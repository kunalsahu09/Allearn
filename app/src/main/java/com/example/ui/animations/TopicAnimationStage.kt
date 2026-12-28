package com.example.ui.animations

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.EducationalCue
import com.example.data.AnimationTemplate
import com.example.data.AppLanguage
import com.example.data.VisualSpec

private fun cycleDurationFor(template: AnimationTemplate): Float = when (template) {
    AnimationTemplate.DISTANCE_MOTION -> 9f
    AnimationTemplate.GRAVITY_FREE_FALL -> 5.5f
    AnimationTemplate.PENDULUM_OSCILLATION -> 3.6f
    AnimationTemplate.SOUND_WAVE -> 4.5f
    AnimationTemplate.PLANT_ANIMAL_TISSUES -> 8f
    AnimationTemplate.PHOTOSYNTHESIS -> 8f
    AnimationTemplate.DIGESTIVE_SYSTEM -> 9f
    AnimationTemplate.SOLAR_SYSTEM -> 12f
    else -> 7f
}

/**
 * Computes a phase bucket for firing subtle, non-distracting educational sound cues
 * strictly synced with the animation's physical events.
 */
@Composable
fun LaunchedAnimationSoundSync(
    template: AnimationTemplate,
    progress: Float,
    isPlaying: Boolean,
    onCue: (EducationalCue) -> Unit
) {
    val phaseBucket = when (template) {
        AnimationTemplate.PENDULUM_OSCILLATION -> {
            // Tick at 0.0 (extreme A) and tock at 0.5 (extreme B)
            if (progress < 0.08f) 1 else if (progress in 0.48f..0.56f) 2 else 0
        }
        AnimationTemplate.HUMAN_HEART -> {
            // Gentle double lub-dub beat twice per 7s cycle
            if (progress < 0.08f || progress in 0.50f..0.58f) 1 else 0
        }
        AnimationTemplate.GRAVITY_FREE_FALL -> {
            if (progress in 0.04f..0.12f) 1 else if (progress in 0.78f..0.86f) 2 else 0
        }
        AnimationTemplate.DISTANCE_MOTION -> {
            if (progress in 0.05f..0.12f || progress in 0.44f..0.50f) 1 else 0
        }
        AnimationTemplate.SOUND_WAVE -> {
            if (progress < 0.06f || progress in 0.50f..0.56f) 1 else 0
        }
        AnimationTemplate.ATOMIC_STRUCTURE -> {
            if (progress < 0.06f) 1 else 0
        }
        AnimationTemplate.PHOTOSYNTHESIS, AnimationTemplate.PLANT_ANIMAL_TISSUES -> {
            if (progress < 0.05f) 1 else 0
        }
        AnimationTemplate.VOLCANO_ERUPTION -> {
            if (progress in 0.35f..0.44f) 1 else 0
        }
        else -> 0
    }

    LaunchedEffect(template, phaseBucket, isPlaying) {
        if (!isPlaying || phaseBucket == 0) return@LaunchedEffect
        val cue = when (template) {
            AnimationTemplate.PENDULUM_OSCILLATION -> if (phaseBucket == 1) EducationalCue.PENDULUM_TICK else EducationalCue.PENDULUM_TOCK
            AnimationTemplate.HUMAN_HEART -> EducationalCue.HEARTBEAT
            AnimationTemplate.GRAVITY_FREE_FALL -> if (phaseBucket == 1) EducationalCue.FREE_FALL_SWEEP else EducationalCue.IMPACT_SOFT
            AnimationTemplate.DISTANCE_MOTION -> EducationalCue.ENGINE_PULSE
            AnimationTemplate.SOUND_WAVE -> EducationalCue.WAVE_PULSE
            AnimationTemplate.ATOMIC_STRUCTURE -> EducationalCue.ATOM_CHIME
            AnimationTemplate.PHOTOSYNTHESIS, AnimationTemplate.PLANT_ANIMAL_TISSUES -> EducationalCue.NATURE_BREEZE
            AnimationTemplate.VOLCANO_ERUPTION -> EducationalCue.VOLCANO_RUMBLE
            else -> null
        }
        if (cue != null) onCue(cue)
    }
}

fun nextAnimationSpeed(current: Float): Float = when (current) {
    0.5f -> 1f
    1f -> 1.5f
    1.5f -> 2f
    else -> 0.5f
}

fun formatSpeedLabel(speed: Float): String = when (speed) {
    0.5f -> "0.5x"
    1f -> "1.0x"
    1.5f -> "1.5x"
    2f -> "2.0x"
    else -> "${speed}x"
}

