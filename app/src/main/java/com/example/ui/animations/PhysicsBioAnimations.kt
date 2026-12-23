package com.example.ui.animations

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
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
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NewtonActionReactionCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pushCycle = (sin(time * 2.1f) * 0.5f + 0.5f)
        val groundY = h * 0.78f

        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0F172A), Color(0xFF1E293B))
            )
        )
        drawSubtleGrid(Color.White.copy(alpha = 0.05f), 42f)

        drawLine(
            color = Color(0xFF475569),
            start = Offset(0f, groundY),
            end = Offset(w, groundY),
            strokeWidth = 6f
        )

        val wallX = w * 0.72f
        val wallWidth = w * 0.14f
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF64748B), Color(0xFF334155))),
            topLeft = Offset(wallX, h * 0.16f),
            size = Size(wallWidth, groundY - h * 0.16f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        var by = h * 0.23f
        while (by < groundY - 12f) {
            drawLine(
                Color(0xFF1E293B).copy(alpha = 0.65f),
                Offset(wallX, by),
                Offset(wallX + wallWidth, by),
                strokeWidth = 3f
            )
            by += h * 0.09f
        }
        drawCanvasLabel(
            "Wall",
            Offset(wallX + wallWidth / 2f, h * 0.22f),
            Color(0xFFE2E8F0),
            textSizePx = h * 0.055f
        )

        val lean = pushCycle * w * 0.04f
        val hipX = w * 0.34f - pushCycle * w * 0.03f
        val hipY = groundY - h * 0.21f
        val shoulderX = hipX + w * 0.06f + lean
        val shoulderY = hipY - h * 0.20f
        val headCenter = Offset(shoulderX + w * 0.015f, shoulderY - h * 0.085f)
        val handContactX = wallX - 2f
        val handContactY = shoulderY + h * 0.02f

        val legColor = Color(0xFF93C5FD)
        drawLine(legColor, Offset(hipX, hipY), Offset(hipX - w * 0.07f, groundY - 4f), 11f, StrokeCap.Round)
        drawLine(legColor, Offset(hipX, hipY), Offset(hipX + w * 0.05f, groundY - 4f), 11f, StrokeCap.Round)
        drawLine(Color(0xFF38BDF8), Offset(hipX, hipY), Offset(shoulderX, shoulderY), 15f, StrokeCap.Round)
        drawLine(Color(0xFFFDE68A), Offset(shoulderX, shoulderY + 4f), Offset(handContactX, handContactY), 10f, StrokeCap.Round)
        drawCircle(Color(0xFFFCD34D), radius = h * 0.062f, center = headCenter)
        drawCircle(Color(0xFFF59E0B), radius = h * 0.062f, center = headCenter, style = Stroke(3f))

        val pulseR = (h * 0.03f) + pushCycle * (h * 0.14f)
        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = (1f - pushCycle) * 0.65f),
            radius = pulseR,
            center = Offset(wallX, handContactY),
            style = Stroke(width = 4f)
        )

        val actionLen = w * (0.10f + pushCycle * 0.11f)
        drawVectorArrow(
            start = Offset(wallX - actionLen - 16f, h * 0.34f),
            end = Offset(wallX - 10f, h * 0.34f),
            color = Color(0xFFFB7185),
            strokeWidth = 9f,
            headLength = 22f
        )
        drawCanvasLabel(
            "Action +F",
            Offset(wallX - actionLen * 0.55f - 12f, h * 0.25f),
            color = Color(0xFFFFE4E6),
            textSizePx = h * 0.052f,
            withPillBg = Color(0xFF881337).copy(alpha = 0.88f),
            pillStroke = Color(0xFFFB7185)
        )

        val reactionLen = w * (0.10f + pushCycle * 0.11f)
        drawVectorArrow(
            start = Offset(wallX - 10f, h * 0.60f),
            end = Offset(wallX - reactionLen - 16f, h * 0.60f),
            color = Color(0xFF34D399),
            strokeWidth = 9f,
            headLength = 22f
        )
        drawCanvasLabel(
            "Reaction −F",
            Offset(wallX - reactionLen * 0.55f - 12f, h * 0.69f),
            color = Color(0xFFD1FAE5),
            textSizePx = h * 0.052f,
            withPillBg = Color(0xFF064E3B).copy(alpha = 0.88f),
            pillStroke = Color(0xFF34D399)
        )

        drawCanvasLabel(
            "F₁₂ = −F₂₁  (Equal & Opposite)",
            Offset(w * 0.33f, h * 0.10f),
            color = Color(0xFFFEF08A),
            textSizePx = h * 0.050f,
            withPillBg = Color(0xFF1E293B).copy(alpha = 0.9f),
            pillStroke = Color(0xFFFACC15)
        )

        val nodeCaption = spec.visualNodes.getOrNull(focusIndex % spec.visualNodes.size.coerceAtLeast(1))?.label
            ?: "Every action has an equal and opposite reaction"
        drawCanvasLabel(
            nodeCaption,
            Offset(w * 0.5f, h * 0.89f),
            color = Color(0xFFE0F2FE),
            textSizePx = h * 0.048f
        )
    }
}

