package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

private const val TAG = "EduSoundEngine"
private const val SAMPLE_RATE = 22_050

enum class EducationalCue {
    HEARTBEAT,
    PENDULUM_TICK,
    PENDULUM_TOCK,
    ENGINE_PULSE,
    FREE_FALL_SWEEP,
    IMPACT_SOFT,
    WAVE_PULSE,
    SOUND_VIBRATION,
    ECHO_PING,
    ULTRASOUND_PING,
    INFRASONIC_HUM,
    CHEMICAL_FIZZ,
    ELECTRIC_HUM,
    WATER_FLOW,
    HISTORY_CHIME,
    ATOM_CHIME,
    NATURE_BREEZE,
    VOLCANO_RUMBLE,
    STEP_CHIME,
    QUIZ_CORRECT,
    QUIZ_WRONG;

    companion object {
        fun fromId(id: String): EducationalCue =
            entries.firstOrNull { it.name.equals(id.trim(), ignoreCase = true) } ?: STEP_CHIME
    }
}

private val INTERACTIVE_PRIORITY_CUES = setOf(
    EducationalCue.QUIZ_CORRECT,
    EducationalCue.QUIZ_WRONG,
    EducationalCue.STEP_CHIME
)

/**
 * Runtime diagnostics surfaced honestly in the Audio Controls panel so users can verify
 * whether their phone's Media Volume is muted or if AudioTrack encountered an error.
 */
data class SoundDiagnostics(
    val lastPlayedCue: String = "",
    val lastPlayedAtMillis: Long = 0L,
    val lastPlaybackOk: Boolean? = null,
    val lastError: String? = null,
    val mediaVolumePercent: Int = 100,
    val isMediaMuted: Boolean = false
)

/**
 * Lightweight procedural educational sound engine generating clear, copyright-free PCM cues
 * directly on Android without bundling heavy audio assets or paid services.
 *
 * Key fixes vs. earlier versions:
 * - Uses [AudioAttributes.USAGE_MEDIA] so SFX follow the phone's Media Volume (instead of
 *   touch/system ring volume, which is often muted on Vivo/Android phones).
 * - Pads short static clips to at least [AudioTrack.getMinBufferSize] and validates
 *   [AudioTrack.STATE_INITIALIZED] + write() return codes before playing.
 * - Uses an audible perceptual volume curve so cues remain clear alongside Hindi TTS narration.
 * - Releases finished tracks via coroutine timers (no Looper dependency).
 */
class EducationalSoundEngine(context: Context? = null) {

    private val audioManager: AudioManager? =
        context?.applicationContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pcmCache = ConcurrentHashMap<EducationalCue, ShortArray>()
    private val lastPlayedByCue = ConcurrentHashMap<EducationalCue, Long>()
    private val activeTracks = mutableListOf<AudioTrack>()
    private val trackLock = Any()

    private val _diagnostics = MutableStateFlow(SoundDiagnostics())
    val diagnostics: StateFlow<SoundDiagnostics> = _diagnostics.asStateFlow()

    @Volatile
    var masterEnabled: Boolean = true

    @Volatile
    var sfxVolume: Float = 0.75f

    @Volatile
    private var lastAmbientMillis: Long = 0L

    private fun readMediaVolumeState(): Pair<Int, Boolean> {
        val am = audioManager ?: return 100 to false
        return try {
            val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val pct = ((current.toFloat() / max.toFloat()) * 100f).toInt().coerceIn(0, 100)
            pct to (current <= 0)
        } catch (_: Exception) {
            100 to false
        }
    }

    fun refreshDiagnostics() {
        val (pct, muted) = readMediaVolumeState()
        _diagnostics.value = _diagnostics.value.copy(
            mediaVolumePercent = pct,
            isMediaMuted = muted
        )
    }

