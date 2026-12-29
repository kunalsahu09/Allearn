package com.example.data

import org.json.JSONArray
import org.json.JSONObject

/**
 * Ten distinct educational visual styles supported by the LearnVisually AI 2.0
 * Animation Generation Engine.
 */
enum class AnimationStyle(val wireName: String, val labelEnglish: String, val labelHindi: String) {
    ANIME_STORY("ANIME_STORY", "Anime-Inspired Story", "एनीमे-प्रेरित कथा"),
    EDUCATIONAL_2D("EDUCATIONAL_2D", "2D Educational Animation", "2D शैक्षिक एनीमेशन"),
    SCIENTIFIC_3D("SCIENTIFIC_3D", "3D Scientific Model", "3D वैज्ञानिक मॉडल"),
    INTERACTIVE_PHYSICS("INTERACTIVE_PHYSICS", "Interactive Physics Sim", "इंटरैक्टिव भौतिकी सिम"),
    ANIMATED_DIAGRAM("ANIMATED_DIAGRAM", "Animated Diagram", "एनिमेटेड आरेख"),
    CHARACTER_DEMO("CHARACTER_DEMO", "Character Demonstration", "पात्र-आधारित प्रदर्शन"),
    HISTORICAL_STORY("HISTORICAL_STORY", "Historical Storytelling", "ऐतिहासिक कथा"),
    MATH_VISUAL("MATH_VISUAL", "Mathematical Visual Proof", "गणितीय दृश्य प्रमाण"),
    GEOGRAPHY_MAP("GEOGRAPHY_MAP", "Geographic Map Process", "भूगोल मानचित्र प्रक्रिया"),
    BIO_MEDICAL("BIO_MEDICAL", "Bio-Medical Illustration", "जीव-चिकित्सा चित्रण");

    fun displayLabel(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) labelHindi else labelEnglish

    companion object {
        fun fromWire(value: String): AnimationStyle =
            entries.firstOrNull { it.wireName.equals(value.trim(), ignoreCase = true) }
                ?: EDUCATIONAL_2D
    }
}

enum class AnimationMotionType(val wireName: String) {
    OSCILLATE_H("OSCILLATE_H"),
    OSCILLATE_V("OSCILLATE_V"),
    WAVE_PROPAGATE("WAVE_PROPAGATE"),
    PULSE("PULSE"),
    ORBIT("ORBIT"),
    FLOW_LINEAR("FLOW_LINEAR"),
    FALL_GRAVITY("FALL_GRAVITY"),
    REFLECT("REFLECT"),
    COLLIDE_REARRANGE("COLLIDE_REARRANGE"),
    STATIC_HIGHLIGHT("STATIC_HIGHLIGHT");

    companion object {
        fun fromWire(value: String): AnimationMotionType =
            entries.firstOrNull { it.wireName.equals(value.trim(), ignoreCase = true) }
                ?: PULSE
    }
}

data class AnimationObjectSpec(
    val id: String,
    val label: String,
    val kind: String,
    val xFrac: Float,
    val yFrac: Float,
    val colorHex: String,
    val motion: AnimationMotionType,
    val amplitude: Float = 0.04f,
    val descriptionHindi: String = "",
    val descriptionEnglish: String = ""
)

data class AnimationScenePlan(
    val sceneNumber: Int,
    val titleEnglish: String,
    val titleHindi: String,
    val descriptionHindi: String,
    val descriptionEnglish: String,
    val durationSeconds: Float = 6f,
    val pauseAtProgress: Float? = null,
    val soundEffectId: String = "STEP_CHIME",
    val formula: String? = null,
    val labels: List<String> = emptyList(),
    val narrationSyncCue: String = "",
    val transitionType: String = "fade",
    val compareLeftLabel: String? = null,
    val compareRightLabel: String? = null,
    val objects: List<AnimationObjectSpec> = emptyList()
)

data class AnimationPlan(
    val style: AnimationStyle,
    val matchedTemplate: AnimationTemplate,
    val soundTopicKey: String? = null,
    val isExactMatch: Boolean = true,
    val fallbackReason: String? = null,
    val scenes: List<AnimationScenePlan> = emptyList()
)

/**
 * Validates AI-generated animation plans, normalizes unsafe values, and enforces
 * deterministic topic-to-animation matching so unrelated topics never reuse the same visual.
 */
object AnimationPlanValidator {

