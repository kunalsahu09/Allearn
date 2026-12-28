package com.example.ui.animations

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.AppLanguage
import com.example.data.VisualSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VolcanoEruptionCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val conePath = remember { Path() }
    val lavaStreamPath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val craterY = h * 0.34f
        val baseY = h * 0.85f
        val focus = focusIndex.coerceAtLeast(0) % 4

        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF451A03), Color(0xFF1C1917)))
        )

        // Earth crust strata layers
        drawRect(Color(0xFF44403C).copy(alpha = 0.65f), Offset(0f, baseY - h * 0.08f), Size(w, h * 0.08f))
        drawRect(Color(0xFF292524), Offset(0f, baseY), Size(w, h - baseY))

        // Rising ash plume
        for (i in 0 until 7) {
            val drift = (progress + i * 0.14f) % 1f
            val ax = cx + sin(elapsed + i * 1.3f) * (w * 0.08f) * (0.4f + drift)
            val ay = craterY - drift * (h * 0.28f)
            val r = h * (0.042f + drift * 0.07f)
            drawCircle(
                color = Color(0xFF94A3B8).copy(alpha = (1f - drift) * (if (focus == 3) 0.72f else 0.50f)),
                radius = r,
                center = Offset(ax, ay)
            )
        }

        // Volcanic cone
        conePath.reset()
        conePath.moveTo(cx - w * 0.35f, baseY)
        conePath.lineTo(cx - w * 0.07f, craterY)
        conePath.lineTo(cx + w * 0.07f, craterY)
        conePath.lineTo(cx + w * 0.35f, baseY)
        conePath.close()
        drawPath(conePath, Brush.verticalGradient(listOf(Color(0xFF57534E), Color(0xFF292524))))

        // Side lava flow stream
        lavaStreamPath.reset()
        lavaStreamPath.moveTo(cx + w * 0.04f, craterY + 6f)
        lavaStreamPath.cubicTo(
            cx + w * 0.13f, h * 0.48f,
            cx + w * 0.20f, h * 0.62f,
            cx + w * 0.27f, baseY
        )
        drawPath(
            lavaStreamPath,
            Brush.verticalGradient(listOf(Color(0xFFFDE047), Color(0xFFF97316), Color(0xFFDC2626))),
            style = Stroke(width = 14f, cap = StrokeCap.Round)
        )

        // Magma chamber
        val chamberPulse = 1f + sin(elapsed * 2.5f) * 0.05f
        if (focus == 0) {
            drawOval(
                color = Color(0xFFFDE047).copy(alpha = 0.28f),
                topLeft = Offset(cx - w * 0.20f, baseY - h * 0.15f),
                size = Size(w * 0.40f, h * 0.20f)
            )
        }
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFEA580C), Color(0xFF991B1B))),
            topLeft = Offset(cx - w * 0.18f * chamberPulse, baseY - h * 0.12f),
            size = Size(w * 0.36f * chamberPulse, h * 0.16f)
        )

        // Central conduit pipe
        drawLine(
            brush = Brush.verticalGradient(listOf(Color(0xFFFACC15), Color(0xFFF97316), Color(0xFFDC2626))),
            start = Offset(cx, baseY - h * 0.06f),
            end = Offset(cx, craterY),
            strokeWidth = if (focus == 1) 24f else 18f,
            cap = StrokeCap.Round
        )

        // Rising magma bubbles inside conduit
        for (i in 0 until 4) {
            val p = (progress + i * 0.25f) % 1f
            drawCircle(
                Color(0xFFFEF08A),
                6f,
                Offset(cx, (baseY - h * 0.06f) - p * (baseY - h * 0.06f - craterY))
            )
        }

        // Parabolic lava bombs ejected from crater
        for (i in 0 until 8) {
            val p = (progress * 1.3f + i * 0.125f) % 1f
            val side = if (i % 2 == 0) -1f else 1f
            val spread = (0.08f + (i % 4) * 0.045f) * w * side
            val lx = cx + spread * p
            val ly = craterY - sin(p * PI).toFloat() * h * 0.19f + p * p * h * 0.26f
            drawCircle(
                color = if (p < 0.45f) Color(0xFFFDE047) else Color(0xFFF97316),
                radius = 6.5f * (1f - p * 0.30f),
                center = Offset(lx, ly)
            )
        }

        drawCanvasLabel(
            tr(language, "Ash & Gases", "राख व गैसें"),
            Offset(w * 0.22f, h * 0.16f),
            Color(0xFFF1F5F9),
            h * 0.041f,
            withPillBg = Color(0xFF334155).copy(0.88f),
            pillStroke = if (focus == 3) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.30f
        )
        drawCanvasLabel(
            tr(language, "Lava Flow", "लावा प्रवाह"),
            Offset(w * 0.78f, h * 0.22f),
            Color(0xFFFDE68A),
            h * 0.041f,
            withPillBg = Color(0xFF7C2D12).copy(0.90f),
            pillStroke = if (focus == 2) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.30f
        )
        drawCanvasLabel(
            tr(language, "Main Vent", "मुख्य नलिका"),
            Offset(w * 0.22f, h * 0.46f),
            Color.White,
            h * 0.040f,
            withPillBg = Color(0xFF334155).copy(0.88f),
            pillStroke = if (focus == 1) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.28f
        )
        drawCanvasLabel(
            tr(language, "Magma Chamber", "मैग्मा कक्ष"),
            Offset(cx, baseY - h * 0.035f),
            Color(0xFFFEF08A),
            h * 0.040f,
            maxWidthPx = w * 0.38f
        )
    }
}

