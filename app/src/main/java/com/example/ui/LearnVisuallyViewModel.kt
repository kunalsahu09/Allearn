package com.example.ui

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiTeachingService
import com.example.audio.EducationalCue
import com.example.audio.EducationalSoundEngine
import com.example.audio.SoundDiagnostics
import com.example.data.AppLanguage
import com.example.data.AppScreen
import com.example.data.AudioPreferences
import com.example.data.CachedTopicSummary
import com.example.data.CurriculumBoard
import com.example.data.CurriculumContext
import com.example.data.CustomSyllabusItem
import com.example.data.FirestoreRepository
import com.example.data.LearningProgressData
import com.example.data.PdfUploadHelper
import com.example.data.Subject
import com.example.data.ThemePreferences
import com.example.data.TopicCourse
import com.example.data.UploadedPdfIndex
import com.example.data.formatTextbookTitleWithBoard
import com.example.data.normalizeProgressKey
import com.example.voice.HindiVoiceController
import com.example.voice.VoiceUiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "LearnVisuallyVM"

class LearnVisuallyViewModel(
    private val appContext: Context,
    private val firestoreRepository: FirestoreRepository,
    private val currentUserId: String
) : ViewModel() {

    private val aiService = GeminiTeachingService()
    private val themePrefs = ThemePreferences(appContext)
    val voiceController = HindiVoiceController(appContext)
    val soundEngine = EducationalSoundEngine(appContext)

    val voiceState: StateFlow<VoiceUiState> = voiceController.state
    val soundDiagnostics: StateFlow<SoundDiagnostics> = soundEngine.diagnostics

    val isDarkMode: StateFlow<Boolean> = themePrefs.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val appLanguage: StateFlow<AppLanguage> = themePrefs.languageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppLanguage.BILINGUAL)

    val academicSession: StateFlow<String> = themePrefs.academicSessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "2026–27")

    val selectedClassLevel: StateFlow<Int> = themePrefs.classLevelFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 9)

    val selectedBoard: StateFlow<CurriculumBoard> = themePrefs.boardFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CurriculumBoard.ICSE)

    val audioPreferences: StateFlow<AudioPreferences> = themePrefs.audioPreferencesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AudioPreferences())

    val learningProgress: StateFlow<LearningProgressData> = themePrefs.progressFlow(currentUserId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearningProgressData())

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    val recentTopics: StateFlow<List<CachedTopicSummary>> =
        firestoreRepository.observeRecentLessons(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Error observing synced lessons", rootError)
                _syncError.value = rootError.message ?: "Unable to sync recent lessons."
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val customSyllabusEntries: StateFlow<List<CustomSyllabusItem>> =
        firestoreRepository.observeCustomSyllabus(currentUserId)
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                val rootError = fsError ?: error
                Log.w(TAG, "Error observing custom syllabus", rootError)
                _syncError.value = rootError.message ?: "Unable to sync custom syllabus."
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _selectedSubject = MutableStateFlow(Subject.ALL)
    val selectedSubject: StateFlow<Subject> = _selectedSubject.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _streamCharCount = MutableStateFlow(0)
    val streamCharCount: StateFlow<Int> = _streamCharCount.asStateFlow()

    private val _uploadedPdfIndex = MutableStateFlow<UploadedPdfIndex?>(null)
    val uploadedPdfIndex: StateFlow<UploadedPdfIndex?> = _uploadedPdfIndex.asStateFlow()

    private val _pdfStatusMessage = MutableStateFlow<String?>(null)
    val pdfStatusMessage: StateFlow<String?> = _pdfStatusMessage.asStateFlow()

    private val _isAnalyzingPdf = MutableStateFlow(false)
    val isAnalyzingPdf: StateFlow<Boolean> = _isAnalyzingPdf.asStateFlow()

    private var activeGenerationJob: Job? = null

    init {
        viewModelScope.launch {
            audioPreferences.collectLatest { prefs ->
                soundEngine.masterEnabled = prefs.masterSoundEnabled
                soundEngine.sfxVolume = prefs.sfxVolume
                voiceController.setVolume(if (prefs.masterSoundEnabled) prefs.narrationVolume else 0f)
            }
        }
    }

    fun playSoundCue(cue: EducationalCue) {
        soundEngine.play(cue)
    }

    fun playSoundCueWithGain(cue: EducationalCue, gain: Float) {
        soundEngine.play(cue, gainMultiplier = gain)
    }

    fun toggleMasterSound() {
        val next = !audioPreferences.value.masterSoundEnabled
        viewModelScope.launch {
            themePrefs.setMasterSoundEnabled(next)
            if (!next) voiceController.stop()
        }
    }

    fun setSfxVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        soundEngine.sfxVolume = clamped
        viewModelScope.launch { themePrefs.setSfxVolume(clamped) }
    }

    fun previewSfxVolume(volume: Float) {
        soundEngine.sfxVolume = volume.coerceIn(0f, 1f)
    }

    fun testSoundEffect() {
        soundEngine.testSound()
    }

    fun refreshSoundDiagnostics() {
        soundEngine.refreshDiagnostics()
    }

    fun selectHindiVoice(voiceId: String) {
        voiceController.selectVoice(voiceId)
    }

    fun refreshHindiVoices() {
        voiceController.refreshVoices()
    }

    fun openInstallTtsData() {
        voiceController.openInstallTtsVoiceData()
    }

    fun setNarrationVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        voiceController.setVolume(if (audioPreferences.value.masterSoundEnabled) clamped else 0f)
        viewModelScope.launch { themePrefs.setNarrationVolume(clamped) }
    }

    fun toggleBookmark(progressKey: String) {
        val key = normalizeProgressKey(progressKey)
        soundEngine.play(EducationalCue.STEP_CHIME)
        viewModelScope.launch { themePrefs.toggleBookmark(currentUserId, key) }
    }

    fun setTopicCompleted(progressKey: String, completed: Boolean) {
        val key = normalizeProgressKey(progressKey)
        if (completed) soundEngine.play(EducationalCue.QUIZ_CORRECT)
        viewModelScope.launch {
            themePrefs.setTopicCompleted(currentUserId, key, completed)
            if (completed) {
                themePrefs.setTopicNeedsRevision(currentUserId, key, false)
            }
        }
    }

    fun toggleNeedsRevision(progressKey: String) {
        val key = normalizeProgressKey(progressKey)
        val current = key in learningProgress.value.needsRevisionTopicIds
        viewModelScope.launch { themePrefs.setTopicNeedsRevision(currentUserId, key, !current) }
    }

    fun clearSyncError() {
        _syncError.value = null
    }

    fun toggleDarkMode() {
        viewModelScope.launch { themePrefs.setDarkMode(!isDarkMode.value) }
    }

    /** Cycles Bilingual (EN+हिं) → English (EN) → Hindi (हिन्दी) → Bilingual. */
    fun toggleLanguage() {
        val next = when (appLanguage.value) {
            AppLanguage.BILINGUAL -> AppLanguage.ENGLISH
            AppLanguage.ENGLISH -> AppLanguage.HINDI
            AppLanguage.HINDI -> AppLanguage.BILINGUAL
        }
        viewModelScope.launch {
            themePrefs.setLanguage(next)
            voiceController.setLanguage(next)
        }
    }

    fun onAcademicSessionSelected(session: String) {
        viewModelScope.launch { themePrefs.setAcademicSession(session) }
    }

    fun onClassLevelSelected(classLevel: Int) {
        viewModelScope.launch { themePrefs.setClassLevel(classLevel) }
    }

    fun onBoardSelected(board: CurriculumBoard) {
        viewModelScope.launch { themePrefs.setBoard(board) }
    }

    fun onQueryChanged(value: String) {
        _searchQuery.value = value
    }

    fun onSubjectSelected(subject: Subject) {
        _selectedSubject.value = subject
    }

    fun openCurriculumBrowser() {
        voiceController.stop()
        _screen.value = AppScreen.Curriculum
    }

    fun openPdfUpload() {
        voiceController.stop()
        _pdfStatusMessage.value = null
        _screen.value = AppScreen.PdfUpload
    }

    fun openAdminSyllabus() {
        voiceController.stop()
        _screen.value = AppScreen.AdminSyllabus
    }

    fun handlePickedPdf(uri: Uri) {
        _isAnalyzingPdf.value = true
        _pdfStatusMessage.value = if (appLanguage.value.usesHindiExplanation) {
            "PDF पढ़ा जा रहा है..."
        } else {
            "Reading selected PDF..."
        }
        viewModelScope.launch {
            val readResult = PdfUploadHelper.readPdfFromUri(appContext, uri)
            val payload = readResult.getOrElse { err ->
                _isAnalyzingPdf.value = false
                _pdfStatusMessage.value = err.localizedMessage ?: "Failed to read PDF."
                return@launch
            }

            try {
                _pdfStatusMessage.value = if (appLanguage.value.usesHindiExplanation) {
                    "AI अध्याय और विषय निकाल रहा है (${payload.pageCount} पृष्ठ)..."
                } else {
                    "AI is extracting chapters & topics (${payload.pageCount} pages)..."
                }
                val index = aiService.analyzeUploadedPdf(
                    pdfBytes = payload.bytes,
                    fileName = payload.fileName,
                    pageCount = payload.pageCount,
                    language = appLanguage.value
                )
                _uploadedPdfIndex.value = index
                _pdfStatusMessage.value = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "PDF analysis failed", e)
                _pdfStatusMessage.value = e.localizedMessage ?: "Could not analyze PDF with AI."
            } finally {
                _isAnalyzingPdf.value = false
            }
        }
    }

    fun clearUploadedPdf() {
        _uploadedPdfIndex.value = null
        _pdfStatusMessage.value = null
    }

    fun learnFromUploadedPdfTopic(chapterTitle: String, topicTitle: String) {
        val index = _uploadedPdfIndex.value ?: return
        val ctx = CurriculumContext(
            academicSession = academicSession.value,
            board = selectedBoard.value.label,
            classLevel = index.detectedClassLevel,
            textbookTitle = index.detectedBookTitle,
            chapterTitle = chapterTitle,
            topicTitle = topicTitle,
            isFromUploadedPdf = true,
            pdfFileName = index.fileName,
            learningModeCode = appLanguage.value.code
        )
        startLearning(
            topicQuery = "$topicTitle ($chapterTitle)",
            subject = index.detectedSubject,
            curriculumContext = ctx,
            pdfBytes = index.bytes
        )
    }

    fun reExplainTopic(course: TopicCourse) {
        startLearning(
            topicQuery = course.queryText.ifBlank { course.topicTitleEnglish },
            subject = course.subject,
            curriculumContext = course.curriculumContext,
            reExplainMode = true
        )
    }

    fun startLearning(
        topicQuery: String,
        subject: Subject = _selectedSubject.value,
        curriculumContext: CurriculumContext? = null,
        pdfBytes: ByteArray? = null,
        reExplainMode: Boolean = false
    ) {
        val cleaned = topicQuery.trim()
        if (cleaned.isEmpty()) return

        voiceController.stop()
        activeGenerationJob?.cancel()
        _searchQuery.value = cleaned
        _selectedSubject.value = subject
        _streamCharCount.value = 0

        val effectiveCtx = (curriculumContext ?: CurriculumContext(
            academicSession = academicSession.value,
            board = selectedBoard.value.label,
            classLevel = selectedClassLevel.value,
            learningModeCode = appLanguage.value.code
        ))
        val subtitle = if (reExplainMode) {
            if (appLanguage.value.usesHindiExplanation) "नए आसान उदाहरण के साथ फिर से समझा रहे हैं..." else "Preparing a simpler analogy..."
        } else {
            effectiveCtx.sourceBadge(appLanguage.value)
        }
        _screen.value = AppScreen.Loading(topicQuery = cleaned, subject = subject, subtitle = subtitle)

        activeGenerationJob = viewModelScope.launch {
            try {
                val course = aiService.generateTopicCourse(
                    topicQuery = cleaned,
                    selectedSubject = subject,
                    language = appLanguage.value,
                    curriculumContext = effectiveCtx,
                    pdfBytes = pdfBytes,
                    reExplainMode = reExplainMode,
                    onStreamProgress = { chars ->
                        _streamCharCount.value = chars
                    }
                )
                saveCourseToCloud(course)
                soundEngine.play(EducationalCue.STEP_CHIME)
                _screen.value = AppScreen.Learning(course = course, initialLessonIndex = 0)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Topic generation timed out", e)
                _screen.value = AppScreen.Error(
                    message = "Generating the lesson took too long. Please check your internet connection and try again.",
                    lastQuery = cleaned,
                    lastSubject = subject
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate topic course", e)
                _screen.value = AppScreen.Error(
                    message = e.localizedMessage ?: "Couldn't generate the lesson from AI. Please try again.",
                    lastQuery = cleaned,
                    lastSubject = subject
                )
            }
        }
    }

    fun addCustomSyllabusEntry(
        board: CurriculumBoard,
        session: String,
        classLevel: Int,
        subject: Subject,
        textbookTitle: String,
        chapterNumber: Int,
        chapterTitle: String,
        topicTitle: String
    ) {
        val taggedTitle = formatTextbookTitleWithBoard(board, textbookTitle)
        viewModelScope.launch {
            val result = firestoreRepository.addCustomSyllabusEntry(
                userId = currentUserId,
                academicSession = session,
                classLevel = classLevel,
                subject = subject,
                textbookTitle = taggedTitle,
                chapterNumber = chapterNumber,
                chapterTitle = chapterTitle,
                topicTitle = topicTitle
            )
            result.onFailure {
                _syncError.value = it.localizedMessage ?: "Could not save syllabus entry."
            }
        }
    }

    fun deleteCustomSyllabusEntry(id: String) {
        viewModelScope.launch {
            firestoreRepository.deleteCustomSyllabusEntry(currentUserId, id)
                .onFailure {
                    _syncError.value = it.localizedMessage ?: "Could not delete syllabus entry."
                }
        }
    }

    fun openCachedTopic(id: String) {
        voiceController.stop()
        viewModelScope.launch {
            firestoreRepository.getCourseById(currentUserId, id)
                .onSuccess { course ->
                    if (course != null) {
                        _screen.value = AppScreen.Learning(course = course, initialLessonIndex = 0)
                    } else {
                        _screen.value = AppScreen.Error(
                            message = "This saved lesson could not be found.",
                            lastQuery = _searchQuery.value,
                            lastSubject = _selectedSubject.value
                        )
                    }
                }
                .onFailure { e ->
                    Log.e(TAG, "Failed to open synced lesson", e)
                    _screen.value = AppScreen.Error(
                        message = "Couldn't open the saved lesson. Please try again.",
                        lastQuery = _searchQuery.value,
                        lastSubject = _selectedSubject.value
                    )
                }
        }
    }

    fun deleteCachedTopic(id: String) {
        val target = recentTopics.value.firstOrNull { it.id == id }
        val targetKey = target?.progressKey ?: normalizeProgressKey(id)
        val hasSiblingLanguageVersion = recentTopics.value.any { it.id != id && it.progressKey == targetKey }
        viewModelScope.launch {
            firestoreRepository.deleteLesson(currentUserId, id)
                .onSuccess {
                    if (!hasSiblingLanguageVersion) {
                        themePrefs.removeTopicProgress(currentUserId, setOf(id, targetKey))
                    }
                }
                .onFailure {
                    _syncError.value = it.localizedMessage ?: "Could not remove lesson."
                }
        }
    }

    fun openQuiz(course: TopicCourse) {
        voiceController.stop()
        _screen.value = AppScreen.Quiz(course = course)
    }

    fun reviseTopic(course: TopicCourse) {
        voiceController.stop()
        _screen.value = AppScreen.Learning(course = course, initialLessonIndex = 0)
    }

    fun saveQuizScore(course: TopicCourse, score: Int, total: Int) {
        viewModelScope.launch {
            val key = course.progressKey
            val ratio = score.toFloat() / total.coerceAtLeast(1).toFloat()
            if (ratio >= 0.6f) {
                themePrefs.setTopicCompleted(currentUserId, key, true)
                themePrefs.setTopicNeedsRevision(currentUserId, key, false)
            } else {
                themePrefs.setTopicNeedsRevision(currentUserId, key, true)
            }
            firestoreRepository.updateQuizScore(currentUserId, course, score, total)
                .onFailure {
                    _syncError.value = it.localizedMessage ?: "Could not save quiz score."
                }
        }
    }

    fun cancelGenerationAndGoHome() {
        activeGenerationJob?.cancel()
        goHome()
    }

    fun openSoundWavesHub() {
        voiceController.stop()
        _screen.value = AppScreen.SoundWavesHub
    }

    fun openSoundTopic(topicKey: String) {
        voiceController.stop()
        val course = com.example.data.SoundWavesChapterData.buildSoundTopicCourse(topicKey, appLanguage.value)
        soundEngine.play(EducationalCue.STEP_CHIME)
        _screen.value = AppScreen.Learning(course = course, initialLessonIndex = 0)
    }

    fun openBellJarClassroom() {
        voiceController.stop()
        val course = com.example.data.SoundWavesChapterData.buildBellJarClassroomCourse(appLanguage.value)
        soundEngine.play(EducationalCue.ELECTRIC_BELL, gainMultiplier = 0.75f)
        _screen.value = AppScreen.Learning(course = course, initialLessonIndex = 0)
    }

    fun openAnimeSoundStory() {
        voiceController.stop()
        val course = com.example.data.SoundWavesChapterData.buildAnimeSoundCourse(appLanguage.value)
        soundEngine.play(EducationalCue.WAVE_PULSE)
        _screen.value = AppScreen.Learning(course = course, initialLessonIndex = 0)
    }

    fun openSoundChapterTest() {
        voiceController.stop()
        val course = com.example.data.SoundWavesChapterData.buildChapterTestCourse(appLanguage.value)
        soundEngine.play(EducationalCue.STEP_CHIME)
        _screen.value = AppScreen.Quiz(course = course)
    }

    fun goHome() {
        voiceController.stop()
        _screen.value = AppScreen.Home
    }

    private suspend fun saveCourseToCloud(course: TopicCourse) {
        firestoreRepository.upsertCourse(currentUserId, course)
            .onFailure {
                _syncError.value = it.localizedMessage ?: "Lesson saved temporarily; cloud sync failed."
            }
    }

    override fun onCleared() {
        voiceController.shutdown()
        soundEngine.release()
        super.onCleared()
    }
}
