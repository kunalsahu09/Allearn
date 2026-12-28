package com.example.ai

import android.util.Log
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
            "topicTitleHindi" to Schema.string(description = "Clear topic title in the requested language"),
            "topicTitleEnglish" to Schema.string(description = "Short topic subtitle or category in English"),
            "subject" to Schema.enumeration(
                values = listOf(
                    "science", "physics", "chemistry", "biology",
                    "mathematics", "social_science", "history",
                    "geography", "civics", "economics", "english", "hindi"
                ),
                description = "Most relevant academic subject"
            ),
            "difficultyLevel" to Schema.string(description = "Difficulty like Easy/Medium/Hard (or सरल/मध्यम/कठिन)"),
            "estimatedMinutes" to Schema.integer(description = "Estimated study minutes between 4 and 15"),
            "shortSummaryHindi" to Schema.string(description = "Concise textbook-aligned chapter summary in the requested language"),
            "visualSpec" to Schema.obj(
                properties = mapOf(
                    "animationTemplate" to Schema.enumeration(
                        values = AnimationTemplate.entries.map { it.wireName },
                        description = "Choose the SINGLE most scientifically accurate template: DISTANCE_MOTION for distance/speed/time/motion along a road; GRAVITY_FREE_FALL for gravity/free-fall/weight/g; NEWTON_ACTION_REACTION for action-reaction forces; PHOTOSYNTHESIS for plant photosynthesis; HUMAN_HEART for heart/blood circulation; DIGESTIVE_SYSTEM for digestion; VOLCANO_ERUPTION for volcanoes/magma; SOLAR_SYSTEM for planets/orbits; PYTHAGORAS_TRIANGLE for Pythagoras/right triangles; ATOMIC_STRUCTURE for atoms/Bohr shells; SUPPLY_DEMAND_GRAPH for supply/demand/equilibrium; HISTORICAL_TIMELINE for chronological events; DYNAMIC_FLOW_DIAGRAM when no specialized template directly fits."
                    ),
                    "visualTitleHindi" to Schema.string(description = "Short visual title in requested language"),
                    "visualRelationLabel" to Schema.string(description = "Short description of how the parts interact or flow"),
                    "cycleMode" to Schema.boolean(description = "True if the diagram represents a repeating cycle"),
                    "visualNodes" to Schema.array(
                        items = Schema.obj(
                            properties = mapOf(
                                "id" to Schema.string(),
                                "label" to Schema.string(description = "Short 2-3 word label"),
                                "subtitle" to Schema.string(description = "Brief 3-6 word explanation or date"),
                                "badge" to Schema.string(description = "Short badge like 1, 1789, LA, O2, a²"),
                                "colorHex" to Schema.string(description = "Hex color like #3B82F6, #10B981, #F59E0B, #8B5CF6, #EF4444, #06B6D4")
                            )
                        )
                    )
                )
            ),
            "lessons" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "stepNumber" to Schema.integer(),
                        "titleHindi" to Schema.string(description = "Friendly lesson heading"),
                        "learningObjective" to Schema.string(description = "Brief CBSE/NCERT learning objective for this step", nullable = true),
                        "textbookDefinition" to Schema.string(description = "Exact textbook-style core definition or rule if applicable", nullable = true),
                        "explanationHindi" to Schema.string(description = "3 to 5 clear short sentences separated by periods (or । for Hindi) for voice highlight"),
                        "importantPoints" to Schema.array(items = Schema.string()),
                        "realLifeExampleHindi" to Schema.string(),
                        "formulaOrEquation" to Schema.string(nullable = true),
                        "additionalKnowledge" to Schema.string(description = "Optional extra context clearly separated from core textbook content", nullable = true),
                        "keywords" to Schema.array(
                            items = Schema.obj(
                                properties = mapOf(
                                    "term" to Schema.string(),
                                    "simpleMeaningHindi" to Schema.string()
                                )
                            )
                        ),
                        "visualFocusIndex" to Schema.integer(description = "0-based index (0 to 3) matching the specific animation object/scene explained in this lesson step")
                    ),
                    optionalProperties = listOf("formulaOrEquation", "learningObjective", "textbookDefinition", "additionalKnowledge")
                )
            ),
            "quiz" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "questionHindi" to Schema.string(),
                        "options" to Schema.array(items = Schema.string()),
                        "correctIndex" to Schema.integer(),
                        "explanationHindi" to Schema.string()
                    )
                ),
                description = "Exactly 5 NCERT-style exam preparation MCQ questions"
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
            You are "LearnVisually AI", an accurate, friendly CBSE/NCERT visual teacher.
            Rules:
            1. Write ALL student-facing fields in the EXACT language requested by the prompt (simple clear English OR simple natural Hindi Devanagari script).
            2. Strictly follow CBSE 2026-27 & NCERT accuracy. Never invent fake chapter numbers or claim unsourced trivia is part of the official textbook.
            3. Clearly separate core textbook content (textbookDefinition & explanationHindi) from bonus context (additionalKnowledge).
            4. If an uploaded PDF is provided, ground explanations, definitions, and quiz questions directly in that PDF while keeping its exact meaning.
            5. Before selecting animationTemplate, identify the core objects, actions, forces, measurements, and cause-effect relationships. Select the specialized template ONLY when it accurately demonstrates that exact concept (e.g., DISTANCE_MOTION for distance/speed/time, GRAVITY_FREE_FALL for gravity/falling objects, PHOTOSYNTHESIS for photosynthesis); otherwise use DYNAMIC_FLOW_DIAGRAM with 4-6 accurate, concise nodes.
            6. Provide exactly 4 visualNodes aligned 1-to-1 with the 4 lesson steps (visualFocusIndex 0, 1, 2, 3) so each scene highlights the exact object/concept currently explained. Keep node labels concise (2-3 words max) in the exact requested language.
            7. Keep explanationHindi as 3-5 clear short sentences separated by '.' (English) or '।' (Hindi) for smooth voice highlight playback.
            8. Generate exactly 4 progressive step-by-step lessons and exactly 5 exam-ready MCQs.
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
        // Proactively ensure an App Check token is available before sending the AI request.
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
        val langInstruction = if (language == AppLanguage.HINDI) {
            "Write summary in simple Hindi, keeping exact textbook chapter titles accurately from the PDF."
        } else {
            "Write everything in clear simple English matching exact titles from the PDF."
        }

        val promptContent: Content = content {
            inlineData(pdfBytes, "application/pdf")
            text(
                """
                Read this uploaded NCERT/CBSE textbook PDF ("$fileName").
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
        onStreamProgress: (Int) -> Unit = {}
    ): TopicCourse {
        val langRule = if (language == AppLanguage.HINDI) {
            "LANGUAGE: Write ALL student-facing explanations, titles, objectives, definitions, additionalKnowledge, examples, visual node labels, and quiz questions in simple, warm, natural Hindi (Devanagari script). Keep scientific symbols/formulas standard."
        } else {
            "LANGUAGE: Write ALL student-facing explanations, titles, objectives, definitions, additionalKnowledge, examples, visual node labels, and quiz questions in clear, simple, friendly English."
        }

        val contextBlock = buildString {
            if (curriculumContext != null) {
                appendLine("OFFICIAL CURRICULUM CONTEXT:")
                appendLine("- Academic Session: ${curriculumContext.academicSession}")
                curriculumContext.classLevel?.let { appendLine("- Class: $it") }
                curriculumContext.textbookTitle?.let { appendLine("- Prescribed NCERT Textbook: $it") }
                curriculumContext.chapterTitle?.let { appendLine("- Chapter: $it") }
                curriculumContext.topicTitle?.let { appendLine("- Specific Topic: $it") }
                if (curriculumContext.isFromUploadedPdf) {
                    appendLine("- SOURCE: Ground strictly in the attached uploaded PDF textbook.")
                }
            }
            if (selectedSubject != Subject.ALL) {
                appendLine("- Subject focus: ${selectedSubject.labelEnglish}")
            }
        }

        val promptText = """
            $langRule
            Topic to teach visually: "$topicQuery"
            $contextBlock
            Requirements:
            - Clearly provide textbookDefinition (official concept) and keep extra facts strictly inside additionalKnowledge.
            - Include a concise CBSE/NCERT learningObjective on each lesson step.
            - Build 4 progressive lessons, an accurate visualSpec animation, chapter summary, and 5 exam-ready MCQs.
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
                if (language == AppLanguage.HINDI) "AI ने खाली उत्तर दिया। कृपया फिर प्रयास करें।"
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