@Composable
fun SolarSystemCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.50f

        drawRect(Brush.radialGradient(listOf(Color(0xFF1E1B4B), Color(0xFF030712)), Offset(cx, cy), w * 0.72f))

        // Twinkling starfield
        for (i in 0 until 24) {
            val sx = ((i * 173) % 100) / 100f * w
            val sy = ((i * 97) % 100) / 100f * h
            val tw = 0.32f + 0.68f * abs(sin(elapsed * 1.6f + i))
            drawCircle(Color.White.copy(alpha = tw), 2.1f, Offset(sx, sy))
        }

        val sunR = minOf(w, h) * 0.095f
        drawCircle(Color(0xFFFBBF24).copy(alpha = 0.24f), sunR * 1.7f, Offset(cx, cy))
        drawCircle(
            Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)), Offset(cx, cy), sunR),
            sunR,
            Offset(cx, cy)
        )

        data class PlanetSpec(val labelEn: String, val labelHi: String, val rx: Float, val ry: Float, val revPerCycle: Float, val r: Float, val color: Color)
        // Qualitatively ordered by Kepler's 3rd law: inner planets orbit faster than outer planets
        val planets = listOf(
            PlanetSpec("Mercury", "बुध", w * 0.14f, h * 0.14f, 4.0f, h * 0.020f, Color(0xFFA8A29E)),
            PlanetSpec("Venus", "शुक्र", w * 0.21f, h * 0.21f, 2.6f, h * 0.028f, Color(0xFFFCD34D)),
            PlanetSpec("Earth", "पृथ्वी", w * 0.29f, h * 0.29f, 2.0f, h * 0.034f, Color(0xFF38BDF8)),
            PlanetSpec("Mars", "मंगल", w * 0.37f, h * 0.37f, 1.3f, h * 0.026f, Color(0xFFFB7185)),
            PlanetSpec("Jupiter", "बृहस्पति", w * 0.44f, h * 0.43f, 0.7f, h * 0.046f, Color(0xFFFDBA74))
        )

        val focus = focusIndex.coerceAtLeast(0) % planets.size
        planets.forEachIndexed { idx, p ->
            val isHighlighted = idx == focus
            drawOval(
                color = if (isHighlighted) p.color.copy(alpha = 0.48f) else Color.White.copy(alpha = 0.14f),
                topLeft = Offset(cx - p.rx, cy - p.ry),
                size = Size(p.rx * 2f, p.ry * 2f),
                style = Stroke(width = if (isHighlighted) 2.6f else 1.5f)
            )
            val angle = progress * p.revPerCycle * 2f * PI.toFloat() + idx * 1.25f
            val px = cx + cos(angle) * p.rx
            val py = cy + sin(angle) * p.ry
            if (isHighlighted) {
                drawCircle(p.color.copy(alpha = 0.34f), p.r * 1.85f, Offset(px, py))
            }
            drawCircle(p.color, p.r, Offset(px, py))
            if (idx == 2) {
                // Continent tint + orbiting Moon
                drawCircle(Color(0xFF22C55E), p.r * 0.42f, Offset(px + p.r * 0.18f, py - p.r * 0.12f))
                val moonAngle = elapsed * 3.8f
                val mx = px + cos(moonAngle) * p.r * 1.8f
                val my = py + sin(moonAngle) * p.r * 1.8f
                drawCircle(Color(0xFFE2E8F0), p.r * 0.24f, Offset(mx, my))
            }
            drawCanvasLabel(
                tr(language, p.labelEn, p.labelHi),
                Offset(px, py - p.r - h * 0.042f),
                if (isHighlighted) Color(0xFFFEF08A) else Color.White,
                h * 0.036f,
                bold = isHighlighted,
                maxWidthPx = w * 0.22f
            )
        }
        drawCanvasLabel(
            tr(language, "Sun", "सूर्य"),
            Offset(cx, cy + sunR + h * 0.048f),
            Color(0xFFFEF08A),
            h * 0.038f
        )
        drawCanvasLabel(
            tr(language, "Inner planets orbit faster (Kepler's Law)", "भीतरी ग्रह तेज़ परिक्रमा करते हैं"),
            Offset(w * 0.5f, h * 0.94f),
            Color(0xFFBAE6FD),
            h * 0.035f,
            bold = false,
            maxWidthPx = w * 0.90f
        )
    }
}

