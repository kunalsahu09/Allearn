package com.example.voice

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.data.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "VoiceController"

enum class VoicePlaybackState {
    IDLE,
    SPEAKING,
    PAUSED,
    COMPLETED
}

data class HindiVoiceOption(
    val id: String,
    val label: String,
    val isHighQuality: Boolean,
    val isOfflineReady: Boolean
)

data class VoiceUiState(
    val isReady: Boolean = false,
    val isLanguageAvailable: Boolean = true,
    val language: AppLanguage = AppLanguage.BILINGUAL,
    val playbackState: VoicePlaybackState = VoicePlaybackState.IDLE,
    val currentSentenceIndex: Int = -1,
    val sentences: List<String> = emptyList(),
    val speechRate: Float = 0.92f,
    val volume: Float = 0.95f,
    val activeVoiceName: String = "",
    val hasHighQualityVoice: Boolean = false,
    val availableHindiVoices: List<HindiVoiceOption> = emptyList()
) {
    val isHindiAvailable: Boolean get() = isLanguageAvailable
}

/**
 * Free, zero-paid-API narration controller powered by Android's built-in TextToSpeech engine.
 *
 * Key upgrades:
 * - Automatically picks the highest-quality available `hi-IN` voice (preferring offline-ready
 *   high-quality voices) and lets students switch voices or install Google Hindi voice data.
 * - Preprocesses scientific formulas & units into natural speakable phrasing while leaving
 *   on-screen English mathematical notation untouched.
 * - Inserts natural teacher pauses between sentences via `playSilentUtterance`.
 *
 * Note: Quality depends on the voices installed on the user's phone (e.g., Google Speech
 * Recognition & Synthesis). This controller does NOT claim basic TTS sounds human.
 */
class HindiVoiceController(context: Context) {

    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var activeSessionToken: Int = 0
    private var pauseResumeIndex: Int = 0
    private var preferredVoiceId: String? = null

