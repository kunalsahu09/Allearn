package com.example.ui.animations

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.EducationalCue
import com.example.data.AppLanguage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

private data class Vec3(val x: Float, val y: Float, val z: Float)

private data class ProjectedPt(val x: Float, val y: Float, val z: Float, val scale: Float)

private data class OrbitCamera(
    val yaw: Float,
    val pitch: Float,
    val zoom: Float,
    val targetX: Float = 0f,
    val targetY: Float = 0f
)

private fun targetCameraForScene(sceneIndex: Int): OrbitCamera = when (sceneIndex.coerceIn(0, 7)) {
    0 -> OrbitCamera(yaw = -0.32f, pitch = 0.24f, zoom = 0.96f, targetX = 0f, targetY = 0f)     // Science Lab entry
    1 -> OrbitCamera(yaw = -0.14f, pitch = 0.14f, zoom = 1.62f, targetX = 0f, targetY = -0.18f) // Electric bell zoom
    2 -> OrbitCamera(yaw = 0.0f, pitch = 0.06f, zoom = 1.85f, targetX = 0.08f, targetY = -0.05f)// Inside jar molecules
    3 -> OrbitCamera(yaw = 0.05f, pitch = 0.04f, zoom = 2.05f, targetX = -0.15f, targetY = 0f)  // Close-up Compression
    4 -> OrbitCamera(yaw = -0.05f, pitch = 0.04f, zoom = 2.05f, targetX = 0.22f, targetY = 0f)  // Close-up Rarefaction
    5 -> OrbitCamera(yaw = 0.0f, pitch = 0.08f, zoom = 1.25f, targetX = 0.08f, targetY = 0f)    // Full Longitudinal Wave
    6 -> OrbitCamera(yaw = -0.26f, pitch = 0.18f, zoom = 0.98f, targetX = 0.08f, targetY = 0f)  // Bell Jar Vacuum Experiment
    else -> OrbitCamera(yaw = 0.0f, pitch = 0.12f, zoom = 1.0f, targetX = 0f, targetY = 0f)     // Final 4-step recap
}

private fun project3D(
    p: Vec3,
    camYaw: Float,
    camPitch: Float,
    camDist: Float,
    zoom: Float,
    targetX: Float,
    targetY: Float,
    cx: Float,
    cy: Float,
    baseScale: Float
): ProjectedPt {
    val tx = p.x - targetX
    val ty = p.y - targetY
    val tz = p.z

    val cosY = cos(camYaw)
    val sinY = sin(camYaw)
    val rx = tx * cosY - tz * sinY
    val rz1 = tx * sinY + tz * cosY

    val cosP = cos(camPitch)
    val sinP = sin(camPitch)
    val ry = ty * cosP - rz1 * sinP
    val rz = ty * sinP + rz1 * cosP

    val zEye = (camDist + rz).coerceAtLeast(0.8f)
    val fov = camDist * zoom
    val persp = fov / zEye
    return ProjectedPt(
        x = cx + rx * persp * baseScale,
        y = cy + ry * persp * baseScale,
        z = rz,
        scale = persp
    )
}

/**
 * Interactive 2.5D Perspective Classroom for the exact 8-scene Bell Jar Sound Waves lesson.
 * Uses a real 3D-to-2D FOV projection matrix, drag-to-orbit yaw/pitch camera, smooth animated
 * camera transitions between scenes, painter Z-sorting, and an optional Low-Performance fallback.
 *
 * NOTE: Honestly labeled "Interactive 2.5D Perspective" on Android (no unverified OpenGL shaders).
 */
