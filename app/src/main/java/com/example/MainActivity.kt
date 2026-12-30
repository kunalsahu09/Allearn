package com.example

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.configureAppCheck
import com.example.data.AppScreen
import com.example.data.FirestoreRepository
import com.example.ui.LearnVisuallyViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.auth.switchGoogleAccount
import com.example.ui.screens.AdminSyllabusScreen
import com.example.ui.screens.CurriculumBrowserScreen
import com.example.ui.screens.ErrorScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearningScreen
import com.example.ui.screens.LoadingLessonScreen
import com.example.ui.screens.PdfUploadScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SoundWavesChapterScreen
import com.example.ui.theme.LearnVisuallyTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE any UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val auth = Firebase.auth
            val currentUser by auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = auth.currentUser)
            val user = currentUser
            var skipAutoSignIn by remember { mutableStateOf(false) }

            LaunchedEffect(user?.uid) {
                if (user != null) {
                    skipAutoSignIn = false
                }
            }

            if (user == null) {
                LearnVisuallyTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        AuthScreen(
                            skipAutoSignIn = skipAutoSignIn,
                            onAuthSuccess = { skipAutoSignIn = false }
                        )
                    }
                }
            } else {
                key(user.uid) {
                    AuthenticatedApp(
                        currentUserId = user.uid,
                        currentUserEmail = user.email,
                        currentUserName = user.displayName,
                        onExplicitSignOut = { skipAutoSignIn = true }
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedApp(
    currentUserId: String,
    currentUserEmail: String?,
    currentUserName: String?,
    onExplicitSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: LearnVisuallyViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LearnVisuallyViewModel(
                    appContext = app.applicationContext,
                    firestoreRepository = FirestoreRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val academicSession by viewModel.academicSession.collectAsStateWithLifecycle()
    val selectedClassLevel by viewModel.selectedClassLevel.collectAsStateWithLifecycle()
    val selectedBoard by viewModel.selectedBoard.collectAsStateWithLifecycle()
    val audioPreferences by viewModel.audioPreferences.collectAsStateWithLifecycle()
    val learningProgress by viewModel.learningProgress.collectAsStateWithLifecycle()
    val customSyllabusEntries by viewModel.customSyllabusEntries.collectAsStateWithLifecycle()
    val uploadedPdfIndex by viewModel.uploadedPdfIndex.collectAsStateWithLifecycle()
    val isAnalyzingPdf by viewModel.isAnalyzingPdf.collectAsStateWithLifecycle()
    val pdfStatusMessage by viewModel.pdfStatusMessage.collectAsStateWithLifecycle()
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedSubject by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val recentTopics by viewModel.recentTopics.collectAsStateWithLifecycle()
    val streamCharCount by viewModel.streamCharCount.collectAsStateWithLifecycle()
    val voiceState by viewModel.voiceState.collectAsStateWithLifecycle()
    val soundDiagnostics by viewModel.soundDiagnostics.collectAsStateWithLifecycle()
    val syncError by viewModel.syncError.collectAsStateWithLifecycle()

    LearnVisuallyTheme(darkTheme = isDarkMode) {
        Surface(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = {
                    fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                },
                label = "learn_visually_screen"
            ) { currentScreen ->
                when (currentScreen) {
                    is AppScreen.Home -> {
                        HomeScreen(
                            searchQuery = searchQuery,
                            selectedSubject = selectedSubject,
                            recentTopics = recentTopics,
                            isDarkMode = isDarkMode,
                            language = appLanguage,
                            academicSession = academicSession,
                            selectedClassLevel = selectedClassLevel,
                            selectedBoard = selectedBoard,
                            learningProgress = learningProgress,
                            masterSoundEnabled = audioPreferences.masterSoundEnabled,
                            onQueryChanged = viewModel::onQueryChanged,
                            onSubjectSelected = viewModel::onSubjectSelected,
                            onStartLearning = { query, subject ->
                                viewModel.startLearning(query, subject)
                            },
                            onOpenRecent = viewModel::openCachedTopic,
                            onDeleteRecent = viewModel::deleteCachedTopic,
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onToggleMasterSound = viewModel::toggleMasterSound,
                            onOpenCurriculum = viewModel::openCurriculumBrowser,
                            onOpenPdfUpload = viewModel::openPdfUpload,
                            onOpenSoundWavesHub = viewModel::openSoundWavesHub,
                            userEmail = currentUserEmail,
                            userDisplayName = currentUserName,
                            onSwitchAccount = {
                                viewModel.voiceController.stop()
                                switchGoogleAccount(
                                    context = context,
                                    scope = scope,
                                    onSwitchError = { msg ->
                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                    }
                                )
                            },
                            onSignOut = {
                                viewModel.voiceController.stop()
                                onExplicitSignOut()
                                signOutUser(context, scope)
                            },
                            syncError = syncError,
                            onDismissSyncError = viewModel::clearSyncError
                        )
                    }

                    is AppScreen.Curriculum -> {
                        CurriculumBrowserScreen(
                            academicSession = academicSession,
                            selectedClassLevel = selectedClassLevel,
                            selectedBoard = selectedBoard,
                            customEntries = customSyllabusEntries,
                            language = appLanguage,
                            onBoardSelected = viewModel::onBoardSelected,
                            onSessionSelected = viewModel::onAcademicSessionSelected,
                            onClassSelected = viewModel::onClassLevelSelected,
                            onBack = viewModel::goHome,
                            onOpenPdfUpload = viewModel::openPdfUpload,
                            onOpenAdminSyllabus = viewModel::openAdminSyllabus,
                            onOpenSoundWavesHub = viewModel::openSoundWavesHub,
                            onLearnWithAnimation = { query, subject, ctx ->
                                viewModel.startLearning(
                                    topicQuery = query,
                                    subject = subject,
                                    curriculumContext = ctx
                                )
                            }
                        )
                    }

                    is AppScreen.PdfUpload -> {
                        PdfUploadScreen(
                            uploadedIndex = uploadedPdfIndex,
                            isAnalyzing = isAnalyzingPdf,
                            statusMessage = pdfStatusMessage,
                            language = appLanguage,
                            onPdfPicked = viewModel::handlePickedPdf,
                            onClearPdf = viewModel::clearUploadedPdf,
                            onLearnFromPdf = viewModel::learnFromUploadedPdfTopic,
                            onBack = viewModel::goHome
                        )
                    }

                    is AppScreen.AdminSyllabus -> {
                        AdminSyllabusScreen(
                            initialBoard = selectedBoard,
                            customEntries = customSyllabusEntries,
                            onAddEntry = viewModel::addCustomSyllabusEntry,
                            onDeleteEntry = viewModel::deleteCustomSyllabusEntry,
                            onBack = viewModel::openCurriculumBrowser
                        )
                    }

                    is AppScreen.SoundWavesHub -> {
                        SoundWavesChapterScreen(
                            language = appLanguage,
                            onBack = viewModel::goHome,
                            onOpenTopic = viewModel::openSoundTopic,
                            onOpenBellJarClassroom = viewModel::openBellJarClassroom,
                            onOpenAnimeStory = viewModel::openAnimeSoundStory,
                            onStartChapterTest = viewModel::openSoundChapterTest
                        )
                    }

                    is AppScreen.Loading -> {
                        LoadingLessonScreen(
                            topicQuery = currentScreen.topicQuery,
                            subject = currentScreen.subject,
                            streamCharCount = streamCharCount,
                            subtitle = currentScreen.subtitle,
                            onCancel = viewModel::cancelGenerationAndGoHome
                        )
                    }

                    is AppScreen.Learning -> {
                        val course = currentScreen.course
                        LearningScreen(
                            course = course,
                            initialLessonIndex = currentScreen.initialLessonIndex,
                            voiceState = voiceState,
                            voiceController = viewModel.voiceController,
                            audioPreferences = audioPreferences,
                            soundDiagnostics = soundDiagnostics,
                            isBookmarked = course.progressKey in learningProgress.bookmarkedTopicIds,
                            isCompleted = course.progressKey in learningProgress.completedTopicIds,
                            needsRevision = course.progressKey in learningProgress.needsRevisionTopicIds,
                            isDarkMode = isDarkMode,
                            onToggleDarkMode = viewModel::toggleDarkMode,
                            onToggleMasterSound = viewModel::toggleMasterSound,
                            onPreviewSfxVolume = viewModel::previewSfxVolume,
                            onSfxVolumeChange = viewModel::setSfxVolume,
                            onNarrationVolumeChange = viewModel::setNarrationVolume,
                            onTestSound = viewModel::testSoundEffect,
                            onRefreshSoundDiagnostics = viewModel::refreshSoundDiagnostics,
                            onSelectHindiVoice = viewModel::selectHindiVoice,
                            onRefreshHindiVoices = viewModel::refreshHindiVoices,
                            onOpenInstallTtsData = viewModel::openInstallTtsData,
                            onToggleBookmark = { viewModel.toggleBookmark(course.progressKey) },
                            onToggleCompleted = {
                                viewModel.setTopicCompleted(
                                    course.progressKey,
                                    course.progressKey !in learningProgress.completedTopicIds
                                )
                            },
                            onToggleNeedsRevision = { viewModel.toggleNeedsRevision(course.progressKey) },
                            onReExplain = { viewModel.reExplainTopic(course) },
                            onSoundCue = viewModel::playSoundCue,
                            onSoundCueWithGain = viewModel::playSoundCueWithGain,
                            onBackHome = viewModel::goHome,
                            onStartQuiz = { viewModel.openQuiz(course) }
                        )
                    }

                    is AppScreen.Quiz -> {
                        QuizScreen(
                            course = currentScreen.course,
                            isDarkMode = isDarkMode,
                            onQuizCompleted = { score, total ->
                                viewModel.saveQuizScore(currentScreen.course, score, total)
                            },
                            onReviseTopic = { viewModel.reviseTopic(currentScreen.course) },
                            onGoHome = viewModel::goHome,
                            onSoundCue = viewModel::playSoundCue
                        )
                    }

                    is AppScreen.Error -> {
                        ErrorScreen(
                            message = currentScreen.message,
                            onRetry = {
                                viewModel.startLearning(
                                    currentScreen.lastQuery,
                                    currentScreen.lastSubject
                                )
                            },
                            onGoHome = viewModel::goHome
                        )
                    }
                }
            }
        }
    }
}
