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
import com.example.data.AppLanguage
import com.example.data.VisualSpec
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Specialized interactive animations expanding LearnVisually AI 2.0 across
 * Physics (Electricity, Optics), Chemistry (Chemical Reactions), Biology (Cell),
 * Geography (Water Cycle), Civics (Democracy & Institutions), and Languages (Grammar).
 */
@Composable
fun ElectricCircuitCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    showFormula: Boolean = true,
    compareAlternate: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0B1120), Color(0xFF172554), Color(0xFF0F172A))))
        drawSubtleGrid(Color(0xFF38BDF8).copy(0.05f), 40f)

        val highResistance = compareAlternate
        val left = w * 0.16f
        val right = w * 0.84f
        val top = h * 0.28f
        val bottom = h * 0.72f

        // Wire loop
        drawRoundRect(
            color = Color(0xFF94A3B8),
            topLeft = Offset(left, top),
            size = Size(right - left, bottom - top),
            cornerRadius = CornerRadius(24f, 24f),
            style = Stroke(width = 7f)
        )

        // Battery on left edge
        drawRoundRect(Color(0xFF1E293B), Offset(left - 24f, h * 0.42f), Size(48f, h * 0.16f), CornerRadius(10f, 10f))
        drawLine(Color(0xFFF59E0B), Offset(left - 20f, h * 0.46f), Offset(left + 20f, h * 0.46f), 6f)
        drawLine(Color(0xFF38BDF8), Offset(left - 12f, h * 0.54f), Offset(left + 12f, h * 0.54f), 8f)
        drawCanvasLabel("+", Offset(left - 34f, h * 0.45f), Color(0xFFFDE68A), h * 0.045f)
        drawCanvasLabel("−", Offset(left - 34f, h * 0.55f), Color(0xFF7DD3FC), h * 0.045f)

        // Glowing Bulb on top edge
        val bulbCenter = Offset(w * 0.50f, top)
        val glowAlpha = if (highResistance) 0.25f else 0.72f
        drawCircle(Color(0xFFFDE047).copy(alpha = glowAlpha), h * 0.14f, bulbCenter)
        drawCircle(if (highResistance) Color(0xFFCA8A04) else Color(0xFFFEF08A), h * 0.068f, bulbCenter)
        drawCanvasLabel(tr(language, "Bulb", "बल्ब"), Offset(bulbCenter.x, top - h * 0.12f), Color.White, h * 0.036f)

        // Resistor on right edge
        drawRoundRect(
            color = if (highResistance) Color(0xFFEF4444) else Color(0xFF34D399),
            topLeft = Offset(right - 22f, h * 0.42f),
            size = Size(44f, h * 0.16f),
            cornerRadius = CornerRadius(8f, 8f)
        )
        drawCanvasLabel(if (highResistance) "R = 12 Ω" else "R = 4 Ω", Offset(right - w * 0.12f, h * 0.50f), Color.White, h * 0.036f)

        // Animated flowing electrons / charges around the loop
        val speedFactor = if (highResistance) 0.45f else 1.25f
        val count = 12
        for (i in 0 until count) {
            val t = ((progress * speedFactor + i.toFloat() / count) % 1f)
            val perimPos = when {
                t < 0.25f -> Offset(left + (t / 0.25f) * (right - left), top)
                t < 0.50f -> Offset(right, top + ((t - 0.25f) / 0.25f) * (bottom - top))
                t < 0.75f -> Offset(right - ((t - 0.50f) / 0.25f) * (right - left), bottom)
                else -> Offset(left, bottom - ((t - 0.75f) / 0.25f) * (bottom - top))
            }
            drawCircle(Color(0xFF38BDF8), 7f, perimPos)
        }

        val reading = if (highResistance) "V = 12 V  •  R = 12 Ω  •  I = 1.0 A" else "V = 12 V  •  R = 4 Ω  •  I = 3.0 A"
        drawCanvasLabel(
            if (showFormula) "Ohm's Law: I = V / R   |   $reading" else tr(language, "Electric Current Flow", "विद्युत धारा प्रवाह"),
            Offset(w * 0.5f, h * 0.88f), Color(0xFFFEF08A), h * 0.038f, withPillBg = Color(0xFF0F172A), maxWidthPx = w * 0.92f
        )
    }
}

