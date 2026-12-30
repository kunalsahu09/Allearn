package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Summarize
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.audio.EducationalCue
import com.example.audio.SoundDiagnostics
import com.example.data.AppLanguage
import com.example.data.AudioPreferences
import com.example.data.LessonStep
import com.example.data.TopicCourse
import com.example.ui.animations.TopicAnimationStageCard
import com.example.ui.animations.nextAnimationSpeed
import com.example.ui.theme.HighlightSpeechBorderDark
import com.example.ui.theme.HighlightSpeechBorderLight
import com.example.ui.theme.HighlightSpeechDark
import com.example.ui.theme.HighlightSpeechLight
import com.example.ui.theme.JetBrainsMono
import com.example.voice.HindiVoiceController
import com.example.voice.VoicePlaybackState
import com.example.voice.VoiceUiState
import com.example.voice.splitHindiSentences
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearningScreen(
    course: TopicCourse,
    initialLessonIndex: Int,
    voiceState: VoiceUiState,
    voiceController: HindiVoiceController,
    audioPreferences: AudioPreferences = AudioPreferences(),
    soundDiagnostics: SoundDiagnostics = SoundDiagnostics(),
    isBookmarked: Boolean = false,
    isCompleted: Boolean = false,
    needsRevision: Boolean = false,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleMasterSound: () -> Unit = {},
    onPreviewSfxVolume: (Float) -> Unit = {},
    onSfxVolumeChange: (Float) -> Unit = {},
    onNarrationVolumeChange: (Float) -> Unit = {},
    onTestSound: () -> Unit = {},
    onRefreshSoundDiagnostics: () -> Unit = {},
    onSelectHindiVoice: (String) -> Unit = {},
    onRefreshHindiVoices: () -> Unit = {},
    onOpenInstallTtsData: () -> Unit = {},
    onToggleBookmark: () -> Unit = {},
    onToggleCompleted: () -> Unit = {},
    onToggleNeedsRevision: () -> Unit = {},
    onReExplain: () -> Unit = {},
    onSoundCue: (EducationalCue) -> Unit = {},
    onSoundCueWithGain: (EducationalCue, Float) -> Unit = { cue, _ -> onSoundCue(cue) },
    onBackHome: () -> Unit,
    onStartQuiz: () -> Unit
) {
    BackHandler(onBack = onBackHome)

    var lessonIndex by remember(course.id, initialLessonIndex) {
        mutableIntStateOf(initialLessonIndex.coerceIn(0, course.lessons.lastIndex))
    }
    var animationPlaying by remember { mutableStateOf(true) }
    var animationSpeed by remember { mutableFloatStateOf(1f) }
    var replayTrigger by remember { mutableIntStateOf(0) }
    var isFullScreen by remember { mutableStateOf(false) }
    var showAudioControls by remember { mutableStateOf(false) }
    var showLabels by remember { mutableStateOf(true) }
    var lowPerfMode by remember { mutableStateOf(false) }

    val currentLesson = course.lessons[lessonIndex]
    var focusNodeIndex by remember(lessonIndex, course.id) {
        mutableIntStateOf(currentLesson.visualFocusIndex)
    }

    val isLastLesson = lessonIndex == course.lessons.lastIndex
    val isHi = course.language == AppLanguage.HINDI
    val isHindiExplained = course.language.usesHindiExplanation

    LaunchedEffect(lessonIndex, course.id, course.language) {
        voiceController.loadText(currentLesson.explanationHindi, course.language)
    }

    val displaySentences = remember(currentLesson.explanationHindi, voiceState.sentences) {
        if (voiceState.sentences.isNotEmpty()) {
            voiceState.sentences
        } else {
            splitHindiSentences(currentLesson.explanationHindi)
        }
    }

    if (isFullScreen) {
        FullScreenAnimationOverlay(
            visualSpec = course.visualSpec,
            currentLesson = currentLesson,
            focusIndex = focusNodeIndex,
            sceneIndex = lessonIndex,
            sceneCount = course.lessons.size,
            language = course.language,
            isPlaying = animationPlaying,
            speedMultiplier = animationSpeed,
            replayTrigger = replayTrigger,
            onTogglePlay = { animationPlaying = !animationPlaying },
            onReplay = {
                replayTrigger++
                animationPlaying = true
            },
            onPrevScene = { if (lessonIndex > 0) lessonIndex-- },
            onNextScene = { if (lessonIndex < course.lessons.lastIndex) lessonIndex++ },
            onCycleSpeed = { animationSpeed = nextAnimationSpeed(animationSpeed) },
            onClose = { isFullScreen = false },
            onSoundCue = onSoundCue,
            onSoundCueWithGain = onSoundCueWithGain,
            showLabels = showLabels,
            lowPerfMode = lowPerfMode
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    voiceController.stop()
                    onBackHome()
                },
                modifier = Modifier.testTag("learning_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = course.topicTitleHindi,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = course.subject.displayLabel(course.language),
                        style = MaterialTheme.typography.labelSmall,
                        color = subjectColor(course.subject),
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = " • ${course.difficultyLevel} • ${course.estimatedMinutes} min",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                val sourceBadge = course.curriculumContext?.sourceBadge(course.language)
                if (!sourceBadge.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = buildString {
                                append(sourceBadge)
                                course.curriculumContext.chapterTitle?.let { append(" • $it") }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("bookmark_topic_button")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                    contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark topic",
                    tint = if (isBookmarked) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = onToggleCompleted,
                modifier = Modifier.testTag("complete_topic_button")
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.CheckCircleOutline,
                    contentDescription = if (isCompleted) "Completed" else "Mark completed",
                    tint = if (isCompleted) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(
                onClick = { showAudioControls = !showAudioControls },
                modifier = Modifier.testTag("audio_controls_toggle")
            ) {
                Icon(
                    imageVector = if (audioPreferences.masterSoundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = "Sound settings",
                    tint = if (audioPreferences.masterSoundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleDarkMode) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                    contentDescription = if (isDarkMode) "Light mode" else "Dark mode",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        if (showAudioControls) {
            LaunchedEffect(showAudioControls) {
                onRefreshSoundDiagnostics()
            }
            var sfxSlider by remember(audioPreferences.sfxVolume) {
                mutableFloatStateOf(audioPreferences.sfxVolume)
            }
            var narrationSlider by remember(audioPreferences.narrationVolume) {
                mutableFloatStateOf(audioPreferences.narrationVolume)
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Tune, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Master Sound (SFX + Narration)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Switch(
                            checked = audioPreferences.masterSoundEnabled,
                            onCheckedChange = { onToggleMasterSound() },
                            modifier = Modifier.testTag("master_sound_switch")
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "SFX",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.width(74.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = sfxSlider,
                            onValueChange = {
                                sfxSlider = it
                                onPreviewSfxVolume(it)
                            },
                            onValueChangeFinished = { onSfxVolumeChange(sfxSlider) },
                            enabled = audioPreferences.masterSoundEnabled,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${(sfxSlider * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.width(36.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Narration",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.width(74.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Slider(
                            value = narrationSlider,
                            onValueChange = { narrationSlider = it },
                            onValueChangeFinished = { onNarrationVolumeChange(narrationSlider) },
                            enabled = audioPreferences.masterSoundEnabled,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${(narrationSlider * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.width(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                onRefreshSoundDiagnostics()
                                onTestSound()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("test_sound_button")
                        ) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Test Sound Effect")
                        }
                        Text(
                            text = "Media: ${soundDiagnostics.mediaVolumePercent}% (${soundDiagnostics.mediaVolumeRaw.ifBlank { "?" }})",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (soundDiagnostics.isMediaMuted) Color(0xFFDC2626) else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            val initLabel = when (soundDiagnostics.initOk) {
                                true -> "OK"
                                false -> "FAIL"
                                null -> "Pending"
                            }
                            val focusLabel = when (soundDiagnostics.audioFocusGranted) {
                                true -> "Granted"
                                false -> "Denied"
                                null -> "—"
                            }
                            Text(
                                text = "Init: $initLabel • ${soundDiagnostics.sampleRateHz} Hz • Route: ${soundDiagnostics.outputRouteLabel} • Ringer: ${soundDiagnostics.ringerModeLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "State: ${soundDiagnostics.playStateLabel} • Frames: ${soundDiagnostics.framesPlayed}/${soundDiagnostics.totalSamples} • Focus: $focusLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            val statusNote = when {
                                soundDiagnostics.isMediaMuted -> "Phone Media Volume is 0%. Press Volume Up to hear SFX & Hindi narration."
                                !soundDiagnostics.lastError.isNullOrBlank() -> "Error: ${soundDiagnostics.lastError}"
                                soundDiagnostics.lastPlaybackOk == true -> "Sent ${soundDiagnostics.lastPlayedCue} (metallic bell test runs at ≥65% gain). Confirm speaker output on phone."
                                else -> "Tap Test Sound Effect to fire a metallic electric bell tone on Android Media stream."
                            }
                            Text(
                                text = statusNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (soundDiagnostics.isMediaMuted || soundDiagnostics.lastPlaybackOk == false) {
                                    Color(0xFFB45309)
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }

        // Lesson Step Pills
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(course.lessons) { idx, lesson ->
                val selected = idx == lessonIndex
                Surface(
                    onClick = { lessonIndex = idx },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = if (isHi) "पाठ ${lesson.stepNumber}" else "Lesson ${lesson.stepNumber}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
            item {
                Surface(
                    onClick = {
                        voiceController.stop()
                        onStartQuiz()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Quiz",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }

        // Scrollable learning content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    TopicAnimationStageCard(
                        spec = course.visualSpec,
                        focusIndex = focusNodeIndex,
                        sceneIndex = lessonIndex,
                        sceneCount = course.lessons.size,
                        language = course.language,
                        isPlaying = animationPlaying,
                        speedMultiplier = animationSpeed,
                        replayTrigger = replayTrigger,
                        onTogglePlay = { animationPlaying = !animationPlaying },
                        onReplay = {
                            replayTrigger++
                            animationPlaying = true
                        },
                        onPrevScene = { if (lessonIndex > 0) lessonIndex-- },
                        onNextScene = { if (lessonIndex < course.lessons.lastIndex) lessonIndex++ },
                        onCycleSpeed = { animationSpeed = nextAnimationSpeed(animationSpeed) },
                        onSelectFocusNode = {
                            focusNodeIndex = it
                            onSoundCue(EducationalCue.STEP_CHIME)
                        },
                        onOpenFullScreen = { isFullScreen = true },
                        showLabels = showLabels,
                        onToggleLabels = { showLabels = !showLabels },
                        lowPerfMode = lowPerfMode,
                        onToggleLowPerf = { lowPerfMode = !lowPerfMode },
                        onReplayNarration = {
                            voiceController.play(currentLesson.explanationHindi)
                        },
                        onOpenAudioControls = { showAudioControls = true },
                        observeHint = currentLesson.learningObjective,
                        onSoundCue = onSoundCue,
                        onSoundCueWithGain = onSoundCueWithGain
                    )
                }

                item {
                    VoiceTeacherBar(
                        voiceState = voiceState,
                        isHi = isHindiExplained,
                        onPlay = { voiceController.play(currentLesson.explanationHindi) },
                        onPause = { voiceController.pause() },
                        onResume = { voiceController.resume() },
                        onReplay = { voiceController.replay() },
                        onCycleSpeed = { voiceController.cycleSpeechRate() },
                        onSelectVoice = onSelectHindiVoice,
                        onRefreshVoices = onRefreshHindiVoices,
                        onInstallVoiceData = onOpenInstallTtsData
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReExplain,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("re_explain_button")
                        ) {
                            Icon(Icons.Rounded.Psychology, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHindiExplained) "नए उदाहरण से समझाएँ" else "Explain Another Way",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleNeedsRevision,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (needsRevision) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("mark_revision_button")
                        ) {
                            Text(
                                text = if (needsRevision) {
                                    if (isHi) "दोहराना ★" else "Revise ★"
                                } else {
                                    if (isHi) "दोहराएँ" else "Mark Revise"
                                },
                                color = if (needsRevision) Color(0xFFD97706) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (!currentLesson.learningObjective.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TrackChanges,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = if (isHi) "अधिगम उद्देश्य (Learning Objective)" else "Learning Objective",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = currentLesson.learningObjective,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    ExplanationCard(
                        lesson = currentLesson,
                        sentences = displaySentences,
                        activeSentenceIndex = if (voiceState.playbackState == VoicePlaybackState.SPEAKING) {
                            voiceState.currentSentenceIndex
                        } else {
                            -1
                        },
                        isDarkMode = isDarkMode
                    )
                }

                if (!currentLesson.textbookDefinition.isNullOrBlank()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "पाठ्यपुस्तक परिभाषा (Textbook Definition)" else "Textbook Definition",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentLesson.textbookDefinition,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (!currentLesson.formulaOrEquation.isNullOrBlank()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Functions,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "मुख्य सूत्र / समीकरण" else "Key Formula / Equation",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentLesson.formulaOrEquation,
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMono),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (currentLesson.importantPoints.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "मुख्य बिंदु" else "Key Takeaways",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                currentLesson.importantPoints.forEach { pt ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 8.dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.tertiary)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = pt,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (currentLesson.realLifeExampleHindi.isNotBlank()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "दैनिक जीवन का उदाहरण" else "Real-Life Example",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = currentLesson.realLifeExampleHindi,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                if (currentLesson.keywords.isNotEmpty()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "मुख्य शब्द और सरल अर्थ" else "Key Terms & Simple Definitions",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    currentLesson.keywords.forEach { kw ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    text = kw.term,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = kw.simpleMeaningHindi,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!currentLesson.commonMistake.isNullOrBlank()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.2.dp, Color(0xFFEF4444).copy(alpha = 0.45f)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.WarningAmber, null, tint = Color(0xFFDC2626), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "सामान्य गलती से बचें" else "Common Mistake to Avoid",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFFDC2626),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentLesson.commonMistake,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (!currentLesson.rememberTip.isNullOrBlank()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.2.dp, Color(0xFF10B981).copy(alpha = 0.50f)),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF10B981).copy(alpha = 0.12f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, tint = Color(0xFF059669), modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "परीक्षा के लिए याद रखें" else "Remember for Exams",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFF059669),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentLesson.rememberTip,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (!currentLesson.conceptCheckQuestion.isNullOrBlank()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.HelpOutline, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "त्वरित अवधारणा जाँच" else "Quick Concept Check",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentLesson.conceptCheckQuestion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                if (!currentLesson.additionalKnowledge.isNullOrBlank()) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Explore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isHi) "अतिरिक्त ज्ञान (पाठ्यपुस्तक के बाहर)" else "Beyond the Textbook • Additional Knowledge",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = currentLesson.additionalKnowledge,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                if (isLastLesson) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                MaterialTheme.colorScheme.primary,
                                                MaterialTheme.colorScheme.tertiary
                                            )
                                        )
                                    )
                                    .padding(18.dp)
                            ) {
                                Column {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Summarize,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHi) "अध्याय सारांश" else "Lesson Summary",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = course.shortSummaryHindi,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White.copy(alpha = 0.95f)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Button(
                                        onClick = {
                                            voiceController.stop()
                                            onStartQuiz()
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color.White,
                                            contentColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("start_quiz_cta_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isHi) "5 प्रश्नों की क्विज़ लें!" else "Take the 5-Question Quiz!",
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }
            }
        }

        // Bottom Previous / Next Lesson Controls
        Surface(
            tonalElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (lessonIndex > 0) lessonIndex-- },
                    enabled = lessonIndex > 0,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("prev_lesson_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isHi) "पिछला" else "Previous")
                }

                Button(
                    onClick = {
                        if (!isLastLesson) {
                            lessonIndex++
                        } else {
                            voiceController.stop()
                            onStartQuiz()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isLastLesson) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("next_lesson_button")
                ) {
                    Text(
                        if (isLastLesson) {
                            if (isHi) "क्विज़ शुरू करें" else "Start Quiz"
                        } else {
                            if (isHi) "अगला पाठ" else "Next Lesson"
                        }
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = if (isLastLesson) Icons.Rounded.Quiz else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceTeacherBar(
    voiceState: VoiceUiState,
    isHi: Boolean,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onReplay: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSelectVoice: (String) -> Unit = {},
    onRefreshVoices: () -> Unit = {},
    onInstallVoiceData: () -> Unit = {}
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_teacher_avatar_1797957458346),
                    contentDescription = "AI Voice Teacher",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHi) "Hindi Voice Teacher (Android TTS)" else "Voice Teacher (Android TTS)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = when (voiceState.playbackState) {
                            VoicePlaybackState.SPEAKING -> "Speaking with formula pacing..."
                            VoicePlaybackState.PAUSED -> "Paused — tap Resume"
                            VoicePlaybackState.COMPLETED -> "Explanation complete"
                            VoicePlaybackState.IDLE -> if (voiceState.isHindiAvailable) {
                                if (voiceState.activeVoiceName.isNotBlank()) voiceState.activeVoiceName
                                else "Tap Play to listen along"
                            } else {
                                "Hindi voice pack missing — tap Get Voices below"
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = "${voiceState.speechRate}x",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (voiceState.availableHindiVoices.isNotEmpty() || !voiceState.hasHighQualityVoice) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(voiceState.availableHindiVoices.take(4)) { _, option ->
                        FilterChip(
                            selected = voiceState.activeVoiceName == option.label,
                            onClick = { onSelectVoice(option.id) },
                            label = {
                                Text(
                                    text = option.label.removePrefix("Hindi "),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            }
                        )
                    }
                    item {
                        Surface(
                            onClick = onInstallVoiceData,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("get_hindi_voices_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Download, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Get Hindi Voices",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                    item {
                        IconButton(onClick = onRefreshVoices) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh voices", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val primaryLabel = when (voiceState.playbackState) {
                    VoicePlaybackState.SPEAKING -> "Pause"
                    VoicePlaybackState.PAUSED -> "Resume"
                    else -> "Play"
                }
                val primaryIcon = when (voiceState.playbackState) {
                    VoicePlaybackState.SPEAKING -> Icons.Rounded.Pause
                    else -> Icons.Rounded.PlayArrow
                }

                Button(
                    onClick = {
                        when (voiceState.playbackState) {
                            VoicePlaybackState.SPEAKING -> onPause()
                            VoicePlaybackState.PAUSED -> onResume()
                            else -> onPlay()
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("voice_play_pause_button")
                ) {
                    Icon(
                        imageVector = primaryIcon,
                        contentDescription = primaryLabel,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(primaryLabel)
                }

                OutlinedButton(
                    onClick = onReplay,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("voice_replay_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = "Replay",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Replay")
                }
            }
        }
    }
}

@Composable
private fun ExplanationCard(
    lesson: LessonStep,
    sentences: List<String>,
    activeSentenceIndex: Int,
    isDarkMode: Boolean
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Step ${lesson.stepNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (!lesson.whatWhyHowTag.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = lesson.whatWhyHowTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = lesson.titleHindi,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))

            sentences.forEachIndexed { idx, sentence ->
                val isHighlighted = idx == activeSentenceIndex
                val bg by animateColorAsState(
                    targetValue = when {
                        isHighlighted && isDarkMode -> HighlightSpeechDark
                        isHighlighted -> HighlightSpeechLight
                        else -> Color.Transparent
                    },
                    label = "sentence_highlight_bg"
                )
                val border by animateColorAsState(
                    targetValue = when {
                        isHighlighted && isDarkMode -> HighlightSpeechBorderDark
                        isHighlighted -> HighlightSpeechBorderLight
                        else -> Color.Transparent
                    },
                    label = "sentence_highlight_border"
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    border = if (isHighlighted) BorderStroke(1.5.dp, border) else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                ) {
                    Text(
                        text = sentence,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(
                            horizontal = if (isHighlighted) 10.dp else 2.dp,
                            vertical = if (isHighlighted) 6.dp else 2.dp
                        )
                    )
                }
            }
        }
    }
}
