package com.example.ui.animations

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.VisualSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun VolcanoEruptionCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val craterY = h * 0.34f
        val baseY = h * 0.86f

        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF451A03), Color(0xFF1C1917)))
        )

        for (i in 0 until 6) {
            val drift = ((time * 0.35f + i * 0.16f) % 1f)
            val ax = cx + sin(time + i * 1.4f) * (w * 0.09f) * (0.5f + drift)
            val ay = craterY - drift * (h * 0.32f)
            val r = h * (0.045f + drift * 0.075f)
            drawCircle(
                color = Color(0xFF64748B).copy(alpha = (1f - drift) * 0.65f),
                radius = r,
                center = Offset(ax, ay)
            )
        }

        val conePath = Path().apply {
            moveTo(cx - w * 0.36f, baseY)
            lineTo(cx - w * 0.07f, craterY)
            lineTo(cx + w * 0.07f, craterY)
            lineTo(cx + w * 0.36f, baseY)
            close()
        }
        drawPath(conePath, Brush.verticalGradient(listOf(Color(0xFF57534E), Color(0xFF292524))))

        val chamberPulse = 1f + sin(time * 2.5f) * 0.06f
        drawOval(
            brush = Brush.radialGradient(listOf(Color(0xFFFDE047), Color(0xFFEA580C), Color(0xFF991B1B))),
            topLeft = Offset(cx - w * 0.18f * chamberPulse, baseY - h * 0.14f),
            size = Size(w * 0.36f * chamberPulse, h * 0.18f)
        )

        drawLine(
            brush = Brush.verticalGradient(listOf(Color(0xFFFACC15), Color(0xFFF97316), Color(0xFFDC2626))),
            start = Offset(cx, baseY - h * 0.08f),
            end = Offset(cx, craterY),
            strokeWidth = 22f,
            cap = StrokeCap.Round
        )

        for (i in 0 until 4) {
            val p = ((time * 0.7f + i * 0.25f) % 1f)
            drawCircle(Color(0xFFFEF08A), 6f, Offset(cx, baseY - h * 0.08f - p * (baseY - h * 0.08f - craterY)))
        }

        for (i in 0 until 8) {
            val p = ((time * 0.9f + i * 0.125f) % 1f)
            val side = if (i % 2 == 0) -1f else 1f
            val spread = (0.08f + (i % 4) * 0.045f) * w * side
            val lx = cx + spread * p
            val ly = craterY - sin(p * PI).toFloat() * h * 0.20f + p * p * h * 0.28f
            drawCircle(
                color = if (p < 0.5f) Color(0xFFFDE047) else Color(0xFFF97316),
                radius = 7f * (1f - p * 0.35f),
                center = Offset(lx, ly)
            )
        }

        drawCanvasLabel("Lava & Ash", Offset(cx + w * 0.24f, h * 0.17f), Color(0xFFFDE68A), h * 0.048f, withPillBg = Color(0xFF7C2D12).copy(0.88f))
        drawCanvasLabel("Crater", Offset(cx - w * 0.22f, craterY + 4f), Color.White, h * 0.048f, withPillBg = Color(0xFF334155).copy(0.85f))
        drawCanvasLabel("Magma Chamber", Offset(cx, baseY - h * 0.04f), Color(0xFFFEF08A), h * 0.046f)
    }
}

