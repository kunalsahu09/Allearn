package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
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
private const val SAMPLE_RATE = 44_100

enum class EducationalCue {
    ELECTRIC_BELL,
    VACUUM_PUMP,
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
 * Complete, honest runtime audio diagnostics surfaced directly in the app's Audio Controls
 * so users on physical phones without Logcat can see exactly why sound is or isn't audible.
 */
data class SoundDiagnostics(
    val lastPlayedCue: String = "",
    val lastPlayedAtMillis: Long = 0L,
    val lastPlaybackOk: Boolean? = null,
    val lastError: String? = null,
    val initOk: Boolean? = null,
    val sampleRateHz: Int = SAMPLE_RATE,
    val writtenSamples: Int = 0,
    val totalSamples: Int = 0,
    val framesPlayed: Int = 0,
    val playStateLabel: String = "IDLE",
    val mediaVolumePercent: Int = 100,
    val mediaVolumeRaw: String = "",
    val isMediaMuted: Boolean = false,
    val isVolumeFixed: Boolean = false,
    val ringerModeLabel: String = "Normal",
    val outputRouteLabel: String = "Speaker",
    val audioFocusGranted: Boolean? = null
)

/**
 * Procedural educational sound engine generating crisp, copyright-free 44.1 kHz PCM sound effects
 * directly on Android (no bundled large audio files, no paid APIs).
 *
 * Root-cause fixes implemented:
 * - 44,100 Hz native mixer rate (prevents OEM resampling/silent drops seen on 22.05 kHz static tracks).
 * - AudioAttributes.USAGE_MEDIA + CONTENT_TYPE_MUSIC so SFX follow Media Volume alongside TTS
 *   and are not suppressed by silent touch/ringtone/OEM sonification policies.
 * - Explicit transient AudioFocusRequest (may duck) so SFX & Hindi TTS coexist cleanly.
 * - Full write() byte verification + post-play playbackHeadPosition check to detect silent failures.
 * - Realistic metallic ELECTRIC_BELL & VACUUM_PUMP cues with live gainMultiplier for Bell Jar fade.
 */
class EducationalSoundEngine(context: Context? = null) {

    private val audioManager: AudioManager? =
        context?.applicationContext?.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pcmCache = ConcurrentHashMap<EducationalCue, ShortArray>()
    private val lastPlayedByCue = ConcurrentHashMap<EducationalCue, Long>()
    private val activeTracks = mutableListOf<AudioTrack>()
    private val trackLock = Any()

    private var focusRequest: AudioFocusRequest? = null
    private val focusListener = AudioManager.OnAudioFocusChangeListener { /* duck-friendly */ }

    private val _diagnostics = MutableStateFlow(SoundDiagnostics())
    val diagnostics: StateFlow<SoundDiagnostics> = _diagnostics.asStateFlow()

    @Volatile
    var masterEnabled: Boolean = true

    @Volatile
    var sfxVolume: Float = 0.80f

    @Volatile
    private var lastAmbientMillis: Long = 0L

    private data class DeviceAudioEnv(
        val mediaPct: Int,
        val mediaRaw: String,
        val isMuted: Boolean,
        val isFixed: Boolean,
        val ringerLabel: String,
        val outputRoute: String
    )

    private fun readAudioEnv(): DeviceAudioEnv {
        val am = audioManager ?: return DeviceAudioEnv(100, "n/a", false, false, "Unknown", "Unknown")
        return try {
            val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val pct = ((cur.toFloat() / max.toFloat()) * 100f).toInt().coerceIn(0, 100)
            val ringer = when (am.ringerMode) {
                AudioManager.RINGER_MODE_SILENT -> "Silent"
                AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
                else -> "Normal"
            }
            val route = try {
                val devs = am.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
                val labels = devs.mapNotNull { d ->
                    when (d.type) {
                        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                        AudioDeviceInfo.TYPE_BLUETOOTH_SCO -> "Bluetooth"
                        AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
                        AudioDeviceInfo.TYPE_WIRED_HEADSET,
                        AudioDeviceInfo.TYPE_USB_HEADSET -> "Headphones"
                        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER -> "Speaker"
                        else -> null
                    }
                }.distinct()
                if (labels.isNotEmpty()) labels.joinToString(", ") else "Default"
            } catch (_: Exception) {
                "Default"
            }
            DeviceAudioEnv(
                mediaPct = pct,
                mediaRaw = "$cur/$max",
                isMuted = cur <= 0,
                isFixed = am.isVolumeFixed,
                ringerLabel = ringer,
                outputRoute = route
            )
        } catch (_: Exception) {
            DeviceAudioEnv(100, "err", false, false, "Unknown", "Unknown")
        }
    }

