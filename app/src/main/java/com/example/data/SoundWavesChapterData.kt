package com.example.data

/**
 * Complete LearnVisually AI 2.0 reference chapter for Sound Waves (ICSE Class 9 Physics Ch. 4
 * & CBSE Class 9 Science Ch. 9). Includes all 25 topic-specific visual lessons, an original
 * 12-scene anime-inspired storytelling demonstration, definitions, formulas, misconceptions,
 * revision notes, and a 10-question chapter test.
 */
data class SoundWaveTopicEntry(
    val number: Int,
    val key: String,
    val titleEnglish: String,
    val titleHindi: String,
    val formula: String?,
    val shortDefinitionEnglish: String,
    val explanationHindi: String,
    val realLifeExampleHindi: String,
    val commonMistakeHindi: String,
    val examTipHindi: String,
    val keyPointsEnglish: List<String>,
    val sfxId: String
)

data class SoundFormulaEntry(
    val name: String,
    val formula: String,
    val units: String,
    val noteHindi: String
)

data class SoundMisconception(
    val mythEnglish: String,
    val truthHindi: String
)

object SoundWavesChapterData {

    const val CHAPTER_INTRO_HINDI =
        "ध्वनि (Sound) ऊर्जा का वह रूप है जो हमारे कानों में सुनने की संवेदना पैदा करता है। यह अध्याय आपको दिखाता है कि ध्वनि कंपन से कैसे बनती है, माध्यम के कणों के दोलन से कैसे आगे बढ़ती है, और प्रतिध्वनि (Echo), तारत्व (Pitch), प्रबलता (Loudness) तथा पराश्रव्य (Ultrasonic) तरंगें दैनिक जीवन व तकनीक में कैसे काम करती हैं।"

    val LEARNING_OBJECTIVES: List<String> = listOf(
        "Explain how vibrating objects produce sound and why a material medium is essential.",
        "Distinguish clearly between longitudinal (C & R) and transverse waves.",
        "Apply v = f × λ, T = 1 / f, and echo formula d = (v × t) / 2 in numericals.",
        "Relate frequency to pitch, amplitude to loudness, and energy spread to intensity.",
        "Compare sound speeds in solids, liquids, and gases and identify audible, infrasonic & ultrasonic ranges."
    )

    val DEFINITIONS_AND_FORMULAS: List<SoundFormulaEntry> = listOf(
        SoundFormulaEntry("Wave Speed", "v = f × λ", "m/s", "तरंग की चाल = आवृत्ति × तरंगदैर्ध्य। एक ही माध्यम में चाल लगभग स्थिर रहती है।"),
        SoundFormulaEntry("Time Period", "T = 1 / f", "second (s)", "एक पूर्ण दोलन में लगा समय। आवृत्ति बढ़ने पर आवर्तकाल घटता है।"),
        SoundFormulaEntry("Frequency", "f = N / t  =  1 / T", "Hertz (Hz)", "एक सेकंड में पूरे होने वाले दोलनों की संख्या।"),
        SoundFormulaEntry("Echo Distance", "d = (v × t) / 2", "meter (m)", "आने और जाने दोनों रास्तों के कारण कुल दूरी का आधा लिया जाता है (न्यूनतम 17.2 m)।"),
        SoundFormulaEntry("Intensity", "I ∝ A² / r²", "W/m²", "आयाम दोगुना करने पर तीव्रता चार गुनी हो जाती है; दूरी बढ़ने पर तेज़ी से घटती है।"),
        SoundFormulaEntry("Audible Range", "20 Hz – 20,000 Hz", "Hz", "मनुष्य इसी सीमा की ध्वनि सुन सकता है; 20 Hz से कम अवश्रव्य और 20 kHz से ऊपर पराश्रव्य।")
    )

    val MISCONCEPTIONS: List<SoundMisconception> = listOf(
        SoundMisconception(
            "Air particles travel all the way from the speaker to your ear.",
            "गलत! कण केवल अपनी माध्य स्थिति (mean position) के आगे-पीछे दोलन करते हैं। केवल ऊर्जा व संपीड़न-विरलन का पैटर्न आगे बढ़ता है।"
        ),
        SoundMisconception(
            "Sound travels fastest in air because air feels light.",
            "गलत! ठोस के कण बहुत पास होते हैं, इसलिए ध्वनि ठोस (स्टील ~5960 m/s) में सबसे तेज़ और गैस (वायु ~343 m/s) में सबसे धीमी चलती है।"
        ),
        SoundMisconception(
            "Loudness and Pitch mean the same thing.",
            "गलत! प्रबलता (Loudness) आयाम (Amplitude) से तय होती है, जबकि तारत्व (Pitch) आवृत्ति (Frequency) से तय होता है।"
        ),
        SoundMisconception(
            "Every reflected sound is heard as a clear echo.",
            "गलत! स्पष्ट प्रतिध्वनि के लिए परावर्तित ध्वनि कम-से-कम 0.1 s बाद पहुँचनी चाहिए, यानी दूरी कम-से-कम 17.2 m (22°C वायु में) हो।"
        ),
        SoundMisconception(
            "Sound can travel through outer space vacuum.",
            "गलत! ध्वनि एक यांत्रिक तरंग (mechanical wave) है; निर्वात में कण न होने से वह नहीं चल सकती।"
        )
    )

    val REVISION_NOTES_HINDI: List<String> = listOf(
        "• ध्वनि कंपन से उत्पन्न होती है और इसे संचरण के लिए माध्यम (ठोस, द्रव या गैस) चाहिए।",
        "• वायु में ध्वनि अनुदैर्ध्य यांत्रिक तरंग है — कण तरंग की दिशा के समानांतर (∥) दोलन करते हैं।",
        "• संपीड़न (C) उच्च दाब व अधिक घनत्व का क्षेत्र है; विरलन (R) निम्न दाब व कम घनत्व का क्षेत्र है।",
        "• एक संपीड़न के केंद्र से अगले संपीड़न के केंद्र की दूरी = 1 तरंगदैर्ध्य (λ)।",
        "• मुख्य सूत्र: v = f × λ, T = 1 / f, तथा Echo के लिए d = (v × t) / 2।",
        "• चाल का क्रम: Solid > Liquid > Gas (स्टील ≈ 5960 m/s > जल ≈ 1498 m/s > वायु ≈ 343 m/s)।",
        "• Pitch ∝ Frequency (तीखी आवाज़ = अधिक f) और Loudness ∝ Amplitude² (तेज़ आवाज़ = बड़ा A)।",
        "• स्पष्ट Echo के लिए समय अंतराल ≥ 0.1 s और न्यूनतम दूरी ≈ 17.2 m।",
        "• बार-बार परावर्तन से ध्वनि का बना रहना अनुरणन (Reverberation) कहलाता है।",
        "• < 20 Hz = Infrasonic (हाथी, भूकंप); 20 Hz–20 kHz = Audible; > 20 kHz = Ultrasonic (चमगादड़, SONAR, Ultrasound)।"
    )