@Composable
fun HumanHeartCanvas(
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

        drawRect(Brush.radialGradient(listOf(Color(0xFF3B0E24), Color(0xFF0F172A)), Offset(cx, cy), w * 0.7f))

        val beatCycle = (time * 1.15f) % 1f
        val lub = sin((beatCycle * 4f).coerceIn(0f, 1f) * PI).toFloat()
        val dub = sin((((beatCycle - 0.22f) * 4.5f)).coerceIn(0f, 1f) * PI).toFloat() * 0.6f
        val beatScale = 1f + (lub + dub) * 0.065f

        val boxW = w * 0.42f * beatScale
        val boxH = h * 0.56f * beatScale
        val left = cx - boxW / 2f
        val top = cy - boxH / 2f

        val venaPath = Path().apply {
            moveTo(cx - boxW * 0.30f, top + 20f)
            lineTo(cx - boxW * 0.30f, h * 0.07f)
        }
        drawPath(venaPath, Color(0xFF3B82F6), style = Stroke(width = 24f, cap = StrokeCap.Round))

        val aortaPath = Path().apply {
            moveTo(cx + boxW * 0.14f, top + 20f)
            cubicTo(cx + boxW * 0.14f, h * 0.02f, cx + boxW * 0.52f, h * 0.04f, cx + boxW * 0.48f, h * 0.26f)
        }
        drawPath(aortaPath, Color(0xFFEF4444), style = Stroke(width = 24f, cap = StrokeCap.Round))

        drawRoundRect(
            color = Color(0xFF2563EB).copy(alpha = if (focusIndex == 0) 0.96f else 0.78f),
            topLeft = Offset(left, top + 6f),
            size = Size(boxW * 0.48f, boxH * 0.44f),
            cornerRadius = CornerRadius(48f, 48f)
        )
        drawRoundRect(
            color = Color(0xFF1D4ED8).copy(alpha = if (focusIndex == 1) 0.96f else 0.78f),
            topLeft = Offset(left + 6f, top + boxH * 0.46f),
            size = Size(boxW * 0.44f, boxH * 0.52f),
            cornerRadius = CornerRadius(52f, 52f)
        )
        drawRoundRect(
            color = Color(0xFFDC2626).copy(alpha = if (focusIndex == 2) 0.96f else 0.78f),
            topLeft = Offset(cx + 4f, top + 6f),
            size = Size(boxW * 0.48f, boxH * 0.44f),
            cornerRadius = CornerRadius(48f, 48f)
        )
        drawRoundRect(
            color = Color(0xFFB91C1C).copy(alpha = if (focusIndex == 3) 0.96f else 0.78f),
            topLeft = Offset(cx + 2f, top + boxH * 0.46f),
            size = Size(boxW * 0.44f, boxH * 0.52f),
            cornerRadius = CornerRadius(52f, 52f)
        )

        drawRoundRect(
            color = Color(0xFFFCA5A5).copy(alpha = 0.65f),
            topLeft = Offset(left - 2f, top + 4f),
            size = Size(boxW + 4f, boxH - 2f),
            cornerRadius = CornerRadius(56f, 56f),
            style = Stroke(width = 4f)
        )

        for (i in 0 until 6) {
            val p = ((time * 0.55f + i / 6f) % 1f)
            val bx = cx - boxW * 0.28f
            val by = h * 0.08f + p * (h * 0.62f)
            drawCircle(Color(0xFF93C5FD), radius = 6.5f, center = Offset(bx, by))
            val rx = cx + boxW * 0.24f
            val ry = (h * 0.72f) - p * (h * 0.62f)
            drawCircle(Color(0xFFFECACA), radius = 6.5f, center = Offset(rx, ry))
        }

        drawCanvasLabel("Right Atrium", Offset(left - w * 0.14f, top + boxH * 0.26f), Color(0xFFBFDBFE), h * 0.044f, withPillBg = Color(0xFF1E3A8A).copy(0.8f))
        drawCanvasLabel("Right Ventricle", Offset(left - w * 0.14f, top + boxH * 0.70f), Color(0xFFBFDBFE), h * 0.044f, withPillBg = Color(0xFF1E3A8A).copy(0.8f))
        drawCanvasLabel("Left Atrium", Offset(cx + boxW * 0.5f + w * 0.14f, top + boxH * 0.26f), Color(0xFFFECACA), h * 0.044f, withPillBg = Color(0xFF7F1D1D).copy(0.8f))
        drawCanvasLabel("Left Ventricle", Offset(cx + boxW * 0.5f + w * 0.14f, top + boxH * 0.70f), Color(0xFFFECACA), h * 0.044f, withPillBg = Color(0xFF7F1D1D).copy(0.8f))

        drawCircle(Color(0xFF60A5FA), 8f, Offset(w * 0.21f, h * 0.90f))
        drawCanvasLabel("Deoxygenated (CO₂)", Offset(w * 0.36f, h * 0.90f), Color(0xFFBFDBFE), h * 0.042f, bold = false)
        drawCircle(Color(0xFFF87171), 8f, Offset(w * 0.60f, h * 0.90f))
        drawCanvasLabel("Oxygenated (O₂)", Offset(w * 0.74f, h * 0.90f), Color(0xFFFECACA), h * 0.042f, bold = false)
    }
}