/**
 * Mathematically accurate visual proof of the Pythagorean Theorem using a 3-4-5 right triangle.
 * Draws TRUE squares (not stretched rectangles!) on all three sides:
 * a² (3×3 = 9 unit cells), b² (4×4 = 16 unit cells), and rotated c² (5×5 = 25 unit cells).
 */
@Composable
fun PythagorasTriangleCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val triPath = remember { Path() }
    val cSquarePath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val focus = focusIndex.coerceAtLeast(0) % 4

        drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B))))
        drawSubtleGrid(Color(0xFF6366F1).copy(alpha = 0.10f), 36f)

        // Compute unit scale so ALL THREE true squares fit cleanly inside canvas with margins
        // Total horizontal span = a + b + (a from rotated c²) = 3 + 4 + 3 = 10 units
        // Total vertical span = b + a + (b from rotated c²) = 4 + 3 + 4 = 11 units
        val unit = minOf(w / 14.5f, h / 13.0f)
        val a = 3f * unit
        val b = 4f * unit

        // Place right-angle vertex so the whole diagram centers horizontally and below top formula pill
        val ox = w * 0.44f - unit * 0.6f
        val oy = h * 0.59f

        val pRight = Offset(ox, oy)
        val pTop = Offset(ox, oy - a)
        val pEnd = Offset(ox + b, oy)

        val pulse = 0.85f + 0.15f * (sin(progress * 2f * PI.toFloat()) * 0.5f + 0.5f)

        // 1. True Square a² (3 × 3 = 9 units) to the left of vertical leg a
        val aFill = Color(0xFF38BDF8).copy(alpha = if (focus == 0) 0.42f else 0.25f * pulse)
        drawRect(aFill, Offset(ox - a, oy - a), Size(a, a))
        for (i in 1..2) {
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.40f), Offset(ox - a + i * unit, oy - a), Offset(ox - a + i * unit, oy), 1.5f)
            drawLine(Color(0xFF7DD3FC).copy(alpha = 0.40f), Offset(ox - a, oy - a + i * unit), Offset(ox, oy - a + i * unit), 1.5f)
        }
        drawRect(
            color = if (focus == 0) Color(0xFFFDE047) else Color(0xFF38BDF8),
            topLeft = Offset(ox - a, oy - a),
            size = Size(a, a),
            style = Stroke(if (focus == 0) 4.5f else 3f)
        )
        drawCanvasLabel("a² = 9", Offset(ox - a / 2f, oy - a / 2f), Color(0xFFE0F2FE), unit * 0.68f)

        // 2. True Square b² (4 × 4 = 16 units) below horizontal leg b (FIXED: true square b × b!)
        val bFill = Color(0xFF34D399).copy(alpha = if (focus == 1) 0.42f else 0.25f * pulse)
        drawRect(bFill, Offset(ox, oy), Size(b, b))
        for (i in 1..3) {
            drawLine(Color(0xFF6EE7B7).copy(alpha = 0.40f), Offset(ox + i * unit, oy), Offset(ox + i * unit, oy + b), 1.5f)
            drawLine(Color(0xFF6EE7B7).copy(alpha = 0.40f), Offset(ox, oy + i * unit), Offset(ox + b, oy + i * unit), 1.5f)
        }
        drawRect(
            color = if (focus == 1) Color(0xFFFDE047) else Color(0xFF34D399),
            topLeft = Offset(ox, oy),
            size = Size(b, b),
            style = Stroke(if (focus == 1) 4.5f else 3f)
        )
        drawCanvasLabel("b² = 16", Offset(ox + b / 2f, oy + b / 2f), Color(0xFFD1FAE5), unit * 0.68f)

        // 3. True Square c² (5 × 5 = 25 units) outward along hypotenuse from pTop -> pEnd
        // Vector pTop->pEnd is (b, a); outward perpendicular upward-right is (a, -b).
        val qTop = Offset(pTop.x + a, pTop.y - b)
        val qEnd = Offset(pEnd.x + a, pEnd.y - b)
        cSquarePath.reset()
        cSquarePath.moveTo(pTop.x, pTop.y)
        cSquarePath.lineTo(pEnd.x, pEnd.y)
        cSquarePath.lineTo(qEnd.x, qEnd.y)
        cSquarePath.lineTo(qTop.x, qTop.y)
        cSquarePath.close()

        drawPath(cSquarePath, Color(0xFFFBBF24).copy(alpha = if (focus == 2 || focus == 3) 0.40f else 0.22f * pulse))
        // Subdivide c² into exact 5×5 = 25 unit grid cells
        for (i in 1..4) {
            val f = i / 5f
            val s1 = Offset(pTop.x + (pEnd.x - pTop.x) * f, pTop.y + (pEnd.y - pTop.y) * f)
            val e1 = Offset(qTop.x + (qEnd.x - qTop.x) * f, qTop.y + (qEnd.y - qTop.y) * f)
            drawLine(Color(0xFFFDE047).copy(alpha = 0.35f), s1, e1, 1.5f)
            val s2 = Offset(pTop.x + (qTop.x - pTop.x) * f, pTop.y + (qTop.y - pTop.y) * f)
            val e2 = Offset(pEnd.x + (qEnd.x - pEnd.x) * f, pEnd.y + (qEnd.y - pEnd.y) * f)
            drawLine(Color(0xFFFDE047).copy(alpha = 0.35f), s2, e2, 1.5f)
        }
        drawPath(
            cSquarePath,
            color = if (focus == 2 || focus == 3) Color(0xFFFEF08A) else Color(0xFFFBBF24),
            style = Stroke(if (focus == 2 || focus == 3) 4.5f else 3f)
        )
        val cCenter = Offset((pTop.x + pEnd.x + qTop.x + qEnd.x) / 4f, (pTop.y + pEnd.y + qTop.y + qEnd.y) / 4f)
        drawCanvasLabel("c² = 25", cCenter, Color(0xFFFEF9C3), unit * 0.72f)

        // Right triangle overlay
        triPath.reset()
        triPath.moveTo(pRight.x, pRight.y)
        triPath.lineTo(pTop.x, pTop.y)
        triPath.lineTo(pEnd.x, pEnd.y)
        triPath.close()
        drawPath(triPath, Color(0xFF1E293B).copy(alpha = 0.72f))
        drawPath(triPath, Color.White, style = Stroke(4.5f, cap = StrokeCap.Round))

        // Right-angle marker (90°)
        val sq = unit * 0.42f
        drawRect(Color(0xFFFDE047), Offset(ox, oy - sq), Size(sq, sq), style = Stroke(2.8f))

        // Side labels
        drawCanvasLabel("a = 3", Offset(ox - a * 0.5f, oy - a - unit * 0.52f), Color(0xFF7DD3FC), h * 0.039f)
        drawCanvasLabel("b = 4", Offset(ox + b * 0.5f, oy + b + unit * 0.58f), Color(0xFF6EE7B7), h * 0.039f)
        drawCanvasLabel(
            tr(language, "Hypotenuse c = 5", "कर्ण c = 5"),
            Offset(w * 0.80f, h * 0.78f),
            Color(0xFFFEF08A),
            h * 0.038f,
            withPillBg = Color(0xFF78350F).copy(0.88f),
            pillStroke = Color(0xFFFBBF24),
            maxWidthPx = w * 0.34f
        )

        // Top formula banner
        drawCanvasLabel(
            tr(language, "a² + b² = c²   →   9 + 16 = 25", "a² + b² = c²   →   9 + 16 = 25"),
            Offset(w * 0.5f, h * 0.085f),
            Color.White,
            h * 0.045f,
            withPillBg = Color(0xFF312E81).copy(0.92f),
            pillStroke = Color(0xFF818CF8),
            maxWidthPx = w * 0.90f
        )
    }
}

