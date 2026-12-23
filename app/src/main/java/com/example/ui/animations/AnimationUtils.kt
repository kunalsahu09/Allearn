package com.example.ui.animations

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun rememberAnimationClock(isPlaying: Boolean, speedMultiplier: Float): Float {
    var elapsedSeconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isPlaying, speedMultiplier) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    elapsedSeconds += deltaSec * speedMultiplier
                }
                lastNanos = frameNanos
            }
        }
    }
    return elapsedSeconds
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF60A5FA)): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        when (cleaned.length) {
            6 -> Color(android.graphics.Color.parseColor("#$cleaned"))
            8 -> Color(android.graphics.Color.parseColor("#$cleaned"))
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

fun DrawScope.drawVectorArrow(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float = 8f,
    headLength: Float = 22f
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val p1 = Offset(
        x = (end.x - headLength * cos(angle - 0.52)).toFloat(),
        y = (end.y - headLength * sin(angle - 0.52)).toFloat()
    )
    val p2 = Offset(
        x = (end.x - headLength * cos(angle + 0.52)).toFloat(),
        y = (end.y - headLength * sin(angle + 0.52)).toFloat()
    )
    val path = Path().apply {
        moveTo(end.x, end.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
    }
    drawPath(path = path, color = color)
}

fun DrawScope.drawCanvasLabel(
    text: String,
    center: Offset,
    color: Color = Color.White,
    textSizePx: Float = 28f,
    bold: Boolean = true,
    align: Paint.Align = Paint.Align.CENTER,
    withPillBg: Color? = null,
    pillStroke: Color? = null
) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color.toArgb()
        textSize = textSizePx
        textAlign = align
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }
    val textWidth = paint.measureText(text)
    val metrics = paint.fontMetrics
    val textHeight = metrics.descent - metrics.ascent
    if (withPillBg != null) {
        val padH = textSizePx * 0.55f
        val padV = textSizePx * 0.30f
        val left = when (align) {
            Paint.Align.LEFT -> center.x - padH
            Paint.Align.RIGHT -> center.x - textWidth - padH
            else -> center.x - textWidth / 2f - padH
        }
        val top = center.y - textHeight / 2f - padV
        drawRoundRect(
            color = withPillBg,
            topLeft = Offset(left, top),
            size = Size(textWidth + padH * 2f, textHeight + padV * 2f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        if (pillStroke != null) {
            drawRoundRect(
                color = pillStroke,
                topLeft = Offset(left, top),
                size = Size(textWidth + padH * 2f, textHeight + padV * 2f),
                cornerRadius = CornerRadius(14f, 14f),
                style = Stroke(width = 2.5f)
            )
        }
    }
    val baselineY = center.y - (metrics.ascent + metrics.descent) / 2f
    drawContext.canvas.nativeCanvas.drawText(text, center.x, baselineY, paint)
}

fun DrawScope.drawSubtleGrid(lineColor: Color, stepDp: Float = 44f) {
    var x = 0f
    while (x < size.width) {
        drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
        x += stepDp
    }
    var y = 0f
    while (y < size.height) {
        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        y += stepDp
    }
}
