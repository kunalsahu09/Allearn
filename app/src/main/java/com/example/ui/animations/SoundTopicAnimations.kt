package com.example.ui.animations

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.example.data.AppLanguage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-clarity, 3D-inspired educational animation dispatcher for every Sound Waves topic.
 * Eliminates generic fallback tubes by rendering dedicated scientific apparatus and dioramas:
 * - Production: 3D wooden resonance box + tuning fork + plucked guitar string
 * - Propagation: 3D loudspeaker cone + lattice + tracked oscillating particle
 * - Needs Medium / Mechanical: 3D glass Bell Jar + brass baseplate + pressure gauge (Air vs Vacuum)
 * - Sound Waves / Longitudinal / Characteristics: 3D glass tube + C/R glowing planes + -cos graph
 * - Graphical: 3D tube aligned directly above Density vs Distance graph with projection lines
 * - Transverse: 3D perspective rope anchored to posts + perpendicular bead
 * - Wavelength / Frequency / Time Period: Dedicated measurement & stopwatch/dual-fork scenes
 * - Amplitude / Loudness / Pitch / Intensity / Speed / Ear / Reflection / Echo / Reverberation /
 *   Ultrasonic / Infrasonic / Echolocation / Applications -> dedicated scenes in SoundTopicScenesExtended.kt
 *
 * All rendering uses lightweight gradients, ellipses, and cached paths tuned for 6GB RAM Android phones.
 */
@Composable
fun SoundTopicSpecificCanvas(
    soundTopicKey: String,
    progress: Float,
    elapsed: Float,
    language: AppLanguage,
    showFormula: Boolean = true,
    compareAlternate: Boolean = false,
    modifier: Modifier = Modifier
) {
    val wavePath = remember { Path() }
    val fillPath = remember { Path() }
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) }
    val phase = progress * (2.0 * PI).toFloat() * 2f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val spotColor = when (soundTopicKey) {
            "needs_medium", "mechanical" -> if (compareAlternate) Color(0xFFEF4444) else Color(0xFF38BDF8)
            "echo", "echolocation", "reflection" -> Color(0xFF10B981)
            "transverse", "amplitude", "loudness" -> Color(0xFFF59E0B)
            "ultrasonic" -> Color(0xFF8B5CF6)
            "infrasonic" -> Color(0xFF6366F1)
            else -> Color(0xFF38BDF8)
        }
        draw3dStudioBackdrop(
            topColor = Color(0xFF06101F),
            horizonColor = Color(0xFF0E233F),
            floorColor = Color(0xFF040B16),
            spotlightColor = spotColor,
            horizonFraction = 0.74f
        )

        val title = when (soundTopicKey) {
            "production" -> "Production of Sound: Vibrating Objects"
            "propagation" -> "Propagation: Energy Travels, Particles Stay"
            "needs_medium" -> "Bell Jar Experiment: Sound Needs a Medium"
            "graphical" -> "Graphical Representation: Wave ↔ Density Graph"
            "mechanical" -> "Mechanical Waves Require Matter"
            "longitudinal" -> "Longitudinal Wave (Vibration ∥ Wave)"
            "transverse" -> "Transverse Wave (Vibration ⊥ Wave)"
            "characteristics" -> "Characteristics of Sound Waves"
            "wavelength" -> "Wavelength (λ): Distance Between C and C"
            "frequency" -> "Frequency (f): Oscillations Per Second (Hz)"
            "time_period" -> "Time Period (T): Time for One Complete Cycle"
            "amplitude" -> "Amplitude (A): Maximum Displacement"
            "intensity" -> "Intensity: Energy Spread (I ∝ A² / r²)"
            "speed_of_sound" -> "Speed of Sound: Solid > Liquid > Gas"
            "human_perception" -> "Human Ear & Audible Range (20 Hz–20 kHz)"
            "pitch" -> "Pitch Depends on Frequency (f)"
            "loudness" -> "Loudness Depends on Amplitude (dB)"
            "reflection" -> "Law of Reflection of Sound (∠i = ∠r)"
            "echo" -> "Echo: Minimum Cliff Distance ≥ 17.2 m"
            "reverberation" -> "Reverberation: Repeated Hall Reflections"
            "ultrasonic" -> "Ultrasonic Waves (> 20,000 Hz)"
            "infrasonic" -> "Infrasonic Waves (< 20 Hz)"
            "echolocation" -> "Echolocation & SONAR Depth Calculation"
            "applications" -> "Sound Applications in Everyday Life"
            else -> "Longitudinal Sound Wave (C & R)"
        }

        drawCanvasLabel(
            text = title,
            center = Offset(w * 0.5f, h * 0.082f),
            color = Color(0xFFE0F2FE),
            textSizePx = (h * 0.046f).coerceIn(13f, 23f),
            withPillBg = Color(0xFF0F172A).copy(alpha = 0.90f),
            pillStroke = spotColor.copy(alpha = 0.65f),
            maxWidthPx = w * 0.94f
        )

        when (soundTopicKey) {
            "production" -> drawProductionScene(w, h, elapsed, progress, wavePath, dash, showFormula)
            "propagation" -> drawPropagationScene(w, h, phase, elapsed, dash, showFormula)
            "needs_medium", "mechanical" -> drawBellJarScene(w, h, progress, elapsed, compareAlternate, showFormula)
            "transverse" -> drawTransverseRopeScene(w, h, phase, wavePath, dash, showFormula)
            "graphical" -> drawGraphicalAlignmentScene(w, h, phase, wavePath, fillPath, dash, showFormula)
            "wavelength" -> drawWavelengthScene(w, h, phase, dash, showFormula)
            "frequency" -> drawFrequencyComparisonScene(w, h, elapsed, phase, wavePath, compareAlternate, showFormula)
            "time_period" -> drawTimePeriodScene(w, h, progress, dash, showFormula)
            "characteristics" -> drawCharacteristicsScene(w, h, phase, wavePath, dash, showFormula)
            "pitch" -> drawPitchScene(w, h, phase, wavePath, compareAlternate, showFormula)
            "loudness", "amplitude" -> drawAmplitudeLoudnessScene(w, h, phase, elapsed, wavePath, compareAlternate, showFormula)
            "intensity" -> drawIntensityScene(w, h, progress, showFormula)
            "speed_of_sound" -> drawSpeedRaceScene(w, h, progress, showFormula)
            "human_perception" -> drawHumanEarScene(w, h, progress, elapsed, showFormula)
            "reflection" -> drawReflectionAngleScene(w, h, progress, dash, showFormula)
            "echo" -> drawEchoDioramaScene(w, h, progress, dash, showFormula)
            "reverberation" -> drawReverberationHallScene(w, h, progress, compareAlternate, showFormula)
            "ultrasonic", "echolocation" -> drawSonarScene(w, h, progress, soundTopicKey == "echolocation", dash, showFormula)
            "infrasonic" -> drawInfrasonicScene(w, h, phase, wavePath, showFormula)
            "applications" -> drawApplicationsScene(w, h, progress, elapsed, showFormula)
            else -> drawLongitudinalTubeScene(w, h, phase, wavePath, fillPath, dash, showFormula)
        }
    }
}