    private val SAFE_HEX_REGEX = Regex("^#([0-9A-Fa-f]{6}|[0-9A-Fa-f]{8})$")

    private val ALLOWED_SFX_IDS = setOf(
        "HEARTBEAT", "PENDULUM_TICK", "PENDULUM_TOCK", "ENGINE_PULSE",
        "FREE_FALL_SWEEP", "IMPACT_SOFT", "WAVE_PULSE", "SOUND_VIBRATION",
        "ECHO_PING", "ULTRASOUND_PING", "INFRASONIC_HUM", "CHEMICAL_FIZZ",
        "ELECTRIC_HUM", "ATOM_CHIME", "NATURE_BREEZE", "VOLCANO_RUMBLE",
        "WATER_FLOW", "HISTORY_CHIME", "STEP_CHIME", "QUIZ_CORRECT", "QUIZ_WRONG"
    )

    fun sanitizeHex(hex: String, fallback: String = "#38BDF8"): String {
        val trimmed = hex.trim()
        return if (SAFE_HEX_REGEX.matches(trimmed)) trimmed else fallback
    }

    fun sanitizeSfxId(raw: String): String {
        val upper = raw.trim().uppercase()
        return if (upper in ALLOWED_SFX_IDS) upper else "STEP_CHIME"
    }

    fun inferSoundTopicKey(query: String): String? {
        val q = query.lowercase()
        return when {
            "anime" in q && "sound" in q -> "anime_pulse"
            "bell jar" in q || "needs a medium" in q || "vacuum" in q && "sound" in q -> "needs_medium"
            "echolocation" in q || ("bat" in q && "sound" in q) || "sonar" in q -> "echolocation"
            "ultrasonic" in q || "ultrasound" in q -> "ultrasonic"
            "infrasonic" in q || "infrasound" in q -> "infrasonic"
            "reverberation" in q -> "reverberation"
            "echo" in q && "echolocation" !in q -> "echo"
            "reflection of sound" in q || ("sound" in q && "reflection" in q) -> "reflection"
            "human perception" in q || "human ear" in q || "ear drum" in q || "eardrum" in q -> "human_perception"
            "pitch" in q && ("loud" !in q) -> "pitch"
            "loudness" in q && ("pitch" !in q) -> "loudness"
            "speed of sound" in q -> "speed_of_sound"
            "intensity" in q && "sound" in q -> "intensity"
            "time period" in q && ("pendulum" !in q) -> "time_period"
            "wavelength" in q -> "wavelength"
            "frequency" in q && "sound" in q -> "frequency"
            "amplitude" in q && "sound" in q -> "amplitude"
            "transverse wave" in q -> "transverse"
            "longitudinal wave" in q -> "longitudinal"
            "mechanical wave" in q -> "mechanical"
            "graphical representation" in q && "sound" in q -> "graphical"
            "characteristics of sound" in q -> "characteristics"
            "applications of sound" in q || "sound in everyday" in q -> "applications"
            "production of sound" in q -> "production"
            "propagation of sound" in q -> "propagation"
            "sound wave" in q || q.contains("sound") || "ध्वनि" in q -> "sound_waves"
            else -> null
        }
    }