@Composable
fun SolarSystemCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        drawRect(Brush.radialGradient(listOf(Color(0xFF1E1B4B), Color(0xFF030712)), Offset(cx, cy), w * 0.68f))

        for (i in 0 until 24) {
            val sx = ((i * 173) % 100) / 100f * w
            val sy = ((i * 97) % 100) / 100f * h
            val tw = 0.35f + 0.65f * abs(sin(time * 1.8f + i))
            drawCircle(Color.White.copy(alpha = tw), 2.2f, Offset(sx, sy))
        }

        val sunR = h * 0.095f
        drawCircle(Color(0xFFFBBF24).copy(alpha = 0.25f), sunR * 1.65f, Offset(cx, cy))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFEF08A), Color(0xFFF59E0B)), Offset(cx, cy), sunR), sunR, Offset(cx, cy))

        data class PlanetSpec(val label: String, val rx: Float, val ry: Float, val speed: Float, val r: Float, val color: Color)
        val planets = listOf(
            PlanetSpec("Mercury", w * 0.14f, h * 0.14f, 1.55f, h * 0.022f, Color(0xFF9CA3AF)),
            PlanetSpec("Venus", w * 0.21f, h * 0.21f, 1.05f, h * 0.030f, Color(0xFFFCD34D)),
            PlanetSpec("Earth", w * 0.29f, h * 0.29f, 0.78f, h * 0.035f, Color(0xFF38BDF8)),
            PlanetSpec("Mars", w * 0.36f, h * 0.36f, 0.56f, h * 0.028f, Color(0xFFFB7185)),
            PlanetSpec("Jupiter", w * 0.44f, h * 0.43f, 0.36f, h * 0.048f, Color(0xFFFDBA74))
        )

        planets.forEachIndexed { idx, p ->
            drawOval(
                color = Color.White.copy(alpha = 0.14f),
                topLeft = Offset(cx - p.rx, cy - p.ry),
                size = Size(p.rx * 2f, p.ry * 2f),
                style = Stroke(width = 1.6f)
            )
            val angle = time * p.speed + idx * 1.3f
            val px = cx + cos(angle) * p.rx
            val py = cy + sin(angle) * p.ry
            val isHighlighted = idx == (focusIndex % planets.size)
            if (isHighlighted) {
                drawCircle(p.color.copy(alpha = 0.35f), p.r * 1.8f, Offset(px, py))
            }
            drawCircle(p.color, p.r, Offset(px, py))
            if (idx == 2) {
                drawCircle(Color(0xFF22C55E), p.r * 0.45f, Offset(px + p.r * 0.2f, py - p.r * 0.15f))
            }
            drawCanvasLabel(p.label, Offset(px, py - p.r - h * 0.04f), Color.White, h * 0.038f)
        }
        drawCanvasLabel("Sun", Offset(cx, cy + sunR + h * 0.055f), Color(0xFFFEF08A), h * 0.042f)
    }
}

@Composable
fun PythagorasTriangleCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B))))
        drawSubtleGrid(Color(0xFF6366F1).copy(alpha = 0.12f), 36f)

        val unit = minOf(w, h) * 0.11f
        val a = 3f * unit
        val b = 4f * unit
        val ox = w * 0.42f
        val oy = h * 0.64f

        val pRight = Offset(ox, oy)
        val pTop = Offset(ox, oy - a)
        val pEnd = Offset(ox + b, oy)

        val grow = 0.85f + 0.15f * (sin(time * 2f) * 0.5f + 0.5f)

        drawRect(
            color = Color(0xFF38BDF8).copy(alpha = 0.30f * grow),
            topLeft = Offset(ox - a, oy - a),
            size = Size(a, a)
        )
        drawRect(
            color = Color(0xFF38BDF8),
            topLeft = Offset(ox - a, oy - a),
            size = Size(a, a),
            style = Stroke(3.5f)
        )
        drawCanvasLabel("a² = 9", Offset(ox - a / 2f, oy - a / 2f), Color(0xFFE0F2FE), h * 0.052f)

        drawRect(
            color = Color(0xFF34D399).copy(alpha = 0.30f * grow),
            topLeft = Offset(ox, oy),
            size = Size(b, b * 0.65f)
        )
        drawRect(
            color = Color(0xFF34D399),
            topLeft = Offset(ox, oy),
            size = Size(b, b * 0.65f),
            style = Stroke(3.5f)
        )
        drawCanvasLabel("b² = 16", Offset(ox + b / 2f, oy + b * 0.32f), Color(0xFFD1FAE5), h * 0.052f)

        val tri = Path().apply {
            moveTo(pRight.x, pRight.y)
            lineTo(pTop.x, pTop.y)
            lineTo(pEnd.x, pEnd.y)
            close()
        }
        drawPath(tri, Color(0xFFF59E0B).copy(alpha = 0.25f))
        drawPath(tri, Color(0xFFFBBF24), style = Stroke(5.5f, cap = StrokeCap.Round))

        val sq = unit * 0.38f
        drawRect(Color(0xFFFDE047), Offset(ox, oy - sq), Size(sq, sq), style = Stroke(3f))

        val hypMid = Offset((pTop.x + pEnd.x) / 2f + unit * 0.55f, (pTop.y + pEnd.y) / 2f - unit * 0.45f)
        drawCanvasLabel(
            "c = 5 (c² = 25)",
            hypMid,
            Color(0xFFFEF08A),
            h * 0.052f,
            withPillBg = Color(0xFF78350F).copy(0.90f),
            pillStroke = Color(0xFFFBBF24)
        )

        drawCanvasLabel(
            "a² + b² = c²  →  9 + 16 = 25",
            Offset(w * 0.5f, h * 0.10f),
            Color.White,
            h * 0.055f,
            withPillBg = Color(0xFF312E81).copy(0.92f),
            pillStroke = Color(0xFF818CF8)
        )

        drawCanvasLabel("Height (a=3)", Offset(ox - a * 0.5f, oy - a - h * 0.06f), Color(0xFF7DD3FC), h * 0.044f)
        drawCanvasLabel("Base (b=4)", Offset(ox + b * 0.5f, oy - h * 0.04f), Color(0xFF6EE7B7), h * 0.044f)
    }
}