    /**
     * Plays a clear two-stage test tone (chime + echo) for verifying speaker output inside
     * Audio Controls, honoring [masterEnabled] and [sfxVolume].
     */
    fun testSound() {
        val (pct, muted) = readMediaVolumeState()
        if (!masterEnabled) {
            _diagnostics.value = SoundDiagnostics(
                lastPlayedCue = "TEST",
                lastPlayedAtMillis = System.currentTimeMillis(),
                lastPlaybackOk = false,
                lastError = "Master Sound is turned off.",
                mediaVolumePercent = pct,
                isMediaMuted = muted
            )
            return
        }
        val effectiveVol = sfxVolume.coerceIn(0.35f, 1.0f)
        scope.launch {
            try {
                val samples = pcmCache.getOrPut(EducationalCue.ECHO_PING) { synthesizeCue(EducationalCue.ECHO_PING) }
                val ok = playSamples(samples, effectiveVol, "TEST (Echo Ping)")
                if (ok && muted) {
                    _diagnostics.value = _diagnostics.value.copy(
                        lastError = "Device Media Volume is 0% — press Volume Up to hear sound."
                    )
                }
            } catch (e: Exception) {
                Log.w(TAG, "Test sound failed: ${e.message}")
                _diagnostics.value = SoundDiagnostics(
                    lastPlayedCue = "TEST",
                    lastPlayedAtMillis = System.currentTimeMillis(),
                    lastPlaybackOk = false,
                    lastError = e.message ?: "AudioTrack failed",
                    mediaVolumePercent = pct,
                    isMediaMuted = muted
                )
            }
        }
    }

    fun play(cue: EducationalCue, minIntervalMs: Long = 160L) {
        if (!masterEnabled) return
        val vol = sfxVolume.coerceIn(0f, 1f)
        if (vol <= 0.01f) return

        val now = System.currentTimeMillis()
        val isInteractive = cue in INTERACTIVE_PRIORITY_CUES
        val lastCue = lastPlayedByCue[cue] ?: 0L
        if (now - lastCue < minIntervalMs) return
        // Debounce ambient animation cues against each other only; never suppress quiz/tap feedback.
        if (!isInteractive && now - lastAmbientMillis < 120L) return

        lastPlayedByCue[cue] = now
        if (!isInteractive) {
            lastAmbientMillis = now
        }

        scope.launch {
            try {
                val samples = pcmCache.getOrPut(cue) { synthesizeCue(cue) }
                playSamples(samples, vol, cue.name)
            } catch (e: Exception) {
                Log.w(TAG, "Sound cue playback skipped for $cue: ${e.message}")
                val (pct, muted) = readMediaVolumeState()
                _diagnostics.value = _diagnostics.value.copy(
                    lastPlayedCue = cue.name,
                    lastPlayedAtMillis = System.currentTimeMillis(),
                    lastPlaybackOk = false,
                    lastError = e.message,
                    mediaVolumePercent = pct,
                    isMediaMuted = muted
                )
            }
        }
    }

    private fun releaseTrackSafely(track: AudioTrack) {
        try {
            if (track.state == AudioTrack.STATE_INITIALIZED &&
                track.playState == AudioTrack.PLAYSTATE_PLAYING
            ) {
                track.stop()
            }
        } catch (_: Exception) {
        }
        try {
            track.release()
        } catch (_: Exception) {
        }
    }

