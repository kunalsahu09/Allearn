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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.AppLanguage
import com.example.data.VisualNode
import com.example.data.VisualSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun HistoricalTimelineCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val nodes = spec.visualNodes.ifEmpty {
        listOf(
            VisualNode("1", tr(language, "Beginning", "शुरुआत"), tr(language, "Key event", "मुख्य घटना"), "1", "#F59E0B"),
            VisualNode("2", tr(language, "Turning Point", "मोड़"), tr(language, "Major shift", "बड़ा परिवर्तन"), "2", "#3B82F6"),
            VisualNode("3", tr(language, "Outcome", "परिणाम"), tr(language, "Historic impact", "ऐतिहासिक प्रभाव"), "3", "#10B981"),
            VisualNode("4", tr(language, "Legacy", "विरासत"), tr(language, "Modern meaning", "आधुनिक महत्व"), "4", "#8B5CF6")
        )
    }.take(5)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val lineY = h * 0.54f
        val startX = w * 0.11f
        val endX = w * 0.89f
        val count = nodes.size

        drawRect(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF0F172A))))

        val beamX = startX + (endX - startX) * clamp01(progress)
        drawLine(Color.White.copy(alpha = 0.22f), Offset(startX, lineY), Offset(endX, lineY), strokeWidth = 8f, cap = StrokeCap.Round)
        drawLine(
            brush = Brush.horizontalGradient(listOf(Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFF34D399))),
            start = Offset(startX, lineY),
            end = Offset(beamX, lineY),
            strokeWidth = 9f,
            cap = StrokeCap.Round
        )

        val focus = focusIndex.coerceAtLeast(0) % count
        val maxSlotW = (endX - startX) / count.coerceAtLeast(1) * 1.15f
        nodes.forEachIndexed { idx, node ->
            val t = if (count == 1) 0.5f else idx.toFloat() / (count - 1).toFloat()
            val x = startX + (endX - startX) * t
            val isFocus = idx == focus
            val nodeColor = parseHexColor(node.colorHex, Color(0xFFF59E0B))
            val pulse = if (isFocus) 1f + sin(elapsed * 4f) * 0.10f else 1f

            if (isFocus) {
                drawCircle(nodeColor.copy(alpha = 0.30f), h * 0.105f * pulse, Offset(x, lineY))
            }
            drawCircle(nodeColor, h * 0.050f * pulse, Offset(x, lineY))
            drawCircle(
                if (isFocus) Color(0xFFFDE047) else Color.White,
                h * 0.050f * pulse,
                Offset(x, lineY),
                style = Stroke(if (isFocus) 4f else 2.5f)
            )

            val above = idx % 2 == 0
            val badgeY = if (above) lineY - h * 0.22f else lineY + h * 0.21f
            drawLine(
                color = nodeColor.copy(alpha = 0.7f),
                start = Offset(x, lineY + (if (above) -h * 0.055f else h * 0.055f)),
                end = Offset(x, badgeY + (if (above) h * 0.055f else -h * 0.055f)),
                strokeWidth = 2.5f
            )
            // Safe Devanagari fitting via maxWidthPx instead of slicing characters!
            drawCanvasLabel(
                node.badge,
                Offset(x, badgeY),
                color = Color(0xFFFEF08A),
                textSizePx = h * 0.044f,
                withPillBg = if (isFocus) nodeColor.copy(0.95f) else Color(0xFF1E293B).copy(0.92f),
                pillStroke = if (isFocus) Color(0xFFFDE047) else nodeColor,
                maxWidthPx = maxSlotW * 0.90f
            )
            drawCanvasLabel(
                node.label,
                Offset(x, if (above) badgeY - h * 0.125f else badgeY + h * 0.125f),
                color = Color.White,
                textSizePx = h * 0.039f,
                bold = isFocus,
                maxWidthPx = maxSlotW * 1.15f
            )
        }
    }
}