/**
 * Scientifically accurate Bohr shell model of a Carbon-12 atom:
 * Nucleus (6 protons + 6 neutrons), K shell (n=1, 2 electrons), L shell (n=2, 4 electrons).
 */
@Composable
fun AtomicStructureCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.49f
        val focus = focusIndex.coerceAtLeast(0) % 4

        drawRect(Brush.radialGradient(listOf(Color(0xFF1E1B4B), Color(0xFF090D16)), Offset(cx, cy), w * 0.65f))

        val kRadius = minOf(w, h) * 0.21f
        val lRadius = minOf(w, h) * 0.35f

        // Concentric Bohr shells
        drawCircle(
            color = if (focus == 1) Color(0xFFFDE047) else Color(0xFF38BDF8).copy(alpha = 0.65f),
            radius = kRadius,
            center = Offset(cx, cy),
            style = Stroke(width = if (focus == 1) 4f else 2.5f)
        )
        drawCircle(
            color = if (focus == 2) Color(0xFFFDE047) else Color(0xFF818CF8).copy(alpha = 0.65f),
            radius = lRadius,
            center = Offset(cx, cy),
            style = Stroke(width = if (focus == 2) 4f else 2.5f)
        )

        // K shell (n=1): 2 electrons
        for (i in 0 until 2) {
            val angle = progress * 4f * PI.toFloat() + i * PI.toFloat()
            val pos = Offset(cx + cos(angle) * kRadius, cy + sin(angle) * kRadius)
            drawCircle(Color(0xFF38BDF8).copy(alpha = 0.30f), 15f, pos)
            drawCircle(Color(0xFF7DD3FC), 8f, pos)
            drawCanvasLabel("−", pos, Color(0xFF0F172A), 14f)
        }

        // L shell (n=2): 4 valence electrons (Carbon)
        for (i in 0 until 4) {
            val angle = -progress * 2f * PI.toFloat() + i * (PI / 2.0).toFloat()
            val pos = Offset(cx + cos(angle) * lRadius, cy + sin(angle) * lRadius)
            drawCircle(Color(0xFF818CF8).copy(alpha = 0.32f), 15f, pos)
            drawCircle(Color(0xFFC4B5FD), 8f, pos)
            drawCanvasLabel("−", pos, Color(0xFF0F172A), 14f)
        }

        // Nucleus (6 protons + 6 neutrons clustered clearly)
        val pulse = 1f + sin(elapsed * 2.5f) * 0.04f
        drawCircle(
            Color(0xFFFB7185).copy(alpha = if (focus == 0) 0.42f else 0.24f),
            h * 0.13f * pulse,
            Offset(cx, cy)
        )
        val nucleons = listOf(
            Offset(-11f, -9f) to Color(0xFFEF4444),
            Offset(10f, -8f) to Color(0xFF94A3B8),
            Offset(-13f, 6f) to Color(0xFF94A3B8),
            Offset(11f, 8f) to Color(0xFFEF4444),
            Offset(0f, -12f) to Color(0xFFEF4444),
            Offset(0f, 12f) to Color(0xFF94A3B8),
            Offset(0f, 0f) to Color(0xFFF87171)
        )
        nucleons.forEach { (off, color) ->
            drawCircle(color, h * 0.036f, Offset(cx + off.x * pulse, cy + off.y * pulse))
        }

        drawCanvasLabel(
            tr(language, "Bohr Model: Carbon (C) • Z = 6", "बोर मॉडल: कार्बन (C) • Z = 6"),
            Offset(w * 0.5f, h * 0.085f),
            Color(0xFFFEF08A),
            h * 0.041f,
            withPillBg = Color(0xFF1E293B).copy(0.88f),
            pillStroke = Color(0xFF818CF8),
            maxWidthPx = w * 0.88f
        )

        drawCanvasLabel(
            tr(language, "Nucleus: 6p⁺, 6n⁰", "नाभिक: 6p⁺, 6n⁰"),
            Offset(w * 0.21f, h * 0.89f),
            Color(0xFFFECACA),
            h * 0.038f,
            withPillBg = Color(0xFF7F1D1D).copy(0.88f),
            pillStroke = if (focus == 0) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.34f
        )
        drawCanvasLabel(
            tr(language, "K shell: 2e⁻ • L shell: 4e⁻", "K कोश: 2e⁻ • L कोश: 4e⁻"),
            Offset(w * 0.72f, h * 0.89f),
            Color(0xFFBAE6FD),
            h * 0.038f,
            withPillBg = Color(0xFF0C4A6E).copy(0.88f),
            pillStroke = if (focus == 1 || focus == 2) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.44f
        )
    }
}