    val TOPICS_25: List<SoundWaveTopicEntry> = listOf(
        SoundWaveTopicEntry(
            1, "production", "Production of Sound", "ध्वनि की उत्पत्ति", null,
            "Sound is produced whenever an object vibrates rapidly back and forth.",
            "जब भी कोई वस्तु तेज़ी से आगे-पीछे कंपन (vibration) करती है, तो वह अपने आस-पास के माध्यम के कणों को धक्का देती है और ध्वनि उत्पन्न होती है। जैसे गिटार का तार या ट्यूनिंग फ़ॉर्क।",
            "बोलते समय गले पर उंगली रखें — स्वर रज्जु (vocal cords) का कंपन महसूस होगा।",
            "केवल हिलती हुई वस्तु ही ध्वनि नहीं बनाती; कंपन इतना तेज़ हो (20–20,000 Hz) कि कान सुन सके।",
            "परीक्षा में लिखें: 'Vibration of source is the essential cause of sound.'",
            listOf("Vibrating tuning fork", "Plucked string", "Vocal cords"), "SOUND_VIBRATION"
        ),
        SoundWaveTopicEntry(
            2, "propagation", "Propagation of Sound", "ध्वनि का संचरण", null,
            "Sound energy moves forward by transferring vibrations from one particle to the next.",
            "स्रोत के कंपन से निकट के वायु कण आगे-पीछे दोलन करते हैं और अपनी ऊर्जा अगले कणों को देते हैं। कण अपनी जगह नहीं छोड़ते — केवल ऊर्जा (तरंग) आगे जाती है।",
            "स्टेडियम की 'मैक्सिकन वेव' में लोग अपनी सीट पर ही उठते-बैठते हैं, लेकिन लहर आगे बढ़ती है।",
            "यह न समझें कि हवा के कण स्पीकर से चलकर आपके कान तक पहुँचते हैं।",
            "स्पष्ट लिखें: 'Energy propagates; particles only oscillate about their mean position.'",
            listOf("Energy transfer", "Oscillating particles", "No net displacement"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            3, "needs_medium", "Sound Needs a Medium (Bell Jar)", "ध्वनि को माध्यम की आवश्यकता", null,
            "Sound cannot travel through a vacuum; it requires solid, liquid, or gas particles.",
            "बेल जार प्रयोग में जब पंप से जार की हवा निकाल दी जाती है (निर्वात/vacuum), तो घंटी का हथौड़ा बजते हुए दिखता है पर आवाज़ सुनाई देना बंद हो जाता है।",
            "अंतरिक्ष यात्री चाँद पर आपस में बात करने के लिए रेडियो तरंगों का उपयोग करते हैं।",
            "प्रकाश निर्वात में चल सकता है, पर ध्वनि नहीं। दोनों को एक जैसा न समझें।",
            "Bell Jar experiment को तुलना ('Air' vs 'Vacuum') के साथ चित्र बनाकर समझाएँ।",
            listOf("Bell jar", "Vacuum pump", "Air vs vacuum toggle"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            4, "sound_waves", "Sound Waves: Compressions & Rarefactions", "ध्वनि तरंगें: संपीड़न व विरलन", "C = High P, R = Low P",
            "Sound travels as alternating regions of high density (C) and low density (R).",
            "जब वस्तु आगे बढ़ती है तो हवा के कण पास-पास दब जाते हैं — इसे संपीड़न (Compression, C) कहते हैं। जब वस्तु पीछे हटती है तो कण दूर-दूर फैल जाते हैं — इसे विरलन (Rarefaction, R) कहते हैं।",
            "स्लिंकी स्प्रिंग को आगे-पीछे धक्का देने पर उसमें सघन व विरल हिस्से आगे बढ़ते दिखते हैं।",
            "संपीड़न वहाँ नहीं होता जहाँ कण का विस्थापन अधिकतम हो, बल्कि वहाँ होता है जहाँ कण सबसे अधिक घने जमा हों।",
            "ग्राफ़ व कण चित्र में C को शिखर (crest) और R को गर्त (trough) से मिलाएँ।",
            listOf("Compression (C)", "Rarefaction (R)", "Density variation"), "SOUND_VIBRATION"
        ),
        SoundWaveTopicEntry(
            5, "graphical", "Graphical Representation of Sound", "ध्वनि का ग्राफ़ीय निरूपण", "Density vs Distance",
            "Pressure or density variations of a sound wave are plotted as a smooth sine-like curve.",
            "आरेख में क्षैतिज अक्ष दूरी या समय दिखाता है और ऊर्ध्वाधर अक्ष घनत्व/दाब दिखाता है। उच्च घनत्व (C) ऊपर शिखर (Crest) और निम्न घनत्व (R) नीचे गर्त (Trough) के रूप में दिखता है।",
            "ऑडियो रिकॉर्डिंग ऐप में दिखने वाली लहरें वास्तव में ध्वनि दाब का ग्राफ़ हैं।",
            "ग्राफ़ की आकृति को देखकर यह न सोचें कि हवा के कण ऊपर-नीचे चल रहे हैं; यह दाब का ग्राफ़ है।",
            "Crest = Compression, Trough = Rarefaction, Zero line = Normal density.",
            listOf("Crest = C", "Trough = R", "Mean pressure line"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            6, "mechanical", "Mechanical Waves", "यांत्रिक तरंगें", null,
            "Mechanical waves require material particles (inertia & elasticity) to propagate.",
            "ध्वनि, जल तरंग और भूकंपीय तरंगें यांत्रिक तरंगें हैं क्योंकि वे केवल ठोस, द्रव या गैस माध्यम में ही चल सकती हैं। निर्वात में इनका संचरण असंभव है।",
            "तालाब में पत्थर डालने से बनने वाली लहरें पानी के माध्यम में चलती हैं।",
            "रेडियो, X-ray व प्रकाश विद्युत-चुंबकीय तरंगें हैं — ये यांत्रिक तरंगें नहीं हैं।",
            "Mechanical vs Electromagnetic का 2-बिंदु अंतर याद रखें।",
            listOf("Needs medium", "Particle interactions", "Cannot travel in vacuum"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            7, "longitudinal", "Longitudinal Waves", "अनुदैर्ध्य तरंगें", "Particle Motion ∥ Wave",
            "Particles oscillate parallel to the direction in which the wave travels.",
            "अनुदैर्ध्य तरंगों में माध्यम के कण उसी रेखा के समानांतर (आगे-पीछे) कंपन करते हैं जिस दिशा में ऊर्जा आगे बढ़ती है। वायु में ध्वनि एक अनुदैर्ध्य तरंग है।",
            "स्लिंकी को खींचकर आगे-पीछे धकेलना इसका सबसे सरल उदाहरण है।",
            "लंबाई में दोलन (∥) को अनुप्रस्थ (⊥) से भ्रमित न करें।",
            "Keywords: Parallel oscillation, Compressions (C), Rarefactions (R).",
            listOf("Parallel oscillation", "Alternating C and R", "Sound in air"), "SOUND_VIBRATION"
        ),
        SoundWaveTopicEntry(
            8, "transverse", "Transverse Waves", "अनुप्रस्थ तरंगें", "Particle Motion ⊥ Wave",
            "Particles oscillate perpendicular (90°) to the direction of wave propagation.",
            "अनुप्रस्थ तरंगों में कण तरंग की गति की दिशा के लंबवत (ऊपर-नीचे) दोलन करते हैं। इससे शिखर (Crest) और गर्त (Trough) बनते हैं।",
            "रस्सी का एक सिरा बांधकर दूसरे सिरे को ऊपर-नीचे हिलाने पर अनुप्रस्थ तरंग बनती है।",
            "सामान्य वायु में ध्वनि अनुप्रस्थ नहीं होती; प्रकाश व रस्सी की तरंगें अनुप्रस्थ हैं।",
            "Comparison question: Longitudinal (∥, C/R) vs Transverse (⊥, Crest/Trough).",
            listOf("Perpendicular motion", "Crest & Trough", "Rope / Light wave"), "SOUND_VIBRATION"
        ),
        SoundWaveTopicEntry(
            9, "characteristics", "Characteristics of Sound Waves", "ध्वनि तरंग के अभिलक्षण", "v = fλ, T = 1/f",
            "A sound wave is described by wavelength, frequency, time period, amplitude, speed, and intensity.",
            "हर ध्वनि तरंग को 5 मुख्य गुणों से पहचाना जाता है — तरंगदैर्ध्य (λ), आवृत्ति (f), आवर्तकाल (T), आयाम (A) और चाल (v)। इनसे तय होता है कि ध्वनि कैसी सुनाई देगी।",
            "ढोल की गहरी थाप और बाँसुरी की पतली धुन इन गुणों में अंतर के कारण अलग लगती हैं।",
            "अलग-अलग गुणों की SI इकाइयाँ (m, Hz, s, m/s) आपस में न मिलाएँ।",
            "एक संक्षिप्त सूत्र-तालिका बनाकर सभी प्रतीक व मात्रक याद करें।",
            listOf("λ (m)", "f (Hz)", "T (s)", "A (m)", "v (m/s)"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            10, "wavelength", "Wavelength (λ)", "तरंगदैर्ध्य (λ)", "λ = v / f",
            "The distance between two consecutive compressions (C) or two rarefactions (R).",
            "दो क्रमागत संपीड़नों (या दो क्रमागत विरलनों) के केंद्रों के बीच की दूरी को तरंगदैर्ध्य (λ) कहते हैं। इसका SI मात्रक मीटर (m) है।",
            "यदि किसी तरंग की आवृत्ति 170 Hz और वायु में चाल 340 m/s हो, तो λ = 2 m होगा।",
            "एक संपीड़न से अगले विरलन की दूरी λ नहीं बल्कि λ/2 होती है।",
            "SI Unit: meter (m); Symbol: Greek letter lambda (λ).",
            listOf("C-to-C or R-to-R", "SI unit: m", "Inversely ∝ frequency"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            11, "frequency", "Frequency (f)", "आवृत्ति (f)", "f = N / t = 1 / T",
            "The number of complete oscillations made per second, measured in Hertz (Hz).",
            "एक सेकंड में स्रोत द्वारा किए गए कुल पूर्ण कंपनों या तरंगों की संख्या को आवृत्ति कहते हैं। 1 Hz का अर्थ है प्रति सेकंड 1 दोलन।",
            "यदि कोई मक्खी 1 सेकंड में 500 बार पंख फड़फड़ाए, तो ध्वनि की आवृत्ति 500 Hz होगी।",
            "किसी ध्वनि का माध्यम बदलने पर उसकी आवृत्ति नहीं बदलती; केवल चाल और λ बदलते हैं।",
            "SI Unit: Hertz (Hz) = s⁻¹.",
            listOf("Oscillations per second", "SI unit: Hz", "Controls pitch"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            12, "time_period", "Time Period (T)", "आवर्तकाल (T)", "T = 1 / f",
            "The time taken by a wave or particle to complete one full oscillation.",
            "दो क्रमागत संपीड़नों (या विरलनों) को एक निश्चित बिंदु से गुज़रने में लगने वाला समय आवर्तकाल (T) कहलाता है। इसका SI मात्रक सेकंड (s) है।",
            "यदि आवृत्ति 50 Hz है, तो आवर्तकाल T = 1/50 = 0.02 s होगा।",
            "आवृत्ति और आवर्तकाल एक-दूसरे के व्युत्क्रमानुपाती हैं (f × T = 1)।",
            "Numerical tip: f दिया हो तो तुरंत T = 1/f निकालें।",
            listOf("Time for 1 cycle", "SI unit: s", "Reciprocal of frequency"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            13, "amplitude", "Amplitude (A)", "आयाम (A)", "Loudness ∝ A²",
            "The maximum displacement of a vibrating particle from its mean equilibrium position.",
            "माध्य स्थिति के एक ओर कण के अधिकतम विस्थापन (या अधिकतम दाब परिवर्तन) को आयाम (A) कहते हैं। बड़ा आयाम यानी ज़्यादा ऊर्जा और तेज़ आवाज़।",
            "गिटार का तार जोर से खींचने पर अधिक आयाम व तेज़ ध्वनि उत्पन्न होती है।",
            "ध्यान दें: आयाम का अर्थ पूरी दूरी (ऊपर से नीचे) नहीं बल्कि मध्य रेखा से शिखर की दूरी है।",
            "Compare toggle से Low Amplitude vs High Amplitude का अंतर देखें।",
            listOf("Max displacement", "Controls loudness", "Half peak-to-peak"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            14, "intensity", "Intensity of Sound", "ध्वनि की तीव्रता", "I ∝ A² / r²",
            "The sound energy passing per second through unit area held perpendicular to propagation.",
            "प्रति सेकंड एकांक क्षेत्रफल से गुज़रने वाली ध्वनि ऊर्जा को तीव्रता कहते हैं। यह स्रोत से दूरी बढ़ने पर तेज़ी से घटती है और इसका मात्रक W/m² है।",
            "लाउडस्पीकर से दूर जाने पर ध्वनि ऊर्जा बड़े गोले में फैलती है, इसलिए आवाज़ धीमी पड़ जाती है।",
            "तीव्रता एक भौतिक माप (W/m²) है, जबकि प्रबलता (Loudness) कान की संवेदना है।",
            "Exam point: Intensity is objective; Loudness is subjective.",
            listOf("SI unit: W/m²", "Proportional to A²", "Decreases as 1/r²"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            15, "speed_of_sound", "Speed of Sound in Different Media", "विभिन्न माध्यमों में ध्वनि की चाल", "v = f × λ",
            "Sound travels fastest in solids, slower in liquids, and slowest in gases.",
            "ठोस के कण बहुत पास व दृढ़ता से जुड़े होते हैं, इसलिए वे कंपन तुरंत आगे भेजते हैं (स्टील ≈ 5960 m/s)। जल में ≈ 1498 m/s और सामान्य वायु (20°C) में ≈ 343 m/s।",
            "रेल की पटरी पर कान लगाने से दूर आती ट्रेन की आवाज़ हवा से पहले सुनाई दे जाती है।",
            "तापमान बढ़ने पर हवा में ध्वनि की चाल बढ़ती है (~0.6 m/s प्रति °C)।",
            "Order: Solid > Liquid > Gas. Remember air ≈ 343 m/s at 20°C.",
            listOf("Steel ~5960 m/s", "Water ~1498 m/s", "Air ~343 m/s"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            16, "human_perception", "Human Perception & Audible Range", "मानव कान व श्रव्य सीमा", "20 Hz – 20 kHz",
            "The human ear detects mechanical vibrations between 20 Hz and 20,000 Hz.",
            "ध्वनि बाहरी कान (pinna) से कान के पर्दे (eardrum) को कंपित करती है। तीन छोटी हड्डियाँ कंपन बढ़ाती हैं और कोक्लिया (cochlea) उसे मस्तिष्क तक विद्युत संकेत के रूप में भेजता है।",
            "छोटे बच्चे व कुत्ते 20 kHz से थोड़ी ऊँची आवृत्ति भी सुन सकते हैं।",
            "मनुष्य 20 Hz से नीचे और 20,000 Hz से ऊपर की ध्वनि नहीं सुन सकता।",
            "Audible range: 20 Hz to 20,000 Hz (20 kHz).",
            listOf("Eardrum vibrates", "Cochlea sends signals", "20 Hz–20 kHz range"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            17, "pitch", "Pitch & Frequency", "तारत्व (Pitch) व आवृत्ति", "Higher f → Higher Pitch",
            "Pitch is how high or low a sound feels to our ears, governed by frequency.",
            "उच्च आवृत्ति वाली ध्वनि तीखी (shrill / high pitch) होती है, जैसे सीटी या पक्षी की चहचहाहट। कम आवृत्ति वाली ध्वनि भारी/मोटी (deep / low pitch) होती है, जैसे शेर की दहाड़।",
            "तबले पर कसी झिल्ली की आवाज़ तीखी और ढीली झिल्ली की भारी होती है।",
            "Pitch को Loudness से न मिलाएँ — तेज़ आवाज़ भारी भी हो सकती है।",
            "Compare: High Pitch (many waves/s) vs Low Pitch (fewer waves/s).",
            listOf("Depends on frequency", "High f = shrill", "Low f = deep/bass"), "SOUND_VIBRATION"
        ),
        SoundWaveTopicEntry(
            18, "loudness", "Loudness & Amplitude", "प्रबलता (Loudness) व आयाम", "Measured in dB",
            "Loudness measures how strong a sound feels, determined by amplitude and measured in decibels.",
            "बड़े आयाम वाली ध्वनि ज़्यादा ऊर्जा लाती है और कान को तेज़ (loud) सुनाई देती है। ध्वनि स्तर डेसीबल (dB) में मापा जाता है — सामान्य बातचीत ~60 dB, 85 dB से ऊपर कानों को नुकसान संभव।",
            "फ़ोन का वॉल्यूम बढ़ाने पर स्पीकर के डायफ़्राम का आयाम बढ़ता है।",
            "आवृत्ति वही रहे तो भी आयाम बढ़ने से ध्वनि तेज़ होती है (तीखी नहीं)।",
            "Unit of loudness/sound level: decibel (dB).",
            listOf("Depends on amplitude", "Unit: dB", "Safe limit ~85 dB"), "WAVE_PULSE"
        ),
        SoundWaveTopicEntry(
            19, "reflection", "Reflection of Sound", "ध्वनि का परावर्तन", "∠i = ∠r",
            "Sound bounces off hard smooth surfaces obeying the same laws of reflection as light.",
            "प्रकाश की तरह ध्वनि भी किसी ठोस व चिकनी सतह से टकराकर वापस लौटती है। आपतन कोण और परावर्तन कोण हमेशा बराबर होते हैं (∠i = ∠r)।",
            "मेगाफ़ोन, स्टेथोस्कोप और कॉन्सर्ट हॉल की घुमावदार छत ध्वनि परावर्तन पर काम करते हैं।",
            "ध्वनि परावर्तन के लिए छोटी सतह नहीं बल्कि तरंगदैर्ध्य से बड़ी ठोस सतह चाहिए।",
            "Two laws: ∠i = ∠r and all three rays lie in the same plane.",
            listOf("∠i = ∠r", "Same plane law", "Megaphone & stethoscope"), "ECHO_PING"
        ),
        SoundWaveTopicEntry(
            20, "echo", "Echo & Minimum Distance", "प्रतिध्वनि (Echo)", "d = (v × t) / 2  (≥ 17.2 m)",
            "An echo is a distinct reflected sound heard at least 0.1 s after the original sound.",
            "हमारा मस्तिष्क किसी ध्वनि की अनुभूति 0.1 सेकंड तक याद रखता है। स्पष्ट प्रतिध्वनि सुनने के लिए परावर्तित ध्वनि ≥ 0.1 s बाद आनी चाहिए — वायु (344 m/s) में कुल दूरी 34.4 m, यानी एक तरफ़ की न्यूनतम दूरी 17.2 m।",
            "पहाड़ों की घाटी या खाली बड़े हॉल में चिल्लाने पर आपकी आवाज़ दोबारा सुनाई देती है।",
            "Echo numericals में समय को 2 से भाग देना (या दूरी × 2) कभी न भूलें।",
            "Formula: 2d = v × t ⇒ d = (v × t) / 2; min d ≈ 17.2 m.",
            listOf("Persistence 0.1 s", "Min distance 17.2 m", "2d = v × t"), "ECHO_PING"
        ),
        SoundWaveTopicEntry(
            21, "reverberation", "Reverberation", "अनुरणन (Reverberation)", null,
            "Persistence of sound due to repeated multiple reflections inside an enclosed space.",
            "बड़े बंद हॉल या ऑडिटोरियम में ध्वनि दीवारों व छत से बार-बार टकराती रहती है, जिससे मूल ध्वनि बंद होने के बाद भी गूंज बनी रहती है — इसे अनुरणन कहते हैं।",
            "सिनेमा हॉल व ऑडिटोरियम की दीवारों पर मोटे पर्दे, गद्दीदार सीटें और फ़ाइबर बोर्ड लगाए जाते हैं।",
            "Echo एक अलग दोबारा सुनी गई ध्वनि है; Reverberation लगातार घुलने वाली गूंज है।",
            "Control methods: porous ceilings, curtains, carpets, upholstered seats.",
            listOf("Multiple reflections", "Sound persists", "Absorbers reduce it"), "ECHO_PING"
        ),
        SoundWaveTopicEntry(
            22, "ultrasonic", "Ultrasonic Waves (> 20,000 Hz)", "पराश्रव्य तरंगें (> 20,000 Hz)", "f > 20,000 Hz",
            "High-frequency sound waves above human hearing used in medicine and industry.",
            "20,000 Hz (20 kHz) से अधिक आवृत्ति की ध्वनि को पराश्रव्य तरंगें कहते हैं। ये कम तरंगदैर्ध्य के कारण सीधी किरण की तरह दूर तक जाती हैं और छोटी बाधा से भी टकराती हैं।",
            "अस्पताल में अल्ट्रासाउंड जांच, धातु की दरार खोजना और नाज़ुक पुर्ज़ों की सफ़ाई।",
            "मनुष्य इन्हें नहीं सुन सकता, पर चमगादड़ और डॉल्फ़िन इन्हें उत्पन्न व सुन सकते हैं।",
            "Applications: Echocardiography, Ultrasound imaging, Flaw detection.",
            listOf("f > 20 kHz", "Medical imaging", "Industrial flaw checks"), "ULTRASOUND_PING"
        ),
        SoundWaveTopicEntry(
            23, "infrasonic", "Infrasonic Waves (< 20 Hz)", "अवश्रव्य तरंगें (< 20 Hz)", "f < 20 Hz",
            "Very low-frequency sound waves below human hearing with very long wavelengths.",
            "20 Hz से कम आवृत्ति वाली ध्वनि को अवश्रव्य (Infrasonic) कहते हैं। ये लंबी दूरी तक बहुत कम ऊर्जा खोकर पहुँचती हैं।",
            "हाथी, व्हेल व गैंडे आपस में संदेश भेजने के लिए और भूकंप की शुरुआती तरंगें अवश्रव्य होती हैं।",
            "इनका आयाम बड़ा हो तब भी मनुष्य का कान इन्हें सुन नहीं सकता।",
            "Examples: Simple pendulum (~0.5 Hz), Earthquakes, Elephants, Whales.",
            listOf("f < 20 Hz", "Long wavelength", "Earthquakes & elephants"), "INFRASONIC_HUM"
        ),
        SoundWaveTopicEntry(
            24, "echolocation", "Echolocation & SONAR", "प्रतिध्वनि स्थान-निर्धारण व SONAR", "d = (v × t) / 2",
            "Using ultrasonic echoes to measure distance, direction, and underwater depth.",
            "चमगादड़ अंधेरे में पराश्रव्य ध्वनि भेजते हैं और लौटी प्रतिध्वनि से शिकार व दीवार की दूरी पता कर लेते हैं। जहाज़ इसी सिद्धांत पर SONAR (Sound Navigation And Ranging) का उपयोग समुद्र की गहराई नापने में करते हैं।",
            "समुद्र में 1500 m/s की चाल से अगर SONAR संकेत 4 s में लौटे, तो गहराई = (1500×4)/2 = 3000 m।",
            "SONAR में ध्वनि तरंगें (Ultrasonic) उपयोग होती हैं, रेडियो तरंगें नहीं।",
            "Full form: Sound Navigation And Ranging; uses formula d = (v × t) / 2.",
            listOf("Bats & dolphins", "SONAR depth finding", "Ultrasonic pulses"), "ECHO_PING"
        ),
        SoundWaveTopicEntry(
            25, "applications", "Everyday Applications of Sound", "दैनिक जीवन में ध्वनि के अनुप्रयोग", null,
            "From music and speech to medical diagnosis, navigation, and safety alerts.",
            "ध्वनि का उपयोग केवल बातचीत और संगीत में ही नहीं, बल्कि चिकित्सा (स्टेथोस्कोप, अल्ट्रासाउंड), समुद्री नेविगेशन (SONAR), इंजीनियरिंग (दरार जांच) और आपातकालीन सायरन में भी होता है।",
            "डॉक्टर दिल की धड़कन सुनने के लिए स्टेथोस्कोप में बहु-परावर्तन (multiple reflection) का उपयोग करते हैं।",
            "अधिक शोर (noise pollution > 85 dB) सुनने की क्षमता को नुकसान पहुँचा सकता है।",
            "Connect each application to its physics principle (reflection, resonance, ultrasound).",
            listOf("Stethoscope", "Ultrasound & SONAR", "Music & alarms"), "HISTORY_CHIME"
        )
    )

    fun buildSoundTopicCourse(topicKey: String, language: AppLanguage): TopicCourse {
        val entry = TOPICS_25.firstOrNull { it.key == topicKey } ?: TOPICS_25.first()
        val isHiOnly = language == AppLanguage.HINDI
        val nodes = entry.keyPointsEnglish.mapIndexed { idx, label ->
            val palette = listOf("#38BDF8", "#F59E0B", "#34D399", "#A78BFA", "#F97316")
            VisualNode(
                id = "n_$idx",
                label = label,
                subtitle = entry.explanationHindi.take(120),
                badge = "${idx + 1}",
                colorHex = palette[idx % palette.size]
            )
        }
        val plan = AnimationPlan(
            style = if (entry.key in setOf("needs_medium", "wavelength", "frequency", "time_period", "amplitude", "echo")) {
                AnimationStyle.INTERACTIVE_PHYSICS
            } else {
                AnimationStyle.ANIMATED_DIAGRAM
            },
            matchedTemplate = AnimationTemplate.SOUND_WAVE,
            soundTopicKey = entry.key,
            isExactMatch = true,
            scenes = listOf(
                AnimationScenePlan(
                    sceneNumber = 1,
                    titleEnglish = entry.titleEnglish,
                    titleHindi = entry.titleHindi,
                    descriptionEnglish = entry.shortDefinitionEnglish,
                    descriptionHindi = entry.explanationHindi,
                    soundEffectId = entry.sfxId,
                    formula = entry.formula,
                    labels = entry.keyPointsEnglish
                )
            )
        )
        return TopicCourse(
            id = "sound25_${language.code}_${entry.key}",
            queryText = "${entry.titleEnglish} - Sound Waves",
            topicTitleHindi = if (isHiOnly) entry.titleHindi else "${entry.titleEnglish} • ${entry.titleHindi}",
            topicTitleEnglish = entry.titleEnglish,
            subject = Subject.PHYSICS,
            difficultyLevel = "Class 9 ICSE / CBSE",
            estimatedMinutes = 4,
            shortSummaryHindi = entry.explanationHindi,
            visualSpec = VisualSpec(
                animationTemplate = AnimationTemplate.SOUND_WAVE,
                visualTitleHindi = entry.titleEnglish,
                visualRelationLabel = entry.formula ?: entry.shortDefinitionEnglish,
                cycleMode = true,
                visualNodes = nodes,
                animationPlan = plan
            ),
            lessons = listOf(
                LessonStep(
                    stepNumber = 1,
                    titleHindi = "1. What Is Happening? — ${entry.titleEnglish}",
                    explanationHindi = "चलिए, एक आसान उदाहरण से '${entry.titleEnglish}' को समझते हैं। ${entry.shortDefinitionEnglish} यह प्रक्रिया हमारे आस-पास की दुनिया में ऊर्जा के आगे बढ़ने का तरीका है। ऊपर चल रहे एनीमेशन को शांत मन से देखिए।",
                    importantPoints = listOf("Topic ${entry.number} of 25", entry.titleEnglish, "English Terms + Hindi Explanation"),
                    realLifeExampleHindi = entry.realLifeExampleHindi,
                    formulaOrEquation = entry.formula,
                    keywords = listOf(KeywordMeaning(entry.titleEnglish, entry.shortDefinitionEnglish)),
                    visualFocusIndex = 0,
                    learningObjective = "OBSERVE: Watch the main source object and see where the vibration or wave begins.",
                    whatWhyHowTag = "1/7 • What Is Happening"
                ),
                LessonStep(
                    stepNumber = 2,
                    titleHindi = "2. Real-World Connection",
                    explanationHindi = "अब इसे अपनी रोज़मर्रा की ज़िंदगी से जोड़कर देखिए। ${entry.realLifeExampleHindi} जब हम असली जीवन के उदाहरण से जुड़ते हैं, तो भौतिकी रटनी नहीं पड़ती बल्कि अपने-आप समझ में आती है।",
                    importantPoints = listOf("Connect theory to daily life", entry.titleEnglish),
                    realLifeExampleHindi = entry.realLifeExampleHindi,
                    formulaOrEquation = entry.formula,
                    keywords = emptyList(),
                    visualFocusIndex = 0,
                    learningObjective = "OBSERVE: Compare the animated motion with the real-life example described below.",
                    whatWhyHowTag = "2/7 • Real-Life Example"
                ),
                LessonStep(
                    stepNumber = 3,
                    titleHindi = "3. How Does It Happen? (Slow Motion)",
                    explanationHindi = "अब ऊपर दिए गए एनीमेशन में स्पीड बटन से '0.35× Slow' या '1.25× Close-up' चुनिए। ध्यान से देखिए कि ऊर्जा एक हिस्से से दूसरे हिस्से तक कदम-दर-कदम कैसे आगे बढ़ती है। तीर हमेशा दिशा और पैटर्न दिखा रहे हैं।",
                    importantPoints = entry.keyPointsEnglish,
                    realLifeExampleHindi = entry.realLifeExampleHindi,
                    formulaOrEquation = entry.formula,
                    keywords = emptyList(),
                    visualFocusIndex = 1.coerceAtMost((nodes.size - 1).coerceAtLeast(0)),
                    learningObjective = "OBSERVE: Switch to Slow Motion and follow one arrow or particle carefully.",
                    whatWhyHowTag = "3/7 • How It Works"
                ),
                LessonStep(
                    stepNumber = 4,
                    titleHindi = "4. Key Parts to Notice",
                    explanationHindi = "इस विषय के सबसे ज़रूरी भाग हैं: ${entry.keyPointsEnglish.joinToString(", ")}। नीचे दिए गए रंगीन चिप्स को दबाइए और हर हिस्से का काम अलग से समझिए।",
                    importantPoints = entry.keyPointsEnglish,
                    realLifeExampleHindi = entry.realLifeExampleHindi,
                    formulaOrEquation = entry.formula,
                    keywords = entry.keyPointsEnglish.mapIndexed { idx, pt ->
                        KeywordMeaning(pt, "Key part ${idx + 1} of ${entry.titleEnglish}")
                    },
                    visualFocusIndex = 2.coerceAtMost((nodes.size - 1).coerceAtLeast(0)),
                    learningObjective = "OBSERVE: Tap each colored chip below to inspect that exact part.",
                    whatWhyHowTag = "4/7 • Important Parts"
                ),
                LessonStep(
                    stepNumber = 5,
                    titleHindi = "5. Why Does It Happen? (Simple Hindi)",
                    explanationHindi = entry.explanationHindi,
                    importantPoints = entry.keyPointsEnglish,
                    realLifeExampleHindi = entry.realLifeExampleHindi,
                    formulaOrEquation = entry.formula,
                    keywords = emptyList(),
                    visualFocusIndex = 0,
                    rememberTip = entry.examTipHindi,
                    learningObjective = "OBSERVE: Pause the animation at the peak point and notice the scientific cause.",
                    whatWhyHowTag = "5/7 • Why (Reason)"
                ),
                LessonStep(
                    stepNumber = 6,
                    titleHindi = "6. Scientific Reason & Formula",
                    explanationHindi = "परीक्षा में लिखने के लिए सटीक वैज्ञानिक परिभाषा: \"${entry.shortDefinitionEnglish}\"${if (entry.formula != null) " मुख्य सूत्र है: ${entry.formula}।" else ""} हर प्रतीक का SI मात्रक ज़रूर याद रखें।",
                    importantPoints = listOfNotNull(entry.shortDefinitionEnglish, entry.formula),
                    realLifeExampleHindi = entry.realLifeExampleHindi,
                    formulaOrEquation = entry.formula,
                    keywords = emptyList(),
                    textbookDefinition = entry.shortDefinitionEnglish,
                    visualFocusIndex = 0,
                    learningObjective = "OBSERVE: Link the formula on screen to what is changing in the animation.",
                    whatWhyHowTag = "6/7 • Scientific Rule"
                ),
                LessonStep(
                    stepNumber = 7,
                    titleHindi = "7. Quick Recap & Common Mistake",
                    explanationHindi = "आज की सबसे ज़रूरी बात याद रखें: ${entry.examTipHindi} और इस सामान्य गलती से हमेशा बचें: ${entry.commonMistakeHindi}",
                    importantPoints = listOfNotNull("Avoid common misconception", entry.examTipHindi, entry.formula),
                    realLifeExampleHindi = entry.realLifeExampleHindi,
                    formulaOrEquation = entry.formula,
                    keywords = emptyList(),
                    commonMistake = entry.commonMistakeHindi,
                    rememberTip = entry.examTipHindi,
                    conceptCheckQuestion = "${entry.titleEnglish} को अपने शब्दों में एक उदाहरण सहित बताइए।",
                    visualFocusIndex = (nodes.size - 1).coerceAtLeast(0),
                    learningObjective = "OBSERVE: Replay the scene once silently and explain what you see in your own words.",
                    whatWhyHowTag = "7/7 • Recap & Check"
                )
            ),
            quiz = buildMiniQuizForTopic(entry),
            language = language,
            curriculumContext = CurriculumContext(
                academicSession = "2026–27",
                board = "ICSE / CBSE",
                classLevel = 9,
                textbookTitle = "Sound Waves 2.0 Reference",
                chapterTitle = "Sound Waves",
                topicTitle = entry.titleEnglish,
                learningModeCode = language.code
            )
        )
    }

    /**
     * Exact 8-scene Interactive 2.5D Perspective Bell Jar Physics Classroom requested for
     * "Production & Propagation of Sound" — teaching-first pacing (no auto-rush),
     * synchronized metallic ELECTRIC_BELL + VACUUM_PUMP SFX, exact Hindi narration.
     */
    fun buildBellJarClassroomCourse(language: AppLanguage): TopicCourse {
        data class ClassroomScene(
            val titleEn: String,
            val narrationHi: String,
            val observeHint: String,
            val definitionEn: String,
            val realLifeHi: String,
            val mistakeHi: String,
            val formula: String?,
            val sfxId: String
        )

        val scenes = listOf(
            ClassroomScene(
                titleEn = "Enter the Science Lab",
                narrationHi = "आज हम जानेंगे कि Sound कैसे पैदा होती है और एक जगह से दूसरी जगह तक कैसे पहुँचती है। इसके लिए हम एक खास प्रयोग देखेंगे।",
                observeHint = "OBSERVE: Drag the lab to orbit around the Glass Bell Jar, Electric Bell, Vacuum Pump, connecting tube & Pressure Gauge.",
                definitionEn = "Bell Jar Setup: An electric bell suspended inside a sealed glass jar connected to a vacuum pump and pressure gauge.",
                realLifeHi = "यह वही प्रयोग है जो कक्षा 9 की ICSE/CBSE प्रयोगशाला में दिखाया जाता है कि ध्वनि को माध्यम चाहिए।",
                mistakeHi = "घंटी को सिर्फ सजावट न समझें — काँच के जार के अंदर हवा भरी हुई है जो ध्वनि को बाहर ले जाती है।",
                formula = null,
                sfxId = "STEP_CHIME"
            ),
            ClassroomScene(
                titleEn = "The Electric Bell Starts Buzzing",
                narrationHi = "देखो, जब इलेक्ट्रिक बेल का हथौड़ा तेजी से बेल से टकराता है, तो बेल में कंपन पैदा होता है। इसी कंपन के कारण ध्वनि उत्पन्न होती है।",
                observeHint = "OBSERVE: Watch the brass hammer strike the bell rapidly and the sound rings expand outward — Vibration → Sound.",
                definitionEn = "PRODUCTION OF SOUND: Rapid back-and-forth vibration of a source pushes nearby air particles and produces sound.",
                realLifeHi = "स्कूल की घंटी या गिटार के तार को छूने पर आपको उसका कंपन उंगली पर महसूस होता है।",
                mistakeHi = "बिना कंपन के कोई भी ध्वनि उत्पन्न नहीं हो सकती।",
                formula = "Vibration → Sound",
                sfxId = "ELECTRIC_BELL"
            ),
            ClassroomScene(
                titleEn = "Show the Air Molecules",
                narrationHi = "अब कैमरा हवा के अंदर जा रहा है। यहाँ छोटे-छोटे molecules मौजूद हैं। जब बेल कंपन करती है, तो पास के molecules भी आगे-पीछे हिलने लगते हैं।",
                observeHint = "OBSERVE: Follow the single RED molecule — it only oscillates back-and-forth around its home line; it NEVER travels to the ear!",
                definitionEn = "Particles of the medium oscillate about their mean position and pass vibrational energy to neighbouring particles.",
                realLifeHi = "स्टेडियम की 'मैक्सिकन वेव' में लोग अपनी सीट पर उठते-बैठते हैं पर लहर पूरे स्टेडियम में घूमती है।",
                mistakeHi = "हवा के कण स्पीकर या घंटी से चलकर आपके कान तक कभी नहीं जाते।",
                formula = "Energy moves, particles oscillate",
                sfxId = "ELECTRIC_BELL"
            ),
            ClassroomScene(
                titleEn = "Compression (High Pressure)",
                narrationHi = "जब हवा के कण एक-दूसरे के पास आ जाते हैं, तो उस क्षेत्र को Compression कहते हैं। यहाँ pressure ज्यादा होता है।",
                observeHint = "OBSERVE: Notice the golden crowded bands marked 'C' — particles are pressed close together (High Pressure & Density).",
                definitionEn = "COMPRESSION (C): A region in a longitudinal wave where particles of the medium are crowded together, causing high pressure and high density.",
                realLifeHi = "स्लिंकी स्प्रिंग को आगे धकेलने पर जहाँ छल्ले सबसे पास दब जाते हैं, वही संपीड़न (Compression) है।",
                mistakeHi = "जहाँ कण सबसे ज़्यादा खिसकते हैं वहाँ Compression नहीं होता; जहाँ वे पास जमा होते हैं वहाँ Compression होता है।",
                formula = "Compression (C) = High Pressure",
                sfxId = "SOUND_VIBRATION"
            ),
            ClassroomScene(
                titleEn = "Rarefaction (Low Pressure)",
                narrationHi = "जब हवा के कण एक-दूसरे से दूर हो जाते हैं, तो उस क्षेत्र को Rarefaction कहते हैं। यहाँ pressure कम होता है।",
                observeHint = "OBSERVE: Notice the cool blue spread-out bands marked 'R' — particles move far apart (Low Pressure & Density).",
                definitionEn = "RAREFACTION (R): A region in a longitudinal wave where particles of the medium are spread apart, causing low pressure and low density.",
                realLifeHi = "जब ट्यूनिंग फ़ॉर्क की भुजा पीछे हटती है, तो वहाँ हवा फैलती है और विरलन (Rarefaction) बनता है।",
                mistakeHi = "Compression और Rarefaction हमेशा बारी-बारी से आगे बढ़ते हैं।",
                formula = "Rarefaction (R) = Low Pressure",
                sfxId = "SOUND_VIBRATION"
            ),
            ClassroomScene(
                titleEn = "Complete Longitudinal Wave",
                narrationHi = "ध्यान दो, हवा के कण आगे-पीछे कंपन कर रहे हैं, लेकिन ध्वनि की तरंग आगे बढ़ रही है। इसलिए Sound Wave को Longitudinal Wave कहते हैं।",
                observeHint = "OBSERVE: Compare the horizontal particle oscillation with the green Wave Direction arrow and the synced Density Graph (Crest = C, Trough = R).",
                definitionEn = "LONGITUDINAL WAVE: A wave in which particle oscillation is parallel (∥) to the direction of wave propagation.",
                realLifeHi = "वायु में ध्वनि तरंगें हमेशा अनुदैर्ध्य (Longitudinal) यांत्रिक तरंगें होती हैं।",
                mistakeHi = "दाब ग्राफ़ ऊपर-नीचे दिखता है, पर हवा के कण ऊपर-नीचे नहीं बल्कि आगे-पीछे हिलते हैं।",
                formula = "Particle motion ∥ Wave direction",
                sfxId = "WAVE_PULSE"
            ),
            ClassroomScene(
                titleEn = "Bell Jar Vacuum Experiment",
                narrationHi = "अब हम बेल जार से हवा निकाल रहे हैं। ध्यान से देखो, बेल अभी भी कंपन कर रही है, लेकिन बाहर सुनाई देने वाली आवाज धीरे-धीरे कम हो रही है। ऐसा इसलिए होता है क्योंकि ध्वनि को आगे बढ़ने के लिए माध्यम चाहिए।",
                observeHint = "OBSERVE: Watch Pressure drop 1.0 → 0.0 atm, air molecules vanish, the bell STILL visibly vibrates, while audible sound fades to 0%!",
                definitionEn = "Sound is a mechanical wave: removing air (creating a vacuum) stops sound transmission even though the bell continues vibrating.",
                realLifeHi = "अंतरिक्ष में निर्वात (Vacuum) होता है, इसलिए अंतरिक्ष यात्री रेडियो तरंगों से बात करते हैं।",
                mistakeHi = "बेल बंद नहीं होती — सिर्फ माध्यम (हवा) निकलने से आवाज़ बाहर नहीं पहुँच पाती।",
                formula = "Vacuum = No Medium → No Sound",
                sfxId = "VACUUM_PUMP"
            ),
            ClassroomScene(
                titleEn = "Final Recap: How Sound Travels",
                narrationHi = "तो आज हमने सीखा कि कंपन से ध्वनि पैदा होती है। ध्वनि माध्यम के कणों के कंपन के जरिए आगे बढ़ती है और Longitudinal Wave के रूप में यात्रा करती है।",
                observeHint = "OBSERVE: Trace all 4 highlighted recap stages: Vibrating Bell → Air Molecules → C & R → Longitudinal Sound Wave.",
                definitionEn = "Summary Chain: Vibrating Bell → Oscillating Air Molecules → Alternating Compression (C) & Rarefaction (R) → Longitudinal Sound Wave.",
                realLifeHi = "अब आप कक्षा 9 में Bell Jar प्रयोग और Longitudinal Wave दोनों आसानी से समझा सकते हैं।",
                mistakeHi = "मुख्य अंतर याद रखें: प्रकाश निर्वात में चल सकता है, ध्वनि नहीं।",
                formula = "Bell → Molecules → C & R → Wave",
                sfxId = "ELECTRIC_BELL"
            )
        )

        val lessons = scenes.mapIndexed { idx, sc ->
            LessonStep(
                stepNumber = idx + 1,
                titleHindi = "${idx + 1}. ${sc.titleEn}",
                explanationHindi = sc.narrationHi,
                importantPoints = listOf(sc.titleEn, sc.definitionEn, sc.formula ?: "Interactive Bell Jar Lab"),
                realLifeExampleHindi = sc.realLifeHi,
                formulaOrEquation = sc.formula,
                keywords = when (idx) {
                    1 -> listOf(KeywordMeaning("Vibration", "वस्तु का आगे-पीछे तेजी से हिलना"))
                    2 -> listOf(KeywordMeaning("Air Molecules", "हवा के सूक्ष्म कण जो अपनी जगह दोलन करते हैं"))
                    3 -> listOf(KeywordMeaning("Compression (C)", "कणों के पास आने से उच्च दाब का क्षेत्र"))
                    4 -> listOf(KeywordMeaning("Rarefaction (R)", "कणों के दूर जाने से निम्न दाब का क्षेत्र"))
                    5 -> listOf(KeywordMeaning("Longitudinal Wave", "कणों की गति ∥ तरंग की दिशा"))
                    6 -> listOf(KeywordMeaning("Vacuum", "वह स्थान जहाँ कोई हवा या माध्यम नहीं होता"))
                    else -> listOf(KeywordMeaning("Bell Jar", "काँच का पारदर्शी जार जिसमें हवा निकाली जा सकती है"))
                },
                textbookDefinition = sc.definitionEn,
                commonMistake = sc.mistakeHi,
                rememberTip = "Use Slow Motion (0.35×) and Drag-to-Orbit to inspect every detail at your own pace.",
                conceptCheckQuestion = if (idx == 6) {
                    "निर्वात होने पर भी इलेक्ट्रिक बेल क्यों हिलती रहती है, पर आवाज़ क्यों नहीं आती?"
                } else {
                    "इस दृश्य में आपने मुख्य रूप से क्या बदलते देखा?"
                },
                visualFocusIndex = idx % 4,
                learningObjective = sc.observeHint,
                whatWhyHowTag = "Bell Jar Lab • Scene ${idx + 1} / 8"
            )
        }

        val plan = AnimationPlan(
            style = AnimationStyle.INTERACTIVE_PHYSICS,
            matchedTemplate = AnimationTemplate.SOUND_WAVE,
            soundTopicKey = "bell_jar_classroom",
            isExactMatch = true,
            scenes = scenes.mapIndexed { idx, sc ->
                AnimationScenePlan(
                    sceneNumber = idx + 1,
                    titleEnglish = sc.titleEn,
                    titleHindi = sc.titleEn,
                    descriptionEnglish = sc.definitionEn,
                    descriptionHindi = sc.narrationHi,
                    soundEffectId = sc.sfxId,
                    formula = sc.formula
                )
            }
        )

        return TopicCourse(
            id = "bell_jar_classroom_8_${language.code}",
            queryText = "Bell Jar Classroom Production and Propagation of Sound",
            topicTitleHindi = "Bell Jar Lab: Production & Propagation of Sound",
            topicTitleEnglish = "Production & Propagation of Sound (8 Scenes)",
            subject = Subject.PHYSICS,
            difficultyLevel = "Class 9 ICSE / CBSE",
            estimatedMinutes = 8,
            shortSummaryHindi = "8 दृश्यों की इंटरैक्टिव 2.5D पर्सपेक्टिव फिजिक्स लैब: इलेक्ट्रिक बेल कंपन, हवा के अणु, Compression / Rarefaction, Longitudinal Wave और Vacuum Sound Fade।",
            visualSpec = VisualSpec(
                animationTemplate = AnimationTemplate.SOUND_WAVE,
                visualTitleHindi = "Bell Jar Physics Classroom (2.5D Perspective)",
                visualRelationLabel = "Vibration → Air Molecules → C & R → Longitudinal Wave",
                cycleMode = true,
                visualNodes = listOf(
                    VisualNode("bj1", "Electric Bell", "हथौड़ा टकराने से बेल में कंपन और ध्वनि उत्पन्न होती है।", "B", "#F59E0B"),
                    VisualNode("bj2", "Compression (C)", "उच्च दाब व घनत्व वाला सघन क्षेत्र।", "C", "#FBBF24"),
                    VisualNode("bj3", "Rarefaction (R)", "निम्न दाब व घनत्व वाला विरल क्षेत्र।", "R", "#38BDF8"),
                    VisualNode("bj4", "Vacuum Fade", "हवा निकलते ही आवाज़ 0% हो जाती है।", "V", "#34D399")
                ),
                animationPlan = plan
            ),
            lessons = lessons,
            quiz = CHAPTER_TEST_10.take(5),
            language = language,
            curriculumContext = CurriculumContext(
                academicSession = "2026–27",
                board = "ICSE / CBSE",
                classLevel = 9,
                textbookTitle = "Sound Waves Interactive Lab",
                chapterTitle = "Sound Waves",
                topicTitle = "Bell Jar Classroom (8 Scenes)",
                learningModeCode = language.code
            )
        )
    }

    private fun buildMiniQuizForTopic(entry: SoundWaveTopicEntry): List<QuizQuestion> = listOf(
        QuizQuestion(
            questionHindi = "What is the key idea of '${entry.titleEnglish}'?",
            options = listOf(
                entry.shortDefinitionEnglish,
                "Sound travels fastest in outer space vacuum.",
                "Air particles travel permanently from source to ear.",
                "Light and sound have identical speeds in air."
            ),
            correctIndex = 0,
            explanationHindi = entry.explanationHindi
        ),
        QuizQuestion(
            questionHindi = "Which formula or rule belongs to this chapter?",
            options = listOf("v = f × λ", "F = m / a", "V = I / R", "E = m × g"),
            correctIndex = 0,
            explanationHindi = "तरंग की चाल v = आवृत्ति (f) × तरंगदैर्ध्य (λ) होती है।"
        )
    )

    /**
     * Original 12-scene anime-inspired educational storytelling course featuring Aarav,
     * an original acoustic explorer demonstrating wave physics step by step.
     */
    fun buildAnimeSoundCourse(language: AppLanguage): TopicCourse {
        val sceneDefs = listOf(
            Triple("Scene 1: Preparing the Pulse", "दृश्य 1: ध्वनि स्पंद की तैयारी", "हमारा खोजकर्ता आरव (Aarav) एक शांत माध्यम में ध्वनि स्पंद छोड़ने के लिए तैयार है। ध्वनि बनाने के लिए ऊर्जा और कंपन की आवश्यकता होती है।"),
            Triple("Scene 2: Emitting the Pulse!", "दृश्य 2: ध्वनि स्पंद उत्पन्न!", "आरव ऊर्जा के साथ स्पंद छोड़ता है। यह ऊर्जा आस-पास के वायु कणों को एक के बाद एक धक्का देती हुई गोलाकार तरंग की तरह फैलती है।"),
            Triple("Scene 3: Vibrating Source", "दृश्य 3: कंपन करता स्रोत", "ट्यूनिंग फ़ॉर्क की भुजाएँ तेज़ी से आगे-पीछे कंपन करती हैं — यही कंपन हर ध्वनि की असली शुरुआत है।"),
            Triple("Scene 4: One Tracked Particle", "दृश्य 4: एक कण का दोलन", "सुनहरे घेरे में दिख रहे एक वायु कण को ध्यान से देखें: वह केवल अपनी माध्य स्थिति (mean position) के आगे-पीछे दोलन करता है, आगे भागता नहीं!"),
            Triple("Scene 5: Compressions & Rarefactions", "दृश्य 5: संपीड़न (C) और विरलन (R)", "जहाँ कण पास-पास दब जाते हैं वहाँ उच्च दाब वाला संपीड़न (C) बनता है; जहाँ कण दूर फैल जाते हैं वहाँ निम्न दाब वाला विरलन (R) बनता है।"),
            Triple("Scene 6: Longitudinal Wave Motion", "दृश्य 6: अनुदैर्ध्य तरंग गति", "कणों का कंपन (⇄) और तरंग के चलने की दिशा (→) एक-दूसरे के समानांतर (∥) है, इसलिए वायु में ध्वनि एक अनुदैर्ध्य तरंग है।"),
            Triple("Scene 7: Wavelength, f & T", "दृश्य 7: λ, आवृत्ति व आवर्तकाल", "दो क्रमागत संपीड़नों (C→C) के बीच की दूरी λ है। मुख्य सूत्र: v = f × λ और T = 1 / f।"),
            Triple("Scene 8: Wave Graph View", "दृश्य 8: ग्राफ़ीय निरूपण", "दाब या घनत्व के बदलाव को ग्राफ़ पर खींचें तो C शिखर (Crest) और R गर्त (Trough) बन जाता है।"),
            Triple("Scene 9: Amplitude & Frequency", "दृश्य 9: आयाम व आवृत्ति तुलना", "'Swap Amp' बटन दबाकर तुलना करें! अधिक आयाम = तेज़ आवाज़ (Loudness), अधिक आवृत्ति = तीखी आवाज़ (Pitch)।"),
            Triple("Scene 10: Speed in Solid/Liquid/Gas", "दृश्य 10: ठोस, द्रव व गैस में चाल", "कणों की नज़दीकी के कारण ध्वनि स्टील (~5960 m/s) में सबसे तेज़, जल (~1498 m/s) में मध्यम और वायु (~343 m/s) में सबसे धीमी चलती है।"),
            Triple("Scene 11: Cliff Echo Reflection", "दृश्य 11: चट्टान से प्रतिध्वनि (Echo)", "जब ध्वनि दूर पहाड़ी से टकराकर ≥ 0.1 s बाद लौटती है तो स्पष्ट प्रतिध्वनि सुनाई देती है। न्यूनतम दूरी ≈ 17.2 m। सूत्र: d = (v × t) / 2।"),
            Triple("Scene 12: Scientific Summary", "दृश्य 12: वैज्ञानिक सारांश", "याद रखें: ध्वनि यांत्रिक अनुदैर्ध्य तरंग है, कण अपनी जगह दोलन करते हैं, v = f × λ, और चाल Solid > Liquid > Gas होती है।")
        )
        val lessons = sceneDefs.mapIndexed { idx, (en, hi, expl) ->
            LessonStep(
                stepNumber = idx + 1,
                titleHindi = "$en — $hi",
                explanationHindi = expl,
                importantPoints = when (idx) {
                    4 -> listOf("C = High density / High pressure", "R = Low density / Low pressure")
                    5 -> listOf("Particle motion ∥ Wave propagation", "Mechanical longitudinal wave")
                    6 -> listOf("v = f × λ", "T = 1 / f", "Unit of f = Hz")
                    9 -> listOf("Steel ≈ 5960 m/s", "Water ≈ 1498 m/s", "Air ≈ 343 m/s")
                    10 -> listOf("d = (v × t) / 2", "t ≥ 0.1 s", "Min d ≈ 17.2 m")
                    else -> listOf(en, "Original explorer character demo", "Scientifically verified")
                },
                realLifeExampleHindi = "यह 12-दृश्य की मूल एनीमे-प्रेरित कथा बिना किसी कॉपीराइट पात्र के ध्वनि तरंगों की सही भौतिकी सिखाती है।",
                formulaOrEquation = when (idx) {
                    6 -> "v = f × λ  •  T = 1 / f"
                    10 -> "d = (v × t) / 2  (Min d ≈ 17.2 m)"
                    11 -> "v_solid > v_liquid > v_gas"
                    else -> null
                },
                keywords = emptyList(),
                visualFocusIndex = idx % 4,
                whatWhyHowTag = "Anime Story • Scene ${idx + 1} / 12"
            )
        }
        val plan = AnimationPlan(
            style = AnimationStyle.ANIME_STORY,
            matchedTemplate = AnimationTemplate.SOUND_ANIME_STORY,
            soundTopicKey = "anime_pulse",
            isExactMatch = true,
            scenes = sceneDefs.mapIndexed { idx, (en, hi, expl) ->
                AnimationScenePlan(
                    sceneNumber = idx + 1,
                    titleEnglish = en,
                    titleHindi = hi,
                    descriptionEnglish = en,
                    descriptionHindi = expl,
                    soundEffectId = if (idx == 10) "ECHO_PING" else if (idx in 2..4) "SOUND_VIBRATION" else "WAVE_PULSE"
                )
            }
        )
        return TopicCourse(
            id = "sound_anime_story_12_${language.code}",
            queryText = "Anime Sound Pulse Story 12 Scenes",
            topicTitleHindi = "Anime Sound Pulse Story • 12 Scenes",
            topicTitleEnglish = "Anime Sound Pulse Story (12 Scenes)",
            subject = Subject.PHYSICS,
            difficultyLevel = "Class 9 ICSE / CBSE",
            estimatedMinutes = 8,
            shortSummaryHindi = "आरव के साथ 12 दृश्यों में ध्वनि तरंगों की पूरी भौतिकी — कंपन, C/R, अनुदैर्ध्य तरंग, v = fλ, चाल और Echo!",
            visualSpec = VisualSpec(
                animationTemplate = AnimationTemplate.SOUND_ANIME_STORY,
                visualTitleHindi = "Aarav's Sound Pulse Journey (12 Scenes)",
                visualRelationLabel = "Mechanical • Longitudinal • v = f × λ • Echo ≥ 17.2 m",
                cycleMode = true,
                visualNodes = listOf(
                    VisualNode("a1", "Source", "कंपन करता स्रोत ध्वनि ऊर्जा बनाता है।", "S", "#F59E0B"),
                    VisualNode("a2", "C / R", "संपीड़न (C) में उच्च घनत्व व विरलन (R) में निम्न घनत्व।", "CR", "#38BDF8"),
                    VisualNode("a3", "v = f × λ", "तरंग चाल = आवृत्ति × तरंगदैर्ध्य।", "fλ", "#34D399"),
                    VisualNode("a4", "Echo", "स्पष्ट प्रतिध्वनि के लिए न्यूनतम दूरी 17.2 m।", "E", "#F97316")
                ),
                animationPlan = plan
            ),
            lessons = lessons,
            quiz = CHAPTER_TEST_10.take(5),
            language = language,
            curriculumContext = CurriculumContext(
                academicSession = "2026–27",
                board = "ICSE / CBSE",
                classLevel = 9,
                textbookTitle = "Sound Waves 2.0 Story Mode",
                chapterTitle = "Sound Waves",
                topicTitle = "12-Scene Sound Pulse Story",
                learningModeCode = language.code
            )
        )
    }

    val CHAPTER_TEST_10: List<QuizQuestion> = listOf(
        QuizQuestion(
            "1. Sound waves in air are which type of wave?",
            listOf("Longitudinal mechanical wave", "Transverse electromagnetic wave", "Static wave", "Light wave"),
            0,
            "वायु में ध्वनि एक अनुदैर्ध्य यांत्रिक तरंग है — कण तरंग की दिशा के समानांतर दोलन करते हैं।"
        ),
        QuizQuestion(
            "2. In a compression (C), particles of the medium are:",
            listOf("Close together (high density & pressure)", "Far apart (low density)", "At rest permanently", "Moving in vacuum"),
            0,
            "संपीड़न (C) में कण सबसे अधिक पास और दाब सबसे अधिक होता है।"
        ),
        QuizQuestion(
            "3. A sound wave has frequency 500 Hz and wavelength 0.68 m. What is its speed (v = f × λ)?",
            listOf("340 m/s", "170 m/s", "680 m/s", "735 m/s"),
            0,
            "v = f × λ = 500 × 0.68 = 340 m/s।"
        ),
        QuizQuestion(
            "4. If the frequency of a vibrating body is 50 Hz, its time period T is:",
            listOf("0.02 s", "0.5 s", "2 s", "50 s"),
            0,
            "T = 1 / f = 1 / 50 = 0.02 s।"
        ),
        QuizQuestion(
            "5. Pitch of a sound depends mainly on its:",
            listOf("Frequency", "Amplitude", "Speed of wind", "Colour"),
            0,
            "तारत्व (Pitch) आवृत्ति (Frequency) से तय होता है; अधिक आवृत्ति = तीखी आवाज़।"
        ),
        QuizQuestion(
            "6. Loudness of sound is determined by its:",
            listOf("Amplitude", "Time period", "Wavelength only", "Vacuum"),
            0,
            "प्रबलता (Loudness) आयाम (Amplitude) पर निर्भर करती है।"
        ),
        QuizQuestion(
            "7. In which medium does sound travel the FASTEST?",
            listOf("Steel (Solid)", "Water (Liquid)", "Air (Gas)", "Vacuum"),
            0,
            "ठोस के कण सबसे पास होते हैं, इसलिए ध्वनि स्टील (~5960 m/s) में सबसे तेज़ चलती है।"
        ),
        QuizQuestion(
            "8. Minimum distance to hear a distinct echo in air (v = 344 m/s, t = 0.1 s) is:",
            listOf("17.2 m", "34.4 m", "8.6 m", "100 m"),
            0,
            "d = (v × t) / 2 = (344 × 0.1) / 2 = 17.2 m।"
        ),
        QuizQuestion(
            "9. What is the human audible frequency range?",
            listOf("20 Hz to 20,000 Hz", "0 Hz to 20 Hz", "20,000 Hz to 100,000 Hz", "100 Hz to 1,000 Hz"),
            0,
            "मनुष्य 20 Hz से 20,000 Hz तक की आवृत्ति की ध्वनि सुन सकता है।"
        ),
        QuizQuestion(
            "10. A SONAR pulse returns from the seabed after 4 s (v = 1500 m/s). Depth of the sea is:",
            listOf("3000 m", "6000 m", "1500 m", "375 m"),
            0,
            "गहराई d = (1500 × 4) / 2 = 3000 m।"
        )
    )

    fun buildChapterTestCourse(language: AppLanguage): TopicCourse =
        buildAnimeSoundCourse(language).copy(
            id = "sound_waves_chapter_test_${language.code}",
            topicTitleHindi = "Sound Waves — 10-Question Chapter Test",
            topicTitleEnglish = "Sound Waves Chapter Test (10 Questions)",
            quiz = CHAPTER_TEST_10
        )
}