    /**
     * Prevents unrelated topics from collapsing into the same generic animation.
     * Returns (bestTemplate, isExactMatch).
     */
    fun resolveTemplate(
        query: String,
        subject: Subject,
        aiSuggested: AnimationTemplate
    ): Pair<AnimationTemplate, Boolean> {
        val q = query.lowercase()
        val soundKey = inferSoundTopicKey(query)
        if (soundKey == "anime_pulse") return AnimationTemplate.SOUND_ANIME_STORY to true
        if (soundKey != null && "light" !in q && "mirror" !in q) {
            return AnimationTemplate.SOUND_WAVE to true
        }

        val matched: AnimationTemplate? = when {
            listOf("electricity", "circuit", "ohm", "current", "voltage", "resistor", "विद्युत", "परिपथ").any { it in q } ->
                AnimationTemplate.ELECTRIC_CIRCUIT
            listOf("chemical reaction", "balancing", "equation", "displacement reaction", "combination reaction", "neutralization", "combustion", "रासायनिक अभिक्रिया").any { it in q } ->
                AnimationTemplate.CHEMICAL_REACTION
            listOf("light", "optics", "mirror", "lens", "refraction", "reflection", "prism", "dispersion", "प्रकाश", "दर्पण", "लेंस").any { it in q } ->
                AnimationTemplate.LIGHT_OPTICS
            listOf("plant cell", "animal cell", "organelle", "mitochondria", "nucleus", "prokaryotic", "eukaryotic", "कोशिका").any { it in q } ->
                AnimationTemplate.PLANT_ANIMAL_CELL
            listOf("tissue", "meristem", "parenchyma", "collenchyma", "sclerenchyma", "xylem", "phloem", "epithelial", "muscular", "ऊतक").any { it in q } ->
                AnimationTemplate.PLANT_ANIMAL_TISSUES
            listOf("photosynthesis", "chlorophyll", "stomata", "प्रकाश संश्लेषण").any { it in q } ->
                AnimationTemplate.PHOTOSYNTHESIS
            listOf("heart", "blood circulation", "ventricle", "atrium", "हृदय").any { it in q } ->
                AnimationTemplate.HUMAN_HEART
            listOf("digest", "stomach", "intestine", "esophagus", "पाचन").any { it in q } ->
                AnimationTemplate.DIGESTIVE_SYSTEM
            listOf("atom", "proton", "neutron", "electron", "bohr", "valency", "bonding", "परमाणु").any { it in q } ->
                AnimationTemplate.ATOMIC_STRUCTURE
            listOf("pendulum", "oscillat", "bob", "लोलक").any { it in q } ->
                AnimationTemplate.PENDULUM_OSCILLATION
            listOf("gravity", "free fall", "gravitation", "गुरुत्वाकर्षण", "मुक्त पतन").any { it in q } ->
                AnimationTemplate.GRAVITY_FREE_FALL
            listOf("newton", "action", "reaction", "force and motion", "inertia", "न्यूटन").any { it in q } ->
                AnimationTemplate.NEWTON_ACTION_REACTION
            listOf("distance", "displacement", "speed", "velocity", "acceleration", "दूरी", "विस्थापन", "चाल").any { it in q } ->
                AnimationTemplate.DISTANCE_MOTION
            listOf("water cycle", "evaporation", "condensation", "precipitation", "river", "monsoon", "जल चक्र", "नदी").any { it in q } ->
                AnimationTemplate.WATER_CYCLE_MAP
            listOf("volcano", "magma", "lava", "tectonic", "earthquake", "ज्वालामुखी").any { it in q } ->
                AnimationTemplate.VOLCANO_ERUPTION
            listOf("solar system", "planet", "orbit", "earth rotation", "सौर मंडल", "ग्रह").any { it in q } ->
                AnimationTemplate.SOLAR_SYSTEM
            listOf("pythagoras", "right triangle", "hypotenuse", "geometry", "triangle", "area", "perimeter", "angle", "quadrilateral", "पाइथागोरस", "त्रिभुज").any { it in q } ->
                AnimationTemplate.PYTHAGORAS_TRIANGLE
            listOf("supply", "demand", "equilibrium", "market", "price", "माँग", "आपूर्ति", "अर्थशास्त्र").any { it in q } ->
                AnimationTemplate.SUPPLY_DEMAND_GRAPH
            listOf("constitution", "democracy", "election", "parliament", "judiciary", "legislature", "executive", "rights", "संविधान", "लोकतंत्र", "चुनाव").any { it in q } ->
                AnimationTemplate.CIVICS_DEMOCRACY
            listOf("revolution", "empire", "civilisation", "civilization", "harappa", "maurya", "independence", "timeline", "क्रांति", "इतिहास", "सभ्यता").any { it in q } ->
                AnimationTemplate.HISTORICAL_TIMELINE
            subject == Subject.ENGLISH || subject == Subject.HINDI || listOf("tense", "grammar", "sandhi", "samas", "noun", "verb", "alankar", "संधि", "समास", "व्याकरण", "अलंकार").any { it in q } ->
                AnimationTemplate.GRAMMAR_BUILDER
            else -> null
        }

        if (matched != null) {
            return matched to true
        }
        // Only trust a specialized AI template if it's not a completely unrelated physics/bio simulation
        if (aiSuggested != AnimationTemplate.DYNAMIC_FLOW_DIAGRAM) {
            return aiSuggested to true
        }
        return AnimationTemplate.DYNAMIC_FLOW_DIAGRAM to false
    }