    private val _state = MutableStateFlow(VoiceUiState())
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                applyLocaleAndBestVoice(_state.value.language)
                attachListener()
            } else {
                Log.w(TAG, "TextToSpeech init failed with status=$status")
                _state.value = _state.value.copy(isReady = false, isLanguageAvailable = false)
            }
        }
    }

    fun setLanguage(language: AppLanguage) {
        if (_state.value.language == language && _state.value.isReady) return
        stop()
        _state.value = _state.value.copy(language = language)
        applyLocaleAndBestVoice(language)
    }

    fun setVolume(volume: Float) {
        _state.value = _state.value.copy(volume = volume.coerceIn(0f, 1f))
    }

    fun selectVoice(voiceId: String) {
        preferredVoiceId = voiceId
        applyLocaleAndBestVoice(_state.value.language)
    }

    fun refreshVoices() {
        applyLocaleAndBestVoice(_state.value.language)
    }

    fun openInstallTtsVoiceData() {
        try {
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            appContext.startActivity(intent)
        } catch (e: Exception) {
            Log.w(TAG, "Unable to open TTS voice installer: ${e.message}")
        }
    }

    private fun friendlyVoiceLabel(voice: Voice): String {
        val raw = voice.name
        val quality = when {
            voice.quality >= Voice.QUALITY_VERY_HIGH -> "HD+"
            voice.quality >= Voice.QUALITY_HIGH -> "High"
            else -> "Standard"
        }
        val mode = if (voice.isNetworkConnectionRequired) "Online" else "Offline"
        val shortCode = raw.substringAfterLast("-").take(8)
        return "Hindi ($quality • $mode • $shortCode)"
    }

    private fun applyLocaleAndBestVoice(language: AppLanguage) {
        val engine = tts ?: return
        val wantsHindi = language.usesHindiExplanation
        val target = if (wantsHindi) {
            Locale.Builder().setLanguage("hi").setRegion("IN").build()
        } else {
            Locale.US
        }

        val result = engine.setLanguage(target)
        var langOk = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        if (!langOk) {
            val fallback = if (wantsHindi) Locale.Builder().setLanguage("hi").build() else Locale.ENGLISH
            val fbRes = engine.setLanguage(fallback)
            langOk = fbRes != TextToSpeech.LANG_MISSING_DATA &&
                fbRes != TextToSpeech.LANG_NOT_SUPPORTED
            if (!langOk) {
                engine.language = Locale.getDefault()
            }
        }

        val allVoices = try {
            engine.voices?.toList().orEmpty()
        } catch (_: Exception) {
            emptyList()
        }

        val matchingHindi = allVoices.filter { v ->
            val lang = v.locale?.language?.lowercase().orEmpty()
            lang == "hi"
        }.sortedWith(
            compareByDescending<Voice> { !it.isNetworkConnectionRequired }
                .thenByDescending { it.quality }
        )

        val options = matchingHindi.take(6).map { v ->
            HindiVoiceOption(
                id = v.name,
                label = friendlyVoiceLabel(v),
                isHighQuality = v.quality >= Voice.QUALITY_HIGH,
                isOfflineReady = !v.isNetworkConnectionRequired
            )
        }

        val chosenVoice: Voice? = if (wantsHindi && matchingHindi.isNotEmpty()) {
            matchingHindi.firstOrNull { it.name == preferredVoiceId } ?: matchingHindi.first()
        } else if (!wantsHindi) {
            allVoices
                .filter { it.locale?.language?.lowercase() == "en" }
                .sortedWith(
                    compareByDescending<Voice> { it.locale?.country.equals("IN", ignoreCase = true) }
                        .thenByDescending { !it.isNetworkConnectionRequired }
                        .thenByDescending { it.quality }
                ).firstOrNull()
        } else {
            null
        }

        if (chosenVoice != null) {
            try {
                engine.voice = chosenVoice
            } catch (e: Exception) {
                Log.w(TAG, "Could not select voice ${chosenVoice.name}: ${e.message}")
            }
        }

        engine.setSpeechRate(_state.value.speechRate)
        engine.setPitch(0.98f)

        val activeLabel = chosenVoice?.let {
            if (wantsHindi) friendlyVoiceLabel(it) else "English (${it.locale?.country ?: "EN"})"
        } ?: if (langOk) "System Default TTS" else "Voice Not Installed"

        _state.value = _state.value.copy(
            isReady = true,
            isLanguageAvailable = langOk,
            activeVoiceName = activeLabel,
            hasHighQualityVoice = (chosenVoice?.quality ?: 0) >= Voice.QUALITY_HIGH,
            availableHindiVoices = options
        )
    }

    private fun attachListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                val (token, idx) = parseUtteranceId(utteranceId) ?: return
                if (token != activeSessionToken) return
                pauseResumeIndex = idx
                _state.value = _state.value.copy(
                    playbackState = VoicePlaybackState.SPEAKING,
                    currentSentenceIndex = idx
                )
            }

            override fun onDone(utteranceId: String?) {
                val (token, idx) = parseUtteranceId(utteranceId) ?: return
                if (token != activeSessionToken) return
                val total = _state.value.sentences.size
                if (idx >= total - 1) {
                    pauseResumeIndex = 0
                    _state.value = _state.value.copy(
                        playbackState = VoicePlaybackState.COMPLETED,
                        currentSentenceIndex = -1
                    )
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                val (token, _) = parseUtteranceId(utteranceId) ?: return
                if (token != activeSessionToken) return
                _state.value = _state.value.copy(
                    playbackState = VoicePlaybackState.IDLE,
                    currentSentenceIndex = -1
                )
            }
        })
    }

    private fun parseUtteranceId(id: String?): Pair<Int, Int>? {
        if (id == null) return null
        val parts = id.split("_")
        if (parts.size != 3 || parts[0] != "lv") return null
        val token = parts[1].toIntOrNull() ?: return null
        val index = parts[2].toIntOrNull() ?: return null
        return token to index
    }

    fun loadText(fullText: String, language: AppLanguage? = null) {
        if (language != null) {
            setLanguage(language)
        } else {
            stop()
        }
        val split = splitHindiSentences(fullText)
        pauseResumeIndex = 0
        _state.value = _state.value.copy(
            sentences = split,
            playbackState = VoicePlaybackState.IDLE,
            currentSentenceIndex = -1
        )
    }

    fun play(fullText: String? = null) {
        val engine = tts ?: return
        if (!_state.value.isReady) return
        if (_state.value.volume <= 0.01f) return

        val sentences = if (fullText != null) {
            splitHindiSentences(fullText)
        } else {
            _state.value.sentences
        }
        if (sentences.isEmpty()) return

        pauseResumeIndex = 0
        _state.value = _state.value.copy(sentences = sentences)
        speakFromIndex(engine, sentences, 0)
    }

    fun pause() {
        val engine = tts ?: return
        if (_state.value.playbackState != VoicePlaybackState.SPEAKING) return
        activeSessionToken++
        pauseResumeIndex = _state.value.currentSentenceIndex.coerceAtLeast(0)
        engine.stop()
        _state.value = _state.value.copy(playbackState = VoicePlaybackState.PAUSED)
    }

    fun resume() {
        val engine = tts ?: return
        if (!_state.value.isReady) return
        if (_state.value.volume <= 0.01f) return
        val sentences = _state.value.sentences
        if (sentences.isEmpty()) return
        val idx = pauseResumeIndex.coerceIn(0, sentences.lastIndex)
        speakFromIndex(engine, sentences, idx)
    }

    fun replay() {
        play(null)
    }

    fun stop() {
        activeSessionToken++
        tts?.stop()
        pauseResumeIndex = 0
        _state.value = _state.value.copy(
            playbackState = VoicePlaybackState.IDLE,
            currentSentenceIndex = -1
        )
    }

    fun cycleSpeechRate() {
        val nextRate = when {
            _state.value.speechRate <= 0.84f -> 0.92f
            _state.value.speechRate <= 1.00f -> 1.10f
            else -> 0.80f
        }
        tts?.setSpeechRate(nextRate)
        _state.value = _state.value.copy(speechRate = nextRate)
    }

    private fun speakFromIndex(engine: TextToSpeech, sentences: List<String>, startIndex: Int) {
        activeSessionToken++
        val token = activeSessionToken
        engine.stop()
        engine.setSpeechRate(_state.value.speechRate)
        engine.setPitch(0.98f)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, _state.value.volume.coerceIn(0f, 1f))
        }
        _state.value = _state.value.copy(
            playbackState = VoicePlaybackState.SPEAKING,
            currentSentenceIndex = startIndex
        )
        for (i in startIndex until sentences.size) {
            val mode = if (i == startIndex) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val speakable = prepareSpeechText(sentences[i], _state.value.language)
            engine.speak(speakable, mode, params, "lv_${token}_$i")
            if (i < sentences.lastIndex) {
                val pauseMs = if (sentences[i].endsWith(":") || sentences[i].length < 36) 460L else 360L
                engine.playSilentUtterance(pauseMs, TextToSpeech.QUEUE_ADD, "lvp_${token}_$i")
            }
        }
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }
}

