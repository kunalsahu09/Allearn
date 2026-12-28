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
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * 4-scene scientifically accurate diagram & animation for Plant and Animal Tissues (Class 9 ICSE/CBSE):
 * - Scene 0: Meristematic Tissue (Apical, Intercalary, Lateral growth regions)
 * - Scene 1: Simple Permanent Plant Tissues (Parenchyma, Collenchyma, Sclerenchyma cell walls)
 * - Scene 2: Complex Vascular Tissues (Xylem upward water flow vs Phloem bidirectional food flow)
 * - Scene 3: Animal Tissues (Epithelial, Connective, Muscular, Nervous impulse animation)
 */
@Composable
fun PlantAnimalTissuesCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val activeScene = focusIndex.coerceAtLeast(0) % 4
    val pulse = 0.5f + 0.5f * sin(elapsed * 2.8f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Calm dark-slate laboratory microscope backdrop
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0A1628), Color(0xFF0F2537), Color(0xFF0D1B2A))
            )
        )
        drawSubtleGrid(Color(0xFF38BDF8).copy(alpha = 0.06f), stepDp = 42f)

        val sceneTitle = when (activeScene) {
            0 -> tr(language, "Plant Meristematic Tissue (Active Division)", "विभज्योतक ऊतक (कोशिका विभाजन)")
            1 -> tr(language, "Simple Permanent Plant Tissues", "सरल स्थायी पादप ऊतक")
            2 -> tr(language, "Complex Vascular: Xylem vs Phloem", "जटिल ऊतक: जाइलम व फ्लोएम")
            else -> tr(language, "Animal Tissues: 4 Major Types", "जंतु ऊतक: 4 मुख्य प्रकार")
        }
        drawCanvasLabel(
            text = sceneTitle,
            center = Offset(w * 0.5f, h * 0.09f),
            color = Color(0xFFE0F2FE),
            textSizePx = (h * 0.056f).coerceIn(16f, 28f),
            withPillBg = Color(0xFF0F172A).copy(alpha = 0.85f),
            pillStroke = Color(0xFF38BDF8).copy(alpha = 0.65f),
            maxWidthPx = w * 0.90f
        )

        when (activeScene) {
            0 -> {
                // Plant shoot with Apical, Intercalary, and Lateral Meristem zones
                val stemX = w * 0.28f
                val stemW = w * 0.10f
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF15803D), Color(0xFF22C55E), Color(0xFF166534))),
                    topLeft = Offset(stemX - stemW / 2f, h * 0.24f),
                    size = Size(stemW, h * 0.60f),
                    cornerRadius = CornerRadius(stemW * 0.35f, stemW * 0.35f)
                )
                // Leaves at node
                val leafColor = Color(0xFF4ADE80).copy(alpha = 0.82f)
                drawOval(leafColor, Offset(stemX - w * 0.16f, h * 0.44f), Size(w * 0.13f, h * 0.06f))
                drawOval(leafColor, Offset(stemX + w * 0.03f, h * 0.44f), Size(w * 0.13f, h * 0.06f))

                // Apical zone glow (tip growth)
                val apicalY = h * 0.26f - pulse * h * 0.01f
                drawCircle(Color(0xFFFDE047).copy(alpha = 0.28f + 0.18f * pulse), h * 0.075f, Offset(stemX, apicalY))
                drawCircle(Color(0xFFFACC15), h * 0.032f, Offset(stemX, apicalY))

                // Intercalary zone glow (node)
                val nodeY = h * 0.47f
                drawRoundRect(
                    color = Color(0xFF38BDF8).copy(alpha = 0.35f + 0.20f * pulse),
                    topLeft = Offset(stemX - stemW * 0.62f, nodeY - h * 0.03f),
                    size = Size(stemW * 1.24f, h * 0.06f),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                // Lateral cambium zone glow (stem girth)
                val latY = h * 0.68f
                drawRoundRect(
                    color = Color(0xFFF97316).copy(alpha = 0.32f + 0.18f * pulse),
                    topLeft = Offset(stemX - stemW * 0.66f, latY - h * 0.08f),
                    size = Size(stemW * 1.32f, h * 0.16f),
                    cornerRadius = CornerRadius(12f, 12f)
                )

                // Callouts right side
                val labelX = w * 0.69f
                val maxLabelW = w * 0.48f
                drawVectorArrow(Offset(stemX + w * 0.06f, apicalY), Offset(w * 0.45f, h * 0.27f), Color(0xFFFDE047), strokeWidth = 4f, headLength = 14f)
                drawCanvasLabel(
                    tr(language, "Apical: Increases Height", "शीर्षस्थ: लंबाई बढ़ाता है"),
                    Offset(labelX, h * 0.27f), Color(0xFFFEF08A), h * 0.046f,
                    withPillBg = Color(0xFF1E293B), pillStroke = Color(0xFFFACC15), maxWidthPx = maxLabelW
                )

                drawVectorArrow(Offset(stemX + w * 0.07f, nodeY), Offset(w * 0.45f, h * 0.47f), Color(0xFF38BDF8), strokeWidth = 4f, headLength = 14f)
                drawCanvasLabel(
                    tr(language, "Intercalary: At Nodes / Base", "अंतर्वेशी: पत्तियों के आधार पर"),
                    Offset(labelX, h * 0.47f), Color(0xFFBAE6FD), h * 0.046f,
                    withPillBg = Color(0xFF1E293B), pillStroke = Color(0xFF38BDF8), maxWidthPx = maxLabelW
                )

                drawVectorArrow(Offset(stemX + w * 0.07f, latY), Offset(w * 0.45f, h * 0.68f), Color(0xFFF97316), strokeWidth = 4f, headLength = 14f)
                drawCanvasLabel(
                    tr(language, "Lateral (Cambium): Increases Girth", "पार्श्व: तने की मोटाई बढ़ाता है"),
                    Offset(labelX, h * 0.68f), Color(0xFFFED7AA), h * 0.046f,
                    withPillBg = Color(0xFF1E293B), pillStroke = Color(0xFFF97316), maxWidthPx = maxLabelW
                )
            }

            1 -> {
                // 3-column cross-section: Parenchyma, Collenchyma, Sclerenchyma
                val cols = listOf(
                    Triple(0.19f, Color(0xFF22C55E), tr(language, "Parenchyma", "पैरेनकाइमा")),
                    Triple(0.50f, Color(0xFFF59E0B), tr(language, "Collenchyma", "कॉलेनकाइमा")),
                    Triple(0.81f, Color(0xFFEF4444), tr(language, "Sclerenchyma", "स्क्लेरेनकाइमा"))
                )
                val subs = listOf(
                    tr(language, "Thin wall • Storage", "पतली भित्ति • भंडारण"),
                    tr(language, "Thick corners • Flex", "कोनों पर मोटी • लचीलापन"),
                    tr(language, "Lignified • Dead • Hard", "लिग्निन • मृत • कठोर")
                )
                cols.forEachIndexed { idx, (xf, col, name) ->
                    val cx = w * xf
                    val cy = h * 0.50f
                    drawRoundRect(
                        color = col.copy(alpha = 0.14f),
                        topLeft = Offset(cx - w * 0.135f, h * 0.21f),
                        size = Size(w * 0.27f, h * 0.58f),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    drawRoundRect(
                        color = col.copy(alpha = 0.6f),
                        topLeft = Offset(cx - w * 0.135f, h * 0.21f),
                        size = Size(w * 0.27f, h * 0.58f),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = 3f)
                    )
                    // Draw 4 clustered cells depicting exact wall thickness
                    val r = h * 0.085f
                    val offsets = listOf(
                        Offset(-r * 0.92f, -r * 0.72f),
                        Offset(r * 0.92f, -r * 0.72f),
                        Offset(-r * 0.92f, r * 0.72f),
                        Offset(r * 0.92f, r * 0.72f)
                    )
                    val wallStroke = when (idx) {
                        0 -> 3.5f
                        1 -> 7.5f
                        else -> 13f
                    }
                    offsets.forEach { d ->
                        val cellCenter = Offset(cx + d.x, cy + d.y * 0.9f)
                        drawCircle(col.copy(alpha = if (idx == 2) 0.25f else 0.42f), r * 0.78f, cellCenter)
                        drawCircle(col, r * 0.78f, cellCenter, style = Stroke(width = wallStroke))
                        if (idx != 2) {
                            // Living nucleus + vacuole pulse
                            drawCircle(Color.White.copy(alpha = 0.45f + 0.15f * pulse), r * 0.28f, cellCenter)
                        } else {
                            // Narrow dead lumen
                            drawCircle(Color(0xFF0F172A), r * 0.22f, cellCenter)
                        }
                    }
                    drawCanvasLabel(name, Offset(cx, h * 0.27f), Color.White, h * 0.046f, maxWidthPx = w * 0.25f)
                    drawCanvasLabel(subs[idx], Offset(cx, h * 0.73f), col.copy(alpha = 0.95f), h * 0.036f, bold = false, maxWidthPx = w * 0.25f)
                }
            }

            2 -> {
                // Vascular bundle: Xylem (upward H2O & minerals) vs Phloem (bidirectional food)
                val xCenter = w * 0.30f
                val pCenter = w * 0.70f
                val topY = h * 0.22f
                val botY = h * 0.80f
                val tubeW = w * 0.13f

                // Xylem tube
                drawRoundRect(
                    color = Color(0xFF0284C7).copy(alpha = 0.25f),
                    topLeft = Offset(xCenter - tubeW / 2f, topY),
                    size = Size(tubeW, botY - topY),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = Color(0xFF38BDF8),
                    topLeft = Offset(xCenter - tubeW / 2f, topY),
                    size = Size(tubeW, botY - topY),
                    cornerRadius = CornerRadius(18f, 18f),
                    style = Stroke(width = 5f)
                )
                // Animated water droplets going UP only
                for (i in 0..4) {
                    val t = (progress * 1.4f + i * 0.2f) % 1f
                    val y = botY - 18f - t * (botY - topY - 36f)
                    drawCircle(Color(0xFF7DD3FC), 9f, Offset(xCenter + (if (i % 2 == 0) -14f else 14f), y))
                }
                drawVectorArrow(Offset(xCenter, botY - h * 0.08f), Offset(xCenter, topY + h * 0.08f), Color(0xFF38BDF8), strokeWidth = 5f, headLength = 16f)
                drawCanvasLabel("Xylem", Offset(xCenter, h * 0.27f), Color(0xFFE0F2FE), h * 0.052f, withPillBg = Color(0xFF0C4A6E), pillStroke = Color(0xFF38BDF8))
                drawCanvasLabel(
                    tr(language, "Water & Minerals ↑ (One-way)", "जल व खनिज ↑ (एकदिशा)"),
                    Offset(xCenter, h * 0.86f), Color(0xFF7DD3FC), h * 0.040f, maxWidthPx = w * 0.42f
                )

                // Phloem tube
                drawRoundRect(
                    color = Color(0xFFD97706).copy(alpha = 0.22f),
                    topLeft = Offset(pCenter - tubeW / 2f, topY),
                    size = Size(tubeW, botY - topY),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                drawRoundRect(
                    color = Color(0xFFFBBF24),
                    topLeft = Offset(pCenter - tubeW / 2f, topY),
                    size = Size(tubeW, botY - topY),
                    cornerRadius = CornerRadius(18f, 18f),
                    style = Stroke(width = 5f)
                )
                // Sieve plate dashes
                val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                drawLine(Color(0xFFFDE68A), Offset(pCenter - tubeW / 2f, h * 0.45f), Offset(pCenter + tubeW / 2f, h * 0.45f), strokeWidth = 3f, pathEffect = dash)
                drawLine(Color(0xFFFDE68A), Offset(pCenter - tubeW / 2f, h * 0.62f), Offset(pCenter + tubeW / 2f, h * 0.62f), strokeWidth = 3f, pathEffect = dash)
                // Bidirectional food (sucrose) particles
                for (i in 0..3) {
                    val t = (progress * 1.1f + i * 0.25f) % 1f
                    val yUp = botY - 18f - t * (botY - topY - 36f)
                    val yDown = topY + 18f + t * (botY - topY - 36f)
                    drawCircle(Color(0xFFFDE047), 8f, Offset(pCenter - 16f, yUp))
                    drawCircle(Color(0xFFFB923C), 8f, Offset(pCenter + 16f, yDown))
                }
                drawVectorArrow(Offset(pCenter - 28f, h * 0.58f), Offset(pCenter - 28f, h * 0.34f), Color(0xFFFDE047), strokeWidth = 4f, headLength = 13f)
                drawVectorArrow(Offset(pCenter + 28f, h * 0.34f), Offset(pCenter + 28f, h * 0.58f), Color(0xFFFB923C), strokeWidth = 4f, headLength = 13f)
                drawCanvasLabel("Phloem", Offset(pCenter, h * 0.27f), Color(0xFFFEF3C7), h * 0.052f, withPillBg = Color(0xFF78350F), pillStroke = Color(0xFFFBBF24))
                drawCanvasLabel(
                    tr(language, "Food (Sugars) ↕ (Two-way)", "भोजन (शर्करा) ↕ (द्विदिशा)"),
                    Offset(pCenter, h * 0.86f), Color(0xFFFDE68A), h * 0.040f, maxWidthPx = w * 0.42f
                )
            }

            else -> {
                // 2x2 grid of Animal Tissues
                val items = listOf(
                    Triple(Offset(0.26f, 0.36f), Color(0xFF38BDF8), tr(language, "Epithelial • Protection", "एपिथीलियल • सुरक्षा")),
                    Triple(Offset(0.74f, 0.36f), Color(0xFFEF4444), tr(language, "Connective • Blood/Bone", "संयोजी • रक्त/अस्थि")),
                    Triple(Offset(0.26f, 0.72f), Color(0xFFF97316), tr(language, "Muscular • Movement", "पेशीय • गति")),
                    Triple(Offset(0.74f, 0.72f), Color(0xFFA78BFA), tr(language, "Nervous • Signals", "तंत्रिका • संदेश"))
                )
                items.forEachIndexed { idx, (pos, color, label) ->
                    val cx = w * pos.x
                    val cy = h * pos.y
                    val cw = w * 0.42f
                    val ch = h * 0.28f
                    drawRoundRect(
                        color = color.copy(alpha = 0.14f),
                        topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                        size = Size(cw, ch),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    drawRoundRect(
                        color = color.copy(alpha = 0.78f),
                        topLeft = Offset(cx - cw / 2f, cy - ch / 2f),
                        size = Size(cw, ch),
                        cornerRadius = CornerRadius(18f, 18f),
                        style = Stroke(width = 3f)
                    )
                    when (idx) {
                        0 -> {
                            // Tightly packed epithelial brick sheet
                            for (c in -2..2) {
                                drawRoundRect(
                                    color.copy(alpha = 0.55f),
                                    Offset(cx + c * cw * 0.17f - cw * 0.07f, cy - ch * 0.22f),
                                    Size(cw * 0.14f, ch * 0.34f),
                                    CornerRadius(6f, 6f)
                                )
                                drawCircle(Color.White.copy(0.8f), 5f, Offset(cx + c * cw * 0.17f, cy - ch * 0.05f))
                            }
                        }
                        1 -> {
                            // Floating blood cells in connective matrix
                            for (i in 0..4) {
                                val angle = elapsed * 0.9f + i * 1.25f
                                val px = cx + cos(angle) * cw * 0.28f
                                val py = cy - ch * 0.05f + sin(angle * 1.3f) * ch * 0.16f
                                drawCircle(color.copy(alpha = 0.85f), 11f, Offset(px, py))
                            }
                        }
                        2 -> {
                            // Contracting striated muscle fibers
                            val squeeze = 0.88f + 0.12f * sin(elapsed * 4.2f)
                            for (r in -1..1) {
                                val ry = cy - ch * 0.06f + r * 20f
                                drawLine(color, Offset(cx - cw * 0.34f * squeeze, ry), Offset(cx + cw * 0.34f * squeeze, ry), strokeWidth = 9f, cap = StrokeCap.Round)
                            }
                        }
                        else -> {
                            // Neuron axon with moving electric impulse
                            val soma = Offset(cx - cw * 0.26f, cy - ch * 0.06f)
                            val end = Offset(cx + cw * 0.32f, cy - ch * 0.06f)
                            drawLine(color, soma, end, strokeWidth = 5f, cap = StrokeCap.Round)
                            drawCircle(color, 16f, soma)
                            drawCircle(Color.White, 6f, soma)
                            val sparkX = soma.x + (end.x - soma.x) * ((elapsed * 1.2f) % 1f)
                            drawCircle(Color(0xFFFDE047), 7f, Offset(sparkX, soma.y))
                        }
                    }
                    drawCanvasLabel(
                        text = label,
                        center = Offset(cx, cy + ch * 0.30f),
                        color = Color.White,
                        textSizePx = h * 0.039f,
                        maxWidthPx = cw * 0.92f
                    )
                }
            }
        }
    }
}