    fun inferStyle(subject: Subject, template: AnimationTemplate, query: String): AnimationStyle {
        val q = query.lowercase()
        return when {
            template == AnimationTemplate.SOUND_ANIME_STORY || ("anime" in q) -> AnimationStyle.ANIME_STORY
            template == AnimationTemplate.HUMAN_HEART || template == AnimationTemplate.DIGESTIVE_SYSTEM ||
                template == AnimationTemplate.PLANT_ANIMAL_TISSUES || template == AnimationTemplate.PLANT_ANIMAL_CELL ||
                template == AnimationTemplate.PHOTOSYNTHESIS -> AnimationStyle.BIO_MEDICAL
            template == AnimationTemplate.HISTORICAL_TIMELINE -> AnimationStyle.HISTORICAL_STORY
            template == AnimationTemplate.WATER_CYCLE_MAP || template == AnimationTemplate.VOLCANO_ERUPTION ||
                template == AnimationTemplate.SOLAR_SYSTEM -> AnimationStyle.GEOGRAPHY_MAP
            template == AnimationTemplate.PYTHAGORAS_TRIANGLE || template == AnimationTemplate.SUPPLY_DEMAND_GRAPH ||
                subject == Subject.MATHEMATICS -> AnimationStyle.MATH_VISUAL
            template == AnimationTemplate.ATOMIC_STRUCTURE || template == AnimationTemplate.CHEMICAL_REACTION ->
                AnimationStyle.SCIENTIFIC_3D
            template == AnimationTemplate.PENDULUM_OSCILLATION || template == AnimationTemplate.GRAVITY_FREE_FALL ||
                template == AnimationTemplate.DISTANCE_MOTION || template == AnimationTemplate.SOUND_WAVE ||
                template == AnimationTemplate.ELECTRIC_CIRCUIT || template == AnimationTemplate.LIGHT_OPTICS ->
                AnimationStyle.INTERACTIVE_PHYSICS
            template == AnimationTemplate.NEWTON_ACTION_REACTION -> AnimationStyle.CHARACTER_DEMO
            template == AnimationTemplate.CIVICS_DEMOCRACY || template == AnimationTemplate.GRAMMAR_BUILDER ->
                AnimationStyle.ANIMATED_DIAGRAM
            else -> AnimationStyle.EDUCATIONAL_2D
        }
    }

    fun validateAndNormalize(
        rawPlan: AnimationPlan?,
        query: String,
        subject: Subject,
        aiSuggestedTemplate: AnimationTemplate,
        visualNodes: List<VisualNode>,
        language: AppLanguage
    ): AnimationPlan {
        val (resolvedTemplate, exactMatch) = resolveTemplate(query, subject, aiSuggestedTemplate)
        val soundTopicKey = if (resolvedTemplate == AnimationTemplate.SOUND_ANIME_STORY) {
            "anime_pulse"
        } else {
            inferSoundTopicKey(query)
        }
        val style = rawPlan?.style ?: inferStyle(subject, resolvedTemplate, query)

        val fallbackReason = if (!exactMatch) {
            if (language == AppLanguage.HINDI) {
                "इस विषय के लिए विशेष वैज्ञानिक सिमुलेशन अभी उपलब्ध नहीं है, इसलिए चरण-दर-चरण अवधारणा आरेख दिखाया जा रहा है।"
            } else {
                "A dedicated custom simulation is not built for this exact topic yet; showing an honest step-by-step concept diagram."
            }
        } else {
            null
        }

        val cleanedScenes = rawPlan?.scenes.orEmpty().mapIndexed { idx, s ->
            AnimationScenePlan(
                sceneNumber = s.sceneNumber.coerceAtLeast(idx + 1),
                titleEnglish = s.titleEnglish.ifBlank { "Scene ${idx + 1}" },
                titleHindi = s.titleHindi.ifBlank { s.titleEnglish.ifBlank { "दृश्य ${idx + 1}" } },
                descriptionHindi = s.descriptionHindi,
                descriptionEnglish = s.descriptionEnglish,
                durationSeconds = s.durationSeconds.coerceIn(2.5f, 18f),
                pauseAtProgress = s.pauseAtProgress?.coerceIn(0.1f, 0.95f),
                soundEffectId = sanitizeSfxId(s.soundEffectId),
                formula = s.formula?.takeIf { it.isNotBlank() },
                labels = s.labels.filter { it.isNotBlank() }.take(8),
                narrationSyncCue = s.narrationSyncCue,
                transitionType = s.transitionType.ifBlank { "fade" },
                compareLeftLabel = s.compareLeftLabel?.takeIf { it.isNotBlank() },
                compareRightLabel = s.compareRightLabel?.takeIf { it.isNotBlank() },
                objects = s.objects.take(8).mapIndexed { oIdx, obj ->
                    AnimationObjectSpec(
                        id = obj.id.ifBlank { "obj_${idx}_$oIdx" },
                        label = obj.label.ifBlank { "Part ${oIdx + 1}" },
                        kind = obj.kind.ifBlank { "circle" },
                        xFrac = obj.xFrac.coerceIn(0.08f, 0.92f),
                        yFrac = obj.yFrac.coerceIn(0.14f, 0.88f),
                        colorHex = sanitizeHex(obj.colorHex),
                        motion = obj.motion,
                        amplitude = obj.amplitude.coerceIn(0.005f, 0.14f),
                        descriptionHindi = obj.descriptionHindi,
                        descriptionEnglish = obj.descriptionEnglish
                    )
                }
            )
        }

        val finalScenes = cleanedScenes.ifEmpty {
            visualNodes.mapIndexed { idx, node ->
                AnimationScenePlan(
                    sceneNumber = idx + 1,
                    titleEnglish = node.label,
                    titleHindi = node.label,
                    descriptionHindi = node.subtitle,
                    descriptionEnglish = node.subtitle,
                    durationSeconds = 6f,
                    soundEffectId = defaultSfxForTemplate(resolvedTemplate),
                    labels = listOf(node.label)
                )
            }
        }

        return AnimationPlan(
            style = style,
            matchedTemplate = resolvedTemplate,
            soundTopicKey = soundTopicKey,
            isExactMatch = exactMatch,
            fallbackReason = fallbackReason,
            scenes = finalScenes
        )
    }