/**
 * Economically accurate Demand & Supply graph showing how a shift in Demand (D₀ → D₁)
 * moves the market equilibrium price and quantity (P*, Q*).
 */
@Composable
fun SupplyDemandGraphCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 10f)) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val padL = w * 0.15f
        val padR = w * 0.10f
        val padT = h * 0.16f
        val padB = h * 0.21f
        val plotW = w - padL - padR
        val plotH = h - padT - padB
        val focus = focusIndex.coerceAtLeast(0) % 4

        drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))))
        drawSubtleGrid(Color.White.copy(alpha = 0.06f), 40f)

        // Axes
        drawVectorArrow(Offset(padL, h - padB), Offset(padL, padT - 12f), Color(0xFFE2E8F0), 5f, 15f)
        drawVectorArrow(Offset(padL, h - padB), Offset(w - padR + 12f, h - padB), Color(0xFFE2E8F0), 5f, 15f)
        drawCanvasLabel(tr(language, "Price (P)", "मूल्य (P)"), Offset(padL, padT - h * 0.075f), Color.White, h * 0.041f, maxWidthPx = w * 0.24f)
        drawCanvasLabel(tr(language, "Quantity (Q)", "मात्रा (Q)"), Offset(w - padR - w * 0.06f, h - padB + h * 0.115f), Color.White, h * 0.041f, maxWidthPx = w * 0.30f)

        // Original demand curve D₀ shown faintly for comparison
        val d0Start = Offset(padL + plotW * 0.12f, padT + plotH * 0.12f)
        val d0End = Offset(padL + plotW * 0.88f, padT + plotH * 0.88f)
        drawLine(Color(0xFFFB7185).copy(alpha = 0.28f), d0Start, d0End, strokeWidth = 4f, pathEffect = dash)
        drawCanvasLabel("D₀", d0End + Offset(-w * 0.01f, -h * 0.055f), Color(0xFFFECDD3).copy(alpha = 0.65f), h * 0.036f)

        // Animated demand shift Δ along x-axis (linear intersection math)
        val shiftFrac = sin(progress * 2f * PI.toFloat()) * 0.10f
        val shiftPx = plotW * shiftFrac
        val dStart = Offset(d0Start.x + shiftPx, d0Start.y)
        val dEnd = Offset(d0End.x + shiftPx, d0End.y)
        drawLine(Color(0xFFFB7185), dStart, dEnd, strokeWidth = if (focus == 0) 9.5f else 7.5f, cap = StrokeCap.Round)
        drawCanvasLabel(
            tr(language, "Demand (D)", "माँग (D)"),
            dStart + Offset(w * 0.05f, -h * 0.025f),
            Color(0xFFFECDD3),
            h * 0.039f,
            withPillBg = Color(0xFF881337).copy(0.88f),
            pillStroke = if (focus == 0) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.25f
        )

        // Fixed Supply curve S
        val sStart = Offset(padL + plotW * 0.12f, padT + plotH * 0.88f)
        val sEnd = Offset(padL + plotW * 0.88f, padT + plotH * 0.12f)
        drawLine(Color(0xFF34D399), sStart, sEnd, strokeWidth = if (focus == 1) 9.5f else 7.5f, cap = StrokeCap.Round)
        drawCanvasLabel(
            tr(language, "Supply (S)", "आपूर्ति (S)"),
            sEnd + Offset(-w * 0.05f, -h * 0.025f),
            Color(0xFFD1FAE5),
            h * 0.039f,
            withPillBg = Color(0xFF064E3B).copy(0.88f),
            pillStroke = if (focus == 1) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.25f
        )

        // Exact intersection of symmetric linear D and S:
        // Normalized coords: x_eq = 0.5 + shiftFrac / 2, y_eq = 0.5 - shiftFrac / 2 (since P rises when D rises!)
        val eqX = padL + plotW * (0.5f + shiftFrac * 0.5f)
        val eqY = padT + plotH * (0.5f - shiftFrac * 0.5f)
        drawLine(Color(0xFFFDE047).copy(0.75f), Offset(padL, eqY), Offset(eqX, eqY), 3f, pathEffect = dash)
        drawLine(Color(0xFFFDE047).copy(0.75f), Offset(eqX, h - padB), Offset(eqX, eqY), 3f, pathEffect = dash)
        drawCanvasLabel("P*", Offset(padL - w * 0.055f, eqY), Color(0xFFFEF08A), h * 0.038f)
        drawCanvasLabel("Q*", Offset(eqX, h - padB + h * 0.052f), Color(0xFFFEF08A), h * 0.038f)

        val pulse = 1f + sin(elapsed * 4f) * 0.14f
        drawCircle(Color(0xFFFDE047).copy(alpha = if (focus >= 2) 0.40f else 0.26f), h * 0.068f * pulse, Offset(eqX, eqY))
        drawCircle(Color(0xFFFACC15), h * 0.032f, Offset(eqX, eqY))
        drawCanvasLabel(
            tr(language, "Equilibrium (E)", "संतुलन (E)"),
            Offset(eqX, eqY - h * 0.11f),
            Color(0xFFFEF08A),
            h * 0.040f,
            withPillBg = Color(0xFF713F12).copy(0.92f),
            pillStroke = if (focus >= 2) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.30f
        )

        val shiftNote = when {
            shiftFrac > 0.02f -> tr(language, "Higher Demand → Price (P*) & Qty (Q*) Rise ↑", "माँग बढ़ी → मूल्य (P*) व मात्रा (Q*) बढ़ी ↑")
            shiftFrac < -0.02f -> tr(language, "Lower Demand → Price (P*) & Qty (Q*) Fall ↓", "माँग घटी → मूल्य (P*) व मात्रा (Q*) घटी ↓")
            else -> tr(language, "Market Balanced at Equilibrium (E)", "बाज़ार संतुलन बिंदु (E) पर स्थिर है")
        }
        drawCanvasLabel(
            shiftNote,
            Offset(w * 0.5f, h * 0.945f),
            Color(0xFFBAE6FD),
            h * 0.036f,
            bold = false,
            maxWidthPx = w * 0.92f
        )
    }
}