/**
 * Physically accurate Simple Harmonic Motion pendulum: θ(t) = θ₀ cos(ωt).
 * Displays live kinetic (KE) and potential (PE) energy bars so students see total mechanical energy stays constant.
 */
@Composable
fun PendulumOscillationCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val arcPath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF0F172A)))
        )
        drawSubtleGrid(Color(0xFF94A3B8).copy(alpha = 0.07f), stepDp = 42f)

        val pivot = Offset(w * 0.42f, h * 0.19f)
        val lengthPx = h * 0.56f
        val maxAngle = 0.58f // ~33 degrees
        val omega = (2.0 * PI).toFloat() // 1 full oscillation per timeline cycle
        val angle = maxAngle * cos(omega * progress)
        val velocityNorm = -sin(omega * progress) // max at mean position (angle = 0)

        val bobX = pivot.x + lengthPx * sin(angle)
        val bobY = pivot.y + lengthPx * cos(angle)
        val bobPos = Offset(bobX, bobY)

        val potentialFrac = (angle * angle) / (maxAngle * maxAngle)
        val kineticFrac = (1f - potentialFrac).coerceIn(0f, 1f)

        // Support ceiling bar
        drawLine(Color(0xFFCBD5E1), Offset(pivot.x - w * 0.22f, pivot.y), Offset(pivot.x + w * 0.22f, pivot.y), strokeWidth = 10f, cap = StrokeCap.Round)

        // Mean position vertical dashed reference
        val dashed = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
        drawLine(
            Color(0xFF38BDF8).copy(alpha = 0.45f),
            pivot,
            Offset(pivot.x, pivot.y + lengthPx + 24f),
            strokeWidth = 2.5f,
            pathEffect = dashed
        )

        // Swing arc trace
        arcPath.reset()
        for (i in 0..32) {
            val a = -maxAngle + (2f * maxAngle) * (i / 32f)
            val px = pivot.x + lengthPx * sin(a)
            val py = pivot.y + lengthPx * cos(a)
            if (i == 0) arcPath.moveTo(px, py) else arcPath.lineTo(px, py)
        }
        drawPath(arcPath, Color(0xFF64748B).copy(alpha = 0.5f), style = Stroke(width = 3f, pathEffect = dashed))

        // Extreme markers A & B
        val leftX = pivot.x - lengthPx * sin(maxAngle)
        val rightX = pivot.x + lengthPx * sin(maxAngle)
        val extY = pivot.y + lengthPx * cos(maxAngle)
        drawCircle(Color(0xFFF59E0B), 7f, Offset(leftX, extY))
        drawCircle(Color(0xFFF59E0B), 7f, Offset(rightX, extY))
        drawCanvasLabel("A (Max PE)", Offset(leftX - w * 0.01f, extY - h * 0.075f), Color(0xFFFDE68A), h * 0.036f)
        drawCanvasLabel("B (Max PE)", Offset(rightX + w * 0.01f, extY - h * 0.075f), Color(0xFFFDE68A), h * 0.036f)
        drawCanvasLabel("O (Mean • Max KE)", Offset(pivot.x, pivot.y + lengthPx + h * 0.12f), Color(0xFF7DD3FC), h * 0.038f, withPillBg = Color(0xFF0C4A6E).copy(0.7f))

        // String & Bob
        drawLine(Color(0xFFE2E8F0), pivot, bobPos, strokeWidth = 4.5f)
        drawCircle(Color(0xFF38BDF8).copy(alpha = 0.28f), h * 0.068f, bobPos)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF7DD3FC), Color(0xFF2563EB)), center = bobPos),
            radius = h * 0.048f,
            center = bobPos
        )
        drawCircle(Color.White, 6f, pivot)

        // Tangential velocity vector arrow
        if (abs(velocityNorm) > 0.12f) {
            val dir = Offset(cos(angle), -sin(angle)) * (velocityNorm * w * 0.11f)
            drawVectorArrow(bobPos, bobPos + dir, Color(0xFF4ADE80), strokeWidth = 5f, headLength = 15f)
        }

        // Right-side Live Energy Conservation Panel
        val panelX = w * 0.72f
        val panelW = w * 0.23f
        val barTop = h * 0.28f
        val barH = h * 0.42f
        drawRoundRect(
            color = Color(0xFF1E293B).copy(alpha = 0.9f),
            topLeft = Offset(panelX - w * 0.02f, h * 0.16f),
            size = Size(panelW + w * 0.04f, h * 0.68f),
            cornerRadius = CornerRadius(16f, 16f)
        )
        drawCanvasLabel(
            tr(language, "Energy", "ऊर्जा"),
            Offset(panelX + panelW / 2f, h * 0.22f),
            Color.White, h * 0.044f
        )

        // PE Bar
        val peW = panelW * 0.34f
        val peX = panelX + panelW * 0.10f
        drawRoundRect(Color(0xFF334155), Offset(peX, barTop), Size(peW, barH), CornerRadius(8f, 8f))
        drawRoundRect(
            Color(0xFFF59E0B),
            Offset(peX, barTop + barH * (1f - potentialFrac)),
            Size(peW, barH * potentialFrac),
            CornerRadius(8f, 8f)
        )
        drawCanvasLabel("PE", Offset(peX + peW / 2f, barTop + barH + h * 0.045f), Color(0xFFFDE68A), h * 0.036f)

        // KE Bar
        val keX = panelX + panelW * 0.56f
        drawRoundRect(Color(0xFF334155), Offset(keX, barTop), Size(peW, barH), CornerRadius(8f, 8f))
        drawRoundRect(
            Color(0xFF22C55E),
            Offset(keX, barTop + barH * (1f - kineticFrac)),
            Size(peW, barH * kineticFrac),
            CornerRadius(8f, 8f)
        )
        drawCanvasLabel("KE", Offset(keX + peW / 2f, barTop + barH + h * 0.045f), Color(0xFF86EFAC), h * 0.036f)

        val thetaDeg = String.format(Locale.US, "%+.0f°", Math.toDegrees(angle.toDouble()))
        drawCanvasLabel(
            "T = 2π√(L/g)  •  θ = $thetaDeg",
            Offset(w * 0.42f, h * 0.08f),
            Color(0xFFE2E8F0),
            h * 0.044f,
            withPillBg = Color(0xFF0F172A).copy(0.85f),
            pillStroke = Color(0xFF38BDF8).copy(0.55f),
            maxWidthPx = w * 0.65f
        )
        drawCanvasLabel(
            "KE + PE = Const",
            Offset(panelX + panelW / 2f, h * 0.79f),
            Color(0xFF93C5FD),
            h * 0.031f
        )
    }
}