@Composable
fun BellJar3dClassroomCanvas(
    progress: Float,
    elapsed: Float,
    sceneIndex: Int,
    language: AppLanguage,
    showLabels: Boolean,
    lowPerfMode: Boolean,
    closeUp: Boolean,
    isPlaying: Boolean,
    isSlowMotion: Boolean,
    resetOrbitTrigger: Int = 0,
    onSoundCueWithGain: (EducationalCue, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val safeScene = sceneIndex.coerceIn(0, 7)
    var userYaw by remember(safeScene, resetOrbitTrigger) { mutableFloatStateOf(0f) }
    var userPitch by remember(safeScene, resetOrbitTrigger) { mutableFloatStateOf(0f) }

    val baseCam = targetCameraForScene(safeScene)
    val closeBoost = if (closeUp) 1.24f else 1.0f

    val animYaw by animateFloatAsState(
        targetValue = (baseCam.yaw + userYaw).coerceIn(-1.2f, 1.2f),
        animationSpec = tween(durationMillis = if (userYaw == 0f) 520 else 90),
        label = "bj_yaw"
    )
    val animPitch by animateFloatAsState(
        targetValue = (baseCam.pitch + userPitch).coerceIn(-0.45f, 0.72f),
        animationSpec = tween(durationMillis = if (userPitch == 0f) 520 else 90),
        label = "bj_pitch"
    )
    val animZoom by animateFloatAsState(
        targetValue = baseCam.zoom * closeBoost,
        animationSpec = tween(durationMillis = 520),
        label = "bj_zoom"
    )
    val animTargetX by animateFloatAsState(
        targetValue = baseCam.targetX,
        animationSpec = tween(durationMillis = 520),
        label = "bj_tx"
    )
    val animTargetY by animateFloatAsState(
        targetValue = baseCam.targetY,
        animationSpec = tween(durationMillis = 520),
        label = "bj_ty"
    )

    // Scene 7 vacuum level: 0f = full air (1.0 atm), 1f = vacuum (0.0 atm)
    val vacuumFraction = if (safeScene == 6) {
        ((progress - 0.14f) / 0.72f).coerceIn(0f, 1f)
    } else {
        0f
    }

    // Synchronized Electric Bell strike & Vacuum Pump SFX cues (including fade with air density!)
    val strikeBucket = remember { mutableIntStateOf(-1) }
    val currentStrike = if (isPlaying && safeScene in listOf(1, 2, 5, 6, 7)) {
        (elapsed * if (isSlowMotion) 1.1f else 2.2f).toInt()
    } else {
        -1
    }
    LaunchedEffect(currentStrike, safeScene, isPlaying) {
        if (!isPlaying || currentStrike < 0 || currentStrike == strikeBucket.intValue) return@LaunchedEffect
        strikeBucket.intValue = currentStrike
        when (safeScene) {
            1 -> onSoundCueWithGain(EducationalCue.ELECTRIC_BELL, 0.90f)
            2, 5 -> if (currentStrike % 2 == 0) onSoundCueWithGain(EducationalCue.ELECTRIC_BELL, 0.45f)
            6 -> {
                val gain = (1f - vacuumFraction).coerceIn(0f, 1f)
                if (vacuumFraction in 0.12f..0.88f && currentStrike % 2 == 1) {
                    onSoundCueWithGain(EducationalCue.VACUUM_PUMP, 0.50f)
                }
                if (gain > 0.06f) {
                    onSoundCueWithGain(EducationalCue.ELECTRIC_BELL, gain * 0.90f)
                }
            }
            7 -> if (currentStrike % 3 == 0) onSoundCueWithGain(EducationalCue.ELECTRIC_BELL, 0.50f)
        }
    }

    val labelPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val subPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(230, 186, 230, 253)
            textSize = 21f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
    }
    val badgePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(255, 254, 240, 138)
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
    }
    val wavePath = remember { Path() }
    val glassPath = remember { Path() }
    val hosePath = remember { Path() }

    val particleCount = if (lowPerfMode) 18 else 34
    val baseParticles = remember(particleCount) {
        buildList {
            val cols = if (lowPerfMode) 9 else 17
            val rows = particleCount / cols
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val x = -0.82f + (c.toFloat() / (cols - 1).coerceAtLeast(1)) * 1.64f
                    val y = -0.22f + (r.toFloat() / (rows - 1).coerceAtLeast(1)) * 0.36f
                    val z = ((c * 7 + r * 13) % 10 - 5) * 0.055f
                    add(Triple(x, y, z))
                }
            }
        }
    }

    // Separate static microscopic field for Scenes 2, 3, 4, 5
    val microCols = if (lowPerfMode) 14 else 22
    val microRows = if (lowPerfMode) 4 else 6

    Box(
        modifier = modifier
            .testTag("bell_jar_classroom_viewport")
            .pointerInput(safeScene) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    userYaw = (userYaw + dragAmount.x * 0.0055f).coerceIn(-0.95f, 0.95f)
                    userPitch = (userPitch + dragAmount.y * 0.0040f).coerceIn(-0.35f, 0.55f)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.53f
            val baseScale = min(w, h) * 0.56f
            val camDist = 3.6f

            // Background Lab Studio Gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = when (safeScene) {
                        2, 3, 4 -> listOf(Color(0xFF040D1E), Color(0xFF0B2545), Color(0xFF071A30))
                        6 -> listOf(Color(0xFF070F24), Color(0xFF10243E), Color(0xFF091322))
                        else -> listOf(Color(0xFF081428), Color(0xFF0F2942), Color(0xFF0B1C30))
                    }
                )
            )

            // Subtle lab ambient spotlight glow behind bell jar
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF0EA5E9).copy(alpha = 0.22f), Color.Transparent),
                    center = Offset(cx, cy * 0.85f),
                    radius = baseScale * 1.4f
                ),
                center = Offset(cx, cy * 0.85f),
                radius = baseScale * 1.4f
            )

            fun p(x: Float, y: Float, z: Float): ProjectedPt =
                project3D(Vec3(x, y, z), animYaw, animPitch, camDist, animZoom, animTargetX, animTargetY, cx, cy, baseScale)

            val omega = (2f * PI.toFloat()) * elapsed * if (isSlowMotion) 0.45f else 1.25f

            when (safeScene) {
                2, 3, 4, 5 -> {
                    drawMicroscopicWaveClassroom(
                        w = w,
                        h = h,
                        sceneIndex = safeScene,
                        omega = omega,
                        elapsed = elapsed,
                        microCols = microCols,
                        microRows = microRows,
                        showLabels = showLabels,
                        lowPerfMode = lowPerfMode,
                        isSlowMotion = isSlowMotion,
                        language = language,
                        wavePath = wavePath,
                        labelPaint = labelPaint,
                        subPaint = subPaint,
                        badgePaint = badgePaint
                    )
                }

                7 -> {
                    drawFinalRecapScene(
                        w = w,
                        h = h,
                        progress = progress,
                        elapsed = elapsed,
                        omega = omega,
                        showLabels = showLabels,
                        labelPaint = labelPaint,
                        subPaint = subPaint,
                        badgePaint = badgePaint
                    )
                }

                else -> {
                    // Scenes 0 (Science Lab Entry), 1 (Electric Bell Buzzing), 6 (Bell Jar Vacuum Experiment)
                    // 1) Perspective Laboratory Workbench Table
                    val tFL = p(-1.65f, 0.50f, -0.78f)
                    val tFR = p(1.85f, 0.50f, -0.78f)
                    val tBR = p(1.85f, 0.50f, 0.78f)
                    val tBL = p(-1.65f, 0.50f, 0.78f)

                    val tablePath = Path().apply {
                        moveTo(tFL.x, tFL.y)
                        lineTo(tFR.x, tFR.y)
                        lineTo(tBR.x, tBR.y)
                        lineTo(tBL.x, tBL.y)
                        close()
                    }
                    drawPath(
                        path = tablePath,
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF1E293B), Color(0xFF334155), Color(0xFF0F172A)),
                            start = Offset(tBL.x, tBL.y),
                            end = Offset(tFR.x, tFR.y)
                        )
                    )
                    // Table front edge thickness
                    drawLine(Color(0xFF475569), Offset(tFL.x, tFL.y), Offset(tFR.x, tFR.y), strokeWidth = 10f, cap = StrokeCap.Round)

                    // Lab subtle grid lines on workbench
                    if (!lowPerfMode) {
                        for (i in -3..3) {
                            val gx = i * 0.48f
                            val g1 = p(gx, 0.50f, -0.72f)
                            val g2 = p(gx, 0.50f, 0.72f)
                            drawLine(Color(0xFF38BDF8).copy(alpha = 0.10f), Offset(g1.x, g1.y), Offset(g2.x, g2.y), strokeWidth = 1.5f)
                        }
                    }

                    // 2) Connecting Vacuum Hose (Bell Jar Base -> Vacuum Pump)
                    val hStart = p(0.55f, 0.40f, 0.0f)
                    val hMid1 = p(0.86f, 0.44f, 0.10f)
                    val hMid2 = p(1.02f, 0.18f, 0.04f)
                    val hEnd = p(1.18f, 0.22f, 0.0f)
                    hosePath.reset()
                    hosePath.moveTo(hStart.x, hStart.y)
                    hosePath.cubicTo(hMid1.x, hMid1.y, hMid2.x, hMid2.y, hEnd.x, hEnd.y)
                    drawPath(hosePath, Color(0xFF0F172A), style = Stroke(width = (14f * hStart.scale).coerceAtLeast(6f), cap = StrokeCap.Round))
                    drawPath(hosePath, Color(0xFF38BDF8).copy(alpha = 0.55f), style = Stroke(width = (5f * hStart.scale).coerceAtLeast(2f), cap = StrokeCap.Round))

                    // Air suction streaks inside hose during Scene 6 vacuum pumping
                    if (safeScene == 6 && vacuumFraction in 0.05f..0.96f) {
                        for (i in 0..4) {
                            val u = ((elapsed * 0.8f + i * 0.2f) % 1f)
                            val px = hStart.x + (hEnd.x - hStart.x) * u
                            val py = hStart.y + (hEnd.y - hStart.y) * u - sin(u * PI.toFloat()) * 16f
                            drawCircle(Color(0xFF7DD3FC).copy(alpha = (1f - vacuumFraction * 0.6f) * 0.85f), 4.5f, Offset(px, py))
                        }
                    }

                    // 3) Vacuum Pump Unit on right side
                    val pumpBase = p(1.26f, 0.30f, 0f)
                    val pumpW = 104f * pumpBase.scale
                    val pumpH = 82f * pumpBase.scale
                    val isPumping = safeScene == 6 && vacuumFraction in 0.05f..0.95f
                    val pumpShake = if (isPumping) sin(elapsed * 42f) * 1.8f else 0f
                    drawRoundRect(
                        color = Color(0xFF1E3A5F),
                        topLeft = Offset(pumpBase.x - pumpW / 2 + pumpShake, pumpBase.y - pumpH / 2),
                        size = Size(pumpW, pumpH),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = if (isPumping) Color(0xFF34D399) else Color(0xFF60A5FA),
                        topLeft = Offset(pumpBase.x - pumpW / 2 + pumpShake, pumpBase.y - pumpH / 2),
                        size = Size(pumpW, pumpH),
                        cornerRadius = CornerRadius(12f, 12f),
                        style = Stroke(width = 2.5f)
                    )
                    // Pump status LED
                    drawCircle(
                        color = if (isPumping) Color(0xFF34D399) else Color(0xFFF59E0B),
                        radius = 6f * pumpBase.scale,
                        center = Offset(pumpBase.x - pumpW * 0.25f + pumpShake, pumpBase.y - pumpH * 0.20f)
                    )

                    // Pressure Gauge Dial above Vacuum Pump
                    val gaugeCenter = p(1.26f, -0.18f, 0f)
                    val gaugeR = 38f * gaugeCenter.scale
                    drawLine(Color(0xFF94A3B8), Offset(pumpBase.x, pumpBase.y - pumpH / 2), Offset(gaugeCenter.x, gaugeCenter.y + gaugeR), strokeWidth = 5f)
                    drawCircle(Color(0xFF0F172A), gaugeR, Offset(gaugeCenter.x, gaugeCenter.y))
                    drawCircle(
                        color = if (vacuumFraction > 0.65f) Color(0xFFF87171) else Color(0xFF38BDF8),
                        radius = gaugeR,
                        center = Offset(gaugeCenter.x, gaugeCenter.y),
                        style = Stroke(width = 4f)
                    )
                    val atmValue = (1f - vacuumFraction).coerceIn(0f, 1f)
                    val needleAngle = (-2.3f + atmValue * 4.6f)
                    drawLine(
                        color = Color(0xFFFDE047),
                        start = Offset(gaugeCenter.x, gaugeCenter.y),
                        end = Offset(
                            gaugeCenter.x + cos(needleAngle - PI.toFloat() / 2f) * (gaugeR * 0.72f),
                            gaugeCenter.y + sin(needleAngle - PI.toFloat() / 2f) * (gaugeR * 0.72f)
                        ),
                        strokeWidth = 3.5f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color.White, 4.5f * gaugeCenter.scale, Offset(gaugeCenter.x, gaugeCenter.y))

                    // 4) Bell Jar Rubber Seal Base
                    val jarBase = p(-0.08f, 0.44f, 0f)
                    val jarW = 246f * jarBase.scale
                    val jarBaseH = 26f * jarBase.scale
                    drawOval(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(jarBase.x - jarW * 0.56f, jarBase.y - jarBaseH * 0.5f),
                        size = Size(jarW * 1.12f, jarBaseH * 1.45f)
                    )
                    drawOval(
                        color = Color(0xFF475569),
                        topLeft = Offset(jarBase.x - jarW * 0.54f, jarBase.y - jarBaseH * 0.65f),
                        size = Size(jarW * 1.08f, jarBaseH * 1.15f),
                        style = Stroke(width = 3f)
                    )

                    // 5) Suspension wires from top of bell jar
                    val topKnob = p(-0.08f, -0.62f, 0f)
                    val bellCenter = p(-0.08f, -0.10f, 0f)
                    drawLine(Color(0xFFEF4444), Offset(topKnob.x - 10f, topKnob.y + 18f), Offset(bellCenter.x - 10f, bellCenter.y - 34f * bellCenter.scale), strokeWidth = 3.2f)
                    drawLine(Color(0xFF1E293B), Offset(topKnob.x + 10f, topKnob.y + 18f), Offset(bellCenter.x + 10f, bellCenter.y - 34f * bellCenter.scale), strokeWidth = 3.2f)

                    // 6) Air Molecules inside Bell Jar (disappear smoothly in Scene 6!)
                    val visibleDensity = (1f - vacuumFraction).coerceIn(0f, 1f)
                    val activeCount = (baseParticles.size * visibleDensity).toInt()
                    val bellActive = safeScene != 0 || progress > 0.25f
                    val drawList = mutableListOf<Pair<ProjectedPt, Boolean>>()
                    for (i in 0 until activeCount) {
                        val (bx, by, bz) = baseParticles[i]
                        // Oscillate radially back and forth — NEVER escape!
                        val distFromBell = sqrt(bx * bx + by * by).coerceAtLeast(0.08f)
                        val waveAmp = if (bellActive) 0.048f * visibleDensity else 0.008f
                        val disp = sin(omega - distFromBell * 11f) * waveAmp
                        val px = bx * 0.44f - 0.08f + (bx / distFromBell) * disp
                        val py = by * 0.90f - 0.02f + (by / distFromBell) * disp * 0.5f
                        val pt = p(px, py, bz * 1.4f)
                        val isCompressed = cos(omega - distFromBell * 11f) > 0.45f
                        drawList.add(pt to isCompressed)
                    }
                    // Painter Z-sort back-to-front
                    drawList.sortBy { it.first.z }
                    drawList.forEach { (pt, isComp) ->
                        val r = (5.2f * pt.scale).coerceIn(2.6f, 9f)
                        drawCircle(
                            color = if (isComp && bellActive) Color(0xFFFBBF24) else Color(0xFF7DD3FC).copy(alpha = 0.78f),
                            radius = r,
                            center = Offset(pt.x, pt.y)
                        )
                    }

                    // 7) Electric Bell & Vibrating Striker Hammer (ALWAYS keeps vibrating in Scene 6!)
                    val vibFreq = if (isSlowMotion) 22f else 54f
                    val bellJitter = if (bellActive) sin(elapsed * vibFreq) * (if (safeScene == 1) 5.5f else 3.8f) else 0f
                    val hammerSwing = if (bellActive) sin(elapsed * if (isSlowMotion) 11f else 26f) * 18f else 0f

                    val bellR = 54f * bellCenter.scale
                    // Metallic brass bell body
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFEF08A), Color(0xFFF59E0B), Color(0xFF92400E)),
                            center = Offset(bellCenter.x + bellJitter - bellR * 0.25f, bellCenter.y - bellR * 0.28f),
                            radius = bellR * 1.3f
                        ),
                        radius = bellR,
                        center = Offset(bellCenter.x + bellJitter, bellCenter.y)
                    )
                    drawCircle(Color(0xFF78350F), bellR, Offset(bellCenter.x + bellJitter, bellCenter.y), style = Stroke(width = 3f))
                    // Bell center dome screw
                    drawCircle(Color(0xFF451A03), bellR * 0.16f, Offset(bellCenter.x + bellJitter, bellCenter.y))

                    // Hammer electromagnet box & striker arm
                    val armTop = Offset(bellCenter.x + bellR * 1.15f, bellCenter.y - bellR * 0.65f)
                    val strikerHead = Offset(bellCenter.x + bellR * 1.05f + hammerSwing, bellCenter.y + bellR * 0.35f)
                    drawLine(Color(0xFFCBD5E1), armTop, strikerHead, strokeWidth = 5f * bellCenter.scale, cap = StrokeCap.Round)
                    drawCircle(Color(0xFF94A3B8), 9f * bellCenter.scale, strikerHead)
                    drawCircle(Color(0xFFFDE047), 4f * bellCenter.scale, Offset(strikerHead.x - 2f, strikerHead.y - 2f))

                    // Expanding sound rings — fade out in Scene 6 as air leaves!
                    if (bellActive && visibleDensity > 0.05f) {
                        for (ring in 0..3) {
                            val rp = ((elapsed * (if (isSlowMotion) 0.45f else 0.95f) + ring * 0.25f) % 1f)
                            val rr = bellR * (1.05f + rp * 1.45f)
                            val alpha = (1f - rp) * visibleDensity * if (safeScene == 1) 0.85f else 0.62f
                            drawCircle(
                                color = Color(0xFF38BDF8).copy(alpha = alpha),
                                radius = rr,
                                center = Offset(bellCenter.x, bellCenter.y),
                                style = Stroke(width = 3.5f * (1f - rp * 0.5f))
                            )
                        }
                    }

                    // 8) Transparent Glass Bell Jar Dome (drawn last for glass refraction look)
                    val jarLeft = jarBase.x - jarW * 0.5f
                    val jarRight = jarBase.x + jarW * 0.5f
                    val jarTopY = topKnob.y + 18f * topKnob.scale
                    glassPath.reset()
                    glassPath.moveTo(jarLeft, jarBase.y)
                    glassPath.lineTo(jarLeft, bellCenter.y - bellR * 0.35f)
                    glassPath.cubicTo(jarLeft, jarTopY, jarRight, jarTopY, jarRight, bellCenter.y - bellR * 0.35f)
                    glassPath.lineTo(jarRight, jarBase.y)
                    glassPath.close()
                    drawPath(
                        path = glassPath,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF7DD3FC).copy(alpha = 0.24f),
                                Color(0xFFE0F2FE).copy(alpha = 0.06f),
                                Color(0xFFBAE6FD).copy(alpha = 0.14f),
                                Color(0xFF7DD3FC).copy(alpha = 0.26f)
                            ),
                            startX = jarLeft,
                            endX = jarRight
                        )
                    )
                    drawPath(glassPath, Color(0xFFBAE6FD).copy(alpha = 0.72f), style = Stroke(width = 3.2f))
                    // Glass top handle knob
                    drawCircle(Color(0xFF7DD3FC).copy(alpha = 0.55f), 14f * topKnob.scale, Offset(topKnob.x, topKnob.y + 6f))
                    drawCircle(Color(0xFFE0F2FE).copy(alpha = 0.8f), 14f * topKnob.scale, Offset(topKnob.x, topKnob.y + 6f), style = Stroke(width = 2.5f))

                    // Glass specular highlight streak
                    drawLine(
                        Color.White.copy(alpha = 0.35f),
                        Offset(jarLeft + jarW * 0.14f, bellCenter.y - bellR * 0.65f),
                        Offset(jarLeft + jarW * 0.12f, jarBase.y - 24f),
                        strokeWidth = 6f * jarBase.scale,
                        cap = StrokeCap.Round
                    )

                    // Sound level bar in Scene 6
                    if (safeScene == 6) {
                        val barW = w * 0.34f
                        val barX = 24f
                        val barY = h - 42f
                        drawRoundRect(Color(0xFF0F172A).copy(alpha = 0.85f), Offset(barX - 8f, barY - 26f), Size(barW + 16f, 44f), CornerRadius(10f, 10f))
                        drawRoundRect(Color(0xFF334155), Offset(barX, barY), Size(barW, 10f), CornerRadius(5f, 5f))
                        drawRoundRect(
                            color = if (atmValue > 0.3f) Color(0xFF34D399) else Color(0xFFF87171),
                            topLeft = Offset(barX, barY),
                            size = Size(barW * atmValue, 10f),
                            cornerRadius = CornerRadius(5f, 5f)
                        )
                        drawContext.canvas.nativeCanvas.drawText(
                            "Audible Sound: ${(atmValue * 100).toInt()}%  |  Pressure: ${"%.2f".format(atmValue)} atm",
                            barX + barW * 0.5f,
                            barY - 8f,
                            subPaint.apply { textSize = 18f }
                        )
                    }

                    // Crisp English Labels
                    if (showLabels) {
                        val nc = drawContext.canvas.nativeCanvas
                        if (safeScene == 1) {
                            nc.drawText("PRODUCTION OF SOUND", cx, 42f, badgePaint)
                            nc.drawText("Vibration → Sound", cx, 72f, subPaint.apply { textSize = 22f })
                            nc.drawText("Hammer strikes bell rapidly", bellCenter.x, bellCenter.y + bellR + 34f, labelPaint)
                        } else if (safeScene == 6) {
                            nc.drawText(
                                if (vacuumFraction > 0.7f) "VACUUM: BELL VIBRATES, NO SOUND!" else "BELL JAR VACUUM EXPERIMENT",
                                cx,
                                40f,
                                badgePaint
                            )
                            nc.drawText("Vacuum Pump", pumpBase.x, pumpBase.y + pumpH / 2 + 24f, subPaint.apply { textSize = 19f })
                            nc.drawText("${"%.1f".format(atmValue)} atm", gaugeCenter.x, gaugeCenter.y - gaugeR - 10f, labelPaint)
                        } else {
                            nc.drawText("BELL JAR EXPERIMENT LAB", cx, 40f, badgePaint)
                            nc.drawText("Electric Bell", bellCenter.x, bellCenter.y + bellR + 28f, labelPaint)
                            nc.drawText("Glass Bell Jar", jarLeft + jarW * 0.25f, jarTopY + 12f, subPaint.apply { textSize = 19f })
                            nc.drawText("Vacuum Pump", pumpBase.x, pumpBase.y + pumpH / 2 + 24f, subPaint.apply { textSize = 19f })
                            nc.drawText("Pressure Gauge", gaugeCenter.x, gaugeCenter.y - gaugeR - 10f, subPaint.apply { textSize = 19f })
                        }
                    }
                }
            }
        }

        // Honest mode badge (bottom-right)
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF061529).copy(alpha = 0.80f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
        ) {
            Text(
                text = if (lowPerfMode) "2.5D Low-Perf" else "2.5D Perspective • Drag to Orbit",
                color = Color(0xFFBAE6FD),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
        }
    }
}