private fun DrawScope.drawProductionScene(
    w: Float, h: Float, elapsed: Float, progress: Float,
    wavePath: Path, dash: PathEffect, showFormula: Boolean
) {
    // LEFT: 3D wooden acoustic box with plucked guitar string
    val boxL = w * 0.08f
    val boxW = w * 0.36f
    val boxT = h * 0.42f
    val boxH = h * 0.24f
    draw3dBoxShadow(Offset(boxL + boxW * 0.5f, boxT + boxH + h * 0.05f), boxW * 1.08f, h * 0.08f)
    // Top face (3D perspective bevel)
    val topFace = wavePath.apply {
        reset()
        moveTo(boxL + w * 0.025f, boxT - h * 0.07f)
        lineTo(boxL + boxW + w * 0.025f, boxT - h * 0.07f)
        lineTo(boxL + boxW, boxT)
        lineTo(boxL, boxT)
        close()
    }
    drawPath(topFace, Brush.linearGradient(listOf(Color(0xFFD97706), Color(0xFFB45309))))
    // Front wooden face
    drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFF92400E), Color(0xFF451A03))),
        Offset(boxL, boxT), Size(boxW, boxH), CornerRadius(10f, 10f)
    )
    // Sound hole
    draw3dSphere(Offset(boxL + boxW * 0.5f, boxT + boxH * 0.52f), h * 0.068f, Color(0xFF1E293B))
    drawCircle(Color(0xFFF59E0B).copy(0.65f), h * 0.068f, Offset(boxL + boxW * 0.5f, boxT + boxH * 0.52f), style = Stroke(3f))
    // String pegs
    draw3dSphere(Offset(boxL + w * 0.03f, boxT - h * 0.035f), 8f, Color(0xFFE2E8F0))
    draw3dSphere(Offset(boxL + boxW - w * 0.03f, boxT - h * 0.035f), 8f, Color(0xFFE2E8F0))
    val amp = sin(elapsed * 26f) * h * 0.065f
    val sY = boxT - h * 0.035f
    drawLine(Color(0xFFFDE047).copy(0.45f), Offset(boxL + w * 0.03f, sY), Offset(boxL + boxW - w * 0.03f, sY), 2f, pathEffect = dash)
    wavePath.reset()
    wavePath.moveTo(boxL + w * 0.03f, sY)
    wavePath.quadraticTo(boxL + boxW * 0.5f, sY + amp, boxL + boxW - w * 0.03f, sY)
    drawPath(wavePath, Color(0xFF38BDF8), style = Stroke(6f, cap = StrokeCap.Round))
    // Subtle vibration motion arcs
    drawArc(Color(0xFF7DD3FC).copy(0.5f), 200f, 140f, false, Offset(boxL + boxW * 0.36f, sY - h * 0.14f), Size(boxW * 0.28f, h * 0.08f), style = Stroke(2.5f))
    drawCanvasLabel("1. Plucked String", Offset(boxL + boxW * 0.5f, h * 0.77f), Color(0xFF7DD3FC), (h * 0.038f).coerceIn(11f, 18f))

    // RIGHT: 3D metallic tuning fork on wooden resonance stand
    val fx = w * 0.74f
    val standW = w * 0.26f
    val standT = h * 0.58f
    draw3dBoxShadow(Offset(fx, standT + h * 0.12f), standW * 1.1f, h * 0.07f)
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF78350F), Color(0xFF451A03))), Offset(fx - standW / 2f, standT), Size(standW, h * 0.10f), CornerRadius(8f, 8f))
    val vib = sin(elapsed * 28f) * w * 0.018f
    // Metallic stem
    drawLine(Color(0xFF94A3B8), Offset(fx, standT), Offset(fx, h * 0.48f), 11f, StrokeCap.Round)
    // Metallic U-bend & prongs with highlight
    val forkGrad = Brush.horizontalGradient(listOf(Color(0xFFE2E8F0), Color(0xFF64748B), Color(0xFFCBD5E1)))
    drawLine(Color(0xFFCBD5E1), Offset(fx - w * 0.06f, h * 0.48f), Offset(fx + w * 0.06f, h * 0.48f), 10f, StrokeCap.Round)
    drawLine(Color(0xFF34D399), Offset(fx - w * 0.06f + vib * 0.5f, h * 0.48f), Offset(fx - w * 0.06f + vib * 1.5f, h * 0.22f), 11f, StrokeCap.Round)
    drawLine(Color(0xFF34D399), Offset(fx + w * 0.06f - vib * 0.5f, h * 0.48f), Offset(fx + w * 0.06f - vib * 1.5f, h * 0.22f), 11f, StrokeCap.Round)
    drawLine(Color.White.copy(0.65f), Offset(fx - w * 0.062f + vib * 1.4f, h * 0.24f), Offset(fx - w * 0.062f + vib * 0.6f, h * 0.44f), 3f, StrokeCap.Round)
    // Expanding emerald sound ripples from fork prongs
    for (rIdx in 0..2) {
        val rp = (progress * 1.6f + rIdx * 0.33f) % 1f
        val rad = h * (0.07f + rp * 0.22f)
        drawCircle(Color(0xFF34D399).copy((1f - rp) * 0.72f), rad, Offset(fx, h * 0.28f), style = Stroke(4f))
    }
    drawCanvasLabel("2. Tuning Fork", Offset(fx, h * 0.77f), Color(0xFF86EFAC), (h * 0.038f).coerceIn(11f, 18f))

    if (showFormula) {
        drawCanvasLabel(
            "Source Vibrates  →  Air Pressure Changes  →  Sound Heard",
            Offset(w * 0.5f, h * 0.90f),
            Color(0xFFFEF08A),
            (h * 0.037f).coerceIn(11f, 17f),
            withPillBg = Color(0xFF0F172A).copy(0.9f),
            pillStroke = Color(0xFFF59E0B).copy(0.6f),
            maxWidthPx = w * 0.92f
        )
    }
}