@Composable
fun PhotosynthesisCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFF0C4A6E), Color(0xFF065F46), Color(0xFF3F2B1A))
            )
        )

        val sunCenter = Offset(w * 0.16f, h * 0.20f)
        val sunPulse = 1f + sin(time * 2.5f) * 0.08f
        drawCircle(Color(0xFFFDE047).copy(alpha = 0.22f), h * 0.19f * sunPulse, sunCenter)
        drawCircle(Color(0xFFFACC15), h * 0.10f, sunCenter)
        for (i in 0 until 8) {
            val angle = time * 0.5f + i * (PI / 4).toFloat()
            val p1 = Offset(sunCenter.x + cos(angle) * h * 0.12f, sunCenter.y + sin(angle) * h * 0.12f)
            val p2 = Offset(sunCenter.x + cos(angle) * h * 0.17f, sunCenter.y + sin(angle) * h * 0.17f)
            drawLine(Color(0xFFFDE047), p1, p2, strokeWidth = 5f, cap = StrokeCap.Round)
        }

        val stemX = w * 0.5f
        drawLine(Color(0xFF22C55E), Offset(stemX, h * 0.85f), Offset(stemX, h * 0.42f), 14f, StrokeCap.Round)
        drawLine(Color(0xFFD6D3D1), Offset(stemX, h * 0.84f), Offset(stemX - w * 0.10f, h * 0.94f), 6f, StrokeCap.Round)
        drawLine(Color(0xFFD6D3D1), Offset(stemX, h * 0.84f), Offset(stemX + w * 0.10f, h * 0.94f), 6f, StrokeCap.Round)

        val leafPath = Path().apply {
            moveTo(stemX, h * 0.62f)
            cubicTo(w * 0.28f, h * 0.50f, w * 0.34f, h * 0.24f, w * 0.56f, h * 0.26f)
            cubicTo(w * 0.72f, h * 0.28f, w * 0.74f, h * 0.56f, stemX, h * 0.62f)
            close()
        }
        drawPath(leafPath, Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF059669))))
        drawPath(leafPath, Color(0xFFA7F3D0), style = Stroke(4f))

        for (i in 0 until 4) {
            val p = ((time * 0.7f + i * 0.25f) % 1f)
            val x = sunCenter.x + (w * 0.42f - sunCenter.x) * p
            val y = sunCenter.y + (h * 0.38f - sunCenter.y) * p
            drawCircle(Color(0xFFFEF08A), 7f, Offset(x, y))
        }

        for (i in 0 until 4) {
            val p = ((time * 0.6f + i * 0.25f) % 1f)
            val y = h * 0.86f - p * (h * 0.36f)
            drawCircle(Color(0xFF38BDF8), 7f, Offset(stemX + sin(time * 4f + i) * 6f, y))
        }

        val co2P = (time * 0.5f) % 1f
        drawVectorArrow(
            Offset(w * 0.12f + co2P * 20f, h * 0.54f),
            Offset(w * 0.31f + co2P * 10f, h * 0.48f),
            Color(0xFFCBD5E1),
            6f
        )
        drawCanvasLabel("CO₂ Gas", Offset(w * 0.16f, h * 0.61f), Color(0xFFE2E8F0), h * 0.05f, withPillBg = Color(0xFF334155).copy(0.85f))

        val o2P = (time * 0.55f) % 1f
        drawVectorArrow(
            Offset(w * 0.68f, h * 0.38f),
            Offset(w * 0.85f + o2P * 16f, h * 0.25f - o2P * 12f),
            Color(0xFF67E8F9),
            6f
        )
        drawCanvasLabel("O₂ Oxygen", Offset(w * 0.82f, h * 0.18f), Color(0xFFCFFAFE), h * 0.05f, withPillBg = Color(0xFF0E7490).copy(0.85f))

        drawCanvasLabel(
            "Chlorophyll • Glucose (C₆H₁₂O₆)",
            Offset(w * 0.52f, h * 0.43f),
            Color(0xFFFEF9C3),
            h * 0.041f,
            withPillBg = Color(0xFF064E3B).copy(0.85f)
        )

        drawCanvasLabel(
            "6CO₂ + 6H₂O + Sunlight → C₆H₁₂O₆ + 6O₂",
            Offset(w * 0.5f, h * 0.91f),
            Color.White,
            h * 0.042f,
            withPillBg = Color(0xFF0F172A).copy(0.82f)
        )
    }
}

