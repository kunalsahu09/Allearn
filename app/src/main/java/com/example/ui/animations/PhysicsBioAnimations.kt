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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NewtonActionReactionCanvas(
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
        val pushCycle = (sin(progress * 2f * PI.toFloat()) * 0.5f + 0.5f)
        val groundY = h * 0.77f
        val focus = focusIndex.coerceAtLeast(0) % 4

        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0F172A), Color(0xFF1E293B))
            )
        )
        drawSubtleGrid(Color.White.copy(alpha = 0.05f), 42f)

        // Floor
        drawLine(Color(0xFF64748B), Offset(0f, groundY), Offset(w, groundY), strokeWidth = 6f)

        // Brick wall (stationary rigid surface)
        val wallX = w * 0.73f
        val wallWidth = w * 0.14f
        if (focus == 2) {
            drawRoundRect(
                color = Color(0xFF34D399).copy(alpha = 0.22f),
                topLeft = Offset(wallX - 10f, h * 0.15f - 8f),
                size = Size(wallWidth + 20f, groundY - h * 0.15f + 12f),
                cornerRadius = CornerRadius(14f, 14f)
            )
        }
        drawRoundRect(
            brush = Brush.linearGradient(listOf(Color(0xFF64748B), Color(0xFF334155))),
            topLeft = Offset(wallX, h * 0.16f),
            size = Size(wallWidth, groundY - h * 0.16f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        var by = h * 0.24f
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
            tr(language, "Wall", "दीवार"),
            Offset(wallX + wallWidth / 2f, h * 0.22f),
            Color(0xFFE2E8F0),
            textSizePx = h * 0.048f,
            maxWidthPx = wallWidth * 0.9f
        )

        // Person leaning to push wall
        val lean = pushCycle * w * 0.032f
        val hipX = w * 0.31f - pushCycle * w * 0.025f
        val hipY = groundY - h * 0.21f
        val shoulderX = hipX + w * 0.06f + lean
        val shoulderY = hipY - h * 0.20f
        val headCenter = Offset(shoulderX + w * 0.015f, shoulderY - h * 0.088f)
        val handContactX = wallX - 2f
        val handContactY = shoulderY + h * 0.015f

        if (focus == 0) {
            drawCircle(
                color = Color(0xFFFDE047).copy(alpha = 0.18f),
                radius = h * 0.22f,
                center = Offset(shoulderX, hipY - h * 0.08f)
            )
        }

        val legColor = Color(0xFF93C5FD)
        drawLine(legColor, Offset(hipX, hipY), Offset(hipX - w * 0.065f, groundY - 4f), 11f, StrokeCap.Round)
        drawLine(legColor, Offset(hipX, hipY), Offset(hipX + w * 0.055f, groundY - 4f), 11f, StrokeCap.Round)
        drawLine(Color(0xFF38BDF8), Offset(hipX, hipY), Offset(shoulderX, shoulderY), 15f, StrokeCap.Round)
        drawLine(Color(0xFFFDE68A), Offset(shoulderX, shoulderY + 4f), Offset(handContactX, handContactY), 10f, StrokeCap.Round)
        drawCircle(Color(0xFFFCD34D), radius = h * 0.060f, center = headCenter)
        drawCircle(Color(0xFFF59E0B), radius = h * 0.060f, center = headCenter, style = Stroke(3f))

        // Contact pressure wave
        val pulseR = (h * 0.03f) + pushCycle * (h * 0.12f)
        drawCircle(
            color = Color(0xFF38BDF8).copy(alpha = (1f - pushCycle) * 0.65f),
            radius = pulseR,
            center = Offset(wallX, handContactY),
            style = Stroke(width = 4f)
        )

        // Strictly equal magnitude, opposite direction vectors!
        val forceLen = w * (0.11f + pushCycle * 0.11f)
        val actionHighlight = focus == 1 || focus == 3
        val reactionHighlight = focus == 2 || focus == 3

        // Action Force (+F) exerted BY person ON wall
        drawVectorArrow(
            start = Offset(wallX - forceLen - 12f, h * 0.34f),
            end = Offset(wallX - 8f, h * 0.34f),
            color = if (actionHighlight) Color(0xFFFDE047) else Color(0xFFFB7185),
            strokeWidth = if (actionHighlight) 10f else 8f,
            headLength = 20f
        )
        drawCanvasLabel(
            tr(language, "Action +F (Push)", "क्रिया बल +F (धक्का)"),
            Offset(wallX - forceLen * 0.55f - 10f, h * 0.25f),
            color = Color(0xFFFFE4E6),
            textSizePx = h * 0.044f,
            withPillBg = Color(0xFF881337).copy(alpha = 0.90f),
            pillStroke = if (actionHighlight) Color(0xFFFDE047) else Color(0xFFFB7185),
            maxWidthPx = w * 0.38f
        )

        // Reaction Force (−F) exerted BY wall ON person
        drawVectorArrow(
            start = Offset(wallX - 8f, h * 0.60f),
            end = Offset(wallX - forceLen - 12f, h * 0.60f),
            color = if (reactionHighlight) Color(0xFFFDE047) else Color(0xFF34D399),
            strokeWidth = if (reactionHighlight) 10f else 8f,
            headLength = 20f
        )
        drawCanvasLabel(
            tr(language, "Reaction −F (Equal)", "प्रतिक्रिया बल −F (बराबर)"),
            Offset(wallX - forceLen * 0.55f - 10f, h * 0.69f),
            color = Color(0xFFD1FAE5),
            textSizePx = h * 0.044f,
            withPillBg = Color(0xFF064E3B).copy(alpha = 0.90f),
            pillStroke = if (reactionHighlight) Color(0xFFFDE047) else Color(0xFF34D399),
            maxWidthPx = w * 0.40f
        )

        drawCanvasLabel(
            tr(language, "F₁₂ = −F₂₁  (Equal & Opposite Forces)", "F₁₂ = −F₂₁  (बराबर और विपरीत बल)"),
            Offset(w * 0.42f, h * 0.095f),
            color = Color(0xFFFEF08A),
            textSizePx = h * 0.044f,
            withPillBg = Color(0xFF1E293B).copy(alpha = 0.92f),
            pillStroke = if (focus == 3) Color(0xFFFDE047) else Color(0xFFFACC15),
            maxWidthPx = w * 0.78f
        )

        val fallbackCaption = tr(
            language,
            "Every action force produces an equal and opposite reaction force",
            "प्रत्येक क्रिया के बराबर और विपरीत प्रतिक्रिया होती है"
        )
        val nodeCaption = spec.visualNodes.getOrNull(focus % spec.visualNodes.size.coerceAtLeast(1))?.label
            ?: fallbackCaption
        drawCanvasLabel(
            nodeCaption,
            Offset(w * 0.5f, h * 0.89f),
            color = Color(0xFFE0F2FE),
            textSizePx = h * 0.042f,
            maxWidthPx = w * 0.90f
        )
    }
}