@Composable
fun TopicAnimationRenderer(
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    timeline: AnimationTimelineState,
    modifier: Modifier = Modifier
) {
    val sceneAlpha = remember { Animatable(1f) }
    LaunchedEffect(focusIndex, spec.animationTemplate) {
        sceneAlpha.snapTo(0.84f)
        sceneAlpha.animateTo(1f, animationSpec = tween(durationMillis = 220))
    }

    val p = timeline.progress
    val e = timeline.elapsedSeconds
    Box(modifier = modifier.alpha(sceneAlpha.value)) {
        when (spec.animationTemplate) {
            AnimationTemplate.DISTANCE_MOTION ->
                DistanceMotionCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.GRAVITY_FREE_FALL ->
                GravityFreeFallCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.PENDULUM_OSCILLATION ->
                PendulumOscillationCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.SOUND_WAVE ->
                SoundWaveCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.PLANT_ANIMAL_TISSUES ->
                PlantAnimalTissuesCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.NEWTON_ACTION_REACTION ->
                NewtonActionReactionCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.HUMAN_HEART ->
                HumanHeartCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.VOLCANO_ERUPTION ->
                VolcanoEruptionCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.HISTORICAL_TIMELINE ->
                HistoricalTimelineCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.PYTHAGORAS_TRIANGLE ->
                PythagorasTriangleCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.SOLAR_SYSTEM ->
                SolarSystemCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.PHOTOSYNTHESIS ->
                PhotosynthesisCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.ATOMIC_STRUCTURE ->
                AtomicStructureCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.SUPPLY_DEMAND_GRAPH ->
                SupplyDemandGraphCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.DIGESTIVE_SYSTEM ->
                DigestiveSystemCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.DYNAMIC_FLOW_DIAGRAM ->
                DynamicFlowDiagramCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
        }
    }
}

@Composable
fun TopicAnimationStageCard(
    spec: VisualSpec,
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
    onSelectFocusNode: (Int) -> Unit,
    onOpenFullScreen: () -> Unit,
    onSoundCue: (EducationalCue) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINDI
    val timeline = rememberAnimationTimeline(
        isPlaying = isPlaying,
        speedMultiplier = speedMultiplier,
        cycleDurationSeconds = cycleDurationFor(spec.animationTemplate),
        resetKey = Pair(spec.animationTemplate, replayTrigger)
    )

    LaunchedAnimationSoundSync(
        template = spec.animationTemplate,
        progress = timeline.progress,
        isPlaying = isPlaying,
        onCue = onSoundCue
    )

    val safeSceneCount = sceneCount.coerceAtLeast(1)
    val safeSceneIdx = sceneIndex.coerceIn(0, safeSceneCount - 1)
    val percent = (timeline.progress * 100f).toInt().coerceIn(0, 100)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row with title + localized template badge + scene counter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = spec.visualTitleHindi,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = spec.animationTemplate.displayBadge(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = if (isHi) "दृश्य ${safeSceneIdx + 1}/$safeSceneCount" else "Scene ${safeSceneIdx + 1}/$safeSceneCount",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = onOpenFullScreen,
                    modifier = Modifier.testTag("fullscreen_animation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fullscreen,
                        contentDescription = if (isHi) "पूर्ण स्क्रीन एनीमेशन देखें" else "View full-screen animation",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Live Interactive Animation Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .aspectRatio(16f / 10f)
                    .clip(RoundedCornerShape(18.dp))
            ) {
                TopicAnimationRenderer(
                    spec = spec,
                    focusIndex = focusIndex,
                    language = language,
                    timeline = timeline,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Scrubbable Timeline / Progress Indicator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 0.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isHi) "प्रगति" else "Timeline",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = timeline.progress,
                    onValueChange = { timeline.seekTo(it) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("animation_timeline_slider"),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$percent%",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Interactive Playback & Scene Controls (all >= 48.dp touch targets)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onPrevScene,
                        enabled = safeSceneIdx > 0,
                        modifier = Modifier.testTag("animation_prev_scene_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                            contentDescription = if (isHi) "पिछला दृश्य" else "Previous Scene"
                        )
                    }

                    Surface(
                        onClick = onTogglePlay,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("animation_play_pause_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) {
                                    if (isHi) "रोकें" else "Pause"
                                } else {
                                    if (isHi) "चलाएँ" else "Play"
                                },
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPlaying) {
                                    if (isHi) "रोकें" else "Pause"
                                } else {
                                    if (isHi) "चलाएँ" else "Play"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            timeline.replay()
                            onReplay()
                        },
                        modifier = Modifier.testTag("animation_replay_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = if (isHi) "फिर से चलाएँ" else "Replay",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    IconButton(
                        onClick = onNextScene,
                        enabled = safeSceneIdx < safeSceneCount - 1,
                        modifier = Modifier.testTag("animation_next_scene_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                            contentDescription = if (isHi) "अगला दृश्य" else "Next Scene"
                        )
                    }
                }

                Surface(
                    onClick = onCycleSpeed,
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("animation_speed_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Speed,
                            contentDescription = if (isHi) "गति बदलें" else "Change speed",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = formatSpeedLabel(speedMultiplier),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Interactive node selector pills synced with animation focus
            if (spec.visualNodes.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(spec.visualNodes) { idx, node ->
                        val selected = idx == (focusIndex.coerceAtLeast(0) % spec.visualNodes.size)
                        val accent = parseHexColor(node.colorHex, MaterialTheme.colorScheme.primary)
                        val bg by animateColorAsState(
                            if (selected) accent.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                            label = "node_bg"
                        )
                        Row(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .clickable { onSelectFocusNode(idx) }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = node.badge.take(2),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = node.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
