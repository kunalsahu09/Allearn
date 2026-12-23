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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.VisualNode
import com.example.data.VisualSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HistoricalTimelineCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    val nodes = spec.visualNodes.ifEmpty {
        listOf(
            VisualNode("1", "Beginning", "Key event", "1", "#F59E0B"),
            VisualNode("2", "Turning Point", "Major shift", "2", "#3B82F6"),
            VisualNode("3", "Outcome", "Historic impact", "3", "#10B981"),
            VisualNode("4", "Legacy", "Modern meaning", "4", "#8B5CF6")
        )
    }.take(5)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val lineY = h * 0.56f
        val startX = w * 0.11f
        val endX = w * 0.89f
        val count = nodes.size

        drawRect(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF0F172A))))

        val scanProgress = (time * 0.25f) % 1f
        val beamX = startX + (endX - startX) * scanProgress

        drawLine(Color.White.copy(alpha = 0.22f), Offset(startX, lineY), Offset(endX, lineY), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFF34D399))),
            start = Offset(startX, lineY),
            end = Offset(beamX, lineY),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )

        nodes.forEachIndexed { idx, node ->
            val t = if (count == 1) 0.5f else idx.toFloat() / (count - 1).toFloat()
            val x = startX + (endX - startX) * t
            val isFocus = idx == (focusIndex % count)
            val nodeColor = parseHexColor(node.colorHex, Color(0xFFF59E0B))
            val pulse = if (isFocus) 1f + sin(time * 4f) * 0.12f else 1f

            if (isFocus) {
                drawCircle(nodeColor.copy(alpha = 0.30f), h * 0.11f * pulse, Offset(x, lineY))
            }
            drawCircle(nodeColor, h * 0.052f * pulse, Offset(x, lineY))
            drawCircle(Color.White, h * 0.052f * pulse, Offset(x, lineY), style = Stroke(3f))

            val above = idx % 2 == 0
            val badgeY = if (above) lineY - h * 0.23f else lineY + h * 0.21f
            drawLine(
                color = nodeColor.copy(alpha = 0.7f),
                start = Offset(x, lineY + (if (above) -h * 0.06f else h * 0.06f)),
                end = Offset(x, badgeY + (if (above) h * 0.06f else -h * 0.06f)),
                strokeWidth = 2.5f
            )
            drawCanvasLabel(
                node.badge.take(10),
                Offset(x, badgeY),
                color = Color(0xFFFEF08A),
                textSizePx = h * 0.050f,
                withPillBg = if (isFocus) nodeColor.copy(0.95f) else Color(0xFF1E293B).copy(0.9f),
                pillStroke = nodeColor
            )
            val shortLabel = node.label.take(14)
            drawCanvasLabel(
                shortLabel,
                Offset(x, if (above) badgeY - h * 0.12f else badgeY + h * 0.12f),
                color = Color.White,
                textSizePx = h * 0.042f,
                bold = isFocus
            )
        }
    }
}

@Composable
fun SupplyDemandGraphCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val padL = w * 0.14f
        val padR = w * 0.10f
        val padT = h * 0.16f
        val padB = h * 0.20f

        drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
        drawSubtleGrid(Color.White.copy(alpha = 0.06f), 40f)

        drawVectorArrow(Offset(padL, h - padB), Offset(padL, padT - 12f), Color(0xFFE2E8F0), 5f, 16f)
        drawVectorArrow(Offset(padL, h - padB), Offset(w - padR + 12f, h - padB), Color(0xFFE2E8F0), 5f, 16f)
        drawCanvasLabel("Price (P)", Offset(padL, padT - h * 0.08f), Color.White, h * 0.045f)
        drawCanvasLabel("Quantity (Q)", Offset(w - padR - w * 0.05f, h - padB + h * 0.10f), Color.White, h * 0.045f)

        val shift = sin(time * 1.4f) * (w * 0.055f)
        val plotW = w - padL - padR
        val plotH = h - padT - padB

        val dStart = Offset(padL + plotW * 0.10f + shift, padT + plotH * 0.12f)
        val dEnd = Offset(padL + plotW * 0.90f + shift, padT + plotH * 0.88f)
        drawLine(Color(0xFFFB7185), dStart, dEnd, strokeWidth = 8f, cap = StrokeCap.Round)
        drawCanvasLabel("Demand (D)", dEnd + Offset(-w * 0.04f, -h * 0.09f), Color(0xFFFECDD3), h * 0.045f, withPillBg = Color(0xFF881337).copy(0.85f))

        val sStart = Offset(padL + plotW * 0.10f, padT + plotH * 0.88f)
        val sEnd = Offset(padL + plotW * 0.90f, padT + plotH * 0.12f)
        drawLine(Color(0xFF34D399), sStart, sEnd, strokeWidth = 8f, cap = StrokeCap.Round)
        drawCanvasLabel("Supply (S)", sEnd + Offset(-w * 0.05f, h * 0.09f), Color(0xFFD1FAE5), h * 0.045f, withPillBg = Color(0xFF064E3B).copy(0.85f))

        val eqX = (padL + plotW * 0.5f) + shift * 0.5f
        val eqY = (padT + plotH * 0.5f) - shift * 0.5f * (plotH / plotW)
        val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
        drawLine(Color(0xFFFDE047).copy(0.7f), Offset(padL, eqY), Offset(eqX, eqY), 3.5f, pathEffect = dash)
        drawLine(Color(0xFFFDE047).copy(0.7f), Offset(eqX, h - padB), Offset(eqX, eqY), 3.5f, pathEffect = dash)

        val pulse = 1f + sin(time * 4f) * 0.18f
        drawCircle(Color(0xFFFDE047).copy(0.32f), h * 0.075f * pulse, Offset(eqX, eqY))
        drawCircle(Color(0xFFFACC15), h * 0.036f, Offset(eqX, eqY))
        drawCanvasLabel("Equilibrium (E)", Offset(eqX, eqY - h * 0.11f), Color(0xFFFEF08A), h * 0.044f, withPillBg = Color(0xFF713F12).copy(0.92f))
    }
}