@Composable
fun DynamicFlowDiagramCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val nodes = spec.visualNodes.ifEmpty {
        listOf(
            VisualNode("1", tr(language, "Core Concept", "मुख्य विचार"), tr(language, "Main idea", "बुनियादी अर्थ"), "1", "#3B82F6"),
            VisualNode("2", tr(language, "Process", "प्रक्रिया"), tr(language, "How it works", "यह कैसे होता है"), "2", "#8B5CF6"),
            VisualNode("3", tr(language, "Example", "उदाहरण"), tr(language, "Real-world case", "वास्तविक उपयोग"), "3", "#F59E0B"),
            VisualNode("4", tr(language, "Result", "परिणाम"), tr(language, "Key takeaway", "मुख्य निष्कर्ष"), "4", "#10B981")
        )
    }.take(6)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val count = nodes.size
        drawRect(Brush.radialGradient(listOf(Color(0xFF1E293B), Color(0xFF0B1120)), Offset(w / 2f, h / 2f), w * 0.72f))
        drawSubtleGrid(Color(0xFF60A5FA).copy(alpha = 0.07f), 38f)

        val positions = if (spec.cycleMode && count >= 3) {
            val rx = w * 0.31f
            val ry = h * 0.29f
            List(count) { i ->
                val angle = -PI / 2.0 + (2.0 * PI * i / count)
                Offset(w * 0.5f + cos(angle).toFloat() * rx, h * 0.49f + sin(angle).toFloat() * ry)
            }
        } else {
            val cols = minOf(count, 3)
            List(count) { i ->
                val row = i / cols
                val totalRows = (count + cols - 1) / cols
                val colInRow = i % cols
                val rowCount = if (row == totalRows - 1) count - row * cols else cols
                val xFrac = if (rowCount == 1) 0.5f else 0.19f + (colInRow.toFloat() / (rowCount - 1)) * 0.62f
                val yFrac = if (totalRows == 1) 0.50f else 0.28f + row * 0.42f
                Offset(w * xFrac, h * yFrac)
            }
        }

        val cardW = w * (if (count <= 3) 0.27f else 0.25f)
        val cardH = h * 0.23f
        val edgeCount = if (spec.cycleMode && count >= 3) count else count - 1
        for (i in 0 until edgeCount) {
            val a = positions[i]
            val b = positions[(i + 1) % count]
            val dx = b.x - a.x
            val dy = b.y - a.y
            val dist = hypot(dx, dy).coerceAtLeast(1f)
            val padEdge = minOf(cardW, cardH) * 0.48f
            val start = Offset(a.x + dx / dist * padEdge, a.y + dy / dist * padEdge)
            val end = Offset(b.x - dx / dist * padEdge, b.y - dy / dist * padEdge)

            drawVectorArrow(
                start = start,
                end = end,
                color = Color(0xFF94A3B8).copy(alpha = 0.62f),
                strokeWidth = 4.5f,
                headLength = 14f
            )
            val p = (progress * 1.4f + i * 0.22f) % 1f
            val px = a.x + dx * p
            val py = a.y + dy * p
            drawCircle(Color(0xFF38BDF8), 7f, Offset(px, py))
            drawCircle(Color.White, 3.2f, Offset(px, py))
        }

        val focus = focusIndex.coerceAtLeast(0) % count
        nodes.forEachIndexed { idx, node ->
            val center = positions[idx]
            val isFocus = idx == focus
            val accent = parseHexColor(node.colorHex, Color(0xFF3B82F6))
            val pulse = if (isFocus) 1.05f + sin(elapsed * 4f) * 0.025f else 1f
            val rw = cardW * pulse
            val rh = cardH * pulse

            if (isFocus) {
                drawRoundRect(
                    color = accent.copy(alpha = 0.30f),
                    topLeft = Offset(center.x - rw / 2f - 7f, center.y - rh / 2f - 7f),
                    size = Size(rw + 14f, rh + 14f),
                    cornerRadius = CornerRadius(24f, 24f)
                )
            }
            drawRoundRect(
                color = Color(0xFF151C32).copy(alpha = 0.96f),
                topLeft = Offset(center.x - rw / 2f, center.y - rh / 2f),
                size = Size(rw, rh),
                cornerRadius = CornerRadius(18f, 18f)
            )
            drawRoundRect(
                color = if (isFocus) Color(0xFFFDE047) else accent,
                topLeft = Offset(center.x - rw / 2f, center.y - rh / 2f),
                size = Size(rw, rh),
                cornerRadius = CornerRadius(18f, 18f),
                style = Stroke(width = if (isFocus) 4.5f else 2.5f)
            )

            val badgeCenter = Offset(center.x - rw * 0.35f, center.y - rh * 0.37f)
            drawCircle(accent, h * 0.043f, badgeCenter)
            drawCanvasLabel(node.badge, badgeCenter, Color.White, h * 0.032f, maxWidthPx = h * 0.075f)

            // Safe Devanagari text fitting (never slices combining vowel marks!)
            drawCanvasLabel(
                node.label,
                Offset(center.x, center.y + rh * 0.03f),
                Color.White,
                h * 0.040f,
                bold = true,
                maxWidthPx = rw * 0.88f
            )
            if (node.subtitle.isNotBlank()) {
                drawCanvasLabel(
                    node.subtitle,
                    Offset(center.x, center.y + rh * 0.28f),
                    Color(0xFFCBD5E1),
                    h * 0.031f,
                    bold = false,
                    maxWidthPx = rw * 0.88f
                )
            }
        }

        drawCanvasLabel(
            spec.visualRelationLabel,
            Offset(w * 0.5f, h * 0.925f),
            Color(0xFFBAE6FD),
            h * 0.038f,
            maxWidthPx = w * 0.92f
        )
    }
}