@Composable
fun ChemicalReactionCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    showFormula: Boolean = true,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF130E2A), Color(0xFF2E1065), Color(0xFF0F172A))))
        drawSubtleGrid(Color(0xFFA78BFA).copy(0.05f), 42f)

        val stage = progress // 0..0.38 reactants, 0.38..0.62 collide/break bonds, 0.62..1.0 products
        val midX = w * 0.5f
        val midY = h * 0.50f

        if (stage < 0.5f) {
            val t = easeInOutCubic((stage / 0.5f))
            // 2 H2 molecules approaching from left
            val h1x = w * (0.20f + t * 0.22f)
            val h2x = w * (0.20f + t * 0.22f)
            drawMoleculePair(Offset(h1x, midY - h * 0.14f), Color(0xFF38BDF8), "H")
            drawMoleculePair(Offset(h2x, midY + h * 0.14f), Color(0xFF38BDF8), "H")
            // 1 O2 molecule approaching from right
            val ox = w * (0.78f - t * 0.22f)
            drawMoleculePair(Offset(ox, midY), Color(0xFFEF4444), "O", radius = 24f)
            drawCanvasLabel(tr(language, "Reactants: 2H₂ + O₂", "अभिकारक: 2H₂ + O₂"), Offset(midX, h * 0.20f), Color(0xFFE0E7FF), h * 0.043f, withPillBg = Color(0xFF1E1B4B))
        } else {
            val t = easeOutCubic(((stage - 0.5f) / 0.5f))
            val flash = (1f - t).coerceIn(0f, 1f)
            if (flash > 0.05f) {
                drawCircle(Color(0xFFFDE047).copy(flash * 0.45f), h * 0.26f * (1f + t * 0.4f), Offset(midX, midY))
            }
            // 2 H2O product molecules separating smoothly
            val c1 = Offset(midX - t * w * 0.16f, midY - h * 0.05f)
            val c2 = Offset(midX + t * w * 0.16f, midY + h * 0.05f)
            listOf(c1, c2).forEach { oPos ->
                drawCircle(Color(0xFFEF4444), 24f, oPos)
                drawCircle(Color(0xFF38BDF8), 14f, oPos + Offset(-28f, 20f))
                drawCircle(Color(0xFF38BDF8), 14f, oPos + Offset(28f, 20f))
                drawCanvasLabel("H₂O", oPos, Color.White, h * 0.032f)
            }
            drawCanvasLabel(tr(language, "Products: 2H₂O (Balanced!)", "उत्पाद: 2H₂O (संतुलित!)"), Offset(midX, h * 0.20f), Color(0xFF86EFAC), h * 0.043f, withPillBg = Color(0xFF064E3B))
        }

        if (showFormula) {
            drawCanvasLabel("2H₂ + O₂  →  2H₂O   •   Mass & Atoms Conserved (4H, 2O)", Offset(midX, h * 0.88f), Color(0xFFFEF08A), h * 0.036f, withPillBg = Color(0xFF0F172A), maxWidthPx = w * 0.92f)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawMoleculePair(
    center: Offset,
    color: Color,
    symbol: String,
    radius: Float = 16f
) {
    drawLine(Color.White.copy(0.75f), center + Offset(-radius, 0f), center + Offset(radius, 0f), 5f)
    drawCircle(color, radius, center + Offset(-radius * 1.15f, 0f))
    drawCircle(color, radius, center + Offset(radius * 1.15f, 0f))
    drawCanvasLabel(symbol, center + Offset(-radius * 1.15f, 0f), Color.White, radius * 0.95f)
    drawCanvasLabel(symbol, center + Offset(radius * 1.15f, 0f), Color.White, radius * 0.95f)
}

@Composable
fun LightOpticsCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    showFormula: Boolean = true,
    compareAlternate: Boolean = false,
    modifier: Modifier = Modifier
) {
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) }
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val isRefraction = compareAlternate
        drawRect(Brush.verticalGradient(listOf(Color(0xFF081020), Color(0xFF172554))))

        val midX = w * 0.50f
        val surfaceY = h * 0.56f
        // Surface / Mirror or Glass slab
        drawRect(
            color = if (isRefraction) Color(0xFF0284C7).copy(0.32f) else Color(0xFF475569),
            topLeft = Offset(w * 0.08f, surfaceY),
            size = Size(w * 0.84f, if (isRefraction) h * 0.28f else 14f)
        )
        // Normal line
        drawLine(Color.White.copy(0.55f), Offset(midX, h * 0.16f), Offset(midX, h * 0.86f), 2.5f, pathEffect = dash)
        drawCanvasLabel("Normal", Offset(midX + w * 0.08f, h * 0.22f), Color(0xFFCBD5E1), h * 0.034f)

        val incidentStart = Offset(w * 0.20f, h * 0.22f)
        val hit = Offset(midX, surfaceY)
        drawVectorArrow(incidentStart, hit, Color(0xFFFDE047), 6f, 16f)
        drawCanvasLabel(tr(language, "Incident Ray", "आपतित किरण"), Offset(w * 0.26f, h * 0.36f), Color(0xFFFEF08A), h * 0.034f)

        val pulseP = progress
        if (!isRefraction) {
            val reflEnd = Offset(w * 0.80f, h * 0.22f)
            drawVectorArrow(hit, reflEnd, Color(0xFF34D399), 6f, 16f)
            drawCanvasLabel(tr(language, "Reflected Ray", "परावर्तित किरण"), Offset(w * 0.74f, h * 0.36f), Color(0xFF86EFAC), h * 0.034f)
            val dotPos = if (pulseP < 0.5f) {
                Offset(incidentStart.x + (hit.x - incidentStart.x) * (pulseP * 2f), incidentStart.y + (hit.y - incidentStart.y) * (pulseP * 2f))
            } else {
                Offset(hit.x + (reflEnd.x - hit.x) * ((pulseP - 0.5f) * 2f), hit.y + (reflEnd.y - hit.y) * ((pulseP - 0.5f) * 2f))
            }
            drawCircle(Color.White, 8f, dotPos)
            if (showFormula) drawCanvasLabel("Reflection: ∠i = ∠r  (Normal Plane Mirror)", Offset(midX, h * 0.90f), Color(0xFFFEF08A), h * 0.038f, withPillBg = Color(0xFF0F172A))
        } else {
            val refrEnd = Offset(w * 0.66f, h * 0.84f)
            drawVectorArrow(hit, refrEnd, Color(0xFF38BDF8), 6f, 16f)
            drawCanvasLabel(tr(language, "Refracted (bends toward normal)", "अपवर्तित किरण"), Offset(w * 0.74f, h * 0.72f), Color(0xFF7DD3FC), h * 0.034f, maxWidthPx = w * 0.36f)
            if (showFormula) drawCanvasLabel("Refraction: n₁ sin i = n₂ sin r  (Snell's Law)", Offset(midX, h * 0.90f), Color(0xFFFEF08A), h * 0.037f, withPillBg = Color(0xFF0F172A))
        }
    }
}