    fun defaultSfxForTemplate(template: AnimationTemplate): String = when (template) {
        AnimationTemplate.SOUND_WAVE, AnimationTemplate.SOUND_ANIME_STORY -> "WAVE_PULSE"
        AnimationTemplate.PENDULUM_OSCILLATION -> "PENDULUM_TICK"
        AnimationTemplate.HUMAN_HEART -> "HEARTBEAT"
        AnimationTemplate.GRAVITY_FREE_FALL -> "FREE_FALL_SWEEP"
        AnimationTemplate.DISTANCE_MOTION -> "ENGINE_PULSE"
        AnimationTemplate.ELECTRIC_CIRCUIT -> "ELECTRIC_HUM"
        AnimationTemplate.CHEMICAL_REACTION -> "CHEMICAL_FIZZ"
        AnimationTemplate.ATOMIC_STRUCTURE -> "ATOM_CHIME"
        AnimationTemplate.WATER_CYCLE_MAP -> "WATER_FLOW"
        AnimationTemplate.VOLCANO_ERUPTION -> "VOLCANO_RUMBLE"
        AnimationTemplate.HISTORICAL_TIMELINE -> "HISTORY_CHIME"
        AnimationTemplate.PHOTOSYNTHESIS, AnimationTemplate.PLANT_ANIMAL_TISSUES,
        AnimationTemplate.PLANT_ANIMAL_CELL -> "NATURE_BREEZE"
        else -> "STEP_CHIME"
    }