@Composable
fun AtomicStructureCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.50f
        drawRect(Brush.radialGradient(listOf(Color(0xFF1E1B4B), Color(0xFF090D16)), Offset(cx, cy), w * 0.65f))

        val maxR = minOf(w, h) * 0.40f
        val shells = listOf(0f, 60f, -60f)

        shells.forEachIndexed { idx, deg ->
            rotate(degrees = deg, pivot = Offset(cx, cy)) {
                drawOval(
                    color = Color(0xFF38BDF8).copy(alpha = 0.48f),
                    topLeft = Offset(cx - maxR, cy - maxR * 0.36f),
                    size = Size(maxR * 2f, maxR * 0.72f),
                    style = Stroke(width = 3f)
                )
                for (e in 0 until 2) {
                    val angle = time * (1.8f + idx * 0.35f) + e * PI.toFloat() + idx * 1.1f
                    val ex = cx + cos(angle) * maxR
                    val ey = cy + sin(angle) * (maxR * 0.36f)
                    drawCircle(Color(0xFF38BDF8).copy(alpha = 0.32f), 16f, Offset(ex, ey))
                    drawCircle(Color(0xFF7DD3FC), 8.5f, Offset(ex, ey))
                }
            }
        }

        val pulse = 1f + sin(time * 3f) * 0.05f
        drawCircle(Color(0xFFFB7185).copy(alpha = 0.25f), h * 0.14f * pulse, Offset(cx, cy))
        val cluster = listOf(
            Offset(-10f, -8f) to Color(0xFFEF4444),
            Offset(10f, -6f) to Color(0xFF94A3B8),
            Offset(-4f, 10f) to Color(0xFF94A3B8),
            Offset(11f, 8f) to Color(0xFFEF4444),
            Offset(0f, 0f) to Color(0xFFF87171)
        )
        cluster.forEach { (off, color) ->
            drawCircle(color, h * 0.044f, Offset(cx + off.x * pulse, cy + off.y * pulse))
        }

        drawCanvasLabel("Protons (+) & Neutrons", Offset(w * 0.27f, h * 0.89f), Color(0xFFFECACA), h * 0.043f, withPillBg = Color(0xFF7F1D1D).copy(0.85f))
        drawCanvasLabel("Electrons (−)", Offset(w * 0.76f, h * 0.89f), Color(0xFFBAE6FD), h * 0.043f, withPillBg = Color(0xFF0C4A6E).copy(0.85f))
    }
}