@Composable
fun DynamicFlowDiagramCanvas(
    time: Float,
    spec: VisualSpec,
    focusIndex: Int,
    modifier: Modifier = Modifier
) {
    val nodes = spec.visualNodes.ifEmpty {
        listOf(
            VisualNode("1", "Core Concept", "Main idea", "1", "#3B82F6"),
            VisualNode("2", "Process", "How it works", "2", "#8B5CF6"),
            VisualNode("3", "Example", "Real-world case", "3", "#F59E0B"),
            VisualNode("4", "Result", "Key takeaway", "4", "#10B981")
        )
    }.take(6)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val count = nodes.size
        drawRect(Brush.radialGradient(listOf(Color(0xFF1E293B), Color(0xFF0B1120)), Offset(w / 2f, h / 2f), w * 0.72f))
        drawSubtleGrid(Color(0xFF60A5FA).copy(alpha = 0.07f), 38f)

        val positions = if (spec.cycleMode && count >= 3) {
            val rx = w * 0.32f
            val ry = h * 0.30f
            List(count) { i ->
                val angle = -PI / 2.0 + (2.0 * PI * i / count)
                Offset(w * 0.5f + cos(angle).toFloat() * rx, h * 0.50f + sin(angle).toFloat() * ry)
            }
        } else {
            val cols = minOf(count, 3)
            List(count) { i ->
                val row = i / cols
                val totalRows = (count + cols - 1) / cols
                val colInRow = i % cols
                val rowCount = if (row == totalRows - 1) count - row * cols else cols
                val xFrac = if (rowCount == 1) 0.5f else 0.19f + (colInRow.toFloat() / (rowCount - 1)) * 0.62f
                val yFrac = if (totalRows == 1) 0.52f else 0.30f + row * 0.42f
                Offset(w * xFrac, h * yFrac)
            }
        }

        val edgeCount = if (spec.cycleMode && count >= 3) count else count - 1
        for (i in 0 until edgeCount) {
            val a = positions[i]
            val b = positions[(i + 1) % count]
            drawLine(
                color = Color(0xFF94A3B8).copy(alpha = 0.45f),
                start = a,
                end = b,
                strokeWidth = 5f,
                cap = StrokeCap.Round
            )
            val p = (time * 0.55f + i * 0.22f) % 1f
            val px = a.x + (b.x - a.x) * p
            val py = a.y + (b.y - a.y) * p
            drawCircle(Color(0xFF38BDF8), 7.5f, Offset(px, py))
            drawCircle(Color.White, 3.5f, Offset(px, py))
        }

        val cardW = w * (if (count <= 3) 0.26f else 0.24f)
        val cardH = h * 0.22f
        nodes.forEachIndexed { idx, node ->
            val center = positions[idx]
            val isFocus = idx == (focusIndex % count)
            val accent = parseHexColor(node.colorHex, Color(0xFF3B82F6))
            val pulse = if (isFocus) 1.05f + sin(time * 4f) * 0.03f else 1f
            val rw = cardW * pulse
            val rh = cardH * pulse

            if (isFocus) {
                drawRoundRect(
                    color = accent.copy(alpha = 0.28f),
                    topLeft = Offset(center.x - rw / 2f - 6f, center.y - rh / 2f - 6f),
                    size = Size(rw + 12f, rh + 12f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
            }
            drawRoundRect(
                color = Color(0xFF151C32).copy(alpha = 0.95f),
                topLeft = Offset(center.x - rw / 2f, center.y - rh / 2f),
                size = Size(rw, rh),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(center.x - rw / 2f, center.y - rh / 2f),
                size = Size(rw, rh),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = if (isFocus) 5f else 2.5f)
            )

            val badgeCenter = Offset(center.x - rw * 0.34f, center.y - rh * 0.38f)
            drawCircle(accent, h * 0.044f, badgeCenter)
            drawCanvasLabel(node.badge.take(4), badgeCenter, Color.White, h * 0.036f)

            drawCanvasLabel(
                node.label.take(15),
                Offset(center.x, center.y + rh * 0.04f),
                Color.White,
                h * 0.042f,
                bold = true
            )
            if (node.subtitle.isNotBlank()) {
                drawCanvasLabel(
                    node.subtitle.take(18),
                    Offset(center.x, center.y + rh * 0.28f),
                    Color(0xFFCBD5E1),
                    h * 0.032f,
                    bold = false
                )
            }
        }

        drawCanvasLabel(
            spec.visualRelationLabel.take(38),
            Offset(w * 0.5f, h * 0.93f),
            Color(0xFFBAE6FD),
            h * 0.040f
        )
    }
}