private fun DrawScope.drawPropagationScene(
    w: Float, h: Float, phase: Float, elapsed: Float, dash: PathEffect, showFormula: Boolean
) {
    // 3D Loudspeaker cone on left
    val spkX = w * 0.14f
    val spkY = h * 0.48f
    val conePush = sin(phase) * w * 0.015f
    draw3dBoxShadow(Offset(spkX - w * 0.02f, h * 0.74f), w * 0.16f, h * 0.06f)
    drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF0F172A))),
        Offset(spkX - w * 0.08f, h * 0.28f), Size(w * 0.09f, h * 0.40f), CornerRadius(14f, 14f)
    )
    // Metallic speaker cone opening
    drawOval(
        Brush.radialGradient(listOf(Color(0xFF64748B), Color(0xFF1E293B)), center = Offset(spkX + conePush, spkY)),
        topLeft = Offset(spkX - w * 0.02f + conePush, h * 0.30f),
        size = Size(w * 0.05f, h * 0.36f)
    )
    draw3dSphere(Offset(spkX + w * 0.01f + conePush, spkY), h * 0.055f, Color(0xFFF59E0B))

    // Air particle lattice (energy moves right, each particle only oscillates left-right!)
    val left = w * 0.24f
    val right = w * 0.92f
    val span = right - left
    val k = (2.0 * PI).toFloat() * 2.0f / span
    val trackedCol = 7
    val trackedRow = 2

    for (c in 0 until 18) {
        val restX = left + (c + 0.5f) / 18f * span
        val arg = k * (restX - left) - phase
        val disp = (span / 18f) * 0.65f * sin(arg)
        val density = -cos(arg)
        val isTracked = c == trackedCol
        for (r in 0..4) {
            val py = h * (0.28f + r * 0.095f)
            val isHero = isTracked && r == trackedRow
            val px = (restX + disp).coerceIn(left, right)
            if (isHero) {
                // Rest position vertical dashed line for tracked particle
                drawLine(Color(0xFFFDE047).copy(0.65f), Offset(restX, py - h * 0.14f), Offset(restX, py + h * 0.14f), 2.5f, pathEffect = dash)
                draw3dSphere(Offset(px, py), (h * 0.032f).coerceIn(9f, 16f), Color(0xFFFACC15), glowColor = Color(0xFFF59E0B))
                drawCanvasLabel("Same particle stays near rest!", Offset(restX, h * 0.20f), Color(0xFFFEF08A), (h * 0.033f).coerceIn(10f, 15f), withPillBg = Color(0xFF78350F).copy(0.92f), maxWidthPx = w * 0.44f)
            } else {
                val baseCol = if (density > 0.30f) Color(0xFF38BDF8) else Color(0xFF64748B)
                val rad = if (density > 0.30f) 7.5f else 5.2f
                draw3dSphere(Offset(px, py), rad, baseCol)
            }
        }
    }

    // Energy flow arrow at bottom
    drawVectorArrow(Offset(left, h * 0.78f), Offset(right, h * 0.78f), Color(0xFF34D399), 6f, 18f)
    drawCanvasLabel("Energy Propagation (→)", Offset((left + right) / 2f, h * 0.84f), Color(0xFF86EFAC), (h * 0.036f).coerceIn(11f, 17f))
    if (showFormula) {
        drawCanvasLabel("Key Fact: Energy travels forward; particles only vibrate!", Offset(w * 0.5f, h * 0.92f), Color(0xFFFEF08A), (h * 0.034f).coerceIn(10f, 16f), withPillBg = Color(0xFF0F172A).copy(0.9f), maxWidthPx = w * 0.94f)
    }
}