@Composable
fun HumanHeartCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val venaPath = remember { Path() }
    val pulmonaryArteryPath = remember { Path() }
    val pulmonaryVeinPath = remember { Path() }
    val aortaPath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.50f
        val focus = focusIndex.coerceAtLeast(0) % 4

        drawRect(Brush.radialGradient(listOf(Color(0xFF3B0E24), Color(0xFF0F172A)), Offset(cx, cy), w * 0.72f))

        // Realistic lub-dub double heartbeat waveform
        val beatCycle = (elapsed * 1.15f) % 1f
        val lub = sin((beatCycle * 4f).coerceIn(0f, 1f) * PI).toFloat()
        val dub = sin(((beatCycle - 0.22f) * 4.5f).coerceIn(0f, 1f) * PI).toFloat() * 0.55f
        val beatScale = 1f + (lub + dub) * 0.055f

        val boxW = w * 0.36f * beatScale
        val boxH = h * 0.54f * beatScale
        val left = cx - boxW / 2f
        val top = cy - boxH / 2f

        // Curved vessel paths
        val vcP0 = Offset(cx - boxW * 0.32f, h * 0.07f)
        val vcP1 = Offset(cx - boxW * 0.32f, h * 0.16f)
        val vcP2 = Offset(cx - boxW * 0.30f, top + 8f)
        val vcP3 = Offset(cx - boxW * 0.30f, top + boxH * 0.25f)
        venaPath.reset()
        venaPath.moveTo(vcP0.x, vcP0.y)
        venaPath.cubicTo(vcP1.x, vcP1.y, vcP2.x, vcP2.y, vcP3.x, vcP3.y)
        drawPath(venaPath, Color(0xFF3B82F6), style = Stroke(width = 20f, cap = StrokeCap.Round))

        val paP0 = Offset(cx - boxW * 0.16f, top + boxH * 0.65f)
        val paP1 = Offset(cx - boxW * 0.16f, top + boxH * 0.20f)
        val paP2 = Offset(cx - boxW * 0.12f, h * 0.08f)
        val paP3 = Offset(cx - boxW * 0.52f, h * 0.08f)
        pulmonaryArteryPath.reset()
        pulmonaryArteryPath.moveTo(paP0.x, paP0.y)
        pulmonaryArteryPath.cubicTo(paP1.x, paP1.y, paP2.x, paP2.y, paP3.x, paP3.y)
        drawPath(pulmonaryArteryPath, Color(0xFF2563EB).copy(alpha = 0.85f), style = Stroke(width = 14f, cap = StrokeCap.Round))

        val pvP0 = Offset(cx + boxW * 0.64f, h * 0.28f)
        val pvP1 = Offset(cx + boxW * 0.48f, h * 0.28f)
        val pvP2 = Offset(cx + boxW * 0.44f, top + boxH * 0.22f)
        val pvP3 = Offset(cx + boxW * 0.30f, top + boxH * 0.22f)
        pulmonaryVeinPath.reset()
        pulmonaryVeinPath.moveTo(pvP0.x, pvP0.y)
        pulmonaryVeinPath.cubicTo(pvP1.x, pvP1.y, pvP2.x, pvP2.y, pvP3.x, pvP3.y)
        drawPath(pulmonaryVeinPath, Color(0xFFF87171), style = Stroke(width = 13f, cap = StrokeCap.Round))

        val aoP0 = Offset(cx + boxW * 0.16f, top + boxH * 0.56f)
        val aoP1 = Offset(cx + boxW * 0.14f, h * 0.04f)
        val aoP2 = Offset(cx + boxW * 0.54f, h * 0.04f)
        val aoP3 = Offset(cx + boxW * 0.56f, h * 0.22f)
        aortaPath.reset()
        aortaPath.moveTo(aoP0.x, aoP0.y)
        aortaPath.cubicTo(aoP1.x, aoP1.y, aoP2.x, aoP2.y, aoP3.x, aoP3.y)
        drawPath(aortaPath, Color(0xFFEF4444), style = Stroke(width = 20f, cap = StrokeCap.Round))

        // 4 chambers (anatomical viewer-left = Right side of heart, deoxygenated blue)
        fun drawChamber(idx: Int, rectTopLeft: Offset, rectSize: Size, fill: Color) {
            val isFocus = focus == idx
            drawRoundRect(
                color = fill.copy(alpha = if (isFocus) 1f else 0.78f),
                topLeft = rectTopLeft,
                size = rectSize,
                cornerRadius = CornerRadius(40f, 40f)
            )
            if (isFocus) {
                drawRoundRect(
                    color = Color(0xFFFDE047),
                    topLeft = rectTopLeft,
                    size = rectSize,
                    cornerRadius = CornerRadius(40f, 40f),
                    style = Stroke(width = 4.5f)
                )
            }
        }

        drawChamber(0, Offset(left, top + 6f), Size(boxW * 0.47f, boxH * 0.42f), Color(0xFF2563EB))
        drawChamber(1, Offset(left + 4f, top + boxH * 0.46f), Size(boxW * 0.45f, boxH * 0.50f), Color(0xFF1D4ED8))
        drawChamber(2, Offset(cx + 4f, top + 6f), Size(boxW * 0.47f, boxH * 0.42f), Color(0xFFDC2626))
        drawChamber(3, Offset(cx + 2f, top + boxH * 0.46f), Size(boxW * 0.45f, boxH * 0.50f), Color(0xFFB91C1C))

        // Heart septum & outline
        drawRoundRect(
            color = Color(0xFFFCA5A5).copy(alpha = 0.55f),
            topLeft = Offset(left - 2f, top + 4f),
            size = Size(boxW + 4f, boxH - 2f),
            cornerRadius = CornerRadius(48f, 48f),
            style = Stroke(width = 3.5f)
        )

        // Animated blood droplets following exact vessel paths
        for (i in 0 until 4) {
            val t = (progress + i * 0.25f) % 1f
            val blueIn = cubicBezierPoint(vcP0, vcP1, vcP2, vcP3, t)
            drawCircle(Color(0xFFBFDBFE), 5.5f, blueIn)

            val blueOut = cubicBezierPoint(paP0, paP1, paP2, paP3, (t + 0.12f) % 1f)
            drawCircle(Color(0xFF93C5FD), 5f, blueOut)

            val redIn = cubicBezierPoint(pvP0, pvP1, pvP2, pvP3, t)
            drawCircle(Color(0xFFFECACA), 5f, redIn)

            val redOut = cubicBezierPoint(aoP0, aoP1, aoP2, aoP3, (t + 0.12f) % 1f)
            drawCircle(Color(0xFFFEE2E2), 5.5f, redOut)
        }

        // Labels placed outside chambers with generous horizontal clearance (no overlap)
        val sideLabelMaxW = w * 0.26f
        drawCanvasLabel(
            tr(language, "Right Atrium", "दायाँ अलिंद (RA)"),
            Offset(w * 0.16f, top + boxH * 0.25f),
            Color(0xFFBFDBFE),
            h * 0.039f,
            withPillBg = Color(0xFF1E3A8A).copy(0.88f),
            pillStroke = if (focus == 0) Color(0xFFFDE047) else null,
            maxWidthPx = sideLabelMaxW
        )
        drawCanvasLabel(
            tr(language, "Right Ventricle", "दायाँ निलय (RV)"),
            Offset(w * 0.16f, top + boxH * 0.72f),
            Color(0xFFBFDBFE),
            h * 0.039f,
            withPillBg = Color(0xFF1E3A8A).copy(0.88f),
            pillStroke = if (focus == 1) Color(0xFFFDE047) else null,
            maxWidthPx = sideLabelMaxW
        )
        drawCanvasLabel(
            tr(language, "Left Atrium", "बायाँ अलिंद (LA)"),
            Offset(w * 0.84f, top + boxH * 0.25f),
            Color(0xFFFECACA),
            h * 0.039f,
            withPillBg = Color(0xFF7F1D1D).copy(0.88f),
            pillStroke = if (focus == 2) Color(0xFFFDE047) else null,
            maxWidthPx = sideLabelMaxW
        )
        drawCanvasLabel(
            tr(language, "Left Ventricle", "बायाँ निलय (LV)"),
            Offset(w * 0.84f, top + boxH * 0.72f),
            Color(0xFFFECACA),
            h * 0.039f,
            withPillBg = Color(0xFF7F1D1D).copy(0.88f),
            pillStroke = if (focus == 3) Color(0xFFFDE047) else null,
            maxWidthPx = sideLabelMaxW
        )

        // Legend at bottom
        drawCircle(Color(0xFF60A5FA), 7.5f, Offset(w * 0.14f, h * 0.90f))
        drawCanvasLabel(
            tr(language, "Deoxygenated (CO₂)", "अशुद्ध रक्त (CO₂)"),
            Offset(w * 0.31f, h * 0.90f),
            Color(0xFFBFDBFE),
            h * 0.037f,
            bold = false,
            maxWidthPx = w * 0.31f
        )
        drawCircle(Color(0xFFF87171), 7.5f, Offset(w * 0.56f, h * 0.90f))
        drawCanvasLabel(
            tr(language, "Oxygenated (O₂)", "शुद्ध रक्त (O₂)"),
            Offset(w * 0.73f, h * 0.90f),
            Color(0xFFFECACA),
            h * 0.037f,
            bold = false,
            maxWidthPx = w * 0.31f
        )
    }
}