private fun DrawScope.drawMicroscopicWaveClassroom(
    w: Float,
    h: Float,
    sceneIndex: Int,
    omega: Float,
    elapsed: Float,
    microCols: Int,
    microRows: Int,
    showLabels: Boolean,
    lowPerfMode: Boolean,
    isSlowMotion: Boolean,
    language: AppLanguage,
    wavePath: Path,
    labelPaint: Paint,
    subPaint: Paint,
    badgePaint: Paint
) {
    val nc = drawContext.canvas.nativeCanvas
    val left = w * 0.08f
    val right = w * 0.92f
    val span = right - left
    val bandTop = h * 0.24f
    val bandH = h * (if (sceneIndex == 5) 0.34f else 0.48f)
    val k = (2f * PI.toFloat() * 2.0f) / span
    val ampPx = if (sceneIndex == 3 || sceneIndex == 4) span * 0.036f else span * 0.028f

    // Highlight vibrating bell surface on left edge
    val bellX = left - 18f + sin(elapsed * if (isSlowMotion) 18f else 42f) * 5f
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFD97706))),
        topLeft = Offset(bellX - 10f, bandTop),
        size = Size(16f, bandH),
        cornerRadius = CornerRadius(6f, 6f)
    )

    // Physically exact phase: dx(x0,t) = A sin(k x0 - omega) => density variation = -d(dx)/dx = -A k cos(k x0 - omega)
    // Compression (C) where cos(k x0 - omega) == -1 (bunched together!)
    // Rarefaction (R) where cos(k x0 - omega) == +1 (spread apart!)
    val regionSamples = 48
    for (s in 0 until regionSamples) {
        val x0 = left + (s.toFloat() / regionSamples) * span
        val segW = span / regionSamples + 1f
        val densityNorm = -cos(k * (x0 - left) - omega) // +1 = Compression, -1 = Rarefaction
        val highlight = when (sceneIndex) {
            3 -> if (densityNorm > 0.4f) Color(0xFFF59E0B).copy(alpha = 0.24f * densityNorm) else Color.Transparent
            4 -> if (densityNorm < -0.4f) Color(0xFF38BDF8).copy(alpha = 0.24f * -densityNorm) else Color.Transparent
            else -> if (densityNorm > 0.5f) Color(0xFFF59E0B).copy(alpha = 0.14f) else if (densityNorm < -0.5f) Color(0xFF38BDF8).copy(alpha = 0.12f) else Color.Transparent
        }
        if (highlight != Color.Transparent) {
            drawRect(highlight, Offset(x0, bandTop), Size(segW, bandH))
        }
    }

    // Track one red/gold highlighted molecule to prove particles NEVER travel to the ear
    val trackedCol = microCols / 2
    val trackedRow = microRows / 2
    var trackedX = left
    var trackedY = bandTop
    var trackedHomeX = left

    for (r in 0 until microRows) {
        val yBase = bandTop + ((r + 0.5f) / microRows) * bandH
        for (c in 0 until microCols) {
            val x0 = left + (c.toFloat() / (microCols - 1).coerceAtLeast(1)) * span
            val phase = k * (x0 - left) - omega
            val dx = sin(phase) * ampPx
            val xNow = x0 + dx
            val densityNorm = -cos(phase)
            val isTracked = (c == trackedCol && r == trackedRow)
            if (isTracked) {
                trackedX = xNow
                trackedY = yBase
                trackedHomeX = x0
            }
            val color = when {
                isTracked -> Color(0xFFEF4444)
                densityNorm > 0.45f -> Color(0xFFFBBF24)
                densityNorm < -0.45f -> Color(0xFF7DD3FC)
                else -> Color(0xFFBAE6FD).copy(alpha = 0.85f)
            }
            val radius = when {
                isTracked -> 9.5f
                lowPerfMode -> 5.2f
                densityNorm > 0.45f -> 6.8f
                else -> 5.4f
            }
            drawCircle(color, radius, Offset(xNow, yBase))
        }
    }

    // Dashed equilibrium guide line for tracked molecule
    drawLine(Color(0xFFEF4444).copy(alpha = 0.65f), Offset(trackedHomeX, trackedY - 26f), Offset(trackedHomeX, trackedY + 26f), strokeWidth = 2.5f)
    drawLine(Color(0xFFEF4444), Offset(trackedHomeX - ampPx, trackedY + 22f), Offset(trackedHomeX + ampPx, trackedY + 22f), strokeWidth = 2.5f)

    // Wave propagation arrow (left -> right)
    val arrowY = bandTop - 16f
    drawLine(Color(0xFF34D399), Offset(left + 20f, arrowY), Offset(right - 20f, arrowY), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(Color(0xFF34D399), Offset(right - 34f, arrowY - 8f), Offset(right - 20f, arrowY), strokeWidth = 4f, cap = StrokeCap.Round)
    drawLine(Color(0xFF34D399), Offset(right - 34f, arrowY + 8f), Offset(right - 20f, arrowY), strokeWidth = 4f, cap = StrokeCap.Round)

    // Find true peak C and trough R markers directly from -cos(phase) == +1 / -1
    if (showLabels) {
        val periodPx = span / 2.0f
        var cycle = 0
        while (cycle < 4) {
            val cX = left + (((omega + PI.toFloat()) / k) + cycle * periodPx) % span
            val rX = left + ((omega / k) + cycle * periodPx) % span
            val normCx = ((cX - left) % span + span) % span + left
            val normRx = ((rX - left) % span + span) % span + left
            if (normCx in (left + 18f)..(right - 18f) && (sceneIndex == 3 || sceneIndex == 5)) {
                nc.drawText("C", normCx, bandTop + bandH + 22f, labelPaint.apply { color = android.graphics.Color.rgb(251, 191, 36); textSize = 24f })
            }
            if (normRx in (left + 18f)..(right - 18f) && (sceneIndex == 4 || sceneIndex == 5)) {
                nc.drawText("R", normRx, bandTop + bandH + 22f, labelPaint.apply { color = android.graphics.Color.rgb(125, 211, 252); textSize = 24f })
            }
            cycle++
        }
        labelPaint.color = android.graphics.Color.WHITE
    }

    // Scene 5: Synchronized Pressure / Density Graph below particle field
    if (sceneIndex == 5) {
        val graphCenterY = h * 0.78f
        val graphAmp = h * 0.10f
        drawLine(Color(0xFF64748B), Offset(left, graphCenterY), Offset(right, graphCenterY), strokeWidth = 2f)
        wavePath.reset()
        for (i in 0..80) {
            val fx = i / 80f
            val px = left + fx * span
            val densityNorm = -cos(k * (px - left) - omega)
            val py = graphCenterY - densityNorm * graphAmp
            if (i == 0) wavePath.moveTo(px, py) else wavePath.lineTo(px, py)
        }
        drawPath(wavePath, Color(0xFF38BDF8), style = Stroke(width = 4f, cap = StrokeCap.Round))
        if (showLabels) {
            nc.drawText("Density / Pressure Graph  (Crest = C, Trough = R)", w * 0.5f, h * 0.94f, subPaint.apply { textSize = 19f })
        }
    }

    if (showLabels) {
        val headline = when (sceneIndex) {
            2 -> "AIR MOLECULES OSCILLATE IN PLACE"
            3 -> "COMPRESSION (HIGH PRESSURE)"
            4 -> "RAREFACTION (LOW PRESSURE)"
            else -> "LONGITUDINAL WAVE"
        }
        val subtitle = when (sceneIndex) {
            2 -> if (language == AppLanguage.HINDI) "लाल कण केवल आगे-पीछे हिलता है" else "Red molecule oscillates back-and-forth only"
            3 -> "Particles crowded together  →  C"
            4 -> "Particles spread far apart  →  R"
            else -> "Particle motion ∥ Wave direction"
        }
        nc.drawText(headline, w * 0.5f, 38f, badgePaint)
        nc.drawText(subtitle, w * 0.5f, 66f, subPaint.apply { textSize = 20f })
        nc.drawText("Wave Direction →", w * 0.5f, arrowY - 10f, labelPaint.apply { textSize = 19f; color = android.graphics.Color.rgb(110, 231, 183) })
        labelPaint.color = android.graphics.Color.WHITE
    }
}

