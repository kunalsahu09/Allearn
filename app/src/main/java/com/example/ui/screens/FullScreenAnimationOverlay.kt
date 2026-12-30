package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.EducationalCue
import com.example.data.AnimationTemplate
import com.example.data.AppLanguage
import com.example.data.LessonStep
import com.example.data.VisualSpec
import com.example.ui.animations.LaunchedAnimationSoundSync
import com.example.ui.animations.TopicAnimationRenderer
import com.example.ui.animations.formatSpeedLabel
import com.example.ui.animations.rememberAnimationTimeline

private fun fullScreenDurationFor(template: AnimationTemplate): Float = when (template) {
    AnimationTemplate.DISTANCE_MOTION -> 9f
    AnimationTemplate.GRAVITY_FREE_FALL -> 5.5f
    AnimationTemplate.PENDULUM_OSCILLATION -> 3.6f
    AnimationTemplate.SOUND_WAVE -> 4.5f
    AnimationTemplate.SOUND_ANIME_STORY -> 5.5f
    AnimationTemplate.ELECTRIC_CIRCUIT -> 6f
    AnimationTemplate.CHEMICAL_REACTION -> 7f
    AnimationTemplate.LIGHT_OPTICS -> 6.5f
    AnimationTemplate.PLANT_ANIMAL_TISSUES -> 8f
    AnimationTemplate.PLANT_ANIMAL_CELL -> 8f
    AnimationTemplate.WATER_CYCLE_MAP -> 9f
    AnimationTemplate.CIVICS_DEMOCRACY -> 8f
    AnimationTemplate.GRAMMAR_BUILDER -> 7f
    AnimationTemplate.PHOTOSYNTHESIS -> 8f
    AnimationTemplate.DIGESTIVE_SYSTEM -> 9f
    AnimationTemplate.SOLAR_SYSTEM -> 12f
    else -> 7f
}

@Composable
fun FullScreenAnimationOverlay(
    visualSpec: VisualSpec,
    currentLesson: LessonStep,
    focusIndex: Int,
    sceneIndex: Int,
    sceneCount: Int,
    language: AppLanguage,
    isPlaying: Boolean,
    speedMultiplier: Float,
    replayTrigger: Int,
    onTogglePlay: () -> Unit,
    onReplay: () -> Unit,
    onPrevScene: () -> Unit,
    onNextScene: () -> Unit,
    onCycleSpeed: () -> Unit,
    onClose: () -> Unit,
    onSoundCue: (EducationalCue) -> Unit = {},
    onSoundCueWithGain: (EducationalCue, Float) -> Unit = { cue, _ -> onSoundCue(cue) },
    showLabels: Boolean = true,
    lowPerfMode: Boolean = false
) {
    BackHandler(onBack = onClose)
    val isHi = language == AppLanguage.HINDI
    val safeSceneCount = sceneCount.coerceAtLeast(1)
    val safeSceneIdx = sceneIndex.coerceIn(0, safeSceneCount - 1)
    val timeline = rememberAnimationTimeline(
        isPlaying = isPlaying,
        speedMultiplier = speedMultiplier,
        cycleDurationSeconds = fullScreenDurationFor(visualSpec.animationTemplate),
        resetKey = Triple(visualSpec.animationTemplate, visualSpec.animationPlan?.soundTopicKey, replayTrigger)
    )
    LaunchedAnimationSoundSync(
        template = visualSpec.animationTemplate,
        progress = timeline.progress,
        isPlaying = isPlaying,
        animationPlan = visualSpec.animationPlan,
        sceneIndex = safeSceneIdx,
        onCue = onSoundCue
    )
    val percent = (timeline.progress * 100f).toInt().coerceIn(0, 100)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF060A18))
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = visualSpec.visualTitleHindi,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = visualSpec.animationTemplate.displayBadge(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF7DD3FC)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF1E293B)
                ) {
                    Text(
                        text = if (isHi) "दृश्य ${safeSceneIdx + 1}/$safeSceneCount" else "Scene ${safeSceneIdx + 1}/$safeSceneCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("close_fullscreen_animation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CloseFullscreen,
                        contentDescription = if (isHi) "पूर्ण स्क्रीन बंद करें" else "Exit full screen",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                TopicAnimationRenderer(
                    spec = visualSpec,
                    focusIndex = focusIndex,
                    language = language,
                    timeline = timeline,
                    sceneIndex = safeSceneIdx,
                    showLabels = showLabels,
                    lowPerfMode = lowPerfMode,
                    isSlowMotion = speedMultiplier <= 0.5f,
                    isPlaying = isPlaying,
                    onSoundCueWithGain = onSoundCueWithGain,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF141B33),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = if (isHi) {
                            "पाठ ${currentLesson.stepNumber}: ${currentLesson.titleHindi}"
                        } else {
                            "Step ${currentLesson.stepNumber}: ${currentLesson.titleHindi}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFFDE68A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = visualSpec.visualRelationLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isHi) "प्रगति" else "Timeline",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF94A3B8)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Slider(
                            value = timeline.progress,
                            onValueChange = { timeline.seekTo(it) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fullscreen_timeline_slider"),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF38BDF8),
                                activeTrackColor = Color(0xFF38BDF8),
                                inactiveTrackColor = Color(0xFF334155)
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF7DD3FC)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onPrevScene,
                                enabled = safeSceneIdx > 0,
                                modifier = Modifier.testTag("fullscreen_prev_scene_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                                    contentDescription = if (isHi) "पिछला दृश्य" else "Previous Scene",
                                    tint = if (safeSceneIdx > 0) Color.White else Color(0xFF475569)
                                )
                            }

                            Surface(
                                onClick = onTogglePlay,
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF3142CC),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("fullscreen_play_pause_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPlaying) {
                                            if (isHi) "रोकें" else "Pause"
                                        } else {
                                            if (isHi) "चलाएँ" else "Play"
                                        },
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isPlaying) {
                                            if (isHi) "रोकें" else "Pause"
                                        } else {
                                            if (isHi) "चलाएँ" else "Play"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    timeline.replay()
                                    onReplay()
                                },
                                modifier = Modifier.testTag("fullscreen_replay_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Replay,
                                    contentDescription = if (isHi) "फिर से चलाएँ" else "Replay",
                                    tint = Color(0xFF7DD3FC)
                                )
                            }

                            IconButton(
                                onClick = onNextScene,
                                enabled = safeSceneIdx < safeSceneCount - 1,
                                modifier = Modifier.testTag("fullscreen_next_scene_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                                    contentDescription = if (isHi) "अगला दृश्य" else "Next Scene",
                                    tint = if (safeSceneIdx < safeSceneCount - 1) Color.White else Color(0xFF475569)
                                )
                            }
                        }

                        Surface(
                            onClick = onCycleSpeed,
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF283054),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("fullscreen_speed_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Speed,
                                    contentDescription = if (isHi) "गति बदलें" else "Speed",
                                    tint = Color(0xFF7DD3FC),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatSpeedLabel(speedMultiplier),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
