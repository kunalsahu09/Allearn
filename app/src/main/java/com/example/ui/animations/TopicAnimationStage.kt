package com.example.ui.animations

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AnimationTemplate
import com.example.data.VisualSpec

@Composable
fun TopicAnimationRenderer(
    spec: VisualSpec,
    focusIndex: Int,
    isPlaying: Boolean,
    speedMultiplier: Float,
    modifier: Modifier = Modifier
) {
    val time = rememberAnimationClock(isPlaying = isPlaying, speedMultiplier = speedMultiplier)
    Box(modifier = modifier) {
        when (spec.animationTemplate) {
            AnimationTemplate.NEWTON_ACTION_REACTION ->
                NewtonActionReactionCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.HUMAN_HEART ->
                HumanHeartCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.VOLCANO_ERUPTION ->
                VolcanoEruptionCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.HISTORICAL_TIMELINE ->
                HistoricalTimelineCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.PYTHAGORAS_TRIANGLE ->
                PythagorasTriangleCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.SOLAR_SYSTEM ->
                SolarSystemCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.PHOTOSYNTHESIS ->
                PhotosynthesisCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.ATOMIC_STRUCTURE ->
                AtomicStructureCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.SUPPLY_DEMAND_GRAPH ->
                SupplyDemandGraphCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.DIGESTIVE_SYSTEM ->
                DigestiveSystemCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
            AnimationTemplate.DYNAMIC_FLOW_DIAGRAM ->
                DynamicFlowDiagramCanvas(time, spec, focusIndex, Modifier.fillMaxSize())
        }
    }
}

@Composable
fun TopicAnimationStageCard(
    spec: VisualSpec,
    focusIndex: Int,
    isPlaying: Boolean,
    speedMultiplier: Float,
    onTogglePlay: () -> Unit,
    onCycleSpeed: () -> Unit,
    onSelectFocusNode: (Int) -> Unit,
    onOpenFullScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header row with title + template badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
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
                        text = spec.animationTemplate.badgeHindi,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(
                    onClick = onOpenFullScreen,
                    modifier = Modifier.testTag("fullscreen_animation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fullscreen,
                        contentDescription = "View full-screen animation",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Live Animation Viewport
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
                    isPlaying = isPlaying,
                    speedMultiplier = speedMultiplier,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Interactive animation controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onTogglePlay,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("animation_play_pause_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPlaying) "Pause" else "Play",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        onClick = onCycleSpeed,
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("animation_speed_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = "Change speed",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${if (speedMultiplier == 1f) "1.0" else speedMultiplier}x",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = if (isPlaying) "Live Animation" else "Paused",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isPlaying) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Interactive node selector pills synced with animation focus
            if (spec.visualNodes.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(spec.visualNodes) { idx, node ->
                        val selected = idx == (focusIndex % spec.visualNodes.size)
                        val accent = parseHexColor(node.colorHex, MaterialTheme.colorScheme.primary)
                        val bg by animateColorAsState(
                            if (selected) accent.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant,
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
                                    fontWeight = FontWeight.Bold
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
                Spacer(modifier = Modifier.height(6.dp))
            }
        }
    }
}
