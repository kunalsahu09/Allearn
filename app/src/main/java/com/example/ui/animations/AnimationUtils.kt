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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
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

/**
 * Draws a polished 3D-inspired studio backdrop with a soft overhead spotlight
 * and a receding perspective floor grid — optimized for smooth 60fps on 6GB RAM phones.
 */
fun DrawScope.draw3dStudioBackdrop(
    topColor: Color = Color(0xFF0A1426),
    horizonColor: Color = Color(0xFF10243E),
    floorColor: Color = Color(0xFF071120),
    spotlightColor: Color = Color(0xFF38BDF8),
    horizonFraction: Float = 0.72f
) {
    val w = size.width
    val h = size.height
    val horizonY = h * horizonFraction

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, horizonColor),
            startY = 0f,
            endY = horizonY
        ),
        size = Size(w, horizonY)
    )
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(lerp(horizonColor, floorColor, 0.45f), floorColor),
            startY = horizonY,
            endY = h
        ),
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )
    // Overhead soft volumetric spotlight
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(spotlightColor.copy(alpha = 0.22f), Color.Transparent),
            center = Offset(w * 0.50f, horizonY * 0.46f),
            radius = w * 0.62f
        ),
        radius = w * 0.62f,
        center = Offset(w * 0.50f, horizonY * 0.46f)
    )
    // Horizon seam glow
    drawLine(
        color = spotlightColor.copy(alpha = 0.26f),
        start = Offset(0f, horizonY),
        end = Offset(w, horizonY),
        strokeWidth = 2f
    )
    // Perspective receding floor grid lines
    val gridColor = spotlightColor.copy(alpha = 0.12f)
    val vanishX = w * 0.5f
    val vanishY = horizonY - h * 0.08f
    for (i in -5..5) {
        val bottomX = w * 0.5f + i * w * 0.18f
        drawLine(
            color = gridColor,
            start = Offset(vanishX + i * w * 0.055f, horizonY),
            end = Offset(bottomX, h),
            strokeWidth = 1.2f
        )
    }
    var row = 0.20f
    while (row < 0.98f) {
        val y = horizonY + (h - horizonY) * (row * row)
        drawLine(gridColor.copy(alpha = 0.10f * row), Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        row += 0.22f
    }
}

/**
 * Draws a soft elliptical contact shadow under a 3D-styled object.
 */
fun DrawScope.draw3dBoxShadow(
    center: Offset,
    width: Float,
    height: Float,
    alpha: Float = 0.42f
) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = alpha), Color.Transparent),
            center = center,
            radius = (width * 0.52f).coerceAtLeast(1f)
        ),
        topLeft = Offset(center.x - width / 2f, center.y - height / 2f),
        size = Size(width, height)
    )
}

/**
 * Draws a shaded 3D-like sphere with radial lighting, specular highlight, and optional glow halo.
 */
fun DrawScope.draw3dSphere(
    center: Offset,
    radius: Float,
    baseColor: Color,
    glowColor: Color? = null,
    drawShadowOffsetY: Float = 0f
) {
    if (radius <= 0.5f) return
    if (drawShadowOffsetY > 0f) {
        draw3dBoxShadow(
            center = Offset(center.x, center.y + drawShadowOffsetY),
            width = radius * 2.1f,
            height = radius * 0.65f,
            alpha = 0.36f
        )
    }
    if (glowColor != null) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glowColor.copy(alpha = 0.42f), Color.Transparent),
                center = center,
                radius = radius * 1.9f
            ),
            radius = radius * 1.9f,
            center = center
        )
    }
    val highlight = lerp(baseColor, Color.White, 0.72f)
    val shadow = lerp(baseColor, Color(0xFF020617), 0.62f)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(highlight, baseColor, shadow),
            center = Offset(center.x - radius * 0.34f, center.y - radius * 0.36f),
            radius = radius * 1.38f
        ),
        radius = radius,
        center = center
    )
    // Specular glint
    drawCircle(
        color = Color.White.copy(alpha = 0.65f),
        radius = (radius * 0.24f).coerceAtLeast(1.2f),
        center = Offset(center.x - radius * 0.34f, center.y - radius * 0.36f)
    )
}

/**
 * Draws a horizontal 3D-shaded cylinder barrel (glass/metal tube) with end caps and top specular streak.
 */
fun DrawScope.draw3dCylinder(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    tintColor: Color,
    rimColor: Color = Color(0xFF93C5FD),
    isGlass: Boolean = true
) {
    if (width <= 2f || height <= 2f) return
    val capW = (height * 0.22f).coerceIn(10f, 32f)
    val topAlpha = if (isGlass) 0.20f else 0.85f
    val midAlpha = if (isGlass) 0.08f else 0.95f
    val botAlpha = if (isGlass) 0.28f else 0.72f

    // Body shading
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                lerp(tintColor, Color.White, 0.48f).copy(alpha = topAlpha),
                tintColor.copy(alpha = midAlpha),
                lerp(tintColor, Color.Black, 0.55f).copy(alpha = botAlpha)
            ),
            startY = top,
            endY = top + height
        ),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(capW * 0.5f, height * 0.16f)
    )
    // Back (left) opening ellipse
    drawOval(
        color = rimColor.copy(alpha = if (isGlass) 0.16f else 0.35f),
        topLeft = Offset(left - capW * 0.35f, top),
        size = Size(capW, height)
    )
    drawOval(
        color = rimColor.copy(alpha = 0.52f),
        topLeft = Offset(left - capW * 0.35f, top),
        size = Size(capW, height),
        style = Stroke(width = 2f)
    )
    // Front (right) opening ellipse
    drawOval(
        color = rimColor.copy(alpha = if (isGlass) 0.12f else 0.28f),
        topLeft = Offset(left + width - capW * 0.65f, top),
        size = Size(capW, height)
    )
    drawOval(
        color = rimColor.copy(alpha = 0.60f),
        topLeft = Offset(left + width - capW * 0.65f, top),
        size = Size(capW, height),
        style = Stroke(width = 2.2f)
    )
    // Specular streak along upper edge
    drawLine(
        color = Color.White.copy(alpha = if (isGlass) 0.42f else 0.30f),
        start = Offset(left + capW * 0.5f, top + height * 0.16f),
        end = Offset(left + width - capW * 0.5f, top + height * 0.16f),
        strokeWidth = (height * 0.055f).coerceIn(2f, 6f),
        cap = StrokeCap.Round
    )
    // Subtle rim outline
    drawRoundRect(
        color = rimColor.copy(alpha = 0.45f),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(capW * 0.5f, height * 0.16f),
        style = Stroke(width = 2f)
    )
}