    fun parseFromJson(obj: JSONObject?): AnimationPlan? {
        if (obj == null) return null
        val style = AnimationStyle.fromWire(obj.optString("style", "EDUCATIONAL_2D"))
        val template = AnimationTemplate.fromWire(obj.optString("matchedTemplate", "DYNAMIC_FLOW_DIAGRAM"))
        val soundTopicKey = obj.optString("soundTopicKey").takeIf { it.isNotBlank() && it != "null" }
        val isExactMatch = obj.optBoolean("isExactMatch", true)
        val fallbackReason = obj.optString("fallbackReason").takeIf { it.isNotBlank() && it != "null" }
        val scenesArr = obj.optJSONArray("scenes") ?: JSONArray()
        val scenes = buildList {
            for (i in 0 until scenesArr.length()) {
                val s = scenesArr.optJSONObject(i) ?: continue
                val labelsArr = s.optJSONArray("labels") ?: JSONArray()
                val labels = (0 until labelsArr.length()).mapNotNull { labelsArr.optString(it).takeIf(String::isNotBlank) }
                val objsArr = s.optJSONArray("objects") ?: JSONArray()
                val objects = buildList {
                    for (j in 0 until objsArr.length()) {
                        val o = objsArr.optJSONObject(j) ?: continue
                        add(
                            AnimationObjectSpec(
                                id = o.optString("id", "obj_${i}_$j"),
                                label = o.optString("label", "Object ${j + 1}"),
                                kind = o.optString("kind", "circle"),
                                xFrac = o.optDouble("xFrac", 0.5).toFloat(),
                                yFrac = o.optDouble("yFrac", 0.5).toFloat(),
                                colorHex = o.optString("colorHex", "#38BDF8"),
                                motion = AnimationMotionType.fromWire(o.optString("motion", "PULSE")),
                                amplitude = o.optDouble("amplitude", 0.04).toFloat(),
                                descriptionHindi = o.optString("descriptionHindi", ""),
                                descriptionEnglish = o.optString("descriptionEnglish", "")
                            )
                        )
                    }
                }
                val pauseVal = if (s.has("pauseAtProgress") && !s.isNull("pauseAtProgress")) {
                    s.optDouble("pauseAtProgress").toFloat()
                } else null
                add(
                    AnimationScenePlan(
                        sceneNumber = s.optInt("sceneNumber", i + 1),
                        titleEnglish = s.optString("titleEnglish", "Scene ${i + 1}"),
                        titleHindi = s.optString("titleHindi", "दृश्य ${i + 1}"),
                        descriptionHindi = s.optString("descriptionHindi", ""),
                        descriptionEnglish = s.optString("descriptionEnglish", ""),
                        durationSeconds = s.optDouble("durationSeconds", 6.0).toFloat(),
                        pauseAtProgress = pauseVal,
                        soundEffectId = s.optString("soundEffectId", "STEP_CHIME"),
                        formula = s.optString("formula").takeIf { it.isNotBlank() && it != "null" },
                        labels = labels,
                        narrationSyncCue = s.optString("narrationSyncCue", ""),
                        transitionType = s.optString("transitionType", "fade"),
                        compareLeftLabel = s.optString("compareLeftLabel").takeIf { it.isNotBlank() && it != "null" },
                        compareRightLabel = s.optString("compareRightLabel").takeIf { it.isNotBlank() && it != "null" },
                        objects = objects
                    )
                )
            }
        }
        return AnimationPlan(
            style = style,
            matchedTemplate = template,
            soundTopicKey = soundTopicKey,
            isExactMatch = isExactMatch,
            fallbackReason = fallbackReason,
            scenes = scenes
        )
    }

    fun toJson(plan: AnimationPlan): JSONObject = JSONObject().apply {
        put("style", plan.style.wireName)
        put("matchedTemplate", plan.matchedTemplate.wireName)
        put("soundTopicKey", plan.soundTopicKey ?: "")
        put("isExactMatch", plan.isExactMatch)
        put("fallbackReason", plan.fallbackReason ?: "")
        put("scenes", JSONArray().apply {
            plan.scenes.forEach { s ->
                put(JSONObject().apply {
                    put("sceneNumber", s.sceneNumber)
                    put("titleEnglish", s.titleEnglish)
                    put("titleHindi", s.titleHindi)
                    put("descriptionHindi", s.descriptionHindi)
                    put("descriptionEnglish", s.descriptionEnglish)
                    put("durationSeconds", s.durationSeconds.toDouble())
                    if (s.pauseAtProgress != null) put("pauseAtProgress", s.pauseAtProgress.toDouble())
                    put("soundEffectId", s.soundEffectId)
                    put("formula", s.formula ?: "")
                    put("labels", JSONArray(s.labels))
                    put("narrationSyncCue", s.narrationSyncCue)
                    put("transitionType", s.transitionType)
                    put("compareLeftLabel", s.compareLeftLabel ?: "")
                    put("compareRightLabel", s.compareRightLabel ?: "")
                    put("objects", JSONArray().apply {
                        s.objects.forEach { o ->
                            put(JSONObject().apply {
                                put("id", o.id)
                                put("label", o.label)
                                put("kind", o.kind)
                                put("xFrac", o.xFrac.toDouble())
                                put("yFrac", o.yFrac.toDouble())
                                put("colorHex", o.colorHex)
                                put("motion", o.motion.wireName)
                                put("amplitude", o.amplitude.toDouble())
                                put("descriptionHindi", o.descriptionHindi)
                                put("descriptionEnglish", o.descriptionEnglish)
                            })
                        }
                    })
                })
            }
        })
    }
}
