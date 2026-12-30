package com.example.ui.animations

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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawPitchScene(
    w: Float, h: Float, phase: Float, wavePath: Path, emphasizeHigh: Boolean, showFormula: Boolean
) {
    val topAlpha = if (emphasizeHigh) 0.45f else 1f
    val botAlpha = if (emphasizeHigh) 1f else 0.72f
    drawWaveCurve(wavePath, w * 0.12f, w * 0.90f, h * 0.34f, h * 0.10f, cycles = 1.6f, phase = phase * 0.8f, color = Color(0xFF38BDF8).copy(topAlpha), strokeWidth = 6.5f)
    drawCanvasLabel("Low Pitch • Low f (Deep Voice / Lion)", Offset(w * 0.50f, h * 0.20f), Color(0xFF7DD3FC).copy(topAlpha), (h * 0.036f).coerceIn(11f, 16f))
    drawWaveCurve(wavePath, w * 0.12f, w * 0.90f, h * 0.67f, h * 0.10f, cycles = 5.5f, phase = phase * 1.8f, color = Color(0xFFF472B6).copy(botAlpha), strokeWidth = 6f)
    drawCanvasLabel("High Pitch • High f (Shrill Voice / Whistle)", Offset(w * 0.50f, h * 0.52f), Color(0xFFFBCFE8).copy(botAlpha), (h * 0.036f).coerceIn(11f, 16f))
    if (showFormula) {
        drawCanvasLabel("Higher Frequency (f)  →  Shorter λ  →  Higher Pitch", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.036f).coerceIn(11f, 16f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

internal fun DrawScope.drawAmplitudeLoudnessScene(
    w: Float, h: Float, phase: Float, elapsed: Float, wavePath: Path, compareSoft: Boolean, showFormula: Boolean
) {
    // Soft lane
    draw3dSphere(Offset(w * 0.10f, h * 0.34f), 14f, Color(0xFF94A3B8))
    drawWaveCurve(wavePath, w * 0.16f, w * 0.86f, h * 0.34f, h * 0.052f, cycles = 2.5f, phase = phase, color = Color(0xFF94A3B8), strokeWidth = 5f)
    drawCanvasLabel("Small A • Soft (~25 dB)", Offset(w * 0.50f, h * 0.21f), Color(0xFFCBD5E1), (h * 0.036f).coerceIn(11f, 16f))

    // Loud lane with live pulsing dB meter
    val activeAmp = if (compareSoft) h * 0.075f else h * 0.15f
    val spkRad = if (compareSoft) 15f else 19f + sin(elapsed * 18f) * 3f
    draw3dSphere(Offset(w * 0.10f, h * 0.68f), spkRad, Color(0xFFF59E0B), glowColor = Color(0xFFF59E0B))
    drawWaveCurve(wavePath, w * 0.16f, w * 0.86f, h * 0.68f, activeAmp, cycles = 2.5f, phase = phase, color = Color(0xFFF59E0B), strokeWidth = 6.5f)
    drawCanvasLabel(if (compareSoft) "Medium A • Moderate (~55 dB)" else "Large A • Loud (~90 dB)", Offset(w * 0.50f, h * 0.50f), Color(0xFFFDE68A), (h * 0.036f).coerceIn(11f, 16f))

    // Vertical dB bar on right
    val barX = w * 0.90f
    val barTop = h * 0.22f
    val barH = h * 0.56f
    drawRoundRect(Color(0xFF1E293B), Offset(barX, barTop), Size(w * 0.045f, barH), CornerRadius(10f, 10f))
    val fillFrac = if (compareSoft) 0.45f else 0.86f + 0.08f * sin(elapsed * 10f)
    drawRoundRect(
        Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFF10B981))),
        Offset(barX, barTop + barH * (1f - fillFrac)),
        Size(w * 0.045f, barH * fillFrac),
        CornerRadius(10f, 10f)
    )
    drawCanvasLabel("dB", Offset(barX + w * 0.022f, barTop - h * 0.03f), Color(0xFFFDE68A), (h * 0.032f).coerceIn(10f, 14f))

    if (showFormula) {
        drawCanvasLabel("Loudness ∝ (Amplitude)²   •   Unit: decibel (dB)", Offset(w * 0.5f, h * 0.91f), Color(0xFFFEF08A), (h * 0.036f).coerceIn(11f, 16f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

internal fun DrawScope.drawIntensityScene(
    w: Float, h: Float, progress: Float, showFormula: Boolean
) {
    val src = Offset(w * 0.16f, h * 0.52f)
    draw3dSphere(src, 19f, Color(0xFFF59E0B), glowColor = Color(0xFFFBBF24))
    for (i in 1..4) {
        val r = i * w * 0.155f
        val alpha = (0.95f - i * 0.18f).coerceAtLeast(0.22f)
        drawCircle(Color(0xFF38BDF8).copy(alpha), r, src, style = Stroke(4.5f))
    }
    val pulseR = ((progress * 0.72f) % 0.72f) * w + w * 0.04f
    drawCircle(Color(0xFFFEF08A).copy(0.55f), pulseR, src, style = Stroke(3f))
    drawCanvasLabel("r  →  I₁", Offset(w * 0.30f, h * 0.32f), Color(0xFFFEF08A), (h * 0.038f).coerceIn(11f, 17f), withPillBg = Color(0xFF0F172A).copy(0.85f))
    drawCanvasLabel("2r → I₁/4", Offset(w * 0.48f, h * 0.25f), Color(0xFF7DD3FC), (h * 0.036f).coerceIn(11f, 16f), withPillBg = Color(0xFF0F172A).copy(0.85f))
    drawCanvasLabel("3r → I₁/9", Offset(w * 0.68f, h * 0.22f), Color(0xFF94A3B8), (h * 0.036f).coerceIn(11f, 16f), withPillBg = Color(0xFF0F172A).copy(0.85f))
    if (showFormula) {
        drawCanvasLabel("Intensity I = Power / Area   •   Inverse Square: I ∝ 1 / r²", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.034f).coerceIn(10f, 16f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

internal fun DrawScope.drawSpeedRaceScene(
    w: Float, h: Float, progress: Float, showFormula: Boolean
) {
    val rows = listOf(
        Triple(0.30f, 1.0f, "Solid (Steel): ~5960 m/s"),
        Triple(0.52f, 0.36f, "Liquid (Water): ~1498 m/s"),
        Triple(0.74f, 0.14f, "Gas (Air 20°C): ~343 m/s")
    )
    val colors = listOf(Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFF34D399))
    rows.forEachIndexed { idx, (yf, speed, label) ->
        val y = h * yf
        draw3dCylinder(w * 0.08f, y - h * 0.06f, w * 0.84f, h * 0.12f, colors[idx], colors[idx], isGlass = true)
        val px = w * 0.12f + ((progress * speed * 2.1f) % 1f) * w * 0.76f
        draw3dSphere(Offset(px, y), 14f, colors[idx], glowColor = colors[idx])
        drawCanvasLabel(label, Offset(w * 0.5f, y - h * 0.10f), colors[idx], (h * 0.036f).coerceIn(11f, 16f))
    }
    if (showFormula) {
        drawCanvasLabel("v_solid  >  v_liquid  >  v_gas   (tighter particles = faster transfer)", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.033f).coerceIn(10f, 15f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

internal fun DrawScope.drawHumanEarScene(
    w: Float, h: Float, progress: Float, elapsed: Float, showFormula: Boolean
) {
    val barY = h * 0.23f
    val barH = h * 0.14f
    drawRoundRect(Color(0xFF6366F1), Offset(w * 0.08f, barY), Size(w * 0.22f, barH), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFF10B981), Offset(w * 0.30f, barY), Size(w * 0.40f, barH), CornerRadius(12f, 12f))
    drawRoundRect(Color(0xFFF97316), Offset(w * 0.70f, barY), Size(w * 0.22f, barH), CornerRadius(12f, 12f))
    drawCanvasLabel("< 20 Hz", Offset(w * 0.19f, barY + barH / 2f), Color.White, (h * 0.035f).coerceIn(10f, 15f))
    drawCanvasLabel("Audible: 20 Hz – 20 kHz", Offset(w * 0.50f, barY + barH / 2f), Color.White, (h * 0.037f).coerceIn(11f, 16f))
    drawCanvasLabel("> 20 kHz", Offset(w * 0.81f, barY + barH / 2f), Color.White, (h * 0.035f).coerceIn(10f, 15f))

    // 3D pathway chain showing ear parts & active vibration pulse
    val parts = listOf("Pinna", "Eardrum", "Ossicles", "Cochlea", "Brain")
    val partCols = listOf(Color(0xFF38BDF8), Color(0xFFF59E0B), Color(0xFFFB7185), Color(0xFFA78BFA), Color(0xFF34D399))
    val activeIdx = ((progress * 5f).toInt() % 5)
    parts.forEachIndexed { idx, name ->
        val cx = w * (0.12f + idx * 0.19f)
        val cy = h * 0.62f
        val isAct = idx == activeIdx
        val rad = if (isAct) 24f + sin(elapsed * 16f) * 3f else 18f
        draw3dSphere(Offset(cx, cy), rad, partCols[idx], glowColor = if (isAct) partCols[idx] else null, drawShadowOffsetY = h * 0.09f)
        drawCanvasLabel(name, Offset(cx, h * 0.76f), if (isAct) Color(0xFFFEF08A) else Color(0xFFE2E8F0), (h * 0.034f).coerceIn(10f, 15f), maxWidthPx = w * 0.18f)
        if (idx < 4) {
            drawVectorArrow(Offset(cx + 26f, cy), Offset(cx + w * 0.19f - 26f, cy), Color(0xFF94A3B8), 4f, 11f)
        }
    }
    if (showFormula) {
        drawCanvasLabel("Ear Drum Vibrates → 3 Bones Amplify → Cochlea Sends Nerve Signal", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.032f).coerceIn(10f, 15f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.95f)
    }
}

internal fun DrawScope.drawReflectionAngleScene(
    w: Float, h: Float, progress: Float, dash: PathEffect, showFormula: Boolean
) {
    val wallY = h * 0.24f
    val hit = Offset(w * 0.50f, wallY + h * 0.04f)
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF64748B), Color(0xFF334155))), Offset(w * 0.14f, wallY - h * 0.04f), Size(w * 0.72f, h * 0.08f), CornerRadius(10f, 10f))
    // Normal line perpendicular to hard wall
    drawLine(Color(0xFFFDE047).copy(0.75f), hit, Offset(hit.x, h * 0.78f), 3f, pathEffect = dash)
    drawCanvasLabel("Normal (N)", Offset(hit.x, h * 0.74f), Color(0xFFFEF08A), (h * 0.032f).coerceIn(10f, 14f))

    val src = Offset(w * 0.18f, h * 0.72f)
    val dst = Offset(w * 0.82f, h * 0.72f)
    drawVectorArrow(src, hit, Color(0xFF38BDF8), 6f, 16f)
    drawVectorArrow(hit, dst, Color(0xFF34D399), 6f, 16f)

    // Moving sound pulse along incident then reflected path
    val isRef = progress > 0.5f
    val t = if (isRef) (progress - 0.5f) * 2f else progress * 2f
    val px = if (isRef) hit.x + (dst.x - hit.x) * t else src.x + (hit.x - src.x) * t
    val py = if (isRef) hit.y + (dst.y - hit.y) * t else src.y + (hit.y - src.y) * t
    draw3dSphere(Offset(px, py), 12f, if (isRef) Color(0xFF34D399) else Color(0xFF38BDF8), glowColor = if (isRef) Color(0xFF34D399) else Color(0xFF38BDF8))

    // Angle arcs
    drawArc(Color(0xFF7DD3FC), 90f, 36f, false, Offset(hit.x - 62f, hit.y - 62f), Size(124f, 124f), style = Stroke(3.5f))
    drawArc(Color(0xFF86EFAC), 54f, 36f, false, Offset(hit.x - 62f, hit.y - 62f), Size(124f, 124f), style = Stroke(3.5f))
    drawCanvasLabel("∠i", Offset(hit.x - 36f, hit.y + 78f), Color(0xFF7DD3FC), (h * 0.038f).coerceIn(11f, 16f))
    drawCanvasLabel("∠r", Offset(hit.x + 36f, hit.y + 78f), Color(0xFF86EFAC), (h * 0.038f).coerceIn(11f, 16f))
    if (showFormula) {
        drawCanvasLabel("Law of Reflection: ∠i = ∠r  (Same plane with Normal)", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.036f).coerceIn(11f, 16f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

internal fun DrawScope.drawEchoDioramaScene(
    w: Float, h: Float, progress: Float, dash: PathEffect, showFormula: Boolean
) {
    val groundY = h * 0.72f
    // Distant rock cliff on right with 3D bevel
    val cliffL = w * 0.78f
    draw3dBoxShadow(Offset(cliffL + w * 0.07f, groundY + 4f), w * 0.18f, h * 0.06f)
    drawRoundRect(
        Brush.horizontalGradient(listOf(Color(0xFF64748B), Color(0xFF334155), Color(0xFF1E293B))),
        Offset(cliffL, h * 0.20f), Size(w * 0.16f, groundY - h * 0.20f), CornerRadius(14f, 14f)
    )
    drawCanvasLabel("Hard Cliff", Offset(cliffL + w * 0.08f, h * 0.28f), Color(0xFFE2E8F0), (h * 0.032f).coerceIn(10f, 14f))

    // Student / speaker on left
    val personX = w * 0.16f
    draw3dBoxShadow(Offset(personX, groundY + 4f), w * 0.09f, h * 0.05f)
    drawRoundRect(Color(0xFF0EA5E9), Offset(personX - 14f, h * 0.50f), Size(28f, groundY - h * 0.50f), CornerRadius(10f, 10f))
    draw3dSphere(Offset(personX, h * 0.44f), 19f, Color(0xFFFBBF24))

    // Outgoing cyan pulse vs returning emerald echo
    val isReturn = progress > 0.5f
    val t = if (isReturn) (progress - 0.5f) * 2f else progress * 2f
    val wx = if (isReturn) cliffL - t * (cliffL - personX - 24f) else personX + 24f + t * (cliffL - personX - 24f)
    val col = if (isReturn) Color(0xFF34D399) else Color(0xFF38BDF8)
    drawArc(col, if (isReturn) 115f else -65f, 130f, false, Offset(wx - 28f, h * 0.38f), Size(56f, h * 0.22f), style = Stroke(6f, cap = StrokeCap.Round))
    drawCanvasLabel(if (isReturn) "Returning Echo (←)" else "Original Sound (→)", Offset(w * 0.47f, h * 0.28f), col, (h * 0.038f).coerceIn(11f, 17f), withPillBg = Color(0xFF0F172A).copy(0.88f))

    // Distance ruler & live stopwatch
    drawMeasurementBracket(personX, cliffL, h * 0.78f, Color(0xFFFDE047), tickHeight = 16f, strokeWidth = 3.5f)
    drawCanvasLabel("d ≥ 17.2 m   •   t = ${"%.2f".format(progress * 0.10f)} s", Offset(w * 0.47f, h * 0.84f), Color(0xFFFEF08A), (h * 0.034f).coerceIn(10f, 15f))
    if (showFormula) {
        drawCanvasLabel("d = (v × t) / 2 = (344 × 0.1) / 2 = 17.2 m", Offset(w * 0.5f, h * 0.92f), Color(0xFFFEF08A), (h * 0.034f).coerceIn(10f, 15f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

internal fun DrawScope.drawReverberationHallScene(
    w: Float, h: Float, progress: Float, hasAcousticFoam: Boolean, showFormula: Boolean
) {
    val l = w * 0.10f
    val r = w * 0.90f
    val t = h * 0.22f
    val b = h * 0.72f
    // Hall walls (hard concrete vs acoustic foam)
    val wallCol = if (hasAcousticFoam) Color(0xFF059669) else Color(0xFF64748B)
    drawRect(Color(0xFF0F172A).copy(0.75f), Offset(l, t), Size(r - l, b - t))
    drawRect(wallCol, Offset(l, t), Size(r - l, b - t), style = Stroke(10f))
    if (hasAcousticFoam) {
        // Soft acoustic foam baffles along ceiling & side walls
        for (i in 0..8) {
            drawCircle(Color(0xFF34D399), 8f, Offset(l + (i + 0.5f) / 9f * (r - l), t + 8f))
        }
    }
    // Speaker on left
    draw3dSphere(Offset(l + w * 0.08f, (t + b) / 2f), 16f, Color(0xFFF59E0B), glowColor = Color(0xFFF59E0B))
    val bounces = if (hasAcousticFoam) 1 else 4
    val pts = if (hasAcousticFoam) {
        listOf(Offset(l + w * 0.08f, (t + b) / 2f), Offset(w * 0.50f, t + 10f))
    } else {
        listOf(
            Offset(l + w * 0.08f, (t + b) / 2f),
            Offset(w * 0.34f, t + 10f),
            Offset(w * 0.58f, b - 10f),
            Offset(w * 0.80f, t + 10f),
            Offset(r - 12f, (t + b) / 2f)
        )
    }
    for (i in 0 until bounces) {
        val alpha = if (hasAcousticFoam) 0.55f else 0.90f - i * 0.14f
        drawVectorArrow(pts[i], pts[i + 1], Color(0xFF38BDF8).copy(alpha), 5f, 12f)
    }
    drawCanvasLabel(
        if (hasAcousticFoam) "Acoustic Foam Absorbs Waves (Clear Sound!)" else "Hard Walls Bounce Waves Repeatedly (Boomy!)",
        Offset(w * 0.5f, h * 0.81f),
        if (hasAcousticFoam) Color(0xFF86EFAC) else Color(0xFFFCA5A5),
        (h * 0.036f).coerceIn(11f, 16f),
        maxWidthPx = w * 0.92f
    )
    if (showFormula) {
        drawCanvasLabel("Reverberation = Persistence of sound by repeated reflections", Offset(w * 0.5f, h * 0.91f), Color(0xFFFEF08A), (h * 0.033f).coerceIn(10f, 15f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

internal fun DrawScope.drawSonarScene(
    w: Float, h: Float, progress: Float, isShipSonar: Boolean, dash: PathEffect, showFormula: Boolean
) {
    if (isShipSonar) {
        // Sea surface + ship hull
        val seaY = h * 0.32f
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0369A1).copy(0.45f), Color(0xFF082F49))), Offset(0f, seaY), Size(w, h * 0.48f))
        drawRoundRect(Color(0xFFE2E8F0), Offset(w * 0.34f, seaY - h * 0.09f), Size(w * 0.32f, h * 0.10f), CornerRadius(12f, 12f))
        drawRect(Color(0xFF475569), Offset(0f, h * 0.76f), Size(w, h * 0.06f))
        drawCanvasLabel("Ship (SONAR)", Offset(w * 0.50f, seaY - h * 0.14f), Color.White, (h * 0.033f).coerceIn(10f, 14f))
        drawCanvasLabel("Seabed", Offset(w * 0.50f, h * 0.79f), Color(0xFFCBD5E1), (h * 0.030f).coerceIn(10f, 13f))

        val ret = progress > 0.5f
        val t = if (ret) (progress - 0.5f) * 2f else progress * 2f
        val wy = if (ret) h * 0.75f - t * (h * 0.75f - seaY - 12f) else seaY + 12f + t * (h * 0.75f - seaY - 12f)
        drawLine(Color(0xFF94A3B8).copy(0.35f), Offset(w * 0.5f, seaY + 10f), Offset(w * 0.5f, h * 0.75f), 2f, pathEffect = dash)
        drawArc(if (ret) Color(0xFF34D399) else Color(0xFFA78BFA), if (ret) 200f else 20f, 140f, false, Offset(w * 0.42f, wy - 20f), Size(w * 0.16f, 40f), style = Stroke(5.5f))
    } else {
        val emitter = Offset(w * 0.18f, h * 0.50f)
        val target = Offset(w * 0.80f, h * 0.50f)
        draw3dSphere(emitter, 26f, Color(0xFF8B5CF6), glowColor = Color(0xFF8B5CF6))
        draw3dSphere(target, 22f, Color(0xFF22D3EE), glowColor = Color(0xFF22D3EE))
        drawCanvasLabel("Ultrasound Probe", Offset(emitter.x, emitter.y + h * 0.16f), Color(0xFFDDD6FE), (h * 0.033f).coerceIn(10f, 14f))
        drawCanvasLabel("Target / Organ", Offset(target.x, target.y + h * 0.16f), Color(0xFF7DD3FC), (h * 0.033f).coerceIn(10f, 14f))
        val ret = progress > 0.5f
        val t = if (ret) (progress - 0.5f) * 2f else progress * 2f
        val wx = if (ret) target.x - t * (target.x - emitter.x) else emitter.x + t * (target.x - emitter.x)
        draw3dSphere(Offset(wx, h * 0.50f), 11f, if (ret) Color(0xFF34D399) else Color(0xFFA78BFA), glowColor = if (ret) Color(0xFF34D399) else Color(0xFFA78BFA))
    }
    if (showFormula) {
        drawCanvasLabel("f > 20,000 Hz   •   Depth d = (v × t) / 2", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.036f).coerceIn(11f, 16f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}

internal fun DrawScope.drawInfrasonicScene(
    w: Float, h: Float, phase: Float, wavePath: Path, showFormula: Boolean
) {
    drawWaveCurve(wavePath, w * 0.08f, w * 0.92f, h * 0.48f, h * 0.15f, cycles = 1.0f, phase = phase * 0.45f, color = Color(0xFF6366F1), strokeWidth = 8f)
    drawCanvasLabel("Very Long Wavelength  •  Frequency < 20 Hz", Offset(w * 0.5f, h * 0.25f), Color(0xFFC7D2FE), (h * 0.038f).coerceIn(11f, 17f))
    drawCanvasLabel("Elephants  •  Whales  •  Seismic Earthquake Waves", Offset(w * 0.5f, h * 0.78f), Color(0xFF93C5FD), (h * 0.035f).coerceIn(10f, 15f))
    if (showFormula) {
        drawCanvasLabel("Too low-pitched for human ears to hear!", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), (h * 0.035f).coerceIn(11f, 16f), withPillBg = Color(0xFF1E1B4B).copy(0.92f))
    }
}

internal fun DrawScope.drawApplicationsScene(
    w: Float, h: Float, progress: Float, elapsed: Float, showFormula: Boolean
) {
    val cards = listOf(
        Triple(0.20f, Color(0xFF38BDF8), "Medical\nUltrasound"),
        Triple(0.50f, Color(0xFF34D399), "SONAR &\nNavigation"),
        Triple(0.80f, Color(0xFFF59E0B), "Music &\nAcoustics")
    )
    val active = ((progress * 3f).toInt() % 3)
    cards.forEachIndexed { idx, (xf, col, label) ->
        val cx = w * xf
        val cy = h * 0.48f
        val isAct = idx == active
        val rad = if (isAct) (h * 0.16f) + sin(elapsed * 8f) * 3f else h * 0.14f
        draw3dBoxShadow(Offset(cx, cy + h * 0.20f), rad * 2.2f, h * 0.06f)
        draw3dSphere(Offset(cx, cy), rad, col, glowColor = if (isAct) col else null)
        drawCanvasLabel(label.replace("\n", " "), Offset(cx, cy + h * 0.28f), if (isAct) Color(0xFFFEF08A) else col, (h * 0.034f).coerceIn(10f, 15f), maxWidthPx = w * 0.27f)
    }
    if (showFormula) {
        drawCanvasLabel("Sound helps in Healthcare, Oceans, Communication & Music!", Offset(w * 0.5f, h * 0.91f), Color(0xFFFEF08A), (h * 0.033f).coerceIn(10f, 15f), withPillBg = Color(0xFF0F172A).copy(0.92f), maxWidthPx = w * 0.94f)
    }
}