@Composable
fun PlantAnimalCellCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val pulse = 0.5f + 0.5f * sin(elapsed * 2.6f)
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF06201D), Color(0xFF0F2937))))

        // Left: Plant Cell (rectangular cell wall + chloroplast + large vacuole)
        val pRect = Size(w * 0.38f, h * 0.62f)
        val pTop = Offset(w * 0.08f, h * 0.21f)
        drawRoundRect(Color(0xFF15803D).copy(0.28f), pTop, pRect, CornerRadius(24f, 24f))
        drawRoundRect(Color(0xFF4ADE80), pTop, pRect, CornerRadius(24f, 24f), style = Stroke(8f))
        // Large vacuole
        drawRoundRect(Color(0xFF38BDF8).copy(0.35f), pTop + Offset(pRect.width * 0.18f, pRect.height * 0.20f), Size(pRect.width * 0.52f, pRect.height * 0.56f), CornerRadius(32f, 32f))
        // Nucleus
        drawCircle(Color(0xFFA78BFA), h * 0.065f * (1f + 0.05f * pulse), pTop + Offset(pRect.width * 0.78f, pRect.height * 0.24f))
        // Chloroplasts
        drawOval(Color(0xFF22C55E), pTop + Offset(pRect.width * 0.10f, pRect.height * 0.78f), Size(28f, 16f))
        drawOval(Color(0xFF22C55E), pTop + Offset(pRect.width * 0.65f, pRect.height * 0.72f), Size(28f, 16f))
        drawCanvasLabel(tr(language, "Plant Cell", "पादप कोशिका"), Offset(pTop.x + pRect.width / 2f, h * 0.14f), Color(0xFF86EFAC), h * 0.044f)
        drawCanvasLabel(tr(language, "Cell Wall + Chloroplast", "कोशिका भित्ति + हरितलवक"), Offset(pTop.x + pRect.width / 2f, h * 0.90f), Color(0xFFBBF7D0), h * 0.032f, maxWidthPx = pRect.width)

        // Right: Animal Cell (flexible rounded membrane + mitochondria + nucleus)
        val aCenter = Offset(w * 0.73f, h * 0.52f)
        drawCircle(Color(0xFF3B82F6).copy(0.24f), h * 0.28f, aCenter)
        drawCircle(Color(0xFF60A5FA), h * 0.28f, aCenter, style = Stroke(5f))
        drawCircle(Color(0xFFF472B6), h * 0.08f * (1f + 0.05f * pulse), aCenter)
        drawOval(Color(0xFFF97316), aCenter + Offset(-w * 0.10f, -h * 0.11f), Size(32f, 16f))
        drawOval(Color(0xFFF97316), aCenter + Offset(w * 0.05f, h * 0.09f), Size(32f, 16f))
        drawCanvasLabel(tr(language, "Animal Cell", "जंतु कोशिका"), Offset(aCenter.x, h * 0.14f), Color(0xFF93C5FD), h * 0.044f)
        drawCanvasLabel(tr(language, "No Cell Wall • Mitochondria", "भित्ति नहीं • माइटोकॉन्ड्रिया"), Offset(aCenter.x, h * 0.90f), Color(0xFFBFDBFE), h * 0.032f, maxWidthPx = w * 0.42f)
    }
}