/**
 * Converts scientific symbols, formulas, and units into clearer speakable text so built-in
 * Android Hindi/English TTS pronounces concepts smoothly like a teacher while keeping
 * crisp mathematical notation visible on screen.
 */
fun prepareSpeechText(raw: String, language: AppLanguage): String {
    val hi = language.usesHindiExplanation
    return raw
        .replace("•", ", ")
        .replace("→", if (hi) " से " else " leads to ")
        .replace("⇒", if (hi) " इसलिए " else " therefore ")
        .replace("⇄", if (hi) " आगे पीछे " else " back and forth ")
        .replace("∥", if (hi) " समानांतर " else " parallel to ")
        .replace("⊥", if (hi) " लंबवत " else " perpendicular to ")
        .replace("≈", if (hi) " लगभग " else " approximately ")
        .replace("≥", if (hi) " या उससे अधिक " else " or more ")
        .replace("≤", if (hi) " या उससे कम " else " or less ")
        .replace("∝", if (hi) " समानुपाती " else " proportional to ")
        .replace("∠i = ∠r", if (hi) "angle i बराबर angle r" else "angle i equals angle r")
        .replace("v = f × λ", if (hi) "v बराबर f गुणा lambda" else "v equals f times lambda")
        .replace("T = 1 / f", if (hi) "T बराबर 1 बटा f" else "T equals 1 over f")
        .replace("d = (v × t) / 2", if (hi) "d बराबर v गुणा t बटा 2" else "d equals v times t divided by 2")
        .replace("λ", " lambda ")
        .replace("×", if (hi) " गुणा " else " times ")
        .replace("²", if (hi) " वर्ग " else " squared ")
        .replace("½", if (hi) " आधा " else " half ")
        .replace("m/s", if (hi) " मीटर प्रति सेकंड " else " meters per second ")
        .replace("W/m", if (hi) " वाट प्रति मीटर " else " watts per meter ")
        .replace("kHz", " kilohertz ")
        .replace("Hz", " hertz ")
        .replace("dB", " decibel ")
        .replace("CO₂", "C O 2")
        .replace("O₂", "O 2")
        .replace("H₂O", "H 2 O")
        .replace("°C", if (hi) " डिग्री सेल्सियस " else " degrees Celsius ")
        .replace(Regex("\\s+"), " ")
        .trim()
}

fun splitHindiSentences(text: String): List<String> {
    val cleaned = text.trim()
    if (cleaned.isEmpty()) return emptyList()
    val result = mutableListOf<String>()
    val current = StringBuilder()
    var i = 0
    while (i < cleaned.length) {
        val ch = cleaned[i]
        current.append(ch)
        val isBoundary = (ch == '.' && (i == cleaned.lastIndex || cleaned[i + 1].isWhitespace())) ||
            ch == '?' || ch == '!' || ch == '।' || ch == '॥' || ch == '\n'
        if (isBoundary) {
            val sentence = current.toString().trim()
            if (sentence.isNotEmpty()) {
                result.add(sentence)
            }
            current.clear()
        }
        i++
    }
    val tail = current.toString().trim()
    if (tail.isNotEmpty()) {
        result.add(tail)
    }
    return result
}
