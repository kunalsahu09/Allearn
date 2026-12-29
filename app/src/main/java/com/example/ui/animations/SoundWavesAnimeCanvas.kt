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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.AppLanguage
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Original 12-scene anime-inspired educational storytelling demonstration for Sound Waves.
 * Features an original acoustic explorer character ("Aarav") emitting a sound pulse,
 * visualizing particle oscillation, compressions/rarefactions, graphs, media speed, and echo.
 * Note: Strictly original vector character art and scientifically accurate wave physics.
 */
@Composable
fun SoundWavesAnimeCanvas(
    progress: Float,
    elapsed: Float,
    sceneIndex: Int,
    language: AppLanguage,
    showFormula: Boolean = true,
    compareAlternate: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scene = sceneIndex.coerceIn(0, 11)
    val wavePath = remember { Path() }
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Stylish deep-indigo anime sky backdrop with subtle speed lines / halftone glow
        drawRect(
            Brush.verticalGradient(
                listOf(Color(0xFF0A0F2C), Color(0xFF161D4A), Color(0xFF0F2647))
            )
        )
        drawCircle(
            Brush.radialGradient(
                listOf(Color(0xFF38BDF8).copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.24f, h * 0.50f),
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = Offset(w * 0.24f, h * 0.50f)
        )
        // Subtle anime action horizon band
        drawRect(
            color = Color(0xFF071123).copy(alpha = 0.72f),
            topLeft = Offset(0f, h * 0.80f),
            size = Size(w, h * 0.20f)
        )
        drawLine(Color(0xFF38BDF8).copy(0.35f), Offset(0f, h * 0.80f), Offset(w, h * 0.80f), strokeWidth = 2.5f)

        val sceneTitle = when (scene) {
            0 -> tr(language, "Scene 1: Preparing the Sound Pulse", "दृश्य 1: ध्वनि स्पंद की तैयारी")
            1 -> tr(language, "Scene 2: Emitting the Sound Pulse!", "दृश्य 2: ध्वनि स्पंद उत्पन्न!")
            2 -> tr(language, "Scene 3: Vibrating Source", "दृश्य 3: कंपन करता स्रोत")
            3 -> tr(language, "Scene 4: Particles Oscillate in Place", "दृश्य 4: कण अपने स्थान पर दोलन करते हैं")
            4 -> tr(language, "Scene 5: Compressions (C) & Rarefactions (R)", "दृश्य 5: संपीड़न (C) व विरलन (R)")
            5 -> tr(language, "Scene 6: Longitudinal Wave Motion", "दृश्य 6: अनुदैर्ध्य तरंग गति")
            6 -> tr(language, "Scene 7: Wavelength, Frequency & Time Period", "दृश्य 7: तरंगदैर्ध्य, आवृत्ति व आवर्तकाल")
            7 -> tr(language, "Scene 8: Graphical Wave Representation", "दृश्य 8: ध्वनि का ग्राफ़ीय निरूपण")
            8 -> tr(language, "Scene 9: Amplitude & Frequency Effects", "दृश्य 9: आयाम व आवृत्ति का प्रभाव")
            9 -> tr(language, "Scene 10: Speed in Solid, Liquid & Gas", "दृश्य 10: ठोस, द्रव व गैस में चाल")
            10 -> tr(language, "Scene 11: Reflection & Echo", "दृश्य 11: परावर्तन और प्रतिध्वनि (Echo)")
            else -> tr(language, "Scene 12: Core Scientific Summary", "दृश्य 12: मुख्य वैज्ञानिक सिद्धांत")
        }

        drawCanvasLabel(
            text = sceneTitle,
            center = Offset(w * 0.5f, h * 0.09f),
            color = Color(0xFFE0F2FE),
            textSizePx = (h * 0.050f).coerceIn(14f, 26f),
            withPillBg = Color(0xFF0F172A).copy(alpha = 0.88f),
            pillStroke = Color(0xFFF59E0B).copy(alpha = 0.78f),
            maxWidthPx = w * 0.92f
        )

        val phase = progress * (2.0 * PI).toFloat() * 2f

        when (scene) {
            0 -> {
                drawOriginalAnimeExplorer(w * 0.25f, h * 0.56f, h * 0.34f, pulseStrength = 0.2f + 0.15f * sin(elapsed * 4f), charging = true)
                // Calm equilibrium air grid on right
                for (c in 0..9) {
                    for (r in 0..3) {
                        val px = w * 0.44f + c * w * 0.052f
                        val py = h * 0.38f + r * h * 0.09f
                        drawCircle(Color(0xFF94A3B8).copy(0.65f), 4.5f, Offset(px, py))
                    }
                }
                drawCanvasLabel(
                    tr(language, "Air particles at rest (equilibrium)", "हवा के कण संतुलन अवस्था में"),
                    Offset(w * 0.68f, h * 0.75f), Color(0xFFBAE6FD), h * 0.039f, maxWidthPx = w * 0.46f
                )
            }
            1 -> {
                drawOriginalAnimeExplorer(w * 0.20f, h * 0.56f, h * 0.34f, pulseStrength = 1f, charging = false)
                // Dramatic anime concentric sound burst rings
                for (i in 0..3) {
                    val t = (progress * 1.3f + i * 0.25f) % 1f
                    val r = w * 0.05f + t * w * 0.60f
                    drawCircle(
                        color = (if (i % 2 == 0) Color(0xFF38BDF8) else Color(0xFFFDE047)).copy(alpha = (1f - t) * 0.85f),
                        radius = r,
                        center = Offset(w * 0.30f, h * 0.49f),
                        style = Stroke(width = 7f * (1f - t * 0.5f))
                    )
                }
                drawCanvasLabel(
                    tr(language, "PULSE! Energy radiates outward", "ऊर्जा चारों ओर तरंग बनकर फैलती है"),
                    Offset(w * 0.65f, h * 0.88f), Color(0xFFFEF08A), h * 0.042f, withPillBg = Color(0xFF1E293B)
                )
            }
            2 -> {
                drawOriginalAnimeExplorer(w * 0.16f, h * 0.58f, h * 0.28f, pulseStrength = 0.6f, charging = false)
                // Vibrating tuning fork closeup
                val forkX = w * 0.48f
                val forkBaseY = h * 0.72f
                val vib = sin(elapsed * 26f) * w * 0.015f
                drawLine(Color(0xFF94A3B8), Offset(forkX, forkBaseY), Offset(forkX, forkBaseY - h * 0.16f), 11f, StrokeCap.Round)
                drawLine(Color(0xFF38BDF8), Offset(forkX - w * 0.055f + vib, forkBaseY - h * 0.16f), Offset(forkX - w * 0.055f + vib * 1.6f, h * 0.26f), 9f, StrokeCap.Round)
                drawLine(Color(0xFF38BDF8), Offset(forkX + w * 0.055f - vib, forkBaseY - h * 0.16f), Offset(forkX + w * 0.055f - vib * 1.6f, h * 0.26f), 9f, StrokeCap.Round)
                drawLine(Color(0xFFCBD5E1), Offset(forkX - w * 0.055f, forkBaseY - h * 0.16f), Offset(forkX + w * 0.055f, forkBaseY - h * 0.16f), 9f, StrokeCap.Round)
                // Vibration arrows
                drawVectorArrow(Offset(forkX + w * 0.12f, h * 0.36f), Offset(forkX + w * 0.22f, h * 0.36f), Color(0xFFFDE047), 4.5f, 13f)
                drawCanvasLabel(
                    tr(language, "Vibration produces sound", "कंपन से ध्वनि उत्पन्न होती है"),
                    Offset(w * 0.72f, h * 0.45f), Color(0xFFE0F2FE), h * 0.041f, withPillBg = Color(0xFF0C4A6E), maxWidthPx = w * 0.44f
                )
            }
            3 -> {
                // Highlight ONE red tracked particle oscillating around its fixed equilibrium line!
                val rowY = h * 0.47f
                val left = w * 0.10f
                val span = w * 0.80f
                val k = (2.0 * PI).toFloat() * 2f / span
                for (c in 0 until 20) {
                    val restX = left + (c + 0.5f) / 20f * span
                    val disp = span / 20f * 0.70f * sin(k * (restX - left) - phase)
                    val isTracked = c == 9
                    if (isTracked) {
                        drawLine(Color(0xFFFDE047), Offset(restX, h * 0.27f), Offset(restX, h * 0.67f), 2.5f, pathEffect = dash)
                        drawCircle(Color(0xFFF97316).copy(0.32f), 22f, Offset(restX + disp, rowY))
                        drawCircle(Color(0xFFF97316), 12f, Offset(restX + disp, rowY))
                        drawCanvasLabel(
                            tr(language, "Mean Position", "माध्य स्थिति"),
                            Offset(restX, h * 0.24f), Color(0xFFFEF08A), h * 0.036f, withPillBg = Color(0xFF78350F)
                        )
                    } else {
                        drawCircle(Color(0xFF38BDF8).copy(0.82f), 7f, Offset(restX + disp, rowY))
                    }
                }
                drawCanvasLabel(
                    tr(language, "Particles oscillate in place — only ENERGY moves forward!", "कण आगे नहीं जाते — केवल ऊर्जा आगे बढ़ती है!"),
                    Offset(w * 0.5f, h * 0.88f), Color(0xFFFDE68A), h * 0.038f, withPillBg = Color(0xFF0F172A), maxWidthPx = w * 0.92f
                )
            }
            4, 5, 6, 7 -> {
                // Scientifically aligned Longitudinal Wave strip + C/R markers + optional Graph / Formula
                val tubeLeft = w * 0.10f
                val tubeRight = w * 0.92f
                val tubeSpan = tubeRight - tubeLeft
                val tubeTop = h * 0.22f
                val tubeBottom = h * 0.50f
                val k = (2.0 * PI).toFloat() * 2f / tubeSpan
                val cols = 26
                val rows = 4
                val ampPx = tubeSpan / cols * 0.78f
                drawRoundRect(Color(0xFF0F172A).copy(0.75f), Offset(tubeLeft, tubeTop), Size(tubeSpan, tubeBottom - tubeTop), CornerRadius(14f, 14f))
                for (c in 0 until cols) {
                    val restX = tubeLeft + (c + 0.5f) / cols * tubeSpan
                    val arg = k * (restX - tubeLeft) - phase
                    val disp = ampPx * sin(arg)
                    val comp = -cos(arg)
                    val col = if (comp > 0.25f) Color(0xFF38BDF8) else if (comp < -0.25f) Color(0xFF64748B) else Color(0xFF93C5FD)
                    for (r in 0 until rows) {
                        val y = tubeTop + (r + 0.7f) / (rows + 0.4f) * (tubeBottom - tubeTop)
                        drawCircle(col, if (comp > 0.25f) 5.5f else 4f, Offset((restX + disp).coerceIn(tubeLeft + 4f, tubeRight - 4f), y))
                    }
                }
                val waveLenPx = tubeSpan / 2f
                val rFrac = (((phase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
                val rX = tubeLeft + rFrac * waveLenPx
                val cX = tubeLeft + ((rFrac + 0.5f) % 1f) * waveLenPx
                drawCanvasLabel("C", Offset(cX.coerceIn(tubeLeft + 16f, tubeRight - 16f), tubeTop - 16f), Color(0xFF38BDF8), h * 0.042f, withPillBg = Color(0xFF0C4A6E))
                drawCanvasLabel("R", Offset(rX.coerceIn(tubeLeft + 16f, tubeRight - 16f), tubeTop - 16f), Color(0xFFCBD5E1), h * 0.042f, withPillBg = Color(0xFF1E293B))

                if (scene == 5) {
                    drawVectorArrow(Offset(w * 0.22f, h * 0.60f), Offset(w * 0.42f, h * 0.60f), Color(0xFFFDE047), 5f, 15f)
                    drawVectorArrow(Offset(w * 0.42f, h * 0.60f), Offset(w * 0.22f, h * 0.60f), Color(0xFFFDE047), 5f, 15f)
                    drawCanvasLabel(tr(language, "Particle Vibration (⇄)", "कणों का दोलन (⇄)"), Offset(w * 0.32f, h * 0.68f), Color(0xFFFEF08A), h * 0.036f)
                    drawVectorArrow(Offset(w * 0.56f, h * 0.60f), Offset(w * 0.84f, h * 0.60f), Color(0xFF34D399), 5f, 15f)
                    drawCanvasLabel(tr(language, "Wave Travel (→ Parallel)", "तरंग दिशा (→ समानांतर)"), Offset(w * 0.70f, h * 0.68f), Color(0xFF86EFAC), h * 0.036f)
                } else {
                    val midY = h * 0.71f
                    val ampY = h * 0.11f
                    drawLine(Color(0xFF475569), Offset(tubeLeft, midY), Offset(tubeRight, midY), 2f)
                    wavePath.reset()
                    for (i in 0..80) {
                        val x = tubeLeft + (i / 80f) * tubeSpan
                        val comp = -cos(k * (x - tubeLeft) - phase)
                        val y = midY - ampY * comp
                        if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                    }
                    drawPath(wavePath, Color(0xFF22D3EE), style = Stroke(5f, cap = StrokeCap.Round))
                }
                if (scene >= 6 && showFormula) {
                    val formula = if (scene == 6) "v = f × λ   •   T = 1 / f" else "Crest = Compression (C)  •  Trough = Rarefaction (R)"
                    drawCanvasLabel(formula, Offset(w * 0.5f, h * 0.89f), Color(0xFFFEF08A), h * 0.041f, withPillBg = Color(0xFF0F172A), pillStroke = Color(0xFFF59E0B))
                }
            }
            8 -> {
                // Amplitude & Frequency comparison (toggleable highlight via compareAlternate)
                val topY = h * 0.36f
                val botY = h * 0.69f
                val x0 = w * 0.10f
                val x1 = w * 0.90f
                val span = x1 - x0
                val amp1 = if (compareAlternate) h * 0.06f else h * 0.12f
                val amp2 = if (compareAlternate) h * 0.12f else h * 0.06f
                drawWaveCurve(wavePath, x0, x1, topY, amp1, cycles = 2f, phase = phase, color = Color(0xFF38BDF8))
                drawCanvasLabel(
                    if (compareAlternate) tr(language, "Low Amplitude (Soft)", "कम आयाम (धीमी आवाज़)")
                    else tr(language, "High Amplitude (Loud)", "अधिक आयाम (तेज़ आवाज़)"),
                    Offset(w * 0.5f, h * 0.21f), Color(0xFF7DD3FC), h * 0.039f
                )
                drawWaveCurve(wavePath, x0, x1, botY, amp2, cycles = 5f, phase = phase * 1.4f, color = Color(0xFFF97316))
                drawCanvasLabel(
                    tr(language, "High Frequency (High Pitch)", "अधिक आवृत्ति (तीखी आवाज़)"),
                    Offset(w * 0.5f, h * 0.54f), Color(0xFFFED7AA), h * 0.039f
                )
            }
            9 -> {
                // Speed of sound in Solid, Liquid, Gas racing pulses
                val lanes = listOf(
                    Triple(0.30f, Color(0xFFF59E0B), tr(language, "Solid (Steel) • ~5100 m/s", "ठोस (स्टील) • ~5100 m/s")),
                    Triple(0.52f, Color(0xFF38BDF8), tr(language, "Liquid (Water) • ~1480 m/s", "द्रव (जल) • ~1480 m/s")),
                    Triple(0.74f, Color(0xFF94A3B8), tr(language, "Gas (Air) • ~343 m/s", "गैस (हवा) • ~343 m/s"))
                )
                val speeds = listOf(1.0f, 0.45f, 0.18f)
                lanes.forEachIndexed { i, (yf, col, label) ->
                    val y = h * yf
                    drawRoundRect(col.copy(0.18f), Offset(w * 0.08f, y - h * 0.055f), Size(w * 0.84f, h * 0.11f), CornerRadius(12f, 12f))
                    val px = w * 0.10f + ((progress * speeds[i] * 1.8f) % 1f) * w * 0.80f
                    drawCircle(col, 14f, Offset(px, y))
                    drawCanvasLabel(label, Offset(w * 0.50f, y - h * 0.095f), col, h * 0.037f, maxWidthPx = w * 0.86f)
                }
            }
            10 -> {
                // Anime explorer shouting toward cliff -> Echo returns!
                drawOriginalAnimeExplorer(w * 0.18f, h * 0.56f, h * 0.28f, pulseStrength = 0.8f, charging = false)
                // Cliff wall on right
                val cliffPath = Path().apply {
                    moveTo(w * 0.80f, h * 0.80f)
                    lineTo(w * 0.84f, h * 0.24f)
                    lineTo(w * 0.96f, h * 0.20f)
                    lineTo(w * 0.96f, h * 0.80f)
                    close()
                }
                drawPath(cliffPath, Color(0xFF475569))
                val isReturning = progress > 0.5f
                val t = if (isReturning) (progress - 0.5f) * 2f else progress * 2f
                val waveX = if (isReturning) w * 0.81f - t * w * 0.56f else w * 0.25f + t * w * 0.56f
                drawCircle(
                    if (isReturning) Color(0xFF34D399) else Color(0xFF38BDF8),
                    24f,
                    Offset(waveX, h * 0.48f),
                    style = Stroke(6f)
                )
                drawCanvasLabel(
                    if (isReturning) tr(language, "Reflected Echo (←)", "परावर्तित प्रतिध्वनि (←)")
                    else tr(language, "Incident Sound (→)", "आपतित ध्वनि (→)"),
                    Offset(w * 0.52f, h * 0.30f),
                    if (isReturning) Color(0xFF86EFAC) else Color(0xFF7DD3FC),
                    h * 0.042f, withPillBg = Color(0xFF0F172A)
                )
                if (showFormula) {
                    drawCanvasLabel("Echo: d = (v × t) / 2  •  Min d ≈ 17.2 m (t ≥ 0.1 s)", Offset(w * 0.52f, h * 0.89f), Color(0xFFFEF08A), h * 0.036f, withPillBg = Color(0xFF0F172A), maxWidthPx = w * 0.92f)
                }
            }
            else -> {
                // Summary board uniting core Sound Wave laws
                val cards = listOf(
                    Triple("Mechanical", "Needs a medium", Color(0xFF38BDF8)),
                    Triple("Longitudinal", "Particles ⇄ wave →", Color(0xFF22D3EE)),
                    Triple("v = f × λ", "T = 1 / f", Color(0xFFF59E0B)),
                    Triple("Echo ≥ 17.2 m", "v_solid > v_liq > v_gas", Color(0xFF34D399))
                )
                cards.forEachIndexed { i, (t1, t2, col) ->
                    val colIdx = i % 2
                    val rowIdx = i / 2
                    val cx = w * (if (colIdx == 0) 0.28f else 0.72f)
                    val cy = h * (if (rowIdx == 0) 0.36f else 0.67f)
                    val cw = w * 0.40f
                    val ch = h * 0.24f
                    drawRoundRect(col.copy(0.18f), Offset(cx - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(18f, 18f))
                    drawRoundRect(col, Offset(cx - cw / 2f, cy - ch / 2f), Size(cw, ch), CornerRadius(18f, 18f), style = Stroke(3.5f))
                    drawCanvasLabel(t1, Offset(cx, cy - ch * 0.14f), Color.White, h * 0.044f, maxWidthPx = cw * 0.90f)
                    drawCanvasLabel(t2, Offset(cx, cy + ch * 0.20f), col, h * 0.034f, maxWidthPx = cw * 0.90f)
                }
            }
        }
    }
}

private fun DrawScope.drawOriginalAnimeExplorer(
    centerX: Float,
    centerY: Float,
    scaleH: Float,
    pulseStrength: Float,
    charging: Boolean
) {
    // Glowing aura when charging/emitting
    val auraColor = if (charging) Color(0xFFF59E0B) else Color(0xFF38BDF8)
    drawCircle(auraColor.copy(alpha = 0.22f * pulseStrength), scaleH * 0.62f, Offset(centerX, centerY - scaleH * 0.08f))

    // Jacket / torso (clean stylized teal-indigo science explorer jacket)
    val torsoTop = centerY + scaleH * 0.02f
    drawRoundRect(
        color = Color(0xFF1D4ED8),
        topLeft = Offset(centerX - scaleH * 0.24f, torsoTop),
        size = Size(scaleH * 0.48f, scaleH * 0.62f),
        cornerRadius = CornerRadius(24f, 24f)
    )
    // Flowing scarf accent (fluttering right during pulse)
    val scarf = Path().apply {
        moveTo(centerX - scaleH * 0.06f, torsoTop + 6f)
        quadraticTo(
            centerX - scaleH * 0.46f,
            torsoTop + scaleH * (0.04f - 0.10f * pulseStrength),
            centerX - scaleH * 0.62f,
            torsoTop + scaleH * (0.20f + 0.05f * pulseStrength)
        )
        lineTo(centerX - scaleH * 0.56f, torsoTop + scaleH * 0.30f)
        quadraticTo(
            centerX - scaleH * 0.36f,
            torsoTop + scaleH * 0.18f,
            centerX + scaleH * 0.02f,
            torsoTop + 20f
        )
        close()
    }
    drawPath(scarf, Color(0xFFF97316))

    // Extended hand emitter
    val armEnd = Offset(centerX + scaleH * 0.46f, centerY + scaleH * 0.08f)
    drawLine(Color(0xFF3B82F6), Offset(centerX + scaleH * 0.14f, torsoTop + scaleH * 0.14f), armEnd, strokeWidth = scaleH * 0.13f, cap = StrokeCap.Round)
    drawCircle(Color(0xFFFDE68A), scaleH * 0.10f, armEnd)
    drawCircle(auraColor, scaleH * (0.14f + 0.05f * pulseStrength), armEnd, style = Stroke(4f))

    // Head
    val headCenter = Offset(centerX, centerY - scaleH * 0.24f)
    drawCircle(Color(0xFFFED7AA), scaleH * 0.25f, headCenter)

    // Original spiky anime hair silhouette (dark navy with cyan highlight)
    val hair = Path().apply {
        moveTo(headCenter.x - scaleH * 0.27f, headCenter.y - scaleH * 0.02f)
        lineTo(headCenter.x - scaleH * 0.32f, headCenter.y - scaleH * 0.24f)
        lineTo(headCenter.x - scaleH * 0.14f, headCenter.y - scaleH * 0.32f)
        lineTo(headCenter.x + scaleH * 0.02f, headCenter.y - scaleH * 0.40f)
        lineTo(headCenter.x + scaleH * 0.18f, headCenter.y - scaleH * 0.30f)
        lineTo(headCenter.x + scaleH * 0.30f, headCenter.y - scaleH * 0.20f)
        lineTo(headCenter.x + scaleH * 0.24f, headCenter.y - scaleH * 0.04f)
        quadraticTo(headCenter.x, headCenter.y - scaleH * 0.18f, headCenter.x - scaleH * 0.27f, headCenter.y - scaleH * 0.02f)
        close()
    }
    drawPath(hair, Color(0xFF0F172A))
    drawCircle(Color(0xFF38BDF8), scaleH * 0.05f, Offset(headCenter.x + scaleH * 0.10f, headCenter.y - scaleH * 0.04f))
}

internal fun DrawScope.drawWaveCurve(
    path: Path,
    startX: Float,
    endX: Float,
    midY: Float,
    ampY: Float,
    cycles: Float,
    phase: Float,
    color: Color,
    strokeWidth: Float = 5.5f
) {
    path.reset()
    val span = endX - startX
    val steps = 90
    for (i in 0..steps) {
        val x = startX + (i.toFloat() / steps) * span
        val y = midY - ampY * sin((i.toFloat() / steps) * (2.0 * PI).toFloat() * cycles - phase)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawLine(Color(0xFF475569), Offset(startX, midY), Offset(endX, midY), 2f)
    drawPath(path, color, style = Stroke(strokeWidth, cap = StrokeCap.Round))
}
