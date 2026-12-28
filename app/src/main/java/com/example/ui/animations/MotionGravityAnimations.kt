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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.data.AppLanguage
import com.example.data.VisualSpec
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Scientifically accurate uniform-motion animation demonstrating Distance = Speed × Time.
 * A car travels smoothly from Point A (0 m) to Point B (100 m) at constant speed v = 10 m/s
 * over t = 10.0 s, with physically linked wheel rotation, expanding measurement bracket,
 * live distance/speed/time readouts, and focus highlighting synchronized to the lesson step.
 */
@Composable
fun DistanceMotionCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val carBodyPath = remember { Path() }
    val carWindowPath = remember { Path() }
    val hillPath = remember { Path() }
    val dashedLane = remember { PathEffect.dashPathEffect(floatArrayOf(24f, 18f), 0f) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Motion timeline: 0.00..0.88 drives from A to B; 0.88..1.00 pauses at B so readings sink in.
        val motionT = clamp01(progress / 0.88f)
        val totalDistanceM = 100f
        val speedMs = 10f
        val totalTimeS = totalDistanceM / speedMs // 10.0 s
        val currentTimeS = motionT * totalTimeS
        val currentDistanceM = speedMs * currentTimeS

        val focus = if (spec.visualNodes.isNotEmpty()) {
            focusIndex.coerceAtLeast(0) % 4
        } else {
            focusIndex.coerceIn(0, 3)
        }

        val roadTopY = h * 0.56f
        val roadHeight = h * 0.16f
        val roadBottomY = roadTopY + roadHeight
        val startX = w * 0.12f
        val endX = w * 0.88f
        val trackSpan = endX - startX
        val carCenterX = startX + trackSpan * motionT

        // Sky & distant sunlit gradient
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0C4A6E), Color(0xFF0369A1), Color(0xFFBAE6FD))
            ),
            size = Size(w, roadTopY)
        )

        // Soft sun glow top-right
        val sunCenter = Offset(w * 0.86f, h * 0.24f)
        drawCircle(Color(0xFFFEF08A).copy(alpha = 0.22f), h * 0.14f, sunCenter)
        drawCircle(Color(0xFFFDE047).copy(alpha = 0.85f), h * 0.055f, sunCenter)

        // Gentle rolling hills
        hillPath.reset()
        hillPath.moveTo(0f, roadTopY)
        hillPath.cubicTo(w * 0.20f, h * 0.34f, w * 0.38f, h * 0.42f, w * 0.56f, roadTopY)
        hillPath.cubicTo(w * 0.72f, h * 0.38f, w * 0.86f, h * 0.35f, w, roadTopY)
        hillPath.close()
        drawPath(hillPath, Color(0xFF15803D).copy(alpha = 0.55f))

        // Ground strip below road
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B))),
            topLeft = Offset(0f, roadBottomY),
            size = Size(w, h - roadBottomY)
        )

        // Roadside grass shoulder
        drawRect(
            color = Color(0xFF16A34A),
            topLeft = Offset(0f, roadTopY - h * 0.025f),
            size = Size(w, h * 0.028f)
        )

        // Decorative background trees spaced away from Point A & B flags
        val treeXs = listOf(0.27f, 0.47f, 0.68f)
        treeXs.forEach { fx ->
            val tx = w * fx
            val base = roadTopY - h * 0.02f
            drawRect(Color(0xFF78350F), Offset(tx - w * 0.008f, base - h * 0.07f), Size(w * 0.016f, h * 0.07f))
            drawCircle(Color(0xFF15803D), h * 0.048f, Offset(tx, base - h * 0.095f))
            drawCircle(Color(0xFF22C55E).copy(alpha = 0.75f), h * 0.032f, Offset(tx - h * 0.012f, base - h * 0.11f))
        }

        // Asphalt road
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF334155), Color(0xFF1E293B))),
            topLeft = Offset(0f, roadTopY),
            size = Size(w, roadHeight)
        )
        drawLine(Color(0xFFE2E8F0).copy(alpha = 0.75f), Offset(0f, roadTopY + 3f), Offset(w, roadTopY + 3f), strokeWidth = 3f)
        drawLine(Color(0xFFE2E8F0).copy(alpha = 0.75f), Offset(0f, roadBottomY - 3f), Offset(w, roadBottomY - 3f), strokeWidth = 3f)
        drawLine(
            color = Color(0xFFFACC15).copy(alpha = 0.8f),
            start = Offset(0f, roadTopY + roadHeight * 0.5f),
            end = Offset(w, roadTopY + roadHeight * 0.5f),
            strokeWidth = 4f,
            pathEffect = dashedLane
        )

        // Subtle traveled highlight strip along road
        drawRect(
            color = Color(0xFF38BDF8).copy(alpha = 0.16f),
            topLeft = Offset(startX, roadTopY + 4f),
            size = Size((carCenterX - startX).coerceAtLeast(0f), roadHeight - 8f)
        )

        // Distance tick marks along lower edge of road (0, 25, 50, 75, 100 m)
        for (i in 0..4) {
            val frac = i / 4f
            val tx = startX + trackSpan * frac
            val meters = i * 25
            drawLine(
                color = Color(0xFF94A3B8),
                start = Offset(tx, roadBottomY),
                end = Offset(tx, roadBottomY + h * 0.025f),
                strokeWidth = 3f
            )
            drawCanvasLabel(
                text = "${meters}m",
                center = Offset(tx, roadBottomY + h * 0.052f),
                color = if (currentDistanceM >= meters - 0.5f) Color(0xFF7DD3FC) else Color(0xFF94A3B8),
                textSizePx = h * 0.033f,
                bold = currentDistanceM >= meters - 0.5f
            )
        }

        // Point A & Point B flags/markers
        val flagPulse = 1f + sin(elapsed * 4f) * 0.08f
        val highlightAB = focus == 0

        fun drawPointPin(x: Float, label: String, color: Color, isHighlighted: Boolean) {
            val poleBottom = roadTopY - h * 0.01f
            val poleTop = roadTopY - h * 0.21f
            if (isHighlighted) {
                drawCircle(color.copy(alpha = 0.28f), h * 0.095f * flagPulse, Offset(x, poleTop + h * 0.04f))
            }
            drawLine(Color(0xFFE2E8F0), Offset(x, poleBottom), Offset(x, poleTop), strokeWidth = 5f, cap = StrokeCap.Round)
            val flagW = w * 0.045f
            val flagH = h * 0.055f
            val flag = Path().apply {
                moveTo(x, poleTop)
                lineTo(x + flagW, poleTop + flagH * 0.45f)
                lineTo(x, poleTop + flagH)
                close()
            }
            drawPath(flag, color)
            drawCircle(color, h * 0.018f, Offset(x, poleBottom + h * 0.01f))
            drawCanvasLabel(
                text = label,
                center = Offset(x, poleTop - h * 0.045f),
                color = Color.White,
                textSizePx = h * 0.040f,
                withPillBg = color.copy(alpha = 0.92f),
                pillStroke = if (isHighlighted) Color(0xFFFDE047) else Color.White.copy(alpha = 0.4f),
                pillStrokeWidth = if (isHighlighted) 3.5f else 2f,
                maxWidthPx = w * 0.22f
            )
        }

        drawPointPin(startX, tr(language, "Point A (0 m)", "बिंदु A (0 m)"), Color(0xFF10B981), highlightAB)
        drawPointPin(endX, tr(language, "Point B (100 m)", "बिंदु B (100 m)"), Color(0xFFF43F5E), highlightAB)

        // Car drawn accurately centered above the road surface
        val carW = w * 0.135f
        val carH = h * 0.105f
        val wheelR = h * 0.032f
        val wheelBaseY = roadTopY + roadHeight * 0.56f
        val carBottomY = wheelBaseY - wheelR * 0.45f
        val carLeft = carCenterX - carW / 2f

        // Soft highlight halo when car / speed is focused
        if (focus == 1) {
            drawOval(
                color = Color(0xFFFDE047).copy(alpha = 0.24f),
                topLeft = Offset(carLeft - 14f, carBottomY - carH - 18f),
                size = Size(carW + 28f, carH + wheelR + 30f)
            )
        }

        // Ground shadow under car
        drawOval(
            color = Color.Black.copy(alpha = 0.42f),
            topLeft = Offset(carLeft + 4f, wheelBaseY + wheelR * 0.55f),
            size = Size(carW - 8f, wheelR * 0.65f)
        )

        // Car body silhouette
        carBodyPath.reset()
        carBodyPath.moveTo(carLeft, carBottomY)
        carBodyPath.lineTo(carLeft, carBottomY - carH * 0.52f)
        carBodyPath.lineTo(carLeft + carW * 0.20f, carBottomY - carH * 0.56f)
        carBodyPath.lineTo(carLeft + carW * 0.34f, carBottomY - carH)
        carBodyPath.lineTo(carLeft + carW * 0.68f, carBottomY - carH)
        carBodyPath.lineTo(carLeft + carW * 0.84f, carBottomY - carH * 0.55f)
        carBodyPath.lineTo(carLeft + carW, carBottomY - carH * 0.48f)
        carBodyPath.lineTo(carLeft + carW, carBottomY)
        carBodyPath.close()
        drawPath(
            path = carBodyPath,
            brush = Brush.verticalGradient(listOf(Color(0xFFEF4444), Color(0xFFB91C1C)))
        )
        drawPath(carBodyPath, Color(0xFFFECACA), style = Stroke(width = 2.5f))

        // Cabin windows
        carWindowPath.reset()
        carWindowPath.moveTo(carLeft + carW * 0.25f, carBottomY - carH * 0.56f)
        carWindowPath.lineTo(carLeft + carW * 0.36f, carBottomY - carH * 0.89f)
        carWindowPath.lineTo(carLeft + carW * 0.66f, carBottomY - carH * 0.89f)
        carWindowPath.lineTo(carLeft + carW * 0.78f, carBottomY - carH * 0.56f)
        carWindowPath.close()
        drawPath(carWindowPath, Color(0xFFBAE6FD))
        drawLine(
            color = Color(0xFF334155),
            start = Offset(carLeft + carW * 0.51f, carBottomY - carH * 0.89f),
            end = Offset(carLeft + carW * 0.51f, carBottomY - carH * 0.56f),
            strokeWidth = 3f
        )

        // Headlight glow & taillight
        if (motionT < 0.99f) {
            drawOval(
                color = Color(0xFFFEF08A).copy(alpha = 0.28f),
                topLeft = Offset(carLeft + carW - 2f, carBottomY - carH * 0.46f),
                size = Size(carW * 0.36f, carH * 0.30f)
            )
        }
        drawCircle(Color(0xFFFEF08A), wheelR * 0.28f, Offset(carLeft + carW - 4f, carBottomY - carH * 0.32f))
        drawCircle(Color(0xFFFF6B6B), wheelR * 0.24f, Offset(carLeft + 4f, carBottomY - carH * 0.34f))

        // Physically rotating wheels: θ = distancePx / wheelRadius
        val traveledPx = trackSpan * motionT
        val wheelDeg = ((traveledPx / wheelR.coerceAtLeast(1f)) * (180f / PI.toFloat()))
        val rearWheel = Offset(carLeft + carW * 0.24f, wheelBaseY)
        val frontWheel = Offset(carLeft + carW * 0.76f, wheelBaseY)
        listOf(rearWheel, frontWheel).forEach { wc ->
            drawCircle(Color(0xFF0F172A), wheelR, wc)
            drawCircle(Color(0xFFCBD5E1), wheelR * 0.62f, wc)
            rotate(degrees = wheelDeg, pivot = wc) {
                drawLine(Color(0xFF334155), wc + Offset(-wheelR * 0.5f, 0f), wc + Offset(wheelR * 0.5f, 0f), strokeWidth = 3f)
                drawLine(Color(0xFF334155), wc + Offset(0f, -wheelR * 0.5f), wc + Offset(0f, wheelR * 0.5f), strokeWidth = 3f)
            }
            drawCircle(Color(0xFF1E293B), wheelR * 0.18f, wc)
        }

        // Speed vector arrow above car
        if (motionT < 0.99f) {
            val arrowLen = w * 0.085f
            val arrowY = carBottomY - carH - h * 0.032f
            drawVectorArrow(
                start = Offset(carCenterX - arrowLen * 0.45f, arrowY),
                end = Offset(carCenterX + arrowLen * 0.55f, arrowY),
                color = if (focus == 1) Color(0xFFFDE047) else Color(0xFF38BDF8),
                strokeWidth = if (focus == 1) 7f else 5.5f,
                headLength = 15f
            )
            drawCanvasLabel(
                text = tr(language, "v = 10 m/s", "चाल = 10 m/s"),
                center = Offset(carCenterX, arrowY - h * 0.044f),
                color = Color(0xFFFEF9C3),
                textSizePx = h * 0.036f,
                withPillBg = Color(0xFF0F172A).copy(alpha = 0.85f),
                pillStroke = if (focus == 1) Color(0xFFFDE047) else Color(0xFF38BDF8),
                maxWidthPx = w * 0.24f
            )
        }

        // Expanding distance measurement bracket below road
        val bracketY = roadBottomY + h * 0.115f
        val distHighlighted = focus == 2
        // Subtle total reference line (0 -> 100 m)
        drawMeasurementBracket(
            startX = startX,
            endX = endX,
            y = bracketY,
            color = Color(0xFF475569).copy(alpha = 0.65f),
            tickHeight = 14f,
            strokeWidth = 2.5f,
            dashed = true
        )
        // Active traveled distance bracket (A -> Car)
        if (carCenterX > startX + 4f) {
            drawMeasurementBracket(
                startX = startX,
                endX = carCenterX,
                y = bracketY,
                color = if (distHighlighted) Color(0xFFFDE047) else Color(0xFF38BDF8),
                tickHeight = if (distHighlighted) 20f else 15f,
                strokeWidth = if (distHighlighted) 5f else 4f,
                dashed = false
            )
        }

        val distKmStr = String.format(Locale.US, "%.2f km", currentDistanceM / 1000f)
        val distLabel = if (distHighlighted || motionT >= 0.85f) {
            tr(
                language,
                "Distance = ${currentDistanceM.toInt()} m ($distKmStr)",
                "दूरी = ${currentDistanceM.toInt()} m ($distKmStr)"
            )
        } else {
            tr(language, "Distance = ${currentDistanceM.toInt()} m", "दूरी = ${currentDistanceM.toInt()} m")
        }
        drawCanvasLabel(
            text = distLabel,
            center = Offset(w * 0.5f, bracketY + h * 0.068f),
            color = if (distHighlighted) Color(0xFFFEF08A) else Color(0xFFE0F2FE),
            textSizePx = h * 0.042f,
            withPillBg = Color(0xFF0C4A6E).copy(alpha = 0.90f),
            pillStroke = if (distHighlighted) Color(0xFFFDE047) else Color(0xFF38BDF8),
            maxWidthPx = w * 0.72f
        )

        // Top HUD: Live telemetry & Formula bar
        val hudY = h * 0.10f
        val timeText = String.format(Locale.US, "%.1f s", currentTimeS)
        drawCanvasLabel(
            text = tr(language, "Time: $timeText", "समय: $timeText"),
            center = Offset(w * 0.17f, hudY),
            color = Color(0xFFE0F2FE),
            textSizePx = h * 0.040f,
            withPillBg = Color(0xFF0F172A).copy(alpha = 0.82f),
            pillStroke = Color(0xFF38BDF8),
            maxWidthPx = w * 0.28f
        )
        drawCanvasLabel(
            text = tr(
                language,
                "d = v × t  (10 × ${String.format(Locale.US, "%.1f", currentTimeS)} = ${currentDistanceM.toInt()} m)",
                "दूरी = चाल × समय  (10 × ${String.format(Locale.US, "%.1f", currentTimeS)} = ${currentDistanceM.toInt()} m)"
            ),
            center = Offset(w * 0.58f, hudY),
            color = if (focus == 3) Color(0xFFFEF08A) else Color.White,
            textSizePx = h * 0.040f,
            withPillBg = if (focus == 3) Color(0xFF713F12).copy(alpha = 0.92f) else Color(0xFF0F172A).copy(alpha = 0.85f),
            pillStroke = if (focus == 3) Color(0xFFFDE047) else Color(0xFF818CF8),
            pillStrokeWidth = if (focus == 3) 3.5f else 2f,
            maxWidthPx = w * 0.62f
        )

        // Bottom caption
        val formulaFooter = tr(
            language,
            "Constant Speed: Distance increases evenly every second",
            "एकसमान चाल: हर सेकंड तय की गई दूरी बराबर बढ़ती है"
        )
        drawCanvasLabel(
            text = formulaFooter,
            center = Offset(w * 0.5f, h * 0.945f),
            color = Color(0xFFCBD5E1),
            textSizePx = h * 0.036f,
            bold = false,
            maxWidthPx = w * 0.90f
        )
    }
}