@Composable
fun DigestiveSystemCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF172554), Color(0xFF0F172A))))

        val points = listOf(
            Offset(w * 0.22f, h * 0.22f),
            Offset(w * 0.28f, h * 0.42f),
            Offset(w * 0.46f, h * 0.50f),
            Offset(w * 0.62f, h * 0.65f),
            Offset(w * 0.80f, h * 0.52f)
        )
        val labels = listOf("Mouth", "Esophagus", "Stomach", "Small Int.", "Large Int.")
        val colors = listOf(
            Color(0xFFF59E0B),
            Color(0xFF38BDF8),
            Color(0xFFFB7185),
            Color(0xFF34D399),
            Color(0xFFA78BFA)
        )

        val tubePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 0 until points.lastIndex) {
                val p1 = points[i]
                val p2 = points[i + 1]
                val midX = (p1.x + p2.x) / 2f
                cubicTo(midX, p1.y, midX, p2.y, p2.x, p2.y)
            }
        }
        drawPath(tubePath, Color(0xFF475569), style = Stroke(width = 30f, cap = StrokeCap.Round))
        drawPath(tubePath, Color(0xFF94A3B8).copy(alpha = 0.55f), style = Stroke(width = 18f, cap = StrokeCap.Round))

        points.forEachIndexed { idx, pt ->
            val isActive = idx == (focusIndex % points.size)
            if (isActive) {
                drawCircle(colors[idx].copy(alpha = 0.28f), h * 0.11f, pt)
            }
            drawCircle(colors[idx], if (isActive) h * 0.068f else h * 0.055f, pt)
            drawCircle(Color.White, if (isActive) h * 0.068f else h * 0.055f, pt, style = Stroke(3f))
            val labelY = if (idx % 2 == 0) pt.y - h * 0.13f else pt.y + h * 0.14f
            drawCanvasLabel(
                labels[idx],
                Offset(pt.x, labelY),
                Color.White,
                h * 0.046f,
                withPillBg = colors[idx].copy(alpha = 0.85f)
            )
        }

        val progress = (time * 0.28f) % 1f
        val segCount = points.lastIndex
        val scaled = progress * segCount
        val segIndex = scaled.toInt().coerceIn(0, segCount - 1)
        val localT = scaled - segIndex
        val a = points[segIndex]
        val b = points[segIndex + 1]
        val bolus = Offset(a.x + (b.x - a.x) * localT, a.y + (b.y - a.y) * localT)

        rotate(degrees = time * 120f, pivot = bolus) {
            drawCircle(Color(0xFFFDE047), h * 0.036f, bolus)
            drawCircle(Color(0xFFB45309), h * 0.016f, bolus + Offset(5f, -4f))
        }

        drawCanvasLabel(
            "Food Journey: Digestion & Nutrient Absorption",
            Offset(w * 0.5f, h * 0.90f),
            Color(0xFFFEF08A),
            h * 0.044f
        )
    }
}