    private fun playSamples(rawSamples: ShortArray, volume: Float, cueLabel: String): Boolean {
        val (pct, muted) = readMediaVolumeState()
        if (rawSamples.isEmpty()) return false

        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(2048)

        val rawBytes = rawSamples.size * 2
        val paddedSamples = if (rawBytes < minBufBytes) {
            val neededShorts = (minBufBytes + 1) / 2
            rawSamples.copyOf(neededShorts)
        } else {
            rawSamples
        }
        val bufferBytes = paddedSamples.size * 2
        val durationMs = ((rawSamples.size * 1000L) / SAMPLE_RATE).coerceAtLeast(80L)

        // USAGE_MEDIA ensures SFX follow Media Volume alongside Hindi TTS narration and work
        // even when ringtone / touch-sounds are muted on physical Android devices.
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val format = AudioFormat.Builder()
            .setSampleRate(SAMPLE_RATE)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()

        val track = AudioTrack.Builder()
            .setAudioAttributes(attributes)
            .setAudioFormat(format)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(bufferBytes)
            .build()

        if (track.state != AudioTrack.STATE_INITIALIZED) {
            releaseTrackSafely(track)
            Log.w(TAG, "AudioTrack failed to initialize for $cueLabel")
            _diagnostics.value = SoundDiagnostics(
                lastPlayedCue = cueLabel,
                lastPlayedAtMillis = System.currentTimeMillis(),
                lastPlaybackOk = false,
                lastError = "AudioTrack did not initialize.",
                mediaVolumePercent = pct,
                isMediaMuted = muted
            )
            return false
        }

        val written = track.write(paddedSamples, 0, paddedSamples.size)
        if (written < 0) {
            releaseTrackSafely(track)
            Log.w(TAG, "AudioTrack.write failed ($written) for $cueLabel")
            _diagnostics.value = SoundDiagnostics(
                lastPlayedCue = cueLabel,
                lastPlayedAtMillis = System.currentTimeMillis(),
                lastPlaybackOk = false,
                lastError = "AudioTrack write error ($written).",
                mediaVolumePercent = pct,
                isMediaMuted = muted
            )
            return false
        }

        // Direct perceptual gain curve — audible even at 40–60% SFX volume without clipping
        val trackGain = (volume * 0.92f).coerceIn(0f, 0.95f)
        track.setVolume(trackGain)

        synchronized(trackLock) {
            val iterator = activeTracks.iterator()
            while (iterator.hasNext()) {
                val old = iterator.next()
                if (old.state != AudioTrack.STATE_INITIALIZED ||
                    old.playState != AudioTrack.PLAYSTATE_PLAYING
                ) {
                    releaseTrackSafely(old)
                    iterator.remove()
                }
            }
            while (activeTracks.size >= 6) {
                val oldest = activeTracks.removeAt(0)
                releaseTrackSafely(oldest)
            }
            activeTracks.add(track)
        }

        track.play()

        _diagnostics.value = SoundDiagnostics(
            lastPlayedCue = cueLabel,
            lastPlayedAtMillis = System.currentTimeMillis(),
            lastPlaybackOk = true,
            lastError = if (muted) "Device Media Volume is 0% — press Volume Up." else null,
            mediaVolumePercent = pct,
            isMediaMuted = muted
        )

        // Looper-free prompt cleanup after playback duration completes with generous tail buffer
        scope.launch {
            delay(durationMs + 220L)
            val removed = synchronized(trackLock) { activeTracks.remove(track) }
            if (removed) {
                releaseTrackSafely(track)
            }
        }
        return true
    }

    private fun synthesizeCue(cue: EducationalCue): ShortArray = when (cue) {
        EducationalCue.HEARTBEAT -> generateHeartbeat()
        EducationalCue.PENDULUM_TICK -> generateTick(1180.0, 0.08, 0.72)
        EducationalCue.PENDULUM_TOCK -> generateTick(890.0, 0.08, 0.72)
        EducationalCue.ENGINE_PULSE -> generateEnginePulse()
        EducationalCue.FREE_FALL_SWEEP -> generateSweep(620.0, 175.0, 0.38, 0.68)
        EducationalCue.IMPACT_SOFT -> generateTick(120.0, 0.16, 0.78)
        EducationalCue.WAVE_PULSE -> generateSineTone(440.0, 0.28, 0.62)
        EducationalCue.SOUND_VIBRATION -> generateVibratoTone(280.0, 12.0, 0.40, 0.62)
        EducationalCue.ECHO_PING -> generateEchoPing(587.33, 0.68, 0.66)
        EducationalCue.ULTRASOUND_PING -> generateSweep(1650.0, 2650.0, 0.22, 0.50)
        EducationalCue.INFRASONIC_HUM -> generateSineTone(82.0, 0.48, 0.72)
        EducationalCue.CHEMICAL_FIZZ -> generateSoftNoise(0.45, 0.55, lowPassAlpha = 0.34f)
        EducationalCue.ELECTRIC_HUM -> generateChord(listOf(180.0, 360.0), 0.34, 0.48)
        EducationalCue.WATER_FLOW -> generateSoftNoise(0.55, 0.46, lowPassAlpha = 0.14f)
        EducationalCue.HISTORY_CHIME -> generateChord(listOf(392.0, 587.33), 0.44, 0.52)
        EducationalCue.ATOM_CHIME -> generateChord(listOf(523.25, 783.99), 0.36, 0.56)
        EducationalCue.NATURE_BREEZE -> generateSoftNoise(0.60, 0.42, lowPassAlpha = 0.16f)
        EducationalCue.VOLCANO_RUMBLE -> generateSoftNoise(0.55, 0.65, lowPassAlpha = 0.05f)
        EducationalCue.STEP_CHIME -> generateSineTone(659.25, 0.20, 0.52)
        EducationalCue.QUIZ_CORRECT -> generateTwoNote(523.25, 659.25, 0.14, 0.65)
        EducationalCue.QUIZ_WRONG -> generateTwoNote(261.63, 220.0, 0.16, 0.55)
    }