private fun DrawScope.drawBellJarScene(
    w: Float, h: Float, progress: Float, elapsed: Float, isVacuum: Boolean, showFormula: Boolean
) {
    val jarX = w * 0.46f
    val jarW = w * 0.38f
    val jarH = h * 0.52f
    val jarTop = h * 0.18f
    val jarBot = jarTop + jarH

    // 3D brass & steel baseplate with shadow
    draw3dBoxShadow(Offset(jarX, jarBot + h * 0.08f), jarW * 1.24f, h * 0.09f)
    drawOval(
        Brush.verticalGradient(listOf(Color(0xFF64748B), Color(0xFF1E293B))),
        topLeft = Offset(jarX - jarW * 0.58f, jarBot - h * 0.04f),
        size = Size(jarW * 1.16f, h * 0.10f)
    )
    drawOval(Color(0xFF94A3B8).copy(0.6f), Offset(jarX - jarW * 0.58f, jarBot - h * 0.04f), Size(jarW * 1.16f, h * 0.10f), style = Stroke(2.5f))

    // Vacuum pump pipe & pressure gauge dial on right
    val pumpX = jarX + jarW * 0.54f
    val gaugeCx = w * 0.84f
    val gaugeCy = h * 0.52f
    drawLine(Color(0xFF94A3B8), Offset(pumpX, jarBot), Offset(gaugeCx, jarBot), 8f, StrokeCap.Round)
    drawLine(Color(0xFF94A3B8), Offset(gaugeCx, jarBot), Offset(gaugeCx, gaugeCy), 8f, StrokeCap.Round)
    val gaugeR = (h * 0.10f).coerceIn(24f, 44f)
    draw3dSphere(Offset(gaugeCx, gaugeCy), gaugeR * 1.05f, Color(0xFF334155))
    drawCircle(Color(0xFF0F172A), gaugeR * 0.86f, Offset(gaugeCx, gaugeCy))
    val needleAngle = if (isVacuum) -140f else -35f
    val rad = Math.toRadians(needleAngle.toDouble())
    drawLine(
        if (isVacuum) Color(0xFFEF4444) else Color(0xFF34D399),
        Offset(gaugeCx, gaugeCy),
        Offset(gaugeCx + (gaugeR * 0.68f * cos(rad)).toFloat(), gaugeCy + (gaugeR * 0.68f * sin(rad)).toFloat()),
        4f, StrokeCap.Round
    )
    drawCanvasLabel(if (isVacuum) "0 atm" else "1 atm", Offset(gaugeCx, gaugeCy + gaugeR * 0.48f), if (isVacuum) Color(0xFFFCA5A5) else Color(0xFF86EFAC), (h * 0.030f).coerceIn(9f, 13f))
    drawCanvasLabel(if (isVacuum) "Pump ON" else "Air Valve", Offset(gaugeCx, gaugeCy + gaugeR * 1.40f), Color(0xFFCBD5E1), (h * 0.032f).coerceIn(10f, 14f))

    // Glass Bell Jar dome body
    drawRoundRect(
        Brush.horizontalGradient(
            listOf(
                Color.White.copy(alpha = 0.18f),
                if (isVacuum) Color(0xFF020617).copy(alpha = 0.85f) else Color(0xFF0C4A6E).copy(alpha = 0.40f),
                Color.White.copy(alpha = 0.12f)
            )
        ),
        topLeft = Offset(jarX - jarW / 2f, jarTop),
        size = Size(jarW, jarH),
        cornerRadius = CornerRadius(jarW * 0.44f, jarW * 0.44f)
    )
    // Glass specular streak
    drawLine(
        Color.White.copy(0.45f),
        Offset(jarX - jarW * 0.34f, jarTop + jarH * 0.24f),
        Offset(jarX - jarW * 0.34f, jarBot - jarH * 0.14f),
        6f, StrokeCap.Round
    )

    // Hanging electric bell & striker
    val bellY = jarTop + jarH * 0.48f
    val bellVib = sin(elapsed * 26f) * 6f
    drawLine(Color(0xFF94A3B8), Offset(jarX, jarTop + 4f), Offset(jarX, bellY - h * 0.08f), 4f)
    draw3dSphere(Offset(jarX + bellVib * 0.3f, bellY), (h * 0.078f).coerceIn(18f, 34f), Color(0xFFF59E0B), glowColor = if (!isVacuum) Color(0xFFFBBF24) else null)
    // Striker ball oscillating left/right
    draw3dSphere(Offset(jarX + jarW * 0.18f + bellVib, bellY + h * 0.01f), 9f, Color(0xFFEF4444))

    if (!isVacuum) {
        // Air molecules carrying wave rings outside the jar!
        for (i in 0..14) {
            val ax = jarX - jarW * 0.36f + ((i * 37) % 100) / 100f * jarW * 0.72f
            val ay = jarTop + jarH * 0.18f + ((i * 53) % 100) / 100f * jarH * 0.68f
            draw3dSphere(Offset(ax + sin(elapsed * 6f + i) * 4f, ay), 4.5f, Color(0xFF7DD3FC))
        }
        for (r in 0..2) {
            val rp = (progress * 1.4f + r * 0.33f) % 1f
            val rr = h * (0.10f + rp * 0.28f)
            drawCircle(Color(0xFF34D399).copy((1f - rp) * 0.85f), rr, Offset(jarX, bellY), style = Stroke(4.5f))
        }
    } else {
        drawCanvasLabel("NO AIR PARTICLES", Offset(jarX, jarTop + jarH * 0.22f), Color(0xFFFCA5A5), (h * 0.032f).coerceIn(10f, 14f))
    }

    // Jar border outline
    drawRoundRect(
        color = if (isVacuum) Color(0xFFEF4444) else Color(0xFF38BDF8),
        topLeft = Offset(jarX - jarW / 2f, jarTop),
        size = Size(jarW, jarH),
        cornerRadius = CornerRadius(jarW * 0.44f, jarW * 0.44f),
        style = Stroke(4.5f)
    )

    // Observer Ear indicator on left
    val earX = w * 0.12f
    draw3dSphere(Offset(earX, bellY), (h * 0.06f).coerceIn(16f, 26f), if (isVacuum) Color(0xFF475569) else Color(0xFF10B981))
    drawCanvasLabel(if (isVacuum) "NO SOUND" else "HEARD!", Offset(earX, bellY + h * 0.11f), if (isVacuum) Color(0xFFFCA5A5) else Color(0xFF86EFAC), (h * 0.032f).coerceIn(10f, 14f))

    if (showFormula) {
        drawCanvasLabel(
            if (isVacuum) "VACUUM: Bell rings, but NO medium → NO sound heard!"
            else "AIR PRESENT: Particles carry vibrations → Sound heard!",
            Offset(w * 0.5f, h * 0.90f),
            if (isVacuum) Color(0xFFFCA5A5) else Color(0xFF86EFAC),
            (h * 0.037f).coerceIn(11f, 17f),
            withPillBg = Color(0xFF0F172A).copy(0.92f),
            pillStroke = if (isVacuum) Color(0xFFEF4444) else Color(0xFF34D399),
            maxWidthPx = w * 0.94f
        )
    }
}