/**
 * Scientifically accurate Longitudinal Sound Wave animation:
 * Shows a vibrating source, air molecules oscillating horizontally to form
 * moving Compressions (C) and Rarefactions (R), plus a synchronized displacement wave graph & λ bracket.
 */
@Composable
fun SoundWaveCanvas(
    progress: Float,
    elapsed: Float,
    spec: VisualSpec,
    focusIndex: Int,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val wavePath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xFF071525), Color(0xFF0E2238), Color(0xFF091426)))
        )

        drawCanvasLabel(
            tr(language, "Longitudinal Sound Wave: Compression (C) & Rarefaction (R)", "अनुदैर्ध्य ध्वनि तरंग: संपीड़न (C) व विरलन (R)"),
            Offset(w * 0.5f, h * 0.09f),
            Color(0xFFE0F2FE),
            h * 0.045f,
            withPillBg = Color(0xFF0F172A).copy(0.85f),
            pillStroke = Color(0xFF06B6D4).copy(0.6f),
            maxWidthPx = w * 0.92f
        )

        val tubeLeft = w * 0.14f
        val tubeRight = w * 0.92f
        val tubeSpan = tubeRight - tubeLeft
        val tubeTop = h * 0.22f
        val tubeBottom = h * 0.54f
        val phase = progress * (2.0 * PI).toFloat() * 2f
        val k = (2.0 * PI).toFloat() * 2f / tubeSpan // 2 full wavelengths visible

        // Vibrating speaker cone / tuning source on left
        val coneShift = sin(phase) * w * 0.015f
        drawRoundRect(
            color = Color(0xFF334155),
            topLeft = Offset(w * 0.04f, tubeTop + h * 0.04f),
            size = Size(w * 0.055f, tubeBottom - tubeTop - h * 0.08f),
            cornerRadius = CornerRadius(10f, 10f)
        )
        drawLine(
            color = Color(0xFF38BDF8),
            start = Offset(w * 0.10f + coneShift, tubeTop + h * 0.02f),
            end = Offset(w * 0.10f + coneShift, tubeBottom - h * 0.02f),
            strokeWidth = 7f,
            cap = StrokeCap.Round
        )

        // Air column box
        drawRoundRect(
            color = Color(0xFF0F172A).copy(alpha = 0.72f),
            topLeft = Offset(tubeLeft, tubeTop),
            size = Size(tubeSpan, tubeBottom - tubeTop),
            cornerRadius = CornerRadius(14f, 14f)
        )

        // Oscillating air molecules
        // Displacement: s(x,t) = A sin(kx - phase)
        // Physical density/compression: Δρ ∝ -∂s/∂x = -Ak cos(kx - phase)
        // Molecules bunch together (Compression C) where kx - phase = π (cos = -1, so -cos = +1)
        // Molecules spread apart (Rarefaction R) where kx - phase = 0 (cos = +1, so -cos = -1)
        val cols = 28
        val rows = 5
        val ampPx = tubeSpan / cols * 0.78f
        for (c in 0 until cols) {
            val restX = tubeLeft + (c + 0.5f) / cols * tubeSpan
            val waveArg = k * (restX - tubeLeft) - phase
            val disp = ampPx * sin(waveArg)
            val compression = -cos(waveArg) // +1 = high density (bunching), -1 = low density (spread apart)
            val dotColor = if (compression > 0.25f) Color(0xFF38BDF8) else if (compression < -0.25f) Color(0xFF64748B) else Color(0xFF93C5FD)
            val dotRadius = if (compression > 0.25f) 5.8f else 4.2f
            for (r in 0 until rows) {
                val y = tubeTop + (r + 0.8f) / (rows + 0.6f) * (tubeBottom - tubeTop)
                drawCircle(dotColor.copy(alpha = 0.90f), dotRadius, Offset((restX + disp).coerceIn(tubeLeft + 4f, tubeRight - 4f), y))
            }
        }

        // Markers tracking actual physical Compression (kx - phase = π) and Rarefaction (kx - phase = 0)
        val waveLenPx = tubeSpan / 2f
        val rarefactionShift = ((phase / (2.0 * PI).toFloat()) % 1f) * waveLenPx
        val rFrac = (rarefactionShift / waveLenPx).let { if (it < 0f) it + 1f else it }
        val rX = tubeLeft + rFrac * waveLenPx
        val cX = tubeLeft + ((rFrac + 0.5f) % 1f) * waveLenPx
        val cX2 = cX + waveLenPx
        val rX2 = rX + waveLenPx

        drawCanvasLabel("C", Offset(cX.coerceIn(tubeLeft + 18f, tubeRight - 18f), tubeTop - h * 0.032f), Color(0xFF38BDF8), h * 0.042f, withPillBg = Color(0xFF0C4A6E))
        if (cX2 <= tubeRight - 12f) {
            drawCanvasLabel("C", Offset(cX2, tubeTop - h * 0.032f), Color(0xFF38BDF8), h * 0.042f, withPillBg = Color(0xFF0C4A6E))
        }
        drawCanvasLabel("R", Offset(rX.coerceIn(tubeLeft + 18f, tubeRight - 18f), tubeTop - h * 0.032f), Color(0xFFCBD5E1), h * 0.042f, withPillBg = Color(0xFF1E293B))
        if (rX2 <= tubeRight - 12f) {
            drawCanvasLabel("R", Offset(rX2, tubeTop - h * 0.032f), Color(0xFFCBD5E1), h * 0.042f, withPillBg = Color(0xFF1E293B))
        }

        // Synchronized pressure/density wave graph underneath (crest = Compression C, trough = Rarefaction R)
        val graphMidY = h * 0.74f
        val graphAmp = h * 0.11f
        drawLine(Color(0xFF475569), Offset(tubeLeft, graphMidY), Offset(tubeRight, graphMidY), strokeWidth = 2f)
        wavePath.reset()
        val steps = 80
        for (i in 0..steps) {
            val x = tubeLeft + (i.toFloat() / steps) * tubeSpan
            val compression = -cos(k * (x - tubeLeft) - phase)
            val y = graphMidY - graphAmp * compression
            if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        drawPath(wavePath, Color(0xFF22D3EE), style = Stroke(width = 5f, cap = StrokeCap.Round))

        // Wavelength λ measurement bracket spanning two adjacent physical compressions (C to C)
        val lambdaStart = if (cX2 <= tubeRight - 6f) cX else (cX - waveLenPx * 0.5f).coerceAtLeast(tubeLeft)
        val lambdaEnd = (lambdaStart + waveLenPx).coerceAtMost(tubeRight)
        drawMeasurementBracket(
            startX = lambdaStart,
            endX = lambdaEnd,
            y = h * 0.89f,
            color = Color(0xFFFDE047),
            strokeWidth = 3f
        )
        drawCanvasLabel(
            "λ (Wavelength: C → C)  •  v = f × λ",
            Offset(w * 0.52f, h * 0.945f),
            Color(0xFFFEF08A),
            h * 0.040f,
            withPillBg = Color(0xFF0F172A).copy(0.85f)
        )
    }
}
