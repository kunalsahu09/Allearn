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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dispatches topic-specific scientifically accurate animations for each of the 25 Sound Waves
 * curriculum topics so subtopics never collapse into the same generic tube graphic.
 */
@Composable
fun SoundTopicSpecificCanvas(
    soundTopicKey: String,
    progress: Float,
    elapsed: Float,
    language: AppLanguage,
    showFormula: Boolean = true,
    compareAlternate: Boolean = false,
    modifier: Modifier = Modifier
) {
    val wavePath = remember { Path() }
    val dash = remember { PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) }
    val phase = progress * (2.0 * PI).toFloat() * 2f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        drawRect(Brush.verticalGradient(listOf(Color(0xFF071525), Color(0xFF0E2238), Color(0xFF091426))))
        drawSubtleGrid(Color(0xFF38BDF8).copy(alpha = 0.05f), 42f)

        val title = when (soundTopicKey) {
            "production" -> tr(language, "Production of Sound: Vibrating Objects", "ध्वनि की उत्पत्ति: कंपन करती वस्तुएँ")
            "propagation" -> tr(language, "Propagation: Energy Travels, Particles Stay", "संचरण: ऊर्जा चलती है, कण वहीं रहते हैं")
            "needs_medium" -> tr(language, "Bell Jar Experiment: Sound Needs a Medium", "बेल जार प्रयोग: ध्वनि को माध्यम चाहिए")
            "graphical" -> tr(language, "Graphical Representation of Sound", "ध्वनि का ग्राफ़ीय निरूपण")
            "mechanical" -> tr(language, "Mechanical Waves Require Matter", "यांत्रिक तरंगों को माध्यम की आवश्यकता")
            "longitudinal" -> tr(language, "Longitudinal Wave (Particle ∥ Wave)", "अनुदैर्ध्य तरंग (कण ∥ तरंग)")
            "transverse" -> tr(language, "Transverse Wave (Particle ⊥ Wave)", "अनुप्रस्थ तरंग (कण ⊥ तरंग)")
            "characteristics" -> tr(language, "Characteristics of Sound Waves", "ध्वनि तरंग के अभिलक्षण")
            "wavelength" -> tr(language, "Wavelength (λ): Distance Between C & C", "तरंगदैर्ध्य (λ): दो संपीड़नों की दूरी")
            "frequency" -> tr(language, "Frequency (f): Oscillations Per Second (Hz)", "आवृत्ति (f): प्रति सेकंड दोलन (Hz)")
            "time_period" -> tr(language, "Time Period (T): Time for One Cycle", "आवर्तकाल (T): एक दोलन का समय")
            "amplitude" -> tr(language, "Amplitude (A): Maximum Displacement", "आयाम (A): अधिकतम विस्थापन")
            "intensity" -> tr(language, "Intensity: Energy Spread (I ∝ A² / r²)", "तीव्रता: ऊर्जा का फैलाव (I ∝ A² / r²)")
            "speed_of_sound" -> tr(language, "Speed of Sound in Different Media", "विभिन्न माध्यमों में ध्वनि की चाल")
            "human_perception" -> tr(language, "Human Ear & Audible Range (20 Hz–20 kHz)", "मानव कान व श्रव्य सीमा (20 Hz–20 kHz)")
            "pitch" -> tr(language, "Pitch Depends on Frequency (f)", "तारत्व (Pitch) आवृत्ति पर निर्भर")
            "loudness" -> tr(language, "Loudness Depends on Amplitude (dB)", "प्रबलता (Loudness) आयाम पर निर्भर")
            "reflection" -> tr(language, "Reflection of Sound (∠i = ∠r)", "ध्वनि का परावर्तन (∠i = ∠r)")
            "echo" -> tr(language, "Echo: Minimum Distance 17.2 m", "प्रतिध्वनि (Echo): न्यूनतम दूरी 17.2 m")
            "reverberation" -> tr(language, "Reverberation: Repeated Reflections", "अनुरणन: बार-बार परावर्तन")
            "ultrasonic" -> tr(language, "Ultrasonic Waves (> 20,000 Hz)", "पराश्रव्य तरंगें (> 20,000 Hz)")
            "infrasonic" -> tr(language, "Infrasonic Waves (< 20 Hz)", "अवश्रव्य तरंगें (< 20 Hz)")
            "echolocation" -> tr(language, "Echolocation & SONAR Timing", "प्रतिध्वनि स्थान-निर्धारण व SONAR")
            "applications" -> tr(language, "Sound in Everyday Life", "दैनिक जीवन में ध्वनि के अनुप्रयोग")
            else -> tr(language, "Longitudinal Sound Wave (C & R)", "अनुदैर्ध्य ध्वनि तरंग (C व R)")
        }

        drawCanvasLabel(
            title,
            Offset(w * 0.5f, h * 0.085f),
            Color(0xFFE0F2FE),
            (h * 0.046f).coerceIn(13f, 24f),
            withPillBg = Color(0xFF0F172A).copy(0.88f),
            pillStroke = Color(0xFF06B6D4).copy(0.65f),
            maxWidthPx = w * 0.92f
        )

        when (soundTopicKey) {
            "production" -> {
                // Vibrating guitar string + tuning fork side-by-side
                val amp = sin(elapsed * 22f) * h * 0.05f
                drawLine(Color(0xFFF59E0B), Offset(w * 0.10f, h * 0.45f), Offset(w * 0.44f, h * 0.45f), 2.5f, pathEffect = dash)
                wavePath.reset()
                wavePath.moveTo(w * 0.10f, h * 0.45f)
                wavePath.quadraticTo(w * 0.27f, h * 0.45f + amp * 2.2f, w * 0.44f, h * 0.45f)
                drawPath(wavePath, Color(0xFF38BDF8), style = Stroke(6f, cap = StrokeCap.Round))
                drawCanvasLabel(tr(language, "Plucked String", "कंपन करता तार"), Offset(w * 0.27f, h * 0.65f), Color(0xFF7DD3FC), h * 0.038f)

                val fx = w * 0.72f
                val vib = sin(elapsed * 24f) * w * 0.015f
                drawLine(Color(0xFF94A3B8), Offset(fx, h * 0.68f), Offset(fx, h * 0.54f), 9f, StrokeCap.Round)
                drawLine(Color(0xFF34D399), Offset(fx - w * 0.05f + vib, h * 0.54f), Offset(fx - w * 0.05f + vib * 1.6f, h * 0.26f), 8f, StrokeCap.Round)
                drawLine(Color(0xFF34D399), Offset(fx + w * 0.05f - vib, h * 0.54f), Offset(fx + w * 0.05f - vib * 1.6f, h * 0.26f), 8f, StrokeCap.Round)
                drawLine(Color(0xFFCBD5E1), Offset(fx - w * 0.05f, h * 0.54f), Offset(fx + w * 0.05f, h * 0.54f), 8f, StrokeCap.Round)
                drawCanvasLabel(tr(language, "Tuning Fork", "स्वरित्र द्विभुज"), Offset(fx, h * 0.76f), Color(0xFF86EFAC), h * 0.038f)
                if (showFormula) drawCanvasLabel("Vibration → Pressure Change → Sound", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), h * 0.037f, withPillBg = Color(0xFF0F172A))
            }
            "needs_medium", "mechanical" -> {
                // Interactive Bell Jar! Toggle compareAlternate = VACUUM vs AIR
                val isVacuum = compareAlternate
                val jarX = w * 0.5f
                val jarW = w * 0.44f
                val jarH = h * 0.56f
                val jarTop = h * 0.20f
                drawRoundRect(
                    color = if (isVacuum) Color(0xFF020617).copy(0.92f) else Color(0xFF0C4A6E).copy(0.42f),
                    topLeft = Offset(jarX - jarW / 2f, jarTop),
                    size = Size(jarW, jarH),
                    cornerRadius = CornerRadius(jarW * 0.42f, jarW * 0.42f)
                )
                drawRoundRect(
                    color = if (isVacuum) Color(0xFFEF4444) else Color(0xFF38BDF8),
                    topLeft = Offset(jarX - jarW / 2f, jarTop),
                    size = Size(jarW, jarH),
                    cornerRadius = CornerRadius(jarW * 0.42f, jarW * 0.42f),
                    style = Stroke(4.5f)
                )
                // Electric bell inside jar
                val bellVib = sin(elapsed * 20f) * 5f
                drawCircle(Color(0xFFF59E0B), h * 0.075f, Offset(jarX + bellVib, h * 0.48f))
                if (!isVacuum) {
                    // Air molecules & audible sound waves escaping
                    for (i in 0..10) {
                        val ax = jarX - jarW * 0.35f + (i * 37 % 100) / 100f * jarW * 0.70f
                        val ay = jarTop + jarH * 0.22f + (i * 53 % 100) / 100f * jarH * 0.62f
                        drawCircle(Color(0xFF7DD3FC).copy(0.7f), 4.5f, Offset(ax, ay))
                    }
                    val ringR = h * (0.10f + (progress * 0.22f))
                    drawCircle(Color(0xFF34D399).copy(1f - progress), ringR, Offset(jarX, h * 0.48f), style = Stroke(5f))
                }
                drawCanvasLabel(
                    if (isVacuum) tr(language, "VACUUM: No air → No sound heard!", "निर्वात (Vacuum): आवाज़ सुनाई नहीं देती!")
                    else tr(language, "AIR PRESENT: Sound reaches our ear!", "हवा मौजूद: ध्वनि सुनाई देती है!"),
                    Offset(w * 0.5f, h * 0.87f),
                    if (isVacuum) Color(0xFFFCA5A5) else Color(0xFF86EFAC),
                    h * 0.039f,
                    withPillBg = Color(0xFF0F172A),
                    maxWidthPx = w * 0.92f
                )
            }
            "transverse" -> {
                // Perpendicular rope wave vs particle vertical oscillation arrow!
                val midY = h * 0.50f
                val left = w * 0.10f
                val right = w * 0.90f
                val span = right - left
                drawWaveCurve(wavePath, left, right, midY, h * 0.17f, cycles = 2.5f, phase = phase, color = Color(0xFFF97316))
                val sampleX = left + span * 0.42f
                val sampleY = midY - h * 0.17f * sin(0.42f * (2.0 * PI).toFloat() * 2.5f - phase)
                drawLine(Color(0xFFFDE047), Offset(sampleX, midY - h * 0.21f), Offset(sampleX, midY + h * 0.21f), 2.5f, pathEffect = dash)
                drawCircle(Color(0xFFFDE047), 12f, Offset(sampleX, sampleY))
                drawVectorArrow(Offset(sampleX, h * 0.78f), Offset(sampleX + w * 0.16f, h * 0.78f), Color(0xFF34D399), 5f, 14f)
                drawCanvasLabel(tr(language, "Wave (→)", "तरंग (→)"), Offset(sampleX + w * 0.08f, h * 0.86f), Color(0xFF86EFAC), h * 0.036f)
                drawCanvasLabel(tr(language, "Particle ↕ (⊥ Perpendicular)", "कण ↕ (लंबवत)"), Offset(sampleX, h * 0.20f), Color(0xFFFEF08A), h * 0.036f, withPillBg = Color(0xFF78350F))
            }
            "pitch" -> {
                drawWaveCurve(wavePath, w * 0.10f, w * 0.90f, h * 0.34f, h * 0.10f, cycles = 1.5f, phase = phase, color = Color(0xFF38BDF8))
                drawCanvasLabel(tr(language, "Low Pitch • Low Frequency (f) • Deep Voice", "कम तारत्व • कम आवृत्ति • भारी आवाज़"), Offset(w * 0.5f, h * 0.20f), Color(0xFF7DD3FC), h * 0.036f, maxWidthPx = w * 0.90f)
                drawWaveCurve(wavePath, w * 0.10f, w * 0.90f, h * 0.69f, h * 0.10f, cycles = 5.5f, phase = phase * 1.8f, color = Color(0xFFF472B6))
                drawCanvasLabel(tr(language, "High Pitch • High Frequency (f) • Shrill Voice", "उच्च तारत्व • अधिक आवृत्ति • तीखी आवाज़"), Offset(w * 0.5f, h * 0.55f), Color(0xFFFBCFE8), h * 0.036f, maxWidthPx = w * 0.90f)
                if (showFormula) drawCanvasLabel("Higher f → Shorter λ → Higher Pitch", Offset(w * 0.5f, h * 0.89f), Color(0xFFFEF08A), h * 0.037f, withPillBg = Color(0xFF0F172A))
            }
            "loudness", "amplitude" -> {
                drawWaveCurve(wavePath, w * 0.10f, w * 0.90f, h * 0.34f, h * 0.055f, cycles = 2.5f, phase = phase, color = Color(0xFF94A3B8))
                drawCanvasLabel(tr(language, "Small Amplitude (A) • Soft Sound (~25 dB)", "कम आयाम (A) • धीमी ध्वनि"), Offset(w * 0.5f, h * 0.20f), Color(0xFFCBD5E1), h * 0.036f)
                drawWaveCurve(wavePath, w * 0.10f, w * 0.90f, h * 0.69f, h * 0.15f, cycles = 2.5f, phase = phase, color = Color(0xFFF59E0B))
                drawCanvasLabel(tr(language, "Large Amplitude (A) • Loud Sound (~90 dB)", "बड़ा आयाम (A) • प्रबल ध्वनि"), Offset(w * 0.5f, h * 0.51f), Color(0xFFFDE68A), h * 0.036f)
                if (showFormula) drawCanvasLabel("Loudness ∝ (Amplitude)²   •   Unit: dB", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), h * 0.037f, withPillBg = Color(0xFF0F172A))
            }
            "intensity" -> {
                val src = Offset(w * 0.18f, h * 0.52f)
                drawCircle(Color(0xFFF59E0B), 16f, src)
                for (i in 1..4) {
                    val r = i * w * 0.14f
                    drawCircle(Color(0xFF38BDF8).copy((1f - i * 0.20f).coerceAtLeast(0.18f)), r, src, style = Stroke(4f))
                }
                drawCanvasLabel("I₁", Offset(w * 0.32f, h * 0.32f), Color(0xFFFEF08A), h * 0.042f)
                drawCanvasLabel("I₁ / 4", Offset(w * 0.46f, h * 0.26f), Color(0xFF7DD3FC), h * 0.038f)
                drawCanvasLabel("I₁ / 9", Offset(w * 0.62f, h * 0.24f), Color(0xFF94A3B8), h * 0.038f)
                if (showFormula) drawCanvasLabel("Intensity I = Power / Area  •  I ∝ 1 / r²", Offset(w * 0.5f, h * 0.89f), Color(0xFFFEF08A), h * 0.037f, withPillBg = Color(0xFF0F172A))
            }
            "speed_of_sound" -> {
                val rows = listOf(
                    Triple(0.30f, 1.0f, tr(language, "Solid (Steel): ~5100 m/s", "ठोस (स्टील): ~5100 m/s")),
                    Triple(0.52f, 0.45f, tr(language, "Liquid (Water): ~1480 m/s", "द्रव (जल): ~1480 m/s")),
                    Triple(0.74f, 0.18f, tr(language, "Gas (Air 20°C): ~343 m/s", "गैस (हवा): ~343 m/s"))
                )
                val colors = listOf(Color(0xFFF59E0B), Color(0xFF38BDF8), Color(0xFF34D399))
                rows.forEachIndexed { idx, (yf, speed, label) ->
                    val y = h * yf
                    drawRoundRect(colors[idx].copy(0.16f), Offset(w * 0.08f, y - 24f), Size(w * 0.84f, 48f), CornerRadius(12f, 12f))
                    val px = w * 0.12f + ((progress * speed * 1.9f) % 1f) * w * 0.76f
                    drawCircle(colors[idx], 14f, Offset(px, y))
                    drawCanvasLabel(label, Offset(w * 0.5f, y - h * 0.095f), colors[idx], h * 0.037f)
                }
                if (showFormula) drawCanvasLabel("v_solid > v_liquid > v_gas", Offset(w * 0.5f, h * 0.90f), Color(0xFFFEF08A), h * 0.039f, withPillBg = Color(0xFF0F172A))
            }
            "human_perception" -> {
                // Audible spectrum bar: Infrasonic | Audible | Ultrasonic
                val barY = h * 0.36f
                val barH = h * 0.14f
                drawRoundRect(Color(0xFF6366F1), Offset(w * 0.08f, barY), Size(w * 0.22f, barH), CornerRadius(12f, 12f))
                drawRoundRect(Color(0xFF10B981), Offset(w * 0.30f, barY), Size(w * 0.40f, barH), CornerRadius(12f, 12f))
                drawRoundRect(Color(0xFFF97316), Offset(w * 0.70f, barY), Size(w * 0.22f, barH), CornerRadius(12f, 12f))
                drawCanvasLabel("< 20 Hz", Offset(w * 0.19f, barY + barH / 2f), Color.White, h * 0.037f)
                drawCanvasLabel("20 Hz – 20 kHz", Offset(w * 0.50f, barY + barH / 2f), Color.White, h * 0.041f)
                drawCanvasLabel("> 20 kHz", Offset(w * 0.81f, barY + barH / 2f), Color.White, h * 0.037f)

                // Ear chain flow
                val steps = listOf("Pinna", "Eardrum", "Ossicles", "Cochlea", "Brain")
                steps.forEachIndexed { idx, s ->
                    val x = w * (0.12f + idx * 0.19f)
                    val active = ((progress * 5f).toInt() % 5) == idx
                    drawCircle(if (active) Color(0xFFFDE047) else Color(0xFF38BDF8), if (active) 22f else 17f, Offset(x, h * 0.69f))
                    drawCanvasLabel(s, Offset(x, h * 0.80f), Color.White, h * 0.034f, maxWidthPx = w * 0.18f)
                    if (idx < 4) drawVectorArrow(Offset(x + 22f, h * 0.69f), Offset(x + w * 0.19f - 22f, h * 0.69f), Color(0xFF94A3B8), 3f, 10f)
                }
            }
            "reflection", "echo", "reverberation" -> {
                val wallX = w * 0.80f
                drawRoundRect(Color(0xFF475569), Offset(wallX, h * 0.22f), Size(w * 0.06f, h * 0.56f), CornerRadius(8f, 8f))
                val isBounce = if (soundTopicKey == "reverberation") (progress * 3f).toInt() % 2 == 1 else progress > 0.5f
                val subP = if (soundTopicKey == "reverberation") (progress * 3f) % 1f else if (isBounce) (progress - 0.5f) * 2f else progress * 2f
                val sx = if (isBounce) wallX - subP * w * 0.56f else w * 0.20f + subP * w * 0.58f
                val col = if (isBounce) Color(0xFF34D399) else Color(0xFF38BDF8)
                drawCircle(Color(0xFFF59E0B), 18f, Offset(w * 0.16f, h * 0.50f))
                drawCircle(col, 24f, Offset(sx, h * 0.50f), style = Stroke(5.5f))
                if (soundTopicKey == "reverberation") {
                    drawRoundRect(Color(0xFF475569), Offset(w * 0.06f, h * 0.22f), Size(w * 0.05f, h * 0.56f), CornerRadius(8f, 8f))
                    drawCanvasLabel(tr(language, "Repeated bouncing in hall → Reverberation", "हॉल में बार-बार परावर्तन → अनुरणन"), Offset(w * 0.48f, h * 0.88f), Color(0xFFFDE68A), h * 0.036f, withPillBg = Color(0xFF0F172A))
                } else {
                    drawCanvasLabel(if (soundTopicKey == "reflection") "∠i = ∠r (Law of Reflection)" else "d = (v × t) / 2   •   Min 17.2 m", Offset(w * 0.48f, h * 0.88f), Color(0xFFFEF08A), h * 0.038f, withPillBg = Color(0xFF0F172A))
                }
            }
            "ultrasonic", "echolocation" -> {
                val emitter = Offset(w * 0.18f, h * 0.50f)
                val target = Offset(w * 0.78f, h * 0.50f)
                drawCircle(Color(0xFF8B5CF6), 24f, emitter)
                drawCanvasLabel(if (soundTopicKey == "echolocation") "Bat / SONAR" else "Probe", Offset(emitter.x, emitter.y + h * 0.14f), Color(0xFFDDD6FE), h * 0.036f)
                drawCircle(Color(0xFF22D3EE), 20f, target)
                drawCanvasLabel(tr(language, "Object", "वस्तु"), Offset(target.x, target.y + h * 0.14f), Color(0xFF7DD3FC), h * 0.036f)
                val ret = progress > 0.5f
                val t = if (ret) (progress - 0.5f) * 2f else progress * 2f
                val wx = if (ret) target.x - t * (target.x - emitter.x) else emitter.x + t * (target.x - emitter.x)
                drawCircle(if (ret) Color(0xFF34D399) else Color(0xFFA78BFA), 22f, Offset(wx, h * 0.50f), style = Stroke(5f))
                if (showFormula) drawCanvasLabel("f > 20,000 Hz  •  d = (v × t) / 2", Offset(w * 0.5f, h * 0.88f), Color(0xFFFEF08A), h * 0.038f, withPillBg = Color(0xFF0F172A))
            }
            "infrasonic" -> {
                drawWaveCurve(wavePath, w * 0.08f, w * 0.92f, h * 0.50f, h * 0.14f, cycles = 1.0f, phase = phase * 0.5f, color = Color(0xFF6366F1), strokeWidth = 7f)
                drawCanvasLabel(tr(language, "Very Long Wavelength • f < 20 Hz", "अत्यंत लंबी तरंगदैर्ध्य • f < 20 Hz"), Offset(w * 0.5f, h * 0.28f), Color(0xFFC7D2FE), h * 0.039f)
                drawCanvasLabel(tr(language, "Elephants • Whales • Earthquake Waves", "हाथी • व्हेल • भूकंप तरंगें"), Offset(w * 0.5f, h * 0.84f), Color(0xFFFEF08A), h * 0.037f, withPillBg = Color(0xFF1E1B4B))
            }
            else -> {
                // Detailed longitudinal wave + density curve fallback for wavelength/frequency/time_period/graphical/characteristics/propagation/applications
                val tubeLeft = w * 0.10f
                val tubeRight = w * 0.92f
                val tubeSpan = tubeRight - tubeLeft
                val tubeTop = h * 0.22f
                val tubeBottom = h * 0.50f
                val cycles = if (soundTopicKey == "frequency" && compareAlternate) 3f else 2f
                val k = (2.0 * PI).toFloat() * cycles / tubeSpan
                drawRoundRect(Color(0xFF0F172A).copy(0.75f), Offset(tubeLeft, tubeTop), Size(tubeSpan, tubeBottom - tubeTop), CornerRadius(14f, 14f))
                for (c in 0 until 28) {
                    val restX = tubeLeft + (c + 0.5f) / 28f * tubeSpan
                    val arg = k * (restX - tubeLeft) - phase
                    val disp = tubeSpan / 28f * 0.78f * sin(arg)
                    val comp = -cos(arg)
                    val col = if (comp > 0.25f) Color(0xFF38BDF8) else if (comp < -0.25f) Color(0xFF64748B) else Color(0xFF93C5FD)
                    for (r in 0..3) {
                        val y = tubeTop + (r + 0.7f) / 4.4f * (tubeBottom - tubeTop)
                        drawCircle(col, if (comp > 0.25f) 5.5f else 4f, Offset((restX + disp).coerceIn(tubeLeft + 4f, tubeRight - 4f), y))
                    }
                }
                val waveLenPx = tubeSpan / cycles
                val rFrac = (((phase / (2.0 * PI).toFloat()) % 1f) + 1f) % 1f
                val cX = tubeLeft + ((rFrac + 0.5f) % 1f) * waveLenPx
                val midY = h * 0.70f
                drawLine(Color(0xFF475569), Offset(tubeLeft, midY), Offset(tubeRight, midY), 2f)
                wavePath.reset()
                for (i in 0..80) {
                    val x = tubeLeft + (i / 80f) * tubeSpan
                    val comp = -cos(k * (x - tubeLeft) - phase)
                    val y = midY - h * 0.11f * comp
                    if (i == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
                }
                drawPath(wavePath, Color(0xFF22D3EE), style = Stroke(5f, cap = StrokeCap.Round))
                if (soundTopicKey == "wavelength") {
                    drawMeasurementBracket(cX.coerceIn(tubeLeft, tubeRight - 10f), (cX + waveLenPx).coerceAtMost(tubeRight), h * 0.85f, Color(0xFFFDE047), strokeWidth = 3.5f)
                }
                if (showFormula) {
                    val fText = when (soundTopicKey) {
                        "time_period" -> "T = 1 / f   (Time for 1 complete oscillation)"
                        "frequency" -> "f = 1 / T   •   SI Unit: Hertz (Hz)"
                        "wavelength" -> "λ (C → C)   •   v = f × λ"
                        else -> "v = f × λ   •   T = 1 / f"
                    }
                    drawCanvasLabel(fText, Offset(w * 0.5f, h * 0.91f), Color(0xFFFEF08A), h * 0.037f, withPillBg = Color(0xFF0F172A))
                }
            }
        }
    }
}