private fun DrawScope.drawTransverseRopeScene(
    w: Float, h: Float, phase: Float, wavePath: Path, dash: PathEffect, showFormula: Boolean
) {
    val left = w * 0.12f
    val right = w * 0.88f
    val midY = h * 0.48f
    val span = right - left

    // Left & right 3D anchor posts
    draw3dBoxShadow(Offset(left, h * 0.72f), w * 0.10f, h * 0.05f)
    draw3dBoxShadow(Offset(right, h * 0.72f), w * 0.10f, h * 0.05f)
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFF334155))), Offset(left - 10f, h * 0.30f), Size(20f, h * 0.42f), CornerRadius(8f, 8f))
    drawRoundRect(Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFF334155))), Offset(right - 10f, h * 0.30f), Size(20f, h * 0.42f), CornerRadius(8f, 8f))

    // Equilibrium dashed axis
    drawLine(Color(0xFF94A3B8).copy(0.45f), Offset(left, midY), Offset(right, midY), 2.5f, pathEffect = dash)
    // Soft glow behind wave
    drawWaveCurve(wavePath, left, right, midY, h * 0.17f, cycles = 2.0f, phase = phase, color = Color(0xFFF97316).copy(0.32f), strokeWidth = 18f)
    drawWaveCurve(wavePath, left, right, midY, h * 0.17f, cycles = 2.0f, phase = phase, color = Color(0xFFF97316), strokeWidth = 7f)

    // Highlighted perpendicular oscillating bead
    val frac = 0.40f
    val bx = left + span * frac
    val by = midY - h * 0.17f * sin(frac * (2.0 * PI).toFloat() * 2.0f - phase)
    drawLine(Color(0xFFFDE047).copy(0.65f), Offset(bx, midY - h * 0.22f), Offset(bx, midY + h * 0.22f), 2.5f, pathEffect = dash)
    drawVectorArrow(Offset(bx, midY), Offset(bx, midY - h * 0.20f), Color(0xFFFDE047), 4f, 12f)
    draw3dSphere(Offset(bx, by), 14f, Color(0xFFFACC15), glowColor = Color(0xFFF59E0B))
    drawCanvasLabel("Particle ↕", Offset(bx, h * 0.20f), Color(0xFFFEF08A), (h * 0.036f).coerceIn(11f, 16f), withPillBg = Color(0xFF78350F).copy(0.92f))

    // Wave direction arrow
    drawVectorArrow(Offset(w * 0.36f, h * 0.78f), Offset(w * 0.66f, h * 0.78f), Color(0xFF34D399), 6f, 16f)
    drawCanvasLabel("Wave Direction (→)  ⊥  90°", Offset(w * 0.51f, h * 0.85f), Color(0xFF86EFAC), (h * 0.036f).coerceIn(11f, 16f))
    if (showFormula) {
        drawCanvasLabel("Example: Light & Rope Waves (NOT Sound in Air)", Offset(w * 0.5f, h * 0.93f), Color(0xFFFEF08A), (h * 0.034f).coerceIn(10f, 15f), withPillBg = Color(0xFF0F172A).copy(0.9f), maxWidthPx = w * 0.94f)
    }
}