/**
 * Complete scientifically accurate Photosynthesis animation:
 * full plant anatomy (roots in soil, stem, veined leaves, chloroplasts),
 * sunlight photons reaching leaves, water (H₂O) absorbed by roots & rising in xylem,
 * CO₂ entering leaf stomata, glucose (C₆H₁₂O₆) produced & sent down phloem, and O₂ released.
 */
@Composable
fun PhotosynthesisCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val mainLeafLeft = remember { Path() }
    val mainLeafRight = remember { Path() }
    val topLeafPath = remember { Path() }
    val dashedArrow = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val soilY = h * 0.68f
        val focus = focusIndex.coerceAtLeast(0) % 4

        // Sky backdrop
        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF0C4A6E), Color(0xFF0284C7), Color(0xFF7DD3FC).copy(alpha = 0.7f))),
            size = Size(w, soilY)
        )

        // Stratified soil cross-section
        drawRect(
            Brush.verticalGradient(listOf(Color(0xFF5C4033), Color(0xFF3E2723), Color(0xFF231510))),
            topLeft = Offset(0f, soilY),
            size = Size(w, h - soilY)
        )
        drawLine(Color(0xFF22C55E), Offset(0f, soilY), Offset(w, soilY), strokeWidth = 6f)

        // Sun & animated rays
        val sunCenter = Offset(w * 0.14f, h * 0.18f)
        val sunPulse = 1f + sin(elapsed * 2.5f) * 0.08f
        val sunFocus = focus == 0
        drawCircle(
            Color(0xFFFDE047).copy(alpha = if (sunFocus) 0.36f else 0.20f),
            h * (if (sunFocus) 0.22f else 0.18f) * sunPulse,
            sunCenter
        )
        drawCircle(Color(0xFFFACC15), h * 0.085f, sunCenter)
        for (i in 0 until 8) {
            val angle = elapsed * 0.45f + i * (PI / 4).toFloat()
            val p1 = Offset(sunCenter.x + cos(angle) * h * 0.105f, sunCenter.y + sin(angle) * h * 0.105f)
            val p2 = Offset(sunCenter.x + cos(angle) * h * 0.145f, sunCenter.y + sin(angle) * h * 0.145f)
            drawLine(Color(0xFFFDE047), p1, p2, strokeWidth = 4.5f, cap = StrokeCap.Round)
        }

        // Light beam shafts reaching the leaves
        val leafTarget = Offset(w * 0.44f, h * 0.38f)
        drawLine(
            Color(0xFFFEF08A).copy(alpha = if (sunFocus) 0.48f else 0.24f),
            sunCenter + Offset(h * 0.07f, h * 0.05f),
            leafTarget,
            strokeWidth = if (sunFocus) 8f else 5f,
            pathEffect = dashedArrow
        )

        // Complete Plant: Roots (taproot + branching lateral roots)
        val stemX = w * 0.50f
        val rootColor = if (focus == 1) Color(0xFFFEF08A) else Color(0xFFD6C7B2)
        drawLine(rootColor, Offset(stemX, soilY), Offset(stemX, h * 0.84f), 8f, StrokeCap.Round)
        val lateralRoots = listOf(
            Offset(stemX, soilY + h * 0.04f) to Offset(stemX - w * 0.12f, soilY + h * 0.11f),
            Offset(stemX, soilY + h * 0.05f) to Offset(stemX + w * 0.13f, soilY + h * 0.12f),
            Offset(stemX, soilY + h * 0.09f) to Offset(stemX - w * 0.09f, soilY + h * 0.17f),
            Offset(stemX, soilY + h * 0.10f) to Offset(stemX + w * 0.10f, soilY + h * 0.17f),
            Offset(stemX - w * 0.06f, soilY + h * 0.08f) to Offset(stemX - w * 0.16f, soilY + h * 0.16f),
            Offset(stemX + w * 0.07f, soilY + h * 0.09f) to Offset(stemX + w * 0.17f, soilY + h * 0.15f)
        )
        lateralRoots.forEach { (rStart, rEnd) ->
            drawLine(rootColor, rStart, rEnd, strokeWidth = 4.5f, cap = StrokeCap.Round)
        }

        // Plant Stem (with subtle xylem/phloem inner tint)
        drawLine(Color(0xFF15803D), Offset(stemX, soilY + 2f), Offset(stemX, h * 0.28f), 16f, StrokeCap.Round)
        drawLine(Color(0xFF4ADE80).copy(alpha = 0.65f), Offset(stemX - 3f, soilY), Offset(stemX - 3f, h * 0.30f), 4f, StrokeCap.Round)

        // Left Leaf (main light & CO₂ receptor)
        mainLeafLeft.reset()
        mainLeafLeft.moveTo(stemX - 4f, h * 0.48f)
        mainLeafLeft.cubicTo(w * 0.28f, h * 0.49f, w * 0.28f, h * 0.29f, w * 0.44f, h * 0.31f)
        mainLeafLeft.cubicTo(w * 0.50f, h * 0.34f, w * 0.50f, h * 0.43f, stemX - 4f, h * 0.48f)
        mainLeafLeft.close()
        drawPath(mainLeafLeft, Brush.linearGradient(listOf(Color(0xFF4ADE80), Color(0xFF15803D))))
        drawPath(mainLeafLeft, if (focus == 2) Color(0xFFFDE047) else Color(0xFFA7F3D0), style = Stroke(if (focus == 2) 4f else 2.5f))
        drawLine(Color(0xFFBBF7D0), Offset(stemX - 4f, h * 0.47f), Offset(w * 0.36f, h * 0.36f), 2.5f)

        // Right Leaf (glucose & O₂ producer highlight)
        mainLeafRight.reset()
        mainLeafRight.moveTo(stemX + 4f, h * 0.48f)
        mainLeafRight.cubicTo(w * 0.72f, h * 0.49f, w * 0.72f, h * 0.29f, w * 0.56f, h * 0.31f)
        mainLeafRight.cubicTo(w * 0.50f, h * 0.34f, w * 0.50f, h * 0.43f, stemX + 4f, h * 0.48f)
        mainLeafRight.close()
        drawPath(mainLeafRight, Brush.linearGradient(listOf(Color(0xFF34D399), Color(0xFF047857))))
        drawPath(mainLeafRight, if (focus == 3) Color(0xFFFDE047) else Color(0xFFA7F3D0), style = Stroke(if (focus == 3) 4f else 2.5f))
        drawLine(Color(0xFFBBF7D0), Offset(stemX + 4f, h * 0.47f), Offset(w * 0.64f, h * 0.36f), 2.5f)

        // Top Crown Leaf
        topLeafPath.reset()
        topLeafPath.moveTo(stemX, h * 0.30f)
        topLeafPath.cubicTo(stemX - w * 0.06f, h * 0.20f, stemX - w * 0.02f, h * 0.13f, stemX, h * 0.13f)
        topLeafPath.cubicTo(stemX + w * 0.02f, h * 0.13f, stemX + w * 0.06f, h * 0.20f, stemX, h * 0.30f)
        topLeafPath.close()
        drawPath(topLeafPath, Brush.verticalGradient(listOf(Color(0xFF4ADE80), Color(0xFF16A34A))))
        drawPath(topLeafPath, Color(0xFFA7F3D0), style = Stroke(2f))

        // Chloroplast dots inside leaves
        listOf(
            Offset(w * 0.39f, h * 0.39f), Offset(w * 0.43f, h * 0.36f),
            Offset(w * 0.57f, h * 0.36f), Offset(w * 0.61f, h * 0.39f)
        ).forEach { cp ->
            drawCircle(Color(0xFF86EFAC), 4.5f, cp)
        }

        // Animated sunlight photon dots traveling from Sun → Leaves
        for (i in 0 until 4) {
            val p = (progress + i * 0.25f) % 1f
            val x = sunCenter.x + (w * 0.42f - sunCenter.x) * p
            val y = sunCenter.y + (h * 0.36f - sunCenter.y) * p
            drawCircle(Color(0xFFFEF08A), if (sunFocus) 8f else 6f, Offset(x, y))
        }

        // Animated H₂O molecules entering roots and rising up xylem
        for (i in 0 until 5) {
            val p = (progress + i * 0.20f) % 1f
            val wy = (soilY + h * 0.16f) - p * (h * 0.48f)
            val wx = stemX - 3f + sin(elapsed * 3.5f + i) * 4f
            drawCircle(Color(0xFF38BDF8), if (focus == 1) 7.5f else 5.5f, Offset(wx, wy))
        }

        // CO₂ entering left leaf stomata
        val co2Shift = (progress * 1.4f % 1f) * 18f
        drawVectorArrow(
            Offset(w * 0.15f + co2Shift, h * 0.44f),
            Offset(w * 0.29f + co2Shift * 0.5f, h * 0.41f),
            if (focus == 2) Color(0xFFFDE047) else Color(0xFFE2E8F0),
            6f,
            15f
        )

        // O₂ released from right leaf
        val o2Shift = (progress * 1.4f % 1f) * 16f
        drawVectorArrow(
            Offset(w * 0.70f, h * 0.34f),
            Offset(w * 0.84f + o2Shift * 0.5f, h * 0.23f - o2Shift * 0.4f),
            if (focus == 3) Color(0xFFFDE047) else Color(0xFF67E8F9),
            6f,
            15f
        )
        for (i in 0 until 3) {
            val p = (progress + i * 0.33f) % 1f
            drawCircle(
                Color(0xFF67E8F9).copy(alpha = 1f - p * 0.5f),
                5.5f,
                Offset(w * 0.69f + p * w * 0.12f, h * 0.32f - p * h * 0.14f)
            )
        }

        // Glucose (C₆H₁₂O₆) droplets transported down phloem toward stem/roots
        for (i in 0 until 3) {
            val p = (progress + i * 0.33f) % 1f
            val gy = h * 0.46f + p * h * 0.28f
            drawCircle(Color(0xFFFBBF24), if (focus == 3) 6.5f else 5f, Offset(stemX + 4f, gy))
        }

        // Clean, non-overlapping EN/HI labels
        drawCanvasLabel(
            tr(language, "Sunlight", "सूर्य प्रकाश"),
            Offset(w * 0.26f, h * 0.10f),
            Color(0xFFFEF08A),
            h * 0.040f,
            withPillBg = Color(0xFF713F12).copy(0.85f),
            pillStroke = if (sunFocus) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.26f
        )
        drawCanvasLabel(
            tr(language, "CO₂ Enters Leaf", "CO₂ पत्तियों में"),
            Offset(w * 0.15f, h * 0.54f),
            Color(0xFFF1F5F9),
            h * 0.039f,
            withPillBg = Color(0xFF334155).copy(0.88f),
            pillStroke = if (focus == 2) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.26f
        )
        drawCanvasLabel(
            tr(language, "O₂ Released", "O₂ बाहर निकलती है"),
            Offset(w * 0.83f, h * 0.14f),
            Color(0xFFCFFAFE),
            h * 0.039f,
            withPillBg = Color(0xFF0E7490).copy(0.90f),
            pillStroke = if (focus == 3) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.30f
        )
        drawCanvasLabel(
            tr(language, "Glucose (Food)", "ग्लूकोज़ (भोजन)"),
            Offset(w * 0.80f, h * 0.54f),
            Color(0xFFFEF08A),
            h * 0.039f,
            withPillBg = Color(0xFF065F46).copy(0.90f),
            pillStroke = if (focus == 3) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.30f
        )
        drawCanvasLabel(
            tr(language, "Water (H₂O) & Roots", "जल (H₂O) और जड़ें"),
            Offset(w * 0.22f, h * 0.77f),
            Color(0xFFBAE6FD),
            h * 0.039f,
            withPillBg = Color(0xFF0C4A6E).copy(0.88f),
            pillStroke = if (focus == 1) Color(0xFFFDE047) else null,
            maxWidthPx = w * 0.32f
        )

        // Balanced chemical equation
        drawCanvasLabel(
            tr(
                language,
                "6CO₂ + 6H₂O + Light → C₆H₁₂O₆ + 6O₂",
                "6CO₂ + 6H₂O + प्रकाश → C₆H₁₂O₆ + 6O₂"
            ),
            Offset(w * 0.5f, h * 0.91f),
            Color.White,
            h * 0.041f,
            withPillBg = Color(0xFF0F172A).copy(0.88f),
            pillStroke = Color(0xFF4ADE80),
            maxWidthPx = w * 0.92f
        )
    }
}