    private fun generateVibratoTone(freqHz: Double, vibHz: Double, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val modFreq = freqHz + sin(2.0 * PI * vibHz * t) * 18.0
            phase += 2.0 * PI * modFreq / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0)
            out[i] = (sin(phase) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateEchoPing(freqHz: Double, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val p1 = if (t < 0.18) sin(2.0 * PI * freqHz * t) * exp(-t * 14.0) * 0.95 else 0.0
            val e1T = t - 0.22
            val p2 = if (e1T in 0.0..0.18) sin(2.0 * PI * freqHz * e1T) * exp(-e1T * 16.0) * 0.56 else 0.0
            val e2T = t - 0.44
            val p3 = if (e2T in 0.0..0.18) sin(2.0 * PI * freqHz * e2T) * exp(-e2T * 18.0) * 0.30 else 0.0
            out[i] = ((p1 + p2 + p3) * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateHeartbeat(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.46).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val lub = if (t < 0.15) {
                val env = sin(PI * (t / 0.15)).coerceAtLeast(0.0) * exp(-t * 12.0)
                (sin(2.0 * PI * 72.0 * t) * 0.75 + sin(2.0 * PI * 144.0 * t) * 0.25) * env * 0.95
            } else 0.0
            val dubT = t - 0.19
            val dub = if (dubT in 0.0..0.14) {
                val env = sin(PI * (dubT / 0.14)).coerceAtLeast(0.0) * exp(-dubT * 15.0)
                (sin(2.0 * PI * 96.0 * dubT) * 0.75 + sin(2.0 * PI * 192.0 * dubT) * 0.25) * env * 0.72
            } else 0.0
            out[i] = ((lub + dub) * Short.MAX_VALUE * 0.85).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateTick(freqHz: Double, durationSec: Double, gain: Double = 0.65): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * (42.0 / durationSec.coerceAtLeast(0.04) * 0.06))
            val sample = sin(2.0 * PI * freqHz * t) * env * gain
            out[i] = (sample * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateEnginePulse(): ShortArray {
        val n = (SAMPLE_RATE * 0.30).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (t / 0.30)).coerceAtLeast(0.0)
            val base = sin(2.0 * PI * 96.0 * t) * 0.65 + sin(2.0 * PI * 192.0 * t) * 0.30
            out[i] = (base * env * 0.56 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateSweep(startHz: Double, endHz: Double, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val frac = i.toDouble() / n
            val freq = startHz + (endHz - startHz) * frac
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(PI * frac).coerceAtLeast(0.0)
            out[i] = (sin(phase) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateSineTone(freqHz: Double, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0) * exp(-t * 4.5)
            out[i] = (sin(2.0 * PI * freqHz * t) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateChord(freqs: List<Double>, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0) * exp(-t * 3.8)
            val sum = freqs.sumOf { sin(2.0 * PI * it * t) } / freqs.size.coerceAtLeast(1)
            out[i] = (sum * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateTwoNote(f1: Double, f2: Double, noteDuration: Double, gain: Double): ShortArray {
        val n1 = (SAMPLE_RATE * noteDuration).toInt()
        val n2 = (SAMPLE_RATE * (noteDuration * 1.35)).toInt()
        val out = ShortArray(n1 + n2)
        for (i in 0 until n1) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n1)).coerceAtLeast(0.0)
            out[i] = (sin(2.0 * PI * f1 * t) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        for (i in 0 until n2) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n2)).coerceAtLeast(0.0) * exp(-t * 4.5)
            out[n1 + i] = (sin(2.0 * PI * f2 * t) * env * gain * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateSoftNoise(durationSec: Double, gain: Double, lowPassAlpha: Float = 0.14f): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val rng = Random(42)
        var smoothed = 0f
        for (i in 0 until n) {
            val white = rng.nextFloat() * 2f - 1f
            smoothed += lowPassAlpha * (white - smoothed)
            val env = sin(PI * (i.toDouble() / n)).toFloat().coerceAtLeast(0f)
            out[i] = (smoothed * env * gain.toFloat() * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun release() {
        synchronized(trackLock) {
            activeTracks.forEach { track -> releaseTrackSafely(track) }
            activeTracks.clear()
        }
        pcmCache.clear()
        scope.cancel()
    }
}
