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
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.audio.EducationalCue
import com.example.data.AnimationPlan
import com.example.data.AnimationTemplate
import com.example.data.AppLanguage
import com.example.data.VisualSpec

private fun cycleDurationFor(template: AnimationTemplate): Float = when (template) {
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

private fun supportsCompareToggle(spec: VisualSpec): Boolean = when (spec.animationTemplate) {
    AnimationTemplate.ELECTRIC_CIRCUIT,
    AnimationTemplate.LIGHT_OPTICS,
    AnimationTemplate.SOUND_ANIME_STORY -> true
    AnimationTemplate.SOUND_WAVE -> {
        val key = spec.animationPlan?.soundTopicKey
        key == "needs_medium" || key == "mechanical" || key == "amplitude" || key == "loudness" ||
            key == "pitch" || key == "frequency" || key == "reverberation"
    }
    else -> false
}

private fun compareLabel(spec: VisualSpec, compareAlternate: Boolean, language: AppLanguage): String {
    val isHi = language == AppLanguage.HINDI
    return when (spec.animationTemplate) {
        AnimationTemplate.ELECTRIC_CIRCUIT -> if (compareAlternate) "R = 12 Ω (Low I)" else "R = 4 Ω (High I)"
        AnimationTemplate.LIGHT_OPTICS -> if (compareAlternate) {
            if (isHi) "अपवर्तन" else "Refraction"
        } else {
            if (isHi) "परावर्तन" else "Reflection"
        }
        AnimationTemplate.SOUND_ANIME_STORY -> if (compareAlternate) {
            if (isHi) "कम बनाम तेज़" else "Swap Amp"
        } else {
            if (isHi) "तुलना बदलें" else "Compare Amp"
        }
        AnimationTemplate.SOUND_WAVE -> when (spec.animationPlan?.soundTopicKey) {
            "needs_medium", "mechanical" -> if (compareAlternate) {
                if (isHi) "निर्वात (Vacuum)" else "Vacuum"
            } else {
                if (isHi) "वायु (Air)" else "Air"
            }
            "pitch" -> if (compareAlternate) {
                if (isHi) "उच्च तारत्व" else "High Pitch"
            } else {
                if (isHi) "निम्न तारत्व" else "Low Pitch"
            }
            "frequency" -> if (compareAlternate) "7 Hz (Fast)" else "5 Hz"
            "reverberation" -> if (compareAlternate) "Acoustic Foam" else "Hard Walls"
            else -> if (compareAlternate) {
                if (isHi) "कम आयाम" else "Soft (Low A)"
            } else {
                if (isHi) "अधिक आयाम" else "Loud (High A)"
            }
        }
        else -> if (isHi) "तुलना" else "Compare"
    }
}

/**
 * Computes a phase bucket for firing subtle, non-distracting educational sound cues
 * strictly synced with the animation's physical events and AI AnimationPlan cues.
 */
@Composable
fun LaunchedAnimationSoundSync(
    template: AnimationTemplate,
    progress: Float,
    isPlaying: Boolean,
    animationPlan: AnimationPlan? = null,
    sceneIndex: Int = 0,
    onCue: (EducationalCue) -> Unit
) {
    val phaseBucket = when (template) {
        AnimationTemplate.PENDULUM_OSCILLATION -> {
            if (progress < 0.08f) 1 else if (progress in 0.48f..0.56f) 2 else 0
        }
        AnimationTemplate.HUMAN_HEART -> {
            if (progress < 0.08f || progress in 0.50f..0.58f) 1 else 0
        }
        AnimationTemplate.GRAVITY_FREE_FALL -> {
            if (progress in 0.04f..0.12f) 1 else if (progress in 0.78f..0.86f) 2 else 0
        }
        AnimationTemplate.DISTANCE_MOTION -> {
            if (progress in 0.05f..0.12f || progress in 0.44f..0.50f) 1 else 0
        }
        AnimationTemplate.SOUND_WAVE, AnimationTemplate.SOUND_ANIME_STORY -> {
            if (progress < 0.06f || progress in 0.50f..0.56f) 1 else 0
        }
        AnimationTemplate.CHEMICAL_REACTION -> {
            if (progress in 0.42f..0.50f) 1 else 0
        }
        AnimationTemplate.ELECTRIC_CIRCUIT -> {
            if (progress < 0.06f) 1 else 0
        }
        AnimationTemplate.WATER_CYCLE_MAP -> {
            if (progress in 0.12f..0.20f) 1 else 0
        }
        AnimationTemplate.HISTORICAL_TIMELINE, AnimationTemplate.CIVICS_DEMOCRACY -> {
            if (progress < 0.06f) 1 else 0
        }
        AnimationTemplate.ATOMIC_STRUCTURE, AnimationTemplate.LIGHT_OPTICS -> {
            if (progress < 0.06f) 1 else 0
        }
        AnimationTemplate.PHOTOSYNTHESIS,
        AnimationTemplate.PLANT_ANIMAL_TISSUES,
        AnimationTemplate.PLANT_ANIMAL_CELL -> {
            if (progress < 0.05f) 1 else 0
        }
        AnimationTemplate.VOLCANO_ERUPTION -> {
            if (progress in 0.35f..0.44f) 1 else 0
        }
        else -> 0
    }

    LaunchedEffect(template, phaseBucket, isPlaying, sceneIndex, animationPlan?.soundTopicKey) {
        if (!isPlaying || phaseBucket == 0) return@LaunchedEffect
        val soundKey = animationPlan?.soundTopicKey
        val plannedCueId = animationPlan?.scenes?.getOrNull(sceneIndex)?.soundEffectId
        val cue = when (template) {
            AnimationTemplate.PENDULUM_OSCILLATION -> if (phaseBucket == 1) EducationalCue.PENDULUM_TICK else EducationalCue.PENDULUM_TOCK
            AnimationTemplate.HUMAN_HEART -> EducationalCue.HEARTBEAT
            AnimationTemplate.GRAVITY_FREE_FALL -> if (phaseBucket == 1) EducationalCue.FREE_FALL_SWEEP else EducationalCue.IMPACT_SOFT
            AnimationTemplate.DISTANCE_MOTION -> EducationalCue.ENGINE_PULSE
            AnimationTemplate.SOUND_WAVE -> when (soundKey) {
                "bell_jar_classroom" -> null // handled directly by BellJar3dClassroomCanvas strike/vacuum-fade engine
                "production" -> EducationalCue.ELECTRIC_BELL
                "needs_medium" -> if (phaseBucket == 1) EducationalCue.ELECTRIC_BELL else EducationalCue.VACUUM_PUMP
                "echo", "echolocation", "reflection", "reverberation" -> EducationalCue.ECHO_PING
                "ultrasonic" -> EducationalCue.ULTRASOUND_PING
                "infrasonic" -> EducationalCue.INFRASONIC_HUM
                "longitudinal", "transverse" -> EducationalCue.SOUND_VIBRATION
                else -> EducationalCue.WAVE_PULSE
            }
            AnimationTemplate.SOUND_ANIME_STORY -> when (sceneIndex) {
                10 -> EducationalCue.ECHO_PING
                2, 3, 4 -> EducationalCue.SOUND_VIBRATION
                else -> EducationalCue.WAVE_PULSE
            }
            AnimationTemplate.CHEMICAL_REACTION -> EducationalCue.CHEMICAL_FIZZ
            AnimationTemplate.ELECTRIC_CIRCUIT -> EducationalCue.ELECTRIC_HUM
            AnimationTemplate.WATER_CYCLE_MAP -> EducationalCue.WATER_FLOW
            AnimationTemplate.HISTORICAL_TIMELINE, AnimationTemplate.CIVICS_DEMOCRACY -> EducationalCue.HISTORY_CHIME
            AnimationTemplate.ATOMIC_STRUCTURE, AnimationTemplate.LIGHT_OPTICS -> EducationalCue.ATOM_CHIME
            AnimationTemplate.PHOTOSYNTHESIS,
            AnimationTemplate.PLANT_ANIMAL_TISSUES,
            AnimationTemplate.PLANT_ANIMAL_CELL -> EducationalCue.NATURE_BREEZE
            AnimationTemplate.VOLCANO_ERUPTION -> EducationalCue.VOLCANO_RUMBLE
            else -> plannedCueId?.let { EducationalCue.fromId(it) }
        }
        if (cue != null) onCue(cue)
    }
}

fun nextAnimationSpeed(current: Float): Float = when {
    current <= 0.36f -> 0.5f
    current <= 0.55f -> 1f
    current <= 1.1f -> 1.5f
    current <= 1.6f -> 2f
    else -> 0.35f
}

fun formatSpeedLabel(speed: Float): String = when {
    speed <= 0.36f -> "0.35× Slow"
    speed <= 0.55f -> "0.5×"
    speed <= 1.1f -> "1.0×"
    speed <= 1.6f -> "1.5×"
    else -> "2.0×"
}

@Composable
fun TopicAnimationRenderer(
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    timeline: AnimationTimelineState,
    sceneIndex: Int = 0,
    showFormula: Boolean = true,
    compareAlternate: Boolean = false,
    showLabels: Boolean = true,
    lowPerfMode: Boolean = false,
    closeUp: Boolean = false,
    isSlowMotion: Boolean = false,
    isPlaying: Boolean = true,
    resetOrbitTrigger: Int = 0,
    onSoundCueWithGain: (EducationalCue, Float) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val sceneAlpha = remember { Animatable(1f) }
    LaunchedEffect(focusIndex, sceneIndex, spec.animationTemplate) {
        sceneAlpha.snapTo(0.84f)
        sceneAlpha.animateTo(1f, animationSpec = tween(durationMillis = 220))
    }

    val p = timeline.progress
    val e = timeline.elapsedSeconds
    val soundKey = spec.animationPlan?.soundTopicKey
    Box(modifier = modifier.alpha(sceneAlpha.value)) {
        when (spec.animationTemplate) {
            AnimationTemplate.DISTANCE_MOTION ->
                DistanceMotionCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.GRAVITY_FREE_FALL ->
                GravityFreeFallCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.PENDULUM_OSCILLATION ->
                PendulumOscillationCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.SOUND_ANIME_STORY ->
                SoundWavesAnimeCanvas(
                    progress = p,
                    elapsed = e,
                    sceneIndex = sceneIndex,
                    language = language,
                    showFormula = showFormula,
                    compareAlternate = compareAlternate,
                    modifier = Modifier.fillMaxSize()
                )
            AnimationTemplate.SOUND_WAVE -> {
                if (soundKey == "bell_jar_classroom") {
                    BellJar3dClassroomCanvas(
                        progress = p,
                        elapsed = e,
                        sceneIndex = sceneIndex,
                        language = language,
                        showLabels = showLabels,
                        lowPerfMode = lowPerfMode,
                        closeUp = closeUp,
                        isPlaying = isPlaying,
                        isSlowMotion = isSlowMotion,
                        resetOrbitTrigger = resetOrbitTrigger,
                        onSoundCueWithGain = onSoundCueWithGain,
                        modifier = Modifier.fillMaxSize()
                    )
                } else if (!soundKey.isNullOrBlank() && soundKey != "sound_waves") {
                    SoundTopicSpecificCanvas(
                        soundTopicKey = soundKey,
                        progress = p,
                        elapsed = e,
                        language = language,
                        showFormula = showFormula,
                        compareAlternate = compareAlternate,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    SoundWaveCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
                }
            }
            AnimationTemplate.ELECTRIC_CIRCUIT ->
                ElectricCircuitCanvas(p, e, spec, focusIndex, language, showFormula, compareAlternate, Modifier.fillMaxSize())
            AnimationTemplate.CHEMICAL_REACTION ->
                ChemicalReactionCanvas(p, e, spec, focusIndex, language, showFormula, Modifier.fillMaxSize())
            AnimationTemplate.LIGHT_OPTICS ->
                LightOpticsCanvas(p, e, spec, focusIndex, language, showFormula, compareAlternate, Modifier.fillMaxSize())
            AnimationTemplate.PLANT_ANIMAL_TISSUES ->
                PlantAnimalTissuesCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.PLANT_ANIMAL_CELL ->
                PlantAnimalCellCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.NEWTON_ACTION_REACTION ->
                NewtonActionReactionCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.HUMAN_HEART ->
                HumanHeartCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.VOLCANO_ERUPTION ->
                VolcanoEruptionCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.WATER_CYCLE_MAP ->
                WaterCycleMapCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.HISTORICAL_TIMELINE ->
                HistoricalTimelineCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
            AnimationTemplate.CIVICS_DEMOCRACY ->
                CivicsDemocracyCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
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
            AnimationTemplate.GRAMMAR_BUILDER ->
                GrammarBuilderCanvas(p, e, spec, focusIndex, language, Modifier.fillMaxSize())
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
    showLabels: Boolean = true,
    onToggleLabels: () -> Unit = {},
    lowPerfMode: Boolean = false,
    onToggleLowPerf: () -> Unit = {},
    onReplayNarration: () -> Unit = {},
    onOpenAudioControls: () -> Unit = {},
    observeHint: String? = null,
    onSoundCue: (EducationalCue) -> Unit = {},
    onSoundCueWithGain: (EducationalCue, Float) -> Unit = { cue, _ -> onSoundCue(cue) },
    modifier: Modifier = Modifier
) {
    val isHi = language == AppLanguage.HINDI
    var showFormula by remember(spec.animationTemplate) { mutableStateOf(true) }
    var compareAlternate by remember(spec.animationTemplate, spec.animationPlan?.soundTopicKey) { mutableStateOf(false) }
    var zoomedIn by remember(spec.animationTemplate, spec.animationPlan?.soundTopicKey, sceneIndex) { mutableStateOf(false) }
    var selectedExplainIdx by remember(spec.animationTemplate, sceneIndex) { mutableStateOf<Int?>(null) }
    var resetOrbitTrigger by remember { mutableStateOf(0) }
    val isBellJarClassroom = spec.animationPlan?.soundTopicKey == "bell_jar_classroom"
    val zoomScale = if (zoomedIn && !isBellJarClassroom) 1.25f else 1f

    val timeline = rememberAnimationTimeline(
        isPlaying = isPlaying,
        speedMultiplier = speedMultiplier,
        cycleDurationSeconds = if (isBellJarClassroom && sceneIndex == 6) 11f else cycleDurationFor(spec.animationTemplate),
        resetKey = Triple(spec.animationTemplate, spec.animationPlan?.soundTopicKey, replayTrigger + sceneIndex * 100)
    )

    LaunchedAnimationSoundSync(
        template = spec.animationTemplate,
        progress = timeline.progress,
        isPlaying = isPlaying,
        animationPlan = spec.animationPlan,
        sceneIndex = sceneIndex,
        onCue = onSoundCue
    )

    val safeSceneCount = sceneCount.coerceAtLeast(1)
    val safeSceneIdx = sceneIndex.coerceIn(0, safeSceneCount - 1)
    val percent = (timeline.progress * 100f).toInt().coerceIn(0, 100)
    val styleLabel = spec.animationPlan?.style?.displayLabel(language)
    val badgeText = if (styleLabel != null) {
        "${spec.animationTemplate.displayBadge(language)} • $styleLabel"
    } else {
        spec.animationTemplate.displayBadge(language)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row with title + template/style badge + scene counter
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
                        text = badgeText,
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

            // Honest Fallback Notice when no bespoke physics/science template matched
            if (spec.animationPlan?.isExactMatch == false) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = spec.animationPlan.fallbackReason ?: if (isHi) {
                                "इस विषय के लिए अभी इंटरैक्टिव अवधारणा आरेख दिखाया जा रहा है।"
                            } else {
                                "Showing an interactive concept diagram while a dedicated simulation is planned."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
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
                    sceneIndex = safeSceneIdx,
                    showFormula = showFormula,
                    compareAlternate = compareAlternate,
                    showLabels = showLabels,
                    lowPerfMode = lowPerfMode,
                    closeUp = zoomedIn,
                    isSlowMotion = speedMultiplier <= 0.5f,
                    isPlaying = isPlaying,
                    resetOrbitTrigger = resetOrbitTrigger,
                    onSoundCueWithGain = onSoundCueWithGain,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = zoomScale
                            scaleY = zoomScale
                        }
                )
            }

            if (!observeHint.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = observeHint,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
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

            // Formula, Zoom & Compare interactive toggle chips
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                item {
                    FilterChip(
                        selected = showFormula,
                        onClick = { showFormula = !showFormula },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Functions,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (showFormula) "Formulas: On" else "Formulas: Off",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("toggle_formula_chip")
                    )
                }

                item {
                    FilterChip(
                        selected = zoomedIn,
                        onClick = { zoomedIn = !zoomedIn },
                        leadingIcon = {
                            Icon(
                                imageVector = if (zoomedIn) Icons.Rounded.ZoomOut else Icons.Rounded.ZoomIn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = if (zoomedIn) "1.25× Close-up" else "1.0× View",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("toggle_zoom_chip")
                    )
                }

                item {
                    FilterChip(
                        selected = showLabels,
                        onClick = onToggleLabels,
                        label = {
                            Text(
                                text = if (showLabels) "Labels: On" else "Labels: Off",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("toggle_labels_chip")
                    )
                }

                item {
                    FilterChip(
                        selected = lowPerfMode,
                        onClick = onToggleLowPerf,
                        label = {
                            Text(
                                text = if (lowPerfMode) "Low-Perf: On" else "Low-Perf",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        modifier = Modifier.testTag("toggle_low_perf_chip")
                    )
                }

                if (isBellJarClassroom) {
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { resetOrbitTrigger++ },
                            label = {
                                Text("Reset Orbit", style = MaterialTheme.typography.labelSmall)
                            },
                            modifier = Modifier.testTag("reset_orbit_chip")
                        )
                    }
                }

                item {
                    FilterChip(
                        selected = false,
                        onClick = onReplayNarration,
                        label = {
                            Text(if (isHi) "आवाज़ फिर से" else "Replay Voice", style = MaterialTheme.typography.labelSmall)
                        },
                        modifier = Modifier.testTag("replay_narration_chip")
                    )
                }

                item {
                    FilterChip(
                        selected = false,
                        onClick = onOpenAudioControls,
                        label = {
                            Text("Test SFX", style = MaterialTheme.typography.labelSmall)
                        },
                        modifier = Modifier.testTag("stage_test_sfx_chip")
                    )
                }

                if (supportsCompareToggle(spec)) {
                    item {
                        FilterChip(
                            selected = compareAlternate,
                            onClick = { compareAlternate = !compareAlternate },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = compareLabel(spec, compareAlternate, language),
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.testTag("toggle_compare_chip")
                        )
                    }
                }
            }

            // Interactive node selector pills synced with animation focus (tap to explain!)
            if (spec.visualNodes.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 10.dp),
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
                                .clickable {
                                    onSelectFocusNode(idx)
                                    selectedExplainIdx = if (selectedExplainIdx == idx) null else idx
                                }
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

                // Tap-to-explain detail strip for selected label/object
                val activeExplain = selectedExplainIdx?.let { spec.visualNodes.getOrNull(it) }
                if (activeExplain != null && activeExplain.subtitle.isNotBlank()) {
                    val plannedObj = spec.animationPlan?.scenes?.getOrNull(safeSceneIdx)?.objects?.getOrNull(selectedExplainIdx ?: 0)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = activeExplain.label,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = if (isHi && !plannedObj?.descriptionHindi.isNullOrBlank()) {
                                    plannedObj.descriptionHindi
                                } else {
                                    activeExplain.subtitle
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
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