private fun DrawScope.drawFinalRecapScene(
    w: Float,
    h: Float,
    progress: Float,
    elapsed: Float,
    omega: Float,
    showLabels: Boolean,
    labelPaint: Paint,
    subPaint: Paint,
    badgePaint: Paint
) {
    val nc = drawContext.canvas.nativeCanvas
    val titles = listOf("1. Vibrating\nBell", "2. Air\nMolecules", "3. C & R\nRegions", "4. Longitudinal\nSound Wave")
    val colors = listOf(Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFFA78BFA), Color(0xFF34D399))
    val activeStep = (progress * 4f).toInt().coerceIn(0, 3)

    if (showLabels) {
        nc.drawText("FINAL RECAP: HOW SOUND TRAVELS", w * 0.5f, 44f, badgePaint)
    }

    val cardW = w * 0.20f
    val gap = w * 0.03f
    val startX = (w - (cardW * 4 + gap * 3)) * 0.5f
    val topY = h * 0.26f
    val cardH = h * 0.52f

    for (i in 0..3) {
        val x = startX + i * (cardW + gap)
        val cx = x + cardW * 0.5f
        val cy = topY + cardH * 0.42f
        val isActive = i <= activeStep
        val accent = colors[i]
        drawRoundRect(
            color = if (isActive) accent.copy(alpha = 0.20f) else Color(0xFF1E293B).copy(alpha = 0.55f),
            topLeft = Offset(x, topY),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = if (i == activeStep) Color(0xFFFDE047) else accent.copy(alpha = if (isActive) 0.9f else 0.35f),
            topLeft = Offset(x, topY),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = if (i == activeStep) 4f else 2f)
        )

        when (i) {
            0 -> {
                val shake = sin(elapsed * 32f) * 4f
                drawCircle(accent, min(cardW, cardH) * 0.20f, Offset(cx + shake, cy))
                drawCircle(accent.copy(alpha = 0.55f), min(cardW, cardH) * (0.28f + (elapsed % 0.6f) * 0.2f), Offset(cx, cy), style = Stroke(2.5f))
            }
            1 -> {
                for (m in -2..2) {
                    val mx = cx + m * cardW * 0.14f + sin(omega - m * 1.1f) * 6f
                    drawCircle(accent, 5.5f, Offset(mx, cy - 10f))
                    drawCircle(accent.copy(alpha = 0.8f), 5.5f, Offset(mx, cy + 12f))
                }
            }
            2 -> {
                for (m in 0..8) {
                    val mx = x + 16f + (m / 8f) * (cardW - 32f) + sin(m * 0.9f - omega) * 7f
                    drawCircle(if (m < 4) Color(0xFFFBBF24) else Color(0xFF7DD3FC), 5.2f, Offset(mx, cy))
                }
            }
            3 -> {
                val wp = Path()
                for (s in 0..24) {
                    val u = s / 24f
                    val px = x + 14f + u * (cardW - 28f)
                    val py = cy + sin(u * PI.toFloat() * 4f - omega) * 18f
                    if (s == 0) wp.moveTo(px, py) else wp.lineTo(px, py)
                }
                drawPath(wp, accent, style = Stroke(width = 3.5f, cap = StrokeCap.Round))
            }
        }

        if (showLabels) {
            val lines = titles[i].split("\n")
            nc.drawText(lines[0], cx, topY + cardH * 0.78f, labelPaint.apply { textSize = 20f })
            if (lines.size > 1) {
                nc.drawText(lines[1], cx, topY + cardH * 0.90f, subPaint.apply { textSize = 18f })
            }
        }

        if (i < 3) {
            val ax1 = x + cardW + 3f
            val ax2 = x + cardW + gap - 3f
            drawLine(Color(0xFFFDE047).copy(alpha = if (i < activeStep) 0.95f else 0.35f), Offset(ax1, topY + cardH * 0.5f), Offset(ax2, topY + cardH * 0.5f), strokeWidth = 4f)
        }
    }
    labelPaint.color = android.graphics.Color.WHITE
}