@Composable
fun WaterCycleMapCanvas(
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
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0C4A6E), Color(0xFF1E3A8A), Color(0xFF0F172A))))

        // Sun
        drawCircle(Color(0xFFFDE047), h * 0.085f, Offset(w * 0.16f, h * 0.18f))
        // Ocean
        drawRect(Color(0xFF0284C7), Offset(0f, h * 0.72f), Size(w * 0.56f, h * 0.28f))
        // Mountain
        val mtn = Path().apply {
            moveTo(w * 0.48f, h * 0.72f)
            lineTo(w * 0.72f, h * 0.34f)
            lineTo(w * 0.98f, h * 0.72f)
            close()
        }
        drawPath(mtn, Color(0xFF475569))
        drawRect(Color(0xFF166534), Offset(w * 0.48f, h * 0.72f), Size(w * 0.52f, h * 0.28f))

        // Cloud
        drawCircle(Color(0xFFE2E8F0), h * 0.075f, Offset(w * 0.58f, h * 0.20f))
        drawCircle(Color(0xFFF1F5F9), h * 0.090f, Offset(w * 0.66f, h * 0.18f))
        drawCircle(Color(0xFFE2E8F0), h * 0.070f, Offset(w * 0.74f, h * 0.21f))

        // Evaporation arrows (ocean -> cloud)
        for (i in 0..2) {
            val t = (progress + i * 0.33f) % 1f
            val x = w * (0.18f + i * 0.10f)
            val y = h * (0.68f - t * 0.38f)
            drawCircle(Color(0xFF7DD3FC).copy(1f - t * 0.6f), 6f, Offset(x, y))
        }
        // Precipitation raindrops
        for (i in 0..4) {
            val t = (progress * 1.4f + i * 0.2f) % 1f
            val x = w * (0.58f + i * 0.045f)
            val y = h * (0.28f + t * 0.34f)
            drawLine(Color(0xFF38BDF8), Offset(x, y), Offset(x - 4f, y + 14f), 4f, StrokeCap.Round)
        }
        drawVectorArrow(Offset(w * 0.70f, h * 0.64f), Offset(w * 0.44f, h * 0.76f), Color(0xFF38BDF8), 5f, 14f)

        drawCanvasLabel(tr(language, "Evaporation ↑", "वाष्पीकरण ↑"), Offset(w * 0.26f, h * 0.50f), Color(0xFFBAE6FD), h * 0.036f, withPillBg = Color(0xFF0F172A))
        drawCanvasLabel(tr(language, "Condensation", "संघनन"), Offset(w * 0.66f, h * 0.08f), Color.White, h * 0.036f)
        drawCanvasLabel(tr(language, "Precipitation ↓", "वर्षण ↓"), Offset(w * 0.84f, h * 0.44f), Color(0xFF7DD3FC), h * 0.036f, withPillBg = Color(0xFF0F172A))
        drawCanvasLabel(tr(language, "River Runoff", "नदी प्रवाह"), Offset(w * 0.60f, h * 0.84f), Color(0xFF86EFAC), h * 0.036f)
    }
}