private fun DrawScope.drawGraphicalAlignmentScene(
    w: Float, h: Float, phase: Float, wavePath: Path, fillPath: Path, dash: PathEffect, showFormula: Boolean
) {
    val left = w * 0.10f
    val right = w * 0.92f
    val span = right - left
    val tubeT = h * 0.17f
    val tubeH = h * 0.26f
    val cycles = 2.0f
    val k = (2.0 * PI).toFloat() * cycles / span

    draw3dCylinder(left, tubeT, span, tubeH, Color(0xFF0EA5E9), Color(0xFF38BDF8), isGlass = true)
    for (c in 0 until 26) {
        val restX = left + (c + 0.5f) / 26f * span
        val arg = k * (restX - left) - phase
        val disp = (span / 26f) * 0.74f * sin(arg)
        val comp = -cos(arg)
        val px = (restX + disp).coerceIn(left + 6f, right - 6f)
        val col = if (comp > 0.28f) Color(0xFF38BDF8) else if (comp < -0.28f) Color(0xFF64748B) else Color(0xFF93C5FD)
        for (r in 0..2) {
            val py = tubeT + (r + 0.8f) / 3.6f * tubeH
            draw3dSphere(Offset(px, py), if (comp > 0.28f) 6.5f else 4.2f, col)
        }
    }

    // Track first compression & rarefaction positions with dashed vertical alignment lines!
    val waveLenPx = span / cycles
    val rFrac = (((phase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
    val rX = left + rFrac * waveLenPx
    val cX = left + ((rFrac + 0.5f) % 1f) * waveLenPx
    val graphMid = h * 0.68f
    val graphAmp = h * 0.12f

    // Projection dashed lines linking tube → graph
    drawLine(Color(0xFF38BDF8).copy(0.65f), Offset(cX, tubeT + tubeH), Offset(cX, graphMid - graphAmp), 2.5f, pathEffect = dash)
    drawLine(Color(0xFF94A3B8).copy(0.65f), Offset(rX, tubeT + tubeH), Offset(rX, graphMid + graphAmp), 2.5f, pathEffect = dash)
    drawCanvasLabel("C = Crest", Offset(cX, tubeT - h * 0.03f), Color(0xFF7DD3FC), (h * 0.030f).coerceIn(10f, 14f))
    drawCanvasLabel("R = Trough", Offset(rX, tubeT - h * 0.03f), Color(0xFFCBD5E1), (h * 0.030f).coerceIn(10f, 14f))

    // Density vs Distance graph
    drawLine(Color(0xFF64748B), Offset(left, graphMid), Offset(right, graphMid), 2.5f)
    drawLine(Color(0xFF64748B), Offset(left, graphMid - graphAmp * 1.2f), Offset(left, graphMid + graphAmp * 1.2f), 2.5f)
    wavePath.reset()
    fillPath.reset()
    fillPath.moveTo(left, graphMid)
    for (i in 0..80) {
        val x = left + i / 80f * span
        val comp = -cos(k * (x - left) - phase)
        val y = graphMid - graphAmp * comp
        if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        fillPath.lineTo(x, y)
    }
    fillPath.lineTo(right, graphMid)
    fillPath.close()
    drawPath(fillPath, Color(0xFF22D3EE).copy(0.18f))
    drawPath(wavePath, Color(0xFF22D3EE), style = Stroke(5f, cap = StrokeCap.Round))
    draw3dSphere(Offset(cX, graphMid - graphAmp), 8f, Color(0xFF38BDF8), glowColor = Color(0xFF38BDF8))
    draw3dSphere(Offset(rX, graphMid + graphAmp), 8f, Color(0xFFF59E0B))
    if (showFormula) {
        drawCanvasLabel("Compression → High Density Peak (Crest)  |  Rarefaction → Low Density (Trough)", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.031f).coerceIn(10f, 15f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.95f)
    }
}

private fun DrawScope.drawWavelengthScene(
    w: Float, h: Float, phase: Float, dash: PathEffect, showFormula: Boolean
) {
    val left = w * 0.08f
    val right = w * 0.92f
    val span = right - left
    val tubeT = h * 0.25f
    val tubeH = h * 0.34f
    val cycles = 2.0f
    val k = (2.0 * PI).toFloat() * cycles / span

    draw3dCylinder(left, tubeT, span, tubeH, Color(0xFF0EA5E9), Color(0xFF38BDF8), isGlass = true)
    for (c in 0 until 30) {
        val restX = left + (c + 0.5f) / 30f * span
        val arg = k * (restX - left) - phase
        val disp = (span / 30f) * 0.78f * sin(arg)
        val comp = -cos(arg)
        val px = (restX + disp).coerceIn(left + 6f, right - 6f)
        for (r in 0..3) {
            val py = tubeT + (r + 0.7f) / 4.4f * tubeH
            draw3dSphere(Offset(px, py), if (comp > 0.28f) 6.5f else 4f, if (comp > 0.28f) Color(0xFF38BDF8) else Color(0xFF64748B))
        }
    }

    val waveLenPx = span / cycles
    val rFrac = (((phase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
    val c1 = left + ((rFrac + 0.5f) % 1f) * waveLenPx
    val startC = if (c1 + waveLenPx > right) c1 - waveLenPx else c1
    val endC = startC + waveLenPx
    val midR = startC + waveLenPx * 0.5f

    drawLine(Color(0xFFFDE047), Offset(startC, tubeT), Offset(startC, h * 0.73f), 2.5f, pathEffect = dash)
    drawLine(Color(0xFFFDE047), Offset(endC, tubeT), Offset(endC, h * 0.73f), 2.5f, pathEffect = dash)
    drawMeasurementBracket(startC, endC, h * 0.71f, Color(0xFFFDE047), tickHeight = 20f, strokeWidth = 4.5f)
    drawCanvasLabel("1 Wavelength (λ): C → C", Offset((startC + endC) / 2f, h * 0.79f), Color(0xFFFEF08A), (h * 0.038f).coerceIn(11f, 17f), withPillBg = Color(0xFF0F172A).copy(0.9f))
    drawMeasurementBracket(startC, midR, h * 0.64f, Color(0xFF34D399), tickHeight = 14f, strokeWidth = 3f)
    drawCanvasLabel("λ/2", Offset((startC + midR) / 2f, h * 0.61f), Color(0xFF86EFAC), (h * 0.032f).coerceIn(10f, 14f))
    if (showFormula) {
        drawCanvasLabel("λ = v / f   •   SI Unit: metre (m)", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.038f).coerceIn(11f, 17f), withPillBg = Color(0xFF0F172A).copy(0.92f))
    }
}

private fun DrawScope.drawFrequencyComparisonScene(
    w: Float, h: Float, elapsed: Float, phase: Float, wavePath: Path, compareHigh: Boolean, showFormula: Boolean
) {
    // Top lane: Low Frequency (2 Hz)
    drawWaveCurve(wavePath, w * 0.14f, w * 0.92f, h * 0.34f, h * 0.09f, cycles = 2.0f, phase = phase * 0.7f, color = Color(0xFF38BDF8), strokeWidth = 6f)
    draw3dSphere(Offset(w * 0.08f, h * 0.34f), 14f, Color(0xFF38BDF8), glowColor = Color(0xFF38BDF8))
    drawCanvasLabel("Low f  (2 Hz — Slow)", Offset(w * 0.52f, h * 0.21f), Color(0xFF7DD3FC), (h * 0.038f).coerceIn(11f, 17f))

    // Bottom lane: High Frequency (5 Hz or 7 Hz)
    val highCycles = if (compareHigh) 7.0f else 5.0f
    drawWaveCurve(wavePath, w * 0.14f, w * 0.92f, h * 0.67f, h * 0.09f, cycles = highCycles, phase = phase * 1.9f, color = Color(0xFFF472B6), strokeWidth = 6f)
    val pulseR = 14f + sin(elapsed * 20f) * 3f
    draw3dSphere(Offset(w * 0.08f, h * 0.67f), pulseR, Color(0xFFF472B6), glowColor = Color(0xFFF472B6))
    drawCanvasLabel("High f  (${highCycles.toInt()} Hz — Rapid)", Offset(w * 0.52f, h * 0.54f), Color(0xFFFBCFE8), (h * 0.038f).coerceIn(11f, 17f))

    if (showFormula) {
        drawCanvasLabel("f = Cycles / Time = 1 / T   •   SI Unit: Hertz (Hz)", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.037f).coerceIn(11f, 17f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

private fun DrawScope.drawTimePeriodScene(
    w: Float, h: Float, progress: Float, dash: PathEffect, showFormula: Boolean
) {
    // Left: Vibrating particle moving Mean → +A → Mean → -A → Mean
    val trackL = w * 0.10f
    val trackR = w * 0.52f
    val midX = (trackL + trackR) / 2f
    val trackY = h * 0.48f
    drawLine(Color(0xFF475569), Offset(trackL, trackY), Offset(trackR, trackY), 6f, StrokeCap.Round)
    drawLine(Color(0xFFFDE047).copy(0.55f), Offset(midX, trackY - h * 0.14f), Offset(midX, trackY + h * 0.14f), 2.5f, pathEffect = dash)
    val px = midX + sin(progress * 2f * PI.toFloat()) * (trackR - trackL) * 0.46f
    draw3dSphere(Offset(px, trackY), 19f, Color(0xFF38BDF8), glowColor = Color(0xFF38BDF8), drawShadowOffsetY = h * 0.09f)
    drawCanvasLabel("-A", Offset(trackL, trackY + h * 0.10f), Color(0xFF94A3B8), (h * 0.034f).coerceIn(10f, 15f))
    drawCanvasLabel("Mean", Offset(midX, trackY + h * 0.10f), Color(0xFFFEF08A), (h * 0.034f).coerceIn(10f, 15f))
    drawCanvasLabel("+A", Offset(trackR, trackY + h * 0.10f), Color(0xFF94A3B8), (h * 0.034f).coerceIn(10f, 15f))

    // Right: Circular Stopwatch Dial tracking 1 full cycle T
    val cx = w * 0.74f
    val cy = h * 0.48f
    val r = (h * 0.21f).coerceIn(46f, 88f)
    draw3dSphere(Offset(cx, cy), r * 1.08f, Color(0xFF1E293B))
    drawCircle(Color(0xFF0F172A), r * 0.90f, Offset(cx, cy))
    drawArc(Color(0xFF34D399), -90f, progress * 360f, false, Offset(cx - r * 0.90f, cy - r * 0.90f), Size(r * 1.8f, r * 1.8f), style = Stroke(8f, cap = StrokeCap.Round))
    val angle = Math.toRadians((progress * 360f - 90f).toDouble())
    drawLine(Color(0xFFFDE047), Offset(cx, cy), Offset(cx + (r * 0.72f * cos(angle)).toFloat(), cy + (r * 0.72f * sin(angle)).toFloat()), 5f, StrokeCap.Round)
    drawCanvasLabel("${(progress * 100).toInt()}%", Offset(cx, cy + r * 0.42f), Color(0xFF86EFAC), (h * 0.042f).coerceIn(12f, 19f))
    drawCanvasLabel("Stopwatch (1 Cycle)", Offset(cx, cy + r * 1.32f), Color(0xFFCBD5E1), (h * 0.034f).coerceIn(10f, 15f))

    if (showFormula) {
        drawCanvasLabel("T = 1 / f   •   SI Unit: second (s)", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.038f).coerceIn(11f, 17f), withPillBg = Color(0xFF0F172A).copy(0.92f))
    }
}

private fun DrawScope.drawCharacteristicsScene(
    w: Float, h: Float, phase: Float, wavePath: Path, dash: PathEffect, showFormula: Boolean
) {
    val left = w * 0.10f
    val right = w * 0.90f
    val midY = h * 0.50f
    val amp = h * 0.18f
    drawLine(Color(0xFF64748B), Offset(left, midY), Offset(right, midY), 2.5f, pathEffect = dash)
    drawWaveCurve(wavePath, left, right, midY, amp, cycles = 2.0f, phase = phase, color = Color(0xFF38BDF8), strokeWidth = 6.5f)
    // Amplitude vertical arrow
    val crestX = left + (right - left) * 0.125f
    drawVectorArrow(Offset(crestX, midY), Offset(crestX, midY - amp), Color(0xFFF59E0B), 5f, 14f)
    drawCanvasLabel("A (Amplitude)", Offset(crestX + w * 0.10f, midY - amp * 0.55f), Color(0xFFFDE68A), (h * 0.033f).coerceIn(10f, 15f))
    // Wavelength bracket
    drawMeasurementBracket(crestX, crestX + (right - left) * 0.5f, h * 0.24f, Color(0xFF34D399), tickHeight = 16f, strokeWidth = 3.5f)
    drawCanvasLabel("λ (Wavelength)", Offset(crestX + (right - left) * 0.25f, h * 0.19f), Color(0xFF86EFAC), (h * 0.034f).coerceIn(10f, 15f))
    if (showFormula) {
        drawCanvasLabel("v = f × λ   •   T = 1 / f   •   Loudness ∝ A²", Offset(w * 0.5f, h * 0.89f), Color(0xFFFEF08A), (h * 0.037f).coerceIn(11f, 17f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

private fun DrawScope.drawLongitudinalTubeScene(
    w: Float, h: Float, phase: Float, wavePath: Path, fillPath: Path, dash: PathEffect, showFormula: Boolean
) {
    val left = w * 0.09f
    val right = w * 0.92f
    val span = right - left
    val tubeT = h * 0.20f
    val tubeH = h * 0.30f
    val cycles = 2.0f
    val k = (2.0 * PI).toFloat() * cycles / span

    draw3dCylinder(left, tubeT, span, tubeH, Color(0xFF0EA5E9), Color(0xFF38BDF8), isGlass = true)
    for (c in 0 until 28) {
        val restX = left + (c + 0.5f) / 28f * span
        val arg = k * (restX - left) - phase
        val disp = (span / 28f) * 0.78f * sin(arg)
        val comp = -cos(arg)
        val px = (restX + disp).coerceIn(left + 6f, right - 6f)
        val col = if (comp > 0.28f) Color(0xFF38BDF8) else if (comp < -0.28f) Color(0xFF64748B) else Color(0xFF93C5FD)
        for (r in 0..3) {
            val py = tubeT + (r + 0.7f) / 4.4f * tubeH
            draw3dSphere(Offset(px, py), if (comp > 0.28f) 6.5f else 4.2f, col)
        }
    }

    val midY = h * 0.71f
    val amp = h * 0.11f
    drawLine(Color(0xFF475569), Offset(left, midY), Offset(right, midY), 2f, pathEffect = dash)
    wavePath.reset()
    fillPath.reset()
    fillPath.moveTo(left, midY)
    for (i in 0..80) {
        val x = left + i / 80f * span
        val y = midY - amp * (-cos(k * (x - left) - phase))
        if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        fillPath.lineTo(x, y)
    }
    fillPath.lineTo(right, midY)
    fillPath.close()
    drawPath(fillPath, Color(0xFF22D3EE).copy(0.20f))
    drawPath(wavePath, Color(0xFF22D3EE), style = Stroke(5.5f, cap = StrokeCap.Round))
    drawCanvasLabel("Particle Motion ⇄   ∥   Wave Direction →", Offset(w * 0.5f, h * 0.55f), Color(0xFF86EFAC), (h * 0.033f).coerceIn(10f, 15f))
    if (showFormula) {
        drawCanvasLabel("C = High Pressure (Dense)  •  R = Low Pressure (Spread)  •  v = f × λ", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.032f).coerceIn(10f, 15f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.95f)
    }
}
