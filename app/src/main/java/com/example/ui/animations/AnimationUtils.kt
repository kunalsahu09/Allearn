package com.example.ui.animations

import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.data.AppLanguage
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Stable
class AnimationTimelineState(val cycleDurationSeconds: Float) {
    var progress by mutableFloatStateOf(0f)
        private set
    var elapsedSeconds by mutableFloatStateOf(0f)
        private set

    fun advance(deltaSeconds: Float, speedMultiplier: Float) {
        val dt = (deltaSeconds * speedMultiplier).coerceAtLeast(0f)
        elapsedSeconds += dt
        val next = progress + dt / cycleDurationSeconds.coerceAtLeast(0.5f)
        progress = if (next >= 1f) next % 1f else next
    }

    fun seekTo(newProgress: Float) {
        val clamped = newProgress.coerceIn(0f, 1f)
        progress = clamped
        elapsedSeconds = clamped * cycleDurationSeconds
    }

    fun replay() {
        progress = 0f
        elapsedSeconds = 0f
    }
}

@Composable
fun rememberAnimationTimeline(
    isPlaying: Boolean,
    speedMultiplier: Float,
    cycleDurationSeconds: Float = 8f,
    resetKey: Any? = null
): AnimationTimelineState {
    val state = remember(cycleDurationSeconds) {
        AnimationTimelineState(cycleDurationSeconds = cycleDurationSeconds)
    }

    LaunchedEffect(resetKey) {
        if (resetKey != null) {
            state.seekTo(0f)
        }
    }

    LaunchedEffect(state, isPlaying, speedMultiplier) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val deltaSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    state.advance(deltaSec, speedMultiplier)
                }
                lastNanos = frameNanos
            }
        }
    }
    return state
}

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

fun clamp01(value: Float): Float = value.coerceIn(0f, 1f)

fun easeInOutCubic(t: Float): Float {
    val x = clamp01(t)
    return if (x < 0.5f) 4f * x * x * x else 1f - (-2f * x + 2f).let { it * it * it } / 2f
}

fun easeOutCubic(t: Float): Float {
    val inv = 1f - clamp01(t)
    return 1f - inv * inv * inv
}

fun cubicBezierPoint(p0: Offset, p1: Offset, p2: Offset, p3: Offset, t: Float): Offset {
    val u = 1f - t.coerceIn(0f, 1f)
    val tt = t * t
    val uu = u * u
    val uuu = uu * u
    val ttt = tt * t
    return Offset(
        x = uuu * p0.x + 3f * uu * t * p1.x + 3f * u * tt * p2.x + ttt * p3.x,
        y = uuu * p0.y + 3f * uu * t * p1.y + 3f * u * tt * p2.y + ttt * p3.y
    )
}

fun parseHexColor(hex: String, fallback: Color = Color(0xFF60A5FA)): Color {
    return try {
        val cleaned = hex.trim().removePrefix("#")
        when (cleaned.length) {
            6, 8 -> Color(android.graphics.Color.parseColor("#$cleaned"))
            else -> fallback
        }
    } catch (_: Exception) {
        fallback
    }
}

fun tr(language: AppLanguage, english: String, hindi: String): String =
    if (language == AppLanguage.HINDI) hindi else english

private val cachedLabelPaint = object : ThreadLocal<TextPaint>() {
    override fun initialValue(): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
}

private val cachedArrowPath = object : ThreadLocal<Path>() {
    override fun initialValue(): Path = Path()
}

private val cachedDashEffect: PathEffect by lazy {
    PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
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
    val p1x = (end.x - headLength * cos(angle - 0.50)).toFloat()
    val p1y = (end.y - headLength * sin(angle - 0.50)).toFloat()
    val p2x = (end.x - headLength * cos(angle + 0.50)).toFloat()
    val p2y = (end.y - headLength * sin(angle + 0.50)).toFloat()
    val path = cachedArrowPath.get() ?: Path().also { cachedArrowPath.set(it) }
    path.reset()
    path.moveTo(end.x, end.y)
    path.lineTo(p1x, p1y)
    path.lineTo(p2x, p2y)
    path.close()
    drawPath(path = path, color = color)
}