@Composable
fun DigestiveSystemCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val tubePath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF172554), Color(0xFF0F172A))))

        val points = listOf(
            Offset(w * 0.16f, h * 0.24f),
            Offset(w * 0.26f, h * 0.45f),
            Offset(w * 0.46f, h * 0.49f),
            Offset(w * 0.64f, h * 0.66f),
            Offset(w * 0.84f, h * 0.48f)
        )
        val labels = listOf(
            tr(language, "Mouth", "मुख"),
            tr(language, "Esophagus", "ग्रासनली"),
            tr(language, "Stomach", "आमाशय"),
            tr(language, "Small Int.", "छोटी आँत"),
            tr(language, "Large Int.", "बड़ी आँत")
        )
        val colors = listOf(
            Color(0xFFF59E0B),
            Color(0xFF38BDF8),
            Color(0xFFFB7185),
            Color(0xFF34D399),
            Color(0xFFA78BFA)
        )

        tubePath.reset()
        tubePath.moveTo(points.first().x, points.first().y)
        for (i in 0 until points.lastIndex) {
            val p1 = points[i]
            val p2 = points[i + 1]
            val midX = (p1.x + p2.x) / 2f
            tubePath.cubicTo(midX, p1.y, midX, p2.y, p2.x, p2.y)
        }
        drawPath(tubePath, Color(0xFF475569), style = Stroke(width = 30f, cap = StrokeCap.Round))
        drawPath(tubePath, Color(0xFF94A3B8).copy(alpha = 0.55f), style = Stroke(width = 18f, cap = StrokeCap.Round))

        // Exact cubic Bezier sampling so the food bolus stays INSIDE the digestive tube!
        val segCount = points.lastIndex
        val scaled = clamp01(progress) * segCount
        val segIndex = scaled.toInt().coerceIn(0, segCount - 1)
        val localT = (scaled - segIndex).coerceIn(0f, 1f)
        val p0 = points[segIndex]
        val p3 = points[segIndex + 1]
        val midX = (p0.x + p3.x) / 2f
        val bolus = cubicBezierPoint(p0, Offset(midX, p0.y), Offset(midX, p3.y), p3, localT)

        rotate(degrees = elapsed * 110f, pivot = bolus) {
            drawCircle(Color(0xFFFDE047), h * 0.036f, bolus)
            drawCircle(Color(0xFFB45309), h * 0.014f, bolus + Offset(4f, -3f))
        }

        // Organ milestones & crisp EN/HI pill labels
        points.forEachIndexed { idx, pt ->
            val isActive = idx == (focusIndex.coerceAtLeast(0) % points.size)
            if (isActive) {
                drawCircle(colors[idx].copy(alpha = 0.30f), h * 0.105f, pt)
            }
            drawCircle(colors[idx], if (isActive) h * 0.064f else h * 0.052f, pt)
            drawCircle(
                if (isActive) Color(0xFFFDE047) else Color.White,
                if (isActive) h * 0.064f else h * 0.052f,
                pt,
                style = Stroke(if (isActive) 4f else 2.5f)
            )
            val labelY = if (idx % 2 == 0) pt.y - h * 0.135f else pt.y + h * 0.145f
            drawCanvasLabel(
                labels[idx],
                Offset(pt.x, labelY),
                Color.White,
                h * 0.041f,
                withPillBg = colors[idx].copy(alpha = 0.88f),
                pillStroke = if (isActive) Color(0xFFFDE047) else null,
                maxWidthPx = w * 0.22f
            )
        }

        drawCanvasLabel(
            tr(
                language,
                "Journey of Food: Digestion & Nutrient Absorption",
                "भोजन की यात्रा: पाचन और पोषक तत्वों का अवशोषण"
            ),
            Offset(w * 0.5f, h * 0.90f),
            Color(0xFFFEF08A),
            h * 0.040f,
            maxWidthPx = w * 0.92f
        )
    }
}
