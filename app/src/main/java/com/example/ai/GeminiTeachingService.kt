package com.example.ai

import android.util.Log
import com.example.data.AnimationMotionType
import com.example.data.AnimationStyle
import com.example.data.AnimationTemplate
import com.example.data.AppLanguage
import com.example.data.CurriculumContext
import com.example.data.PdfExtractedChapter
import com.example.data.Subject
import com.example.data.TopicCourse
import com.example.data.TopicJsonCodec
import com.example.data.UploadedPdfIndex
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "GeminiTeachingService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiTeachingService {

    private val courseSchema: Schema = Schema.obj(
        properties = mapOf(
            "topicTitleHindi" to Schema.string(description = "Display heading (English in BILINGUAL or ENGLISH mode; Devanagari Hindi in HINDI mode)"),
            "topicTitleEnglish" to Schema.string(description = "Short concept title/subtitle in English"),
            "subject" to Schema.enumeration(
                values = listOf(
                    "science", "physics", "chemistry", "biology",
                    "mathematics", "social_science", "history",
                    "geography", "civics", "economics", "english", "hindi"
                ),
                description = "Most relevant academic subject"
            ),
            "difficultyLevel" to Schema.string(description = "Difficulty like Easy/Medium/Hard (or सरल/मध्यम/कठिन)"),
            "estimatedMinutes" to Schema.integer(description = "Estimated study minutes between 5 and 20"),
            "shortSummaryHindi" to Schema.string(description = "Comprehensive chapter summary answering what to remember"),
            "visualSpec" to Schema.obj(
                properties = mapOf(
                    "animationTemplate" to Schema.enumeration(
                        values = AnimationTemplate.entries.map { it.wireName },
                        description = "Choose the SINGLE most scientifically accurate template: SOUND_ANIME_STORY for anime sound pulse story; SOUND_WAVE for sound waves/production/propagation/medium/pitch/loudness/echo/reverberation/ultrasonic/infrasonic/echolocation; ELECTRIC_CIRCUIT for electricity/Ohm's law/circuits/current/voltage; CHEMICAL_REACTION for chemical reactions/equations/displacement/combustion; LIGHT_OPTICS for light/reflection/refraction/mirrors/lenses/prism; PLANT_ANIMAL_CELL for cells/organelles/prokaryotic/eukaryotic; PLANT_ANIMAL_TISSUES for plant/animal tissues; WATER_CYCLE_MAP for water cycle/evaporation/rain/rivers/monsoon; CIVICS_DEMOCRACY for constitution/democracy/elections/legislature/executive/judiciary; GRAMMAR_BUILDER for English/Hindi grammar/tenses/sandhi/samas; PENDULUM_OSCILLATION for simple pendulum; DISTANCE_MOTION for distance/displacement/speed/velocity; GRAVITY_FREE_FALL for gravity/free-fall; NEWTON_ACTION_REACTION for Newton's laws/forces; PHOTOSYNTHESIS for photosynthesis; HUMAN_HEART for heart/circulation; DIGESTIVE_SYSTEM for digestion; VOLCANO_ERUPTION for volcanoes; SOLAR_SYSTEM for solar system/orbits; PYTHAGORAS_TRIANGLE for geometry/Pythagoras/triangles; ATOMIC_STRUCTURE for atoms/Bohr shells/bonding; SUPPLY_DEMAND_GRAPH for supply/demand/equilibrium; HISTORICAL_TIMELINE for history timelines; DYNAMIC_FLOW_DIAGRAM only when none fit."
                    ),
                    "visualTitleHindi" to Schema.string(description = "Short visual title (English in BILINGUAL/ENGLISH mode)"),
                    "visualRelationLabel" to Schema.string(description = "Short label describing the process/relationship shown"),
                    "cycleMode" to Schema.boolean(description = "True if the diagram represents a repeating cycle"),
                    "visualNodes" to Schema.array(
                        items = Schema.obj(
                            properties = mapOf(
                                "id" to Schema.string(),
                                "label" to Schema.string(description = "Short 2-3 word label (English in BILINGUAL/ENGLISH mode)"),
                                "subtitle" to Schema.string(description = "Brief 3-6 word explanation or date"),
                                "badge" to Schema.string(description = "Short badge like 1, 1789, O2, λ, a²"),
                                "colorHex" to Schema.string(description = "Hex color like #3B82F6, #10B981, #F59E0B, #8B5CF6, #EF4444, #06B6D4")
                            )
                        )
                    ),
                    "animationPlan" to Schema.obj(
                        properties = mapOf(
                            "style" to Schema.enumeration(
                                values = AnimationStyle.entries.map { it.wireName },
                                description = "Best educational visual style for this exact topic"
                            ),
                            "matchedTemplate" to Schema.enumeration(
                                values = AnimationTemplate.entries.map { it.wireName }
                            ),
                            "soundTopicKey" to Schema.string(nullable = true),
                            "scenes" to Schema.array(
                                items = Schema.obj(
                                    properties = mapOf(
                                        "sceneNumber" to Schema.integer(),
                                        "titleEnglish" to Schema.string(),
                                        "titleHindi" to Schema.string(),
                                        "descriptionHindi" to Schema.string(),
                                        "descriptionEnglish" to Schema.string(),
                                        "durationSeconds" to Schema.double(),
                                        "soundEffectId" to Schema.enumeration(
                                            values = listOf(
                                                "ELECTRIC_BELL", "VACUUM_PUMP", "HEARTBEAT", "PENDULUM_TICK", "ENGINE_PULSE", "FREE_FALL_SWEEP",
                                                "WAVE_PULSE", "SOUND_VIBRATION", "ECHO_PING", "ULTRASOUND_PING",
                                                "INFRASONIC_HUM", "CHEMICAL_FIZZ", "ELECTRIC_HUM", "ATOM_CHIME",
                                                "NATURE_BREEZE", "VOLCANO_RUMBLE", "WATER_FLOW", "HISTORY_CHIME", "STEP_CHIME"
                                            )
                                        ),
                                        "formula" to Schema.string(nullable = true),
                                        "labels" to Schema.array(items = Schema.string()),
                                        "narrationSyncCue" to Schema.string(),
                                        "transitionType" to Schema.string(),
                                        "objects" to Schema.array(
                                            items = Schema.obj(
                                                properties = mapOf(
                                                    "id" to Schema.string(),
                                                    "label" to Schema.string(),
                                                    "kind" to Schema.string(),
                                                    "xFrac" to Schema.double(),
                                                    "yFrac" to Schema.double(),
                                                    "colorHex" to Schema.string(),
                                                    "motion" to Schema.enumeration(values = AnimationMotionType.entries.map { it.wireName }),
                                                    "amplitude" to Schema.double()
                                                )
                                            )
                                        )
                                    ),
                                    optionalProperties = listOf("formula")
                                )
                            )
                        ),
                        optionalProperties = listOf("soundTopicKey")
                    )
                ),
                optionalProperties = listOf("animationPlan")
            ),
            "lessons" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "stepNumber" to Schema.integer(),
                        "whatWhyHowTag" to Schema.string(description = "Focus tag e.g. '1. What & Why', '2. Important Parts', '3. How It Works', '4. Real Life & Exam Tips'", nullable = true),
                        "titleHindi" to Schema.string(description = "Clear lesson step heading (English in BILINGUAL/ENGLISH mode)"),
                        "learningObjective" to Schema.string(description = "Brief syllabus learning objective for this step", nullable = true),
                        "textbookDefinition" to Schema.string(description = "Accurate textbook-style definition, theorem, or rule", nullable = true),
                        "explanationHindi" to Schema.string(description = "Detailed 4-6 short sentences separated by '.' (English) or '।' (Hindi) answering What, Why, and How patiently like a great teacher"),
                        "importantPoints" to Schema.array(items = Schema.string()),
                        "realLifeExampleHindi" to Schema.string(description = "Relatable everyday example explaining the concept visually"),
                        "formulaOrEquation" to Schema.string(description = "Formula/equation/rule or step-by-step solved example", nullable = true),
                        "commonMistake" to Schema.string(description = "One common misconception students make and how to avoid it", nullable = true),
                        "rememberTip" to Schema.string(description = "Short crisp exam memory tip / takeaway", nullable = true),
                        "conceptCheckQuestion" to Schema.string(description = "Quick thinking question for self-check", nullable = true),
                        "additionalKnowledge" to Schema.string(description = "Optional extra context clearly separated from core textbook content", nullable = true),
                        "keywords" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "term" to Schema.string(description = "Scientific/technical term in English (or Hindi literary term for Hindi subject)"),
                                    "simpleMeaningHindi" to Schema.string(description = "Simple clear meaning in Hindi (Devanagari) or English")
                                )
                            )
                        ),
                        "visualFocusIndex" to Schema.integer(description = "0-based index (0 to 3) matching the specific animation object/scene explained in this step")
                    ),
                    optionalProperties = listOf(
                        "formulaOrEquation", "learningObjective", "textbookDefinition",
                        "additionalKnowledge", "commonMistake", "rememberTip",
                        "conceptCheckQuestion", "whatWhyHowTag"
                    )
                )
            ),
            "quiz" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionHindi" to Schema.string(),
                        "options" to Schema.array(items = Schema.string()),
                        "correctIndex" to Schema.integer(),
                        "explanationHindi" to Schema.string(description = "Explain clearly WHY the answer is correct")
                    )
                ),
                description = "Exactly 5 concept-based exam preparation MCQ questions"
            )
        )
    )

    private val pdfIndexSchema: Schema = Schema.obj(
        properties = mapOf(
            "detectedBookTitle" to Schema.string(description = "Exact title of the textbook/document read from the PDF"),
            "detectedSubject" to Schema.enumeration(
                values = listOf(
                    "science", "physics", "chemistry", "biology",
                    "mathematics", "social_science", "history",
                    "geography", "civics", "economics", "english", "hindi"
                )
            ),
            "detectedClassLevel" to Schema.integer(description = "Class number between 6 and 12 (use 9 if unspecified)"),
            "summary" to Schema.string(description = "Concise overview of what this uploaded PDF covers"),
            "chapters" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "number" to Schema.integer(),
                        "title" to Schema.string(description = "Exact chapter or section heading found inside the PDF"),
                        "topics" to Schema.array(items = Schema.string(), description = "2 to 5 key topics actually present in this chapter")
                    )
                ),
                description = "List of chapters/sections actually present inside the uploaded PDF"
            )
        )
    )

    private val systemPrompt = content {
        text(
            """
            You are "LearnVisually AI", a warm, patient, expert Indian Class 9 Science & Physics teacher (ICSE/CISCE & CBSE/NCERT).
            Pedagogical Rules (Teaching-First, Never Shallow Summaries):
            1. Across progressive steps, every lesson MUST answer clearly like a real classroom teacher:
               (a) What is happening? (b) Why does it happen? (c) How does it happen step by step?
               (d) What should the student observe in the animation right now? (put this in learningObjective starting with "OBSERVE:")
               (e) What is the scientific reason/principle? (put in textbookDefinition & explanationHindi)
               (f) Real-life example (g) Common mistake students make (commonMistake) + rememberTip + conceptCheckQuestion.
            2. Language Rule:
               - Keep headings, scientific terms, formulas, units, and diagram labels in clear ENGLISH (e.g. Compression, Rarefaction, Longitudinal Wave, Frequency, Amplitude).
               - Write explanations & voice narration in simple, natural, conversational Devanagari Hindi (unless the user explicitly selected English-only mode) so a Class 9 student genuinely feels taught by a kind teacher—no robotic jargon or textbook walls of text.
            3. Respect scientific, mathematical, and historical accuracy:
               - PHYSICS/CHEMISTRY/BIOLOGY: Accurate SI units, balanced equations, exact scientific names.
                 For SOUND WAVES: ALWAYS remind students that air molecules oscillate back-and-forth around their mean positions (NEVER travel to the ear); Compression (C) = crowded / high pressure; Rarefaction (R) = spread apart / low pressure; Sound needs a material medium.
                 For TISSUES: Clearly differentiate Plant Tissues (Meristematic, Parenchyma, Collenchyma, Sclerenchyma, Xylem, Phloem) and Animal Tissues (Epithelial, Connective, Muscular, Nervous).
               - MATHEMATICS: NEVER skip intermediate calculation steps.
               - HISTORY: Reliable dates/events; separate facts from interpretations.
               - ENGLISH / HINDI: Accurate examples and literary terms (संधि, समास, अलंकार, रस, मुहावरे).
            4. Never invent fake chapter numbers or pretend unsourced trivia is verbatim textbook content. If an uploaded PDF is provided, ground everything directly in that PDF.
            5. Animation accuracy (CRITICAL): NEVER assign an unrelated generic template. Match ELECTRIC_CIRCUIT for electricity/Ohm's law, CHEMICAL_REACTION for reactions, LIGHT_OPTICS for light/mirrors/lenses, PLANT_ANIMAL_CELL for cells, PLANT_ANIMAL_TISSUES for tissues, WATER_CYCLE_MAP for water cycle/geography, CIVICS_DEMOCRACY for constitution/elections, GRAMMAR_BUILDER for grammar, SOUND_WAVE/SOUND_ANIME_STORY for sound waves (use soundEffectId "ELECTRIC_BELL" or "VACUUM_PUMP" when showing bell/vacuum experiments), PENDULUM_OSCILLATION for pendulum, DISTANCE_MOTION for distance/speed/time, GRAVITY_FREE_FALL for gravity. Always populate visualSpec.animationPlan with a matching style, synchronized soundEffectId, formulas, and 4 scene plans aligned 1-to-1 with the 4 lessons.
            6. Provide exactly 4 visualNodes aligned 1-to-1 with the 4 lesson steps (visualFocusIndex 0, 1, 2, 3). Keep node labels crisp (2-3 words).
            7. Write explanationHindi as 4-6 short, clear, engaging teacher sentences separated by '।' (Hindi) or '.' (English) for smooth sentence-by-sentence voice highlighting and pause-and-observe learning.
            8. Generate exactly 4 progressive lessons and 5 concept-based MCQs explaining WHY each answer is right.
            """.trimIndent()
        )
    }

    private fun buildConfig(schema: Schema, level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = schema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig { thinkingLevel = level }
    }

    private val primaryCourseModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(courseSchema, ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackCourseModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(courseSchema, ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private val primaryPdfModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(pdfIndexSchema, ThinkingLevel.LOW)
        )
    }

    private val fallbackPdfModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(pdfIndexSchema, ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        language: AppLanguage,
        block: suspend (GenerativeModel) -> T
    ): T {
        val preflight = ensureValidAppCheckToken(forceRefresh = false)
        if (preflight.isFailure) {
            val err = preflight.exceptionOrNull()
            Log.w(TAG, "Initial App Check preflight failed; retrying once with forceRefresh=true", err)
            val retryPreflight = ensureValidAppCheckToken(forceRefresh = true)
            if (retryPreflight.isFailure) {
                throw IllegalStateException(userFacingAppCheckMessage(language), retryPreflight.exceptionOrNull() ?: err)
            }
        }

        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isAppCheckError(e)) {
                Log.w(TAG, "Primary AI call hit App Check error; forcing one token refresh and retrying", e)
                val refreshed = ensureValidAppCheckToken(forceRefresh = true)
                if (refreshed.isSuccess) {
                    try {
                        return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
                    } catch (retryEx: CancellationException) {
                        throw retryEx
                    } catch (retryEx: Exception) {
                        if (isAppCheckError(retryEx)) {
                            throw IllegalStateException(userFacingAppCheckMessage(language), retryEx)
                        }
                        if (!isTransientAiFailure(retryEx)) throw retryEx
                        Log.w(TAG, "Retry after App Check refresh hit transient error; falling back", retryEx)
                    }
                } else {
                    throw IllegalStateException(userFacingAppCheckMessage(language), refreshed.exceptionOrNull() ?: e)
                }
            } else if (!isTransientAiFailure(e)) {
                throw e
            } else {
                Log.w(TAG, "Primary model hit transient error; falling back", e)
            }
        }

        return try {
            withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isAppCheckError(e)) {
                throw IllegalStateException(userFacingAppCheckMessage(language), e)
            }
            throw e
        }
    }

    suspend fun analyzeUploadedPdf(
        pdfBytes: ByteArray,
        fileName: String,
        pageCount: Int,
        language: AppLanguage
    ): UploadedPdfIndex {
        val langInstruction = when (language) {
            AppLanguage.HINDI -> "Write summary in simple Hindi, keeping exact textbook chapter titles accurately from the PDF."
            AppLanguage.BILINGUAL -> "Keep textbook chapter titles and technical terms in English exactly as in the PDF, and write the summary in simple Hindi (Devanagari)."
            AppLanguage.ENGLISH -> "Write everything in clear simple English matching exact titles from the PDF."
        }

        val promptContent: Content = content {
            inlineData(pdfBytes, "application/pdf")
            text(
                """
                Read this uploaded textbook PDF ("$fileName").
                Extract the REAL chapters, sections, and key topics actually found inside this PDF.
                Do NOT invent chapters that are not present in the document.
                $langInstruction
                """.trimIndent()
            )
        }

        val rawJson = runWithFallback(primaryPdfModel, fallbackPdfModel, language) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI could not extract chapters from this PDF.")
        }

        val json = JSONObject(rawJson)
        val chaptersArr = json.optJSONArray("chapters") ?: JSONArray()
        val chapters = buildList {
            for (i in 0 until chaptersArr.length()) {
                val c = chaptersArr.optJSONObject(i) ?: continue
                val topicsArr = c.optJSONArray("topics") ?: JSONArray()
                val topics = (0 until topicsArr.length())
                    .mapNotNull { topicsArr.optString(it).takeIf(String::isNotBlank) }
                add(
                    PdfExtractedChapter(
                        number = c.optInt("number", i + 1),
                        title = c.optString("title", "Section ${i + 1}"),
                        topics = topics
                    )
                )
            }
        }

        return UploadedPdfIndex(
            fileName = fileName,
            pageCount = pageCount,
            detectedBookTitle = json.optString("detectedBookTitle", fileName.removeSuffix(".pdf")),
            detectedSubject = Subject.fromIdOrName(json.optString("detectedSubject", "science")),
            detectedClassLevel = json.optInt("detectedClassLevel", 9).coerceIn(6, 12),
            summary = json.optString("summary", ""),
            chapters = chapters,
            bytes = pdfBytes
        )
    }

    suspend fun generateTopicCourse(
        topicQuery: String,
        selectedSubject: Subject,
        language: AppLanguage,
        curriculumContext: CurriculumContext? = null,
        pdfBytes: ByteArray? = null,
        reExplainMode: Boolean = false,
        onStreamProgress: (Int) -> Unit = {}
    ): TopicCourse {
        val langRule = when (language) {
            AppLanguage.BILINGUAL -> """
                BILINGUAL LANGUAGE RULE (VERY IMPORTANT):
                - WRITTEN HEADINGS, SCIENTIFIC TERMS, FORMULAS, VISUAL TITLES, VISUAL NODE LABELS, KEYWORD TERMS, AND LESSON TITLES MUST BE IN ENGLISH (e.g., "Distance and Displacement", "Meristematic Tissue", "d = v × t").
                - DETAILED EXPLANATIONS (explanationHindi), realLifeExampleHindi, simpleMeaningHindi, commonMistake, rememberTip, shortSummaryHindi, and quiz explanationHindi MUST BE IN SIMPLE, NATURAL HINDI (Devanagari script), while keeping important English scientific terminology in English inside the Hindi sentences (e.g. "Distance का मतलब है तय किया गया कुल रास्ता।").
                - For English subject lessons, keep grammar sentences/examples in English and explain the rule simply in Hindi.
                - For Hindi subject lessons, preserve Hindi literary terms (संधि, समास, अलंकार) and explain them simply in Hindi.
            """.trimIndent()
            AppLanguage.HINDI -> "LANGUAGE: Write ALL student-facing explanations, titles, objectives, definitions, examples, commonMistake, rememberTip, visual node labels, and quiz questions in simple, natural Hindi (Devanagari script). Keep scientific symbols/formulas standard."
            AppLanguage.ENGLISH -> "LANGUAGE: Write ALL student-facing explanations, titles, objectives, definitions, examples, commonMistake, rememberTip, visual node labels, and quiz questions in clear, simple, friendly English."
        }

        val contextBlock = buildString {
            if (curriculumContext != null) {
                appendLine("CURRICULUM CONTEXT:")
                appendLine("- Board: ${curriculumContext.board}")
                appendLine("- Academic Session: ${curriculumContext.academicSession}")
                curriculumContext.classLevel?.let { appendLine("- Class: $it") }
                curriculumContext.textbookTitle?.let { appendLine("- Reference Textbook: $it") }
                curriculumContext.chapterTitle?.let { appendLine("- Chapter: $it") }
                curriculumContext.topicTitle?.let { appendLine("- Specific Topic: $it") }
                if (curriculumContext.isFromUploadedPdf) {
                    appendLine("- SOURCE: Ground strictly in the attached uploaded PDF textbook.")
                }
            }
            if (selectedSubject != Subject.ALL) {
                appendLine("- Subject focus: ${selectedSubject.labelEnglish}")
            }
            if (reExplainMode) {
                appendLine("- IMPORTANT: The student did NOT fully understand the previous explanation! Re-explain using a COMPLETELY NEW, simpler everyday analogy, slower step-by-step reasoning, and crystal-clear examples.")
            }
        }

        val promptText = """
            $langRule
            Topic to teach deeply and visually: "$topicQuery"
            $contextBlock
            Requirements:
            - Structure 4 progressive steps covering: (1) What is this concept & Why it matters, (2) Important parts/types/structure, (3) How it works step-by-step with formula/proof, (4) Real-life application & exam mastery.
            - Include textbookDefinition, formulaOrEquation (show intermediate steps in Maths!), commonMistake, rememberTip, conceptCheckQuestion, and additionalKnowledge.
            - Pick the most scientifically accurate animationTemplate and 4 aligned visualNodes.
            - Generate 5 concept-based exam MCQs explaining WHY each answer is correct.
        """.trimIndent()

        val requestContent: Content = content {
            if (pdfBytes != null && pdfBytes.isNotEmpty()) {
                inlineData(pdfBytes, "application/pdf")
            }
            text(promptText)
        }

        val rawJson = runWithFallback(primaryCourseModel, fallbackCourseModel, language) { model ->
            val buffer = StringBuilder()
            var emittedChars = 0
            model.generateContentStream(requestContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    emittedChars += delta.length
                    onStreamProgress(emittedChars)
                }
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException(
                if (language.usesHindiExplanation) "AI ने खाली उत्तर दिया। कृपया फिर प्रयास करें।"
                else "AI returned an empty response. Please try again."
            )
        }

        return TopicJsonCodec.parseCourse(
            rawJson = rawJson,
            queryText = topicQuery,
            requestedSubject = selectedSubject,
            language = language,
            curriculumContext = curriculumContext
        )
    }
}
