package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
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
 * Lightweight procedural educational sound engine generating subtle, copyright-free PCM cues
 * directly on Android without bundling heavy audio assets.
 *
 * All cues are intentionally soft, short, and non-distracting, strictly gated by
 * [masterEnabled] and [sfxVolume]. Completed [AudioTrack] instances are released promptly
 * via coroutine timers rather than Looper-dependent playback listeners.
 */
class EducationalSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val pcmCache = ConcurrentHashMap<EducationalCue, ShortArray>()
    private val lastPlayedByCue = ConcurrentHashMap<EducationalCue, Long>()
    private val activeTracks = mutableListOf<AudioTrack>()
    private val trackLock = Any()

    @Volatile
    var masterEnabled: Boolean = true

    @Volatile
    var sfxVolume: Float = 0.35f

    @Volatile
    private var lastAmbientMillis: Long = 0L

    fun play(cue: EducationalCue, minIntervalMs: Long = 160L) {
        if (!masterEnabled) return
        val vol = (sfxVolume * 0.55f).coerceIn(0f, 0.7f) // Never harshly loud
        if (vol <= 0.01f) return

        val now = System.currentTimeMillis()
        val isInteractive = cue in INTERACTIVE_PRIORITY_CUES
        val lastCue = lastPlayedByCue[cue] ?: 0L
        if (now - lastCue < minIntervalMs) return
        // Only debounce ambient animation cues against each other; never suppress quiz/tap feedback.
        if (!isInteractive && now - lastAmbientMillis < 120L) return

        lastPlayedByCue[cue] = now
        if (!isInteractive) {
            lastAmbientMillis = now
        }

        scope.launch {
            try {
                val samples = pcmCache.getOrPut(cue) { synthesizeCue(cue) }
                playSamples(samples, vol)
            } catch (e: Exception) {
                Log.w(TAG, "Sound cue playback skipped for $cue: ${e.message}")
            }
        }
    }

    private fun releaseTrackSafely(track: AudioTrack) {
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                track.stop()
            }
        } catch (_: Exception) {
        }
        try {
            track.release()
        } catch (_: Exception) {
        }
    }

    private fun playSamples(samples: ShortArray, volume: Float) {
        val byteSize = samples.size * 2
        if (byteSize <= 0) return

        val durationMs = ((samples.size * 1000L) / SAMPLE_RATE).coerceAtLeast(50L)

        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
            .setBufferSizeInBytes(byteSize)
            .build()

        track.write(samples, 0, samples.size)
        track.setVolume(volume)

        synchronized(trackLock) {
            // Reclaim stopped tracks proactively before starting a new one
            val iterator = activeTracks.iterator()
            while (iterator.hasNext()) {
                val old = iterator.next()
                if (old.playState != AudioTrack.PLAYSTATE_PLAYING) {
                    releaseTrackSafely(old)
                    iterator.remove()
                }
            }
            while (activeTracks.size >= 4) {
                val oldest = activeTracks.removeAt(0)
                releaseTrackSafely(oldest)
            }
            activeTracks.add(track)
        }

        track.play()

        // Looper-free prompt cleanup once playback duration finishes
        scope.launch {
            delay(durationMs + 100L)
            val removed = synchronized(trackLock) { activeTracks.remove(track) }
            if (removed) {
                releaseTrackSafely(track)
            }
        }
    }

    private fun synthesizeCue(cue: EducationalCue): ShortArray = when (cue) {
        EducationalCue.HEARTBEAT -> generateHeartbeat()
        EducationalCue.PENDULUM_TICK -> generateTick(1180.0, 0.055)
        EducationalCue.PENDULUM_TOCK -> generateTick(890.0, 0.055)
        EducationalCue.ENGINE_PULSE -> generateEnginePulse()
        EducationalCue.FREE_FALL_SWEEP -> generateSweep(540.0, 180.0, 0.34, 0.38)
        EducationalCue.IMPACT_SOFT -> generateTick(115.0, 0.14, 0.55)
        EducationalCue.WAVE_PULSE -> generateSineTone(440.0, 0.22, 0.26)
        EducationalCue.SOUND_VIBRATION -> generateVibratoTone(260.0, 12.0, 0.32, 0.26)
        EducationalCue.ECHO_PING -> generateEchoPing(520.0, 0.58, 0.28)
        EducationalCue.ULTRASOUND_PING -> generateSweep(1800.0, 2600.0, 0.16, 0.18)
        EducationalCue.INFRASONIC_HUM -> generateSineTone(58.0, 0.42, 0.32)
        EducationalCue.CHEMICAL_FIZZ -> generateSoftNoise(0.36, 0.15, lowPassAlpha = 0.28f)
        EducationalCue.ELECTRIC_HUM -> generateChord(listOf(120.0, 240.0), 0.28, 0.16)
        EducationalCue.WATER_FLOW -> generateSoftNoise(0.48, 0.13, lowPassAlpha = 0.10f)
        EducationalCue.HISTORY_CHIME -> generateChord(listOf(392.0, 587.33), 0.40, 0.20)
        EducationalCue.ATOM_CHIME -> generateChord(listOf(523.25, 783.99), 0.32, 0.25)
        EducationalCue.NATURE_BREEZE -> generateSoftNoise(0.55, 0.12)
        EducationalCue.VOLCANO_RUMBLE -> generateSoftNoise(0.45, 0.20, lowPassAlpha = 0.04f)
        EducationalCue.STEP_CHIME -> generateSineTone(659.25, 0.16, 0.22)
        EducationalCue.QUIZ_CORRECT -> generateTwoNote(523.25, 659.25, 0.13, 0.32)
        EducationalCue.QUIZ_WRONG -> generateTwoNote(261.63, 220.0, 0.15, 0.24)
    }

    private fun generateVibratoTone(freqHz: Double, vibHz: Double, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        var phase = 0.0
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val modFreq = freqHz + sin(2.0 * PI * vibHz * t) * 14.0
            phase += 2.0 * PI * modFreq / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0)
            out[i] = (sin(phase) * env * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateEchoPing(freqHz: Double, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val p1 = if (t < 0.16) sin(2.0 * PI * freqHz * t) * exp(-t * 16.0) * 0.9 else 0.0
            val e1T = t - 0.21
            val p2 = if (e1T in 0.0..0.16) sin(2.0 * PI * freqHz * e1T) * exp(-e1T * 18.0) * 0.48 else 0.0
            val e2T = t - 0.40
            val p3 = if (e2T in 0.0..0.16) sin(2.0 * PI * freqHz * e2T) * exp(-e2T * 20.0) * 0.22 else 0.0
            out[i] = ((p1 + p2 + p3) * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateHeartbeat(): ShortArray {
        val totalSamples = (SAMPLE_RATE * 0.42).toInt()
        val out = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val lub = if (t < 0.14) {
                val env = sin(PI * (t / 0.14)).coerceAtLeast(0.0) * exp(-t * 14.0)
                sin(2.0 * PI * 64.0 * t) * env * 0.85
            } else 0.0
            val dubT = t - 0.18
            val dub = if (dubT in 0.0..0.13) {
                val env = sin(PI * (dubT / 0.13)).coerceAtLeast(0.0) * exp(-dubT * 18.0)
                sin(2.0 * PI * 84.0 * dubT) * env * 0.62
            } else 0.0
            out[i] = ((lub + dub) * Short.MAX_VALUE * 0.72).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateTick(freqHz: Double, durationSec: Double, gain: Double = 0.42): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = exp(-t * (42.0 / durationSec.coerceAtLeast(0.04) * 0.06))
            val sample = sin(2.0 * PI * freqHz * t) * env * gain
            out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateEnginePulse(): ShortArray {
        val n = (SAMPLE_RATE * 0.28).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (t / 0.28)).coerceAtLeast(0.0)
            val base = sin(2.0 * PI * 72.0 * t) * 0.6 + sin(2.0 * PI * 144.0 * t) * 0.25
            out[i] = (base * env * 0.24 * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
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
            out[i] = (sin(phase) * env * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateSineTone(freqHz: Double, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0) * exp(-t * 6.0)
            out[i] = (sin(2.0 * PI * freqHz * t) * env * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    private fun generateChord(freqs: List<Double>, durationSec: Double, gain: Double): ShortArray {
        val n = (SAMPLE_RATE * durationSec).toInt()
        val out = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n)).coerceAtLeast(0.0) * exp(-t * 4.5)
            val sum = freqs.sumOf { sin(2.0 * PI * it * t) } / freqs.size.coerceAtLeast(1)
            out[i] = (sum * env * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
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
            out[i] = (sin(2.0 * PI * f1 * t) * env * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        for (i in 0 until n2) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = sin(PI * (i.toDouble() / n2)).coerceAtLeast(0.0) * exp(-t * 5.0)
            out[n1 + i] = (sin(2.0 * PI * f2 * t) * env * gain * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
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
            out[i] = (smoothed * env * gain.toFloat() * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return out
    }

    fun release() {
        synchronized(trackLock) {
            activeTracks.forEach { track ->
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {
                }
            }
            activeTracks.clear()
        }
        pcmCache.clear()
        scope.cancel()
    }
}