/**
 * Scientifically accurate free-fall animation under Earth's gravity (g = 9.8 m/s²).
 * Object falls from h₀ = 19.6 m, taking exactly t = √(2h/g) = 2.0 s to hit the ground.
 * Equal-time strobe ghosts (0.4 s, 0.8 s, 1.2 s, 1.6 s) visually demonstrate acceleration.
 */
@Composable
fun GravityFreeFallCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val g = 9.8f
    val h0 = 19.6f // exact height so t_fall = sqrt(2 * 19.6 / 9.8) = 2.0 s
    val tFallTotal = sqrt(2f * h0 / g) // 2.0f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        val focus = if (spec.visualNodes.isNotEmpty()) {
            focusIndex.coerceAtLeast(0) % 4
        } else {
            focusIndex.coerceIn(0, 3)
        }

        val groundY = h * 0.80f
        val dropTopY = h * 0.18f
        val dropSpanPx = groundY - dropTopY
        val objRadius = h * 0.044f
        val dropX = w * 0.44f
        val rulerX = w * 0.23f

        // Background sky to earth
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF38BDF8).copy(alpha = 0.7f))
            ),
            size = Size(w, groundY)
        )
        drawSubtleGrid(Color.White.copy(alpha = 0.05f), 42f)

        // Earth / ground surface
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF15803D), Color(0xFF3F2B1A), Color(0xFF1C1917))),
            topLeft = Offset(0f, groundY),
            size = Size(w, h - groundY)
        )
        drawLine(Color(0xFF4ADE80), Offset(0f, groundY), Offset(w, groundY), strokeWidth = 5f)

        // Support platform at release height h₀
        drawLine(
            color = Color(0xFF94A3B8),
            start = Offset(rulerX, dropTopY),
            end = Offset(dropX + objRadius * 1.4f, dropTopY),
            strokeWidth = 5f,
            cap = StrokeCap.Round
        )

        // Vertical height ruler (0 m to 20 m)
        drawLine(
            color = Color(0xFFE2E8F0),
            start = Offset(rulerX, dropTopY),
            end = Offset(rulerX, groundY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        val marks = listOf(0, 5, 10, 15, 20)
        marks.forEach { m ->
            val fracFromBottom = (m / h0).coerceIn(0f, 1f)
            val my = groundY - dropSpanPx * fracFromBottom
            drawLine(Color(0xFFE2E8F0), Offset(rulerX - 10f, my), Offset(rulerX + 10f, my), strokeWidth = 3f)
            drawCanvasLabel(
                text = "${m}m",
                center = Offset(rulerX - w * 0.065f, my),
                color = Color(0xFFBAE6FD),
                textSizePx = h * 0.036f,
                maxWidthPx = w * 0.12f
            )
        }

        // Fall phase: 0.00..0.72 true free-fall; 0.72..0.90 small damped bounce; 0.90..1.0 rest
        val fallFrac = clamp01(progress / 0.72f)
        val tPhys = fallFrac * tFallTotal
        val sFallen = 0.5f * g * tPhys * tPhys
        val currentHeightM = (h0 - sFallen).coerceAtLeast(0f)
        val currentVelMs = g * tPhys

        val ballY = when {
            progress <= 0.72f -> {
                dropTopY + (sFallen / h0) * (dropSpanPx - objRadius)
            }
            progress <= 0.90f -> {
                val bt = (progress - 0.72f) / 0.18f
                val bounceHeight = dropSpanPx * 0.14f * abs(sin(bt * PI)).toFloat() * (1f - bt * 0.4f)
                groundY - objRadius - bounceHeight
            }
            else -> groundY - objRadius
        }

        // Equal-time strobe trail proving acceleration (widening spacing!)
        val strobeTimes = listOf(0.4f, 0.8f, 1.2f, 1.6f)
        strobeTimes.forEach { st ->
            if (tPhys >= st || progress > 0.72f) {
                val stS = 0.5f * g * st * st
                val sy = dropTopY + (stS / h0) * (dropSpanPx - objRadius)
                drawCircle(
                    color = if (focus == 2) Color(0xFFFDE047).copy(alpha = 0.42f) else Color(0xFF7DD3FC).copy(alpha = 0.25f),
                    radius = objRadius * 0.72f,
                    center = Offset(dropX, sy),
                    style = Stroke(width = 2.5f)
                )
                drawCanvasLabel(
                    text = "${String.format(Locale.US, "%.1f", st)}s",
                    center = Offset(dropX - objRadius * 2.15f, sy),
                    color = if (focus == 2) Color(0xFFFEF08A) else Color(0xFFCBD5E1),
                    textSizePx = h * 0.031f,
                    maxWidthPx = w * 0.14f
                )
            }
        }

        // Downward gravitational force vector arrow F = mg
        val arrowLen = h * (0.11f + fallFrac * 0.08f)
        val arrowEndY = (ballY + objRadius + arrowLen).coerceAtMost(groundY - 4f)
        if (ballY + objRadius + 10f < groundY) {
            drawVectorArrow(
                start = Offset(dropX, ballY + objRadius + 4f),
                end = Offset(dropX, arrowEndY),
                color = if (focus == 1) Color(0xFFFDE047) else Color(0xFFFB7185),
                strokeWidth = if (focus == 1) 9f else 7f,
                headLength = 18f
            )
            drawCanvasLabel(
                text = tr(language, "Gravity (F = mg)", "गुरुत्वाकर्षण बल (F = mg)"),
                center = Offset(dropX + w * 0.21f, (ballY + objRadius + arrowEndY) * 0.5f),
                color = Color(0xFFFFE4E6),
                textSizePx = h * 0.038f,
                withPillBg = Color(0xFF881337).copy(alpha = 0.90f),
                pillStroke = if (focus == 1) Color(0xFFFDE047) else Color(0xFFFB7185),
                maxWidthPx = w * 0.36f
            )
        }

        // Impact ring when hitting ground
        if (progress in 0.72f..0.90f) {
            val ip = (progress - 0.72f) / 0.18f
            drawOval(
                color = Color(0xFFFDE047).copy(alpha = (1f - ip) * 0.8f),
                topLeft = Offset(dropX - objRadius * (1f + ip * 2.2f), groundY - 8f),
                size = Size(objRadius * 2f * (1f + ip * 2.2f), 16f),
                style = Stroke(width = 4f)
            )
        }

        // Falling object (apple-styled mass sphere with highlight)
        if (focus == 0 && progress < 0.15f) {
            val p = 1f + sin(elapsed * 4f) * 0.1f
            drawCircle(Color(0xFFFDE047).copy(alpha = 0.30f), objRadius * 1.65f * p, Offset(dropX, ballY))
        }
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFFCA5A5), Color(0xFFDC2626), Color(0xFF7F1D1D)),
                center = Offset(dropX - objRadius * 0.3f, ballY - objRadius * 0.3f),
                radius = objRadius * 1.4f
            ),
            radius = objRadius,
            center = Offset(dropX, ballY)
        )
        drawCircle(Color(0xFFFEE2E2).copy(alpha = 0.8f), objRadius, Offset(dropX, ballY), style = Stroke(2.5f))
        // Small leaf on top so it evokes the classic gravity apple
        drawLine(
            Color(0xFF78350F),
            Offset(dropX, ballY - objRadius),
            Offset(dropX + objRadius * 0.18f, ballY - objRadius * 1.38f),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )
        drawOval(
            Color(0xFF22C55E),
            topLeft = Offset(dropX + objRadius * 0.12f, ballY - objRadius * 1.44f),
            size = Size(objRadius * 0.48f, objRadius * 0.28f)
        )

        // Right-side physics telemetry panel
        val panelX = w * 0.77f
        val panelW = w * 0.35f
        val panelTop = h * 0.18f
        val panelH = h * 0.44f
        drawRoundRect(
            color = Color(0xFF0F172A).copy(alpha = 0.82f),
            topLeft = Offset(panelX - panelW / 2f, panelTop),
            size = Size(panelW, panelH),
            cornerRadius = CornerRadius(18f, 18f)
        )
        drawRoundRect(
            color = if (focus == 3) Color(0xFFFDE047) else Color(0xFF38BDF8).copy(alpha = 0.65f),
            topLeft = Offset(panelX - panelW / 2f, panelTop),
            size = Size(panelW, panelH),
            cornerRadius = CornerRadius(18f, 18f),
            style = Stroke(width = if (focus == 3) 3.5f else 2f)
        )

        drawCanvasLabel(
            text = tr(language, "g = 9.8 m/s² ↓", "g = 9.8 m/s² ↓"),
            center = Offset(panelX, panelTop + panelH * 0.16f),
            color = Color(0xFFFEF08A),
            textSizePx = h * 0.042f,
            maxWidthPx = panelW * 0.90f
        )
        drawCanvasLabel(
            text = tr(
                language,
                "Height: ${String.format(Locale.US, "%.1f", currentHeightM)} m",
                "ऊँचाई: ${String.format(Locale.US, "%.1f", currentHeightM)} m"
            ),
            center = Offset(panelX, panelTop + panelH * 0.38f),
            color = Color(0xFFBAE6FD),
            textSizePx = h * 0.039f,
            maxWidthPx = panelW * 0.90f
        )
        drawCanvasLabel(
            text = tr(
                language,
                "Time: ${String.format(Locale.US, "%.2f", tPhys)} s",
                "समय: ${String.format(Locale.US, "%.2f", tPhys)} s"
            ),
            center = Offset(panelX, panelTop + panelH * 0.57f),
            color = Color.White,
            textSizePx = h * 0.039f,
            maxWidthPx = panelW * 0.90f
        )
        drawCanvasLabel(
            text = tr(
                language,
                "Speed: ${String.format(Locale.US, "%.1f", currentVelMs)} m/s",
                "वेग: ${String.format(Locale.US, "%.1f", currentVelMs)} m/s"
            ),
            center = Offset(panelX, panelTop + panelH * 0.76f),
            color = Color(0xFF6EE7B7),
            textSizePx = h * 0.039f,
            maxWidthPx = panelW * 0.90f
        )

        // Top formula badge
        drawCanvasLabel(
            text = tr(language, "Free Fall: s = ½gt²   •   v = g·t", "मुक्त पतन: s = ½gt²   •   v = g·t"),
            center = Offset(w * 0.5f, h * 0.09f),
            color = Color(0xFFFEF08A),
            textSizePx = h * 0.043f,
            withPillBg = Color(0xFF1E293B).copy(alpha = 0.90f),
            pillStroke = if (focus == 3) Color(0xFFFDE047) else Color(0xFF38BDF8),
            maxWidthPx = w * 0.88f
        )

        // Bottom explanation caption
        val footer = tr(
            language,
            "Earth pulls objects down so speed increases by 9.8 m/s every second",
            "पृथ्वी वस्तु को नीचे खींचती है; हर सेकंड वेग 9.8 m/s बढ़ता है"
        )
        drawCanvasLabel(
            text = footer,
            center = Offset(w * 0.5f, h * 0.91f),
            color = Color(0xFFE2E8F0),
            textSizePx = h * 0.036f,
            bold = false,
            maxWidthPx = w * 0.92f
        )
    }
}