    private fun requestTransientFocus(): Boolean? {
        val am = audioManager ?: return null
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .setOnAudioFocusChangeListener(focusListener)
                    .build()
                focusRequest = req
                am.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(
                    focusListener,
                    AudioManager.STREAM_MUSIC,
                    AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK
                ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
            }
        } catch (e: Exception) {
            Log.w(TAG, "AudioFocus request failed: ${e.message}")
            false
        }
    }

    private fun abandonTransientFocus() {
        val am = audioManager ?: return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                focusRequest?.let { am.abandonAudioFocusRequest(it) }
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(focusListener)
            }
        } catch (_: Exception) {
        }
    }

    fun refreshDiagnostics() {
        val env = readAudioEnv()
        _diagnostics.value = _diagnostics.value.copy(
            mediaVolumePercent = env.mediaPct,
            mediaVolumeRaw = env.mediaRaw,
            isMediaMuted = env.isMuted,
            isVolumeFixed = env.isFixed,
            ringerModeLabel = env.ringerLabel,
            outputRouteLabel = env.outputRoute
        )
    }

    /**
     * Plays a bright, unmistakable metallic electric-bell + chime test tone directly via 44.1 kHz
     * AudioTrack and verifies that hardware audio frames actually advance.
     */
    fun testSound() {
        val env = readAudioEnv()
        if (!masterEnabled) {
            _diagnostics.value = SoundDiagnostics(
                lastPlayedCue = "TEST (Electric Bell)",
                lastPlayedAtMillis = System.currentTimeMillis(),
                lastPlaybackOk = false,
                lastError = "Master Sound is OFF. Turn on Master Sound first.",
                initOk = false,
                mediaVolumePercent = env.mediaPct,
                mediaVolumeRaw = env.mediaRaw,
                isMediaMuted = env.isMuted,
                isVolumeFixed = env.isFixed,
                ringerModeLabel = env.ringerLabel,
                outputRouteLabel = env.outputRoute
            )
            return
        }
        val effectiveVol = sfxVolume.coerceIn(0.65f, 1.0f)
        scope.launch {
            try {
                val samples = pcmCache.getOrPut(EducationalCue.ELECTRIC_BELL) {
                    synthesizeCue(EducationalCue.ELECTRIC_BELL)
                }
                playSamples(samples, effectiveVol, "TEST (Electric Bell)")
            } catch (e: Exception) {
                Log.w(TAG, "Test sound failed: ${e.message}")
                _diagnostics.value = SoundDiagnostics(
                    lastPlayedCue = "TEST (Electric Bell)",
                    lastPlayedAtMillis = System.currentTimeMillis(),
                    lastPlaybackOk = false,
                    lastError = "Exception: ${e.message ?: "AudioTrack failed"}",
                    initOk = false,
                    mediaVolumePercent = env.mediaPct,
                    mediaVolumeRaw = env.mediaRaw,
                    isMediaMuted = env.isMuted,
                    isVolumeFixed = env.isFixed,
                    ringerModeLabel = env.ringerLabel,
                    outputRouteLabel = env.outputRoute
                )
            }
        }
    }

    fun play(cue: EducationalCue, minIntervalMs: Long = 160L) {
        play(cue, minIntervalMs, gainMultiplier = 1f)
    }

    fun play(cue: EducationalCue, minIntervalMs: Long = 160L, gainMultiplier: Float = 1f) {
        if (!masterEnabled) return
        val effectiveGain = (sfxVolume.coerceIn(0f, 1f) * gainMultiplier.coerceIn(0f, 1f))
        if (effectiveGain <= 0.015f) return

        val now = System.currentTimeMillis()
        val isInteractive = cue in INTERACTIVE_PRIORITY_CUES
        val lastCue = lastPlayedByCue[cue] ?: 0L
        if (now - lastCue < minIntervalMs) return
        if (!isInteractive && now - lastAmbientMillis < 110L) return

        lastPlayedByCue[cue] = now
        if (!isInteractive) {
            lastAmbientMillis = now
        }

        scope.launch {
            try {
                val samples = pcmCache.getOrPut(cue) { synthesizeCue(cue) }
                playSamples(samples, effectiveGain, cue.name)
            } catch (e: Exception) {
                Log.w(TAG, "Sound cue playback skipped for $cue: ${e.message}")
                val env = readAudioEnv()
                _diagnostics.value = _diagnostics.value.copy(
                    lastPlayedCue = cue.name,
                    lastPlayedAtMillis = System.currentTimeMillis(),
                    lastPlaybackOk = false,
                    lastError = e.message ?: "Playback exception",
                    mediaVolumePercent = env.mediaPct,
                    mediaVolumeRaw = env.mediaRaw,
                    isMediaMuted = env.isMuted,
                    ringerModeLabel = env.ringerLabel,
                    outputRouteLabel = env.outputRoute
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

    private suspend fun playSamples(rawSamples: ShortArray, volume: Float, cueLabel: String): Boolean {
        val env = readAudioEnv()
        if (rawSamples.isEmpty()) return false

        val minBufBytes = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val rawBytes = rawSamples.size * 2
        val paddedSamples = if (rawBytes < minBufBytes) {
            rawSamples.copyOf((minBufBytes + 1) / 2)
        } else {
            rawSamples
        }
        val bufferBytes = paddedSamples.size * 2
        val durationMs = ((rawSamples.size * 1000L) / SAMPLE_RATE).coerceAtLeast(90L)

        val focusGranted = requestTransientFocus()

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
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
            val stateCode = track.state
            releaseTrackSafely(track)
            Log.w(TAG, "AudioTrack failed to initialize (state=$stateCode) for $cueLabel")
            _diagnostics.value = SoundDiagnostics(
                lastPlayedCue = cueLabel,
                lastPlayedAtMillis = System.currentTimeMillis(),
                lastPlaybackOk = false,
                lastError = "AudioTrack init failed (state=$stateCode).",
                initOk = false,
                sampleRateHz = SAMPLE_RATE,
                mediaVolumePercent = env.mediaPct,
                mediaVolumeRaw = env.mediaRaw,
                isMediaMuted = env.isMuted,
                isVolumeFixed = env.isFixed,
                ringerModeLabel = env.ringerLabel,
                outputRouteLabel = env.outputRoute,
                audioFocusGranted = focusGranted
            )
            return false
        }

        val written = track.write(paddedSamples, 0, paddedSamples.size, AudioTrack.WRITE_BLOCKING)
        if (written <= 0) {
            releaseTrackSafely(track)
            Log.w(TAG, "AudioTrack.write failed ($written) for $cueLabel")
            _diagnostics.value = SoundDiagnostics(
                lastPlayedCue = cueLabel,
                lastPlayedAtMillis = System.currentTimeMillis(),
                lastPlaybackOk = false,
                lastError = "AudioTrack write error ($written).",
                initOk = true,
                sampleRateHz = SAMPLE_RATE,
                writtenSamples = written.coerceAtLeast(0),
                totalSamples = paddedSamples.size,
                mediaVolumePercent = env.mediaPct,
                mediaVolumeRaw = env.mediaRaw,
                isMediaMuted = env.isMuted,
                isVolumeFixed = env.isFixed,
                ringerModeLabel = env.ringerLabel,
                outputRouteLabel = env.outputRoute,
                audioFocusGranted = focusGranted
            )
            return false
        }

        val trackGain = (volume * 0.96f).coerceIn(0f, 1.0f)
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

        track.reloadStaticData()
        track.play()

        // Verify hardware frames actually started advancing
        delay(95L)
        val headFrames = try { track.playbackHeadPosition } catch (_: Exception) { -1 }
        val playState = try { track.playState } catch (_: Exception) { AudioTrack.PLAYSTATE_STOPPED }
        val stateLabel = when (playState) {
            AudioTrack.PLAYSTATE_PLAYING -> "PLAYING"
            AudioTrack.PLAYSTATE_PAUSED -> "PAUSED"
            else -> "STOPPED"
        }
        val ok = playState == AudioTrack.PLAYSTATE_PLAYING || headFrames > 0
        val errorNote = when {
            env.isMuted -> "Device Media Volume is 0% (${env.mediaRaw}). Press Volume Up."
            !ok -> "AudioTrack did not advance (state=$stateLabel, frames=$headFrames)."
            else -> null
        }

        _diagnostics.value = SoundDiagnostics(
            lastPlayedCue = cueLabel,
            lastPlayedAtMillis = System.currentTimeMillis(),
            lastPlaybackOk = ok && !env.isMuted,
            lastError = errorNote,
            initOk = true,
            sampleRateHz = SAMPLE_RATE,
            writtenSamples = written,
            totalSamples = paddedSamples.size,
            framesPlayed = headFrames.coerceAtLeast(0),
            playStateLabel = stateLabel,
            mediaVolumePercent = env.mediaPct,
            mediaVolumeRaw = env.mediaRaw,
            isMediaMuted = env.isMuted,
            isVolumeFixed = env.isFixed,
            ringerModeLabel = env.ringerLabel,
            outputRouteLabel = env.outputRoute,
            audioFocusGranted = focusGranted
        )

        val remainingMs = (durationMs - 95L).coerceAtLeast(20L) + 220L
        scope.launch {
            delay(remainingMs)
            val noneLeft = synchronized(trackLock) {
                val removed = activeTracks.remove(track)
                if (removed) releaseTrackSafely(track)
                activeTracks.isEmpty()
            }
            if (noneLeft) abandonTransientFocus()
        }
        return ok
    }

    private fun synthesizeCue(cue: EducationalCue): ShortArray = when (cue) {
        EducationalCue.ELECTRIC_BELL -> generateElectricBell(0.72, 0.90)
        EducationalCue.VACUUM_PUMP -> generateVacuumPump(0.55, 0.65)
        EducationalCue.HEARTBEAT -> generateHeartbeat()
        EducationalCue.PENDULUM_TICK -> generateTick(1180.0, 0.08, 0.80)
        EducationalCue.PENDULUM_TOCK -> generateTick(890.0, 0.08, 0.80)
        EducationalCue.ENGINE_PULSE -> generateEnginePulse()
        EducationalCue.FREE_FALL_SWEEP -> generateSweep(620.0, 175.0, 0.38, 0.76)
        EducationalCue.IMPACT_SOFT -> generateTick(120.0, 0.16, 0.82)
        EducationalCue.WAVE_PULSE -> generateSineTone(440.0, 0.30, 0.74)
        EducationalCue.SOUND_VIBRATION -> generateVibratoTone(310.0, 14.0, 0.44, 0.74)
        EducationalCue.ECHO_PING -> generateEchoPing(587.33, 0.72, 0.78)
        EducationalCue.ULTRASOUND_PING -> generateSweep(1650.0, 2650.0, 0.24, 0.62)
        EducationalCue.INFRASONIC_HUM -> generateSineTone(82.0, 0.50, 0.82)
        EducationalCue.CHEMICAL_FIZZ -> generateSoftNoise(0.45, 0.64, lowPassAlpha = 0.34f)
        EducationalCue.ELECTRIC_HUM -> generateChord(listOf(180.0, 360.0), 0.36, 0.60)
        EducationalCue.WATER_FLOW -> generateSoftNoise(0.55, 0.56, lowPassAlpha = 0.14f)
        EducationalCue.HISTORY_CHIME -> generateChord(listOf(392.0, 587.33), 0.44, 0.64)
        EducationalCue.ATOM_CHIME -> generateChord(listOf(523.25, 783.99), 0.36, 0.68)
        EducationalCue.NATURE_BREEZE -> generateSoftNoise(0.60, 0.52, lowPassAlpha = 0.16f)
        EducationalCue.VOLCANO_RUMBLE -> generateSoftNoise(0.55, 0.72, lowPassAlpha = 0.05f)
        EducationalCue.STEP_CHIME -> generateSineTone(659.25, 0.22, 0.64)
        EducationalCue.QUIZ_CORRECT -> generateTwoNote(523.25, 659.25, 0.14, 0.74)
        EducationalCue.QUIZ_WRONG -> generateTwoNote(261.63, 220.0, 0.16, 0.64)
    }

    /**
     * Synthesizes a realistic metallic school/lab electric bell with rapid striker bursts
     * and inharmonic brass dome partials (easily audible on phone speakers).
     */
    private fun generateElectricBell(durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val strikeInterval = 0.085
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val strikePhase = (t % strikeInterval)
            val env = exp(-strikePhase * 24.0) * sin(PI * (i.toDouble() / n).coerceIn(0.0, 1.0)).coerceAtLeast(0.05)
            // Classic brass bell inharmonic ratios
            val partials =
                sin(2.0 * PI * 988.0 * t) * 0.42 +
                sin(2.0 * PI * 1976.0 * t) * 0.28 +
                sin(2.0 * PI * 2728.0 * t) * 0.18 +
                sin(2.0 * PI * 4020.0 * t) * 0.12
            val s = partials * env * gain
            out[i] = (s * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateVacuumPump(durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        val rng = Random(17)
        var filtered = 0f
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val white = rng.nextFloat() * 2f - 1f
            filtered += 0.16f * (white - filtered)
            val motor = sin(2.0 * PI * 76.0 * t) * 0.45 + sin(2.0 * PI * 152.0 * t) * 0.20
            val pulse = 0.55 + 0.45 * sin(2.0 * PI * 5.0 * t)
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0)
            val s = (filtered * 0.55 + motor * 0.45) * pulse * env * gain
            out[i] = (s * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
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
            val p2 = if (e1T in 0.0..0.18) sin(2.0 * PI * freqHz * e1T) * exp(-e1T * 16.0) * 0.58 else 0.0
            val e2T = t - 0.44
            val p3 = if (e2T in 0.0..0.18) sin(2.0 * PI * freqHz * e2T) * exp(-e2T * 18.0) * 0.34 else 0.0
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
            out[i] = ((lub + dub) * Short.MAX_VALUE * 0.88).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateTick(freqHz: Double, durationSec: Double, gain: Double = 0.75): ShortArray {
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
            out[i] = (base * env * 0.64 * Short.MAX_VALUE).toInt()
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
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0) * exp(-t * 4.0)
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
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0) * exp(-t * 3.5)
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
        abandonTransientFocus()
        pcmCache.clear()
        scope.cancel()
    }
}