fun DrawScope.drawMeasurementBracket(
    startX: Float,
    endX: Float,
    y: Float,
    color: Color,
    tickHeight: Float = 14f,
    strokeWidth: Float = 3.5f,
    dashed: Boolean = false
) {
    if (endX <= startX + 2f) return
    drawLine(
        color = color,
        start = Offset(startX, y - tickHeight / 2f),
        end = Offset(startX, y + tickHeight / 2f),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(endX, y - tickHeight / 2f),
        end = Offset(endX, y + tickHeight / 2f),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    drawLine(
        color = color,
        start = Offset(startX, y),
        end = Offset(endX, y),
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round,
        pathEffect = if (dashed) cachedDashEffect else null
    )
    if (endX - startX > 36f) {
        drawVectorArrow(
            start = Offset(startX + (endX - startX) * 0.5f, y),
            end = Offset(startX + 2f, y),
            color = color,
            strokeWidth = strokeWidth * 0.8f,
            headLength = 12f
        )
        drawVectorArrow(
            start = Offset(startX + (endX - startX) * 0.5f, y),
            end = Offset(endX - 2f, y),
            color = color,
            strokeWidth = strokeWidth * 0.8f,
            headLength = 12f
        )
    }
}

/**
 * Draws a crisp Canvas label using a reusable thread-local TextPaint.
 * Automatically scales down slightly and uses Android TextUtils.ellipsize if [maxWidthPx]
 * is exceeded, which preserves Devanagari (Hindi) combining vowel marks safely.
 */
fun DrawScope.drawCanvasLabel(
    text: String,
    center: Offset,
    color: Color = Color.White,
    textSizePx: Float = 28f,
    bold: Boolean = true,
    align: Paint.Align = Paint.Align.CENTER,
    withPillBg: Color? = null,
    pillStroke: Color? = null,
    maxWidthPx: Float? = null,
    pillCornerRadius: Float = 14f,
    pillStrokeWidth: Float = 2.5f
) {
    if (text.isEmpty()) return
    val paint = cachedLabelPaint.get() ?: TextPaint(Paint.ANTI_ALIAS_FLAG).also { cachedLabelPaint.set(it) }
    paint.reset()
    paint.isAntiAlias = true
    paint.color = color.toArgb()
    paint.textSize = textSizePx.coerceAtLeast(10f)
    paint.textAlign = align
    paint.typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT

    var drawText = text
    var rawWidth = paint.measureText(drawText)
    if (maxWidthPx != null && maxWidthPx > 12f && rawWidth > maxWidthPx) {
        val ratio = (maxWidthPx / rawWidth).coerceAtLeast(0.70f)
        paint.textSize = (textSizePx * ratio).coerceAtLeast(10f)
        rawWidth = paint.measureText(drawText)
        if (rawWidth > maxWidthPx) {
            drawText = TextUtils.ellipsize(drawText, paint, maxWidthPx, TextUtils.TruncateAt.END).toString()
            rawWidth = paint.measureText(drawText)
        }
    }

    val effectiveSize = paint.textSize
    val metrics = paint.fontMetrics
    val textHeight = metrics.descent - metrics.ascent

    if (withPillBg != null) {
        val padH = effectiveSize * 0.52f
        val padV = effectiveSize * 0.28f
        val left = when (align) {
            Paint.Align.LEFT -> center.x - padH
            Paint.Align.RIGHT -> center.x - rawWidth - padH
            else -> center.x - rawWidth / 2f - padH
        }
        val top = center.y - textHeight / 2f - padV
        val rectSize = Size(rawWidth + padH * 2f, textHeight + padV * 2f)
        val radius = CornerRadius(pillCornerRadius, pillCornerRadius)
        drawRoundRect(
            color = withPillBg,
            topLeft = Offset(left, top),
            size = rectSize,
            cornerRadius = radius
        )
        if (pillStroke != null) {
            drawRoundRect(
                color = pillStroke,
                topLeft = Offset(left, top),
                size = rectSize,
                cornerRadius = radius,
                style = Stroke(width = pillStrokeWidth)
            )
        }
    }

    val baselineY = center.y - (metrics.ascent + metrics.descent) / 2f
    drawContext.canvas.nativeCanvas.drawText(drawText, center.x, baselineY, paint)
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
