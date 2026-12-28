package com.example.voice

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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

data class VoiceUiState(
    val isReady: Boolean = false,
    val isLanguageAvailable: Boolean = true,
    val language: AppLanguage = AppLanguage.BILINGUAL,
    val playbackState: VoicePlaybackState = VoicePlaybackState.IDLE,
    val currentSentenceIndex: Int = -1,
    val sentences: List<String> = emptyList(),
    val speechRate: Float = 0.95f,
    val volume: Float = 0.90f
) {
    // Backwards-friendly alias
    val isHindiAvailable: Boolean get() = isLanguageAvailable
}

class HindiVoiceController(context: Context) {

    private var tts: TextToSpeech? = null
    private var activeSessionToken: Int = 0
    private var pauseResumeIndex: Int = 0

    private val _state = MutableStateFlow(VoiceUiState())
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                applyLocale(_state.value.language)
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
        applyLocale(language)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        _state.value = _state.value.copy(volume = clamped)
    }

    private fun applyLocale(language: AppLanguage) {
        val engine = tts ?: return
        // Bilingual explanations are in natural Hindi Devanagari with English scientific terms preserved.
        val target = if (language.usesHindiExplanation) Locale.Builder().setLanguage("hi").setRegion("IN").build() else Locale.US
        val result = engine.setLanguage(target)
        val ok = result != TextToSpeech.LANG_MISSING_DATA &&
            result != TextToSpeech.LANG_NOT_SUPPORTED
        if (!ok) {
            val fallback = if (language.usesHindiExplanation) Locale.Builder().setLanguage("hi").build() else Locale.ENGLISH
            val fbRes = engine.setLanguage(fallback)
            val fbOk = fbRes != TextToSpeech.LANG_MISSING_DATA &&
                fbRes != TextToSpeech.LANG_NOT_SUPPORTED
            if (!fbOk) {
                engine.language = Locale.getDefault()
            }
            _state.value = _state.value.copy(isReady = true, isLanguageAvailable = fbOk)
        } else {
            _state.value = _state.value.copy(isReady = true, isLanguageAvailable = true)
        }
        engine.setSpeechRate(_state.value.speechRate)
        engine.setPitch(1.02f)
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
        val nextRate = when (_state.value.speechRate) {
            0.8f -> 0.95f
            0.95f -> 1.15f
            else -> 0.8f
        }
        tts?.setSpeechRate(nextRate)
        _state.value = _state.value.copy(speechRate = nextRate)
    }

    private fun speakFromIndex(engine: TextToSpeech, sentences: List<String>, startIndex: Int) {
        activeSessionToken++
        val token = activeSessionToken
        engine.stop()
        engine.setSpeechRate(_state.value.speechRate)
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, _state.value.volume.coerceIn(0f, 1f))
        }
        _state.value = _state.value.copy(
            playbackState = VoicePlaybackState.SPEAKING,
            currentSentenceIndex = startIndex
        )
        for (i in startIndex until sentences.size) {
            val mode = if (i == startIndex) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            engine.speak(sentences[i], mode, params, "lv_${token}_$i")
        }
    }

    fun shutdown() {
        stop()
        tts?.shutdown()
        tts = null
    }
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
        val isBoundary = ch == '.' && (i == cleaned.lastIndex || cleaned[i + 1].isWhitespace()) ||
            ch == '?' || ch == '!' || ch == '।' || ch == '॥'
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