@Composable
fun CivicsDemocracyCanvas(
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
        drawRect(Brush.verticalGradient(listOf(Color(0xFF1E1B4B), Color(0xFF0F172A))))

        val organs = listOf(
            Triple(Offset(w * 0.50f, h * 0.28f), Color(0xFFF59E0B), tr(language, "Legislature", "विधायिका")),
            Triple(Offset(w * 0.24f, h * 0.68f), Color(0xFF38BDF8), tr(language, "Executive", "कार्यपालिका")),
            Triple(Offset(w * 0.76f, h * 0.68f), Color(0xFF10B981), tr(language, "Judiciary", "न्यायपालिका"))
        )
        val subs = listOf(
            tr(language, "Makes Laws", "कानून बनाती है"),
            tr(language, "Implements Laws", "लागू करती है"),
            tr(language, "Protects Rights", "न्याय व अधिकार")
        )
        // Connecting checks-and-balances triangle
        for (i in 0..2) {
            val a = organs[i].first
            val b = organs[(i + 1) % 3].first
            drawLine(Color(0xFF94A3B8).copy(0.6f), a, b, 4f)
            val p = (progress + i * 0.33f) % 1f
            drawCircle(Color(0xFFFDE047), 7f, Offset(a.x + (b.x - a.x) * p, a.y + (b.y - a.y) * p))
        }
        val active = ((focusIndex.coerceAtLeast(0)) % 3)
        organs.forEachIndexed { idx, (pos, col, title) ->
            val cw = w * 0.30f
            val ch = h * 0.24f
            drawRoundRect(col.copy(if (idx == active) 0.35f else 0.18f), pos - Offset(cw / 2f, ch / 2f), Size(cw, ch), CornerRadius(18f, 18f))
            drawRoundRect(if (idx == active) Color(0xFFFDE047) else col, pos - Offset(cw / 2f, ch / 2f), Size(cw, ch), CornerRadius(18f, 18f), style = Stroke(if (idx == active) 5f else 3f))
            drawCanvasLabel(title, pos + Offset(0f, -12f), Color.White, h * 0.042f, maxWidthPx = cw * 0.90f)
            drawCanvasLabel(subs[idx], pos + Offset(0f, 18f), col, h * 0.032f, maxWidthPx = cw * 0.90f)
        }
        drawCanvasLabel(tr(language, "Checks & Balances • People Elect Representatives", "शक्ति पृथक्करण व लोकतांत्रिक संतुलन"), Offset(w * 0.5f, h * 0.91f), Color(0xFFFEF08A), h * 0.035f, maxWidthPx = w * 0.92f)
    }
}

@Composable
fun GrammarBuilderCanvas(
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
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF134E4A), Color(0xFF0F172A))))

        val blocks = spec.visualNodes.take(4).ifEmpty {
            listOf(
                com.example.data.VisualNode("s", tr(language, "Subject", "कर्ता"), "Aarav", "S", "#38BDF8"),
                com.example.data.VisualNode("v", tr(language, "Verb", "क्रिया"), "learns", "V", "#F59E0B"),
                com.example.data.VisualNode("o", tr(language, "Object", "कर्म"), "Science", "O", "#10B981")
            )
        }
        val count = blocks.size
        val boxW = (w * 0.84f / count) - 14f
        val active = ((progress * count).toInt()) % count
        blocks.forEachIndexed { idx, node ->
            val cx = w * 0.08f + idx * (w * 0.84f / count) + boxW / 2f
            val cy = h * 0.50f
            val col = parseHexColor(node.colorHex, Color(0xFF38BDF8))
            val lift = if (idx == active) -12f else 0f
            drawRoundRect(col.copy(0.24f), Offset(cx - boxW / 2f, cy - h * 0.17f + lift), Size(boxW, h * 0.34f), CornerRadius(18f, 18f))
            drawRoundRect(if (idx == active) Color(0xFFFDE047) else col, Offset(cx - boxW / 2f, cy - h * 0.17f + lift), Size(boxW, h * 0.34f), CornerRadius(18f, 18f), style = Stroke(4f))
            drawCanvasLabel(node.label, Offset(cx, cy - h * 0.04f + lift), Color.White, h * 0.042f, maxWidthPx = boxW * 0.88f)
            drawCanvasLabel(node.subtitle, Offset(cx, cy + h * 0.08f + lift), col, h * 0.032f, maxWidthPx = boxW * 0.88f)
        }
        drawCanvasLabel(spec.visualRelationLabel, Offset(w * 0.5f, h * 0.88f), Color(0xFFFEF08A), h * 0.038f, maxWidthPx = w * 0.90f)
    }
}
