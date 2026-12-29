package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object TopicJsonCodec {

    fun parseCourse(
        rawJson: String,
        queryText: String,
        requestedSubject: Subject,
        language: AppLanguage = AppLanguage.BILINGUAL,
        curriculumContext: CurriculumContext? = null
    ): TopicCourse {
        val json = JSONObject(rawJson)

        val titleHindi = json.optString("topicTitleHindi").ifBlank { queryText }
        val titleEnglish = json.optString("topicTitleEnglish").ifBlank { queryText }
        val subjectStr = json.optString("subject", requestedSubject.labelEnglish)
        val parsedSubject = if (requestedSubject != Subject.ALL) {
            requestedSubject
        } else {
            Subject.fromIdOrName(subjectStr)
        }
        val difficulty = json.optString("difficultyLevel", if (language == AppLanguage.HINDI) "आसान" else "Easy")
            .ifBlank { if (language == AppLanguage.HINDI) "आसान" else "Easy" }
        val minutes = json.optInt("estimatedMinutes", 8).coerceIn(2, 35)
        val summaryHindi = json.optString("shortSummaryHindi").ifBlank {
            if (language.usesHindiExplanation) {
                "इस पाठ में हमने $titleEnglish के मुख्य सिद्धांत, कारण, वास्तविक उदाहरण और याद रखने योग्य बातें समझीं।"
            } else {
                "In this lesson, we explored the core concepts and real-world applications of $titleEnglish."
            }
        }

        val visualObj = json.optJSONObject("visualSpec") ?: JSONObject()
        val aiTemplate = AnimationTemplate.fromWire(
            visualObj.optString("animationTemplate", AnimationTemplate.DYNAMIC_FLOW_DIAGRAM.wireName)
        )
        val visualTitle = visualObj.optString("visualTitleHindi").ifBlank { titleHindi }
        val visualRelation = visualObj.optString("visualRelationLabel").ifBlank {
            if (language == AppLanguage.HINDI) "चरण-दर-चरण प्रक्रिया" else "Step-by-step process"
        }
        val cycleMode = visualObj.optBoolean("cycleMode", false)
        val nodesArray = visualObj.optJSONArray("visualNodes") ?: JSONArray()
        val nodes = buildList {
            for (i in 0 until nodesArray.length()) {
                val n = nodesArray.optJSONObject(i) ?: continue
                add(
                    VisualNode(
                        id = n.optString("id", "node_$i"),
                        label = n.optString("label", if (language == AppLanguage.HINDI) "चरण ${i + 1}" else "Step ${i + 1}"),
                        subtitle = n.optString("subtitle", ""),
                        badge = n.optString("badge", "${i + 1}"),
                        colorHex = AnimationPlanValidator.sanitizeHex(n.optString("colorHex", "#3B82F6"))
                    )
                )
            }
        }
        val rawPlan = AnimationPlanValidator.parseFromJson(visualObj.optJSONObject("animationPlan"))
        val validatedPlan = AnimationPlanValidator.validateAndNormalize(
            rawPlan = rawPlan,
            query = "$queryText $titleEnglish",
            subject = parsedSubject,
            aiSuggestedTemplate = aiTemplate,
            visualNodes = nodes,
            language = language
        )
        val template = validatedPlan.matchedTemplate

        val lessonsArray = json.optJSONArray("lessons") ?: JSONArray()
        val lessons = buildList {
            for (i in 0 until lessonsArray.length()) {
                val l = lessonsArray.optJSONObject(i) ?: continue
                val ptsArray = l.optJSONArray("importantPoints") ?: JSONArray()
                val pts = (0 until ptsArray.length())
                    .mapNotNull { ptsArray.optString(it).takeIf(String::isNotBlank) }

                val kwArray = l.optJSONArray("keywords") ?: JSONArray()
                val kws = buildList {
                    for (k in 0 until kwArray.length()) {
                        val kwObj = kwArray.optJSONObject(k) ?: continue
                        val term = kwObj.optString("term")
                        val meaning = kwObj.optString("simpleMeaningHindi")
                        if (term.isNotBlank() && meaning.isNotBlank()) {
                            add(KeywordMeaning(term = term, simpleMeaningHindi = meaning))
                        }
                    }
                }

                fun cleanOptional(key: String): String? =
                    l.optString(key).takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }

                add(
                    LessonStep(
                        stepNumber = l.optInt("stepNumber", i + 1),
                        titleHindi = l.optString("titleHindi", if (language == AppLanguage.HINDI) "पाठ ${i + 1}" else "Step ${i + 1}"),
                        explanationHindi = l.optString("explanationHindi", ""),
                        importantPoints = pts,
                        realLifeExampleHindi = l.optString("realLifeExampleHindi", ""),
                        formulaOrEquation = cleanOptional("formulaOrEquation"),
                        keywords = kws,
                        visualFocusIndex = l.optInt("visualFocusIndex", i),
                        learningObjective = cleanOptional("learningObjective"),
                        textbookDefinition = cleanOptional("textbookDefinition"),
                        additionalKnowledge = cleanOptional("additionalKnowledge"),
                        commonMistake = cleanOptional("commonMistake"),
                        rememberTip = cleanOptional("rememberTip"),
                        conceptCheckQuestion = cleanOptional("conceptCheckQuestion"),
                        whatWhyHowTag = cleanOptional("whatWhyHowTag")
                    )
                )
            }
        }

        val quizArray = json.optJSONArray("quiz") ?: JSONArray()
        val quiz = buildList {
            for (i in 0 until quizArray.length()) {
                val q = quizArray.optJSONObject(i) ?: continue
                val optsArr = q.optJSONArray("options") ?: JSONArray()
                val opts = (0 until optsArr.length())
                    .map { optsArr.optString(it) }
                    .filter { it.isNotBlank() }
                if (opts.size >= 2) {
                    val correctIdx = q.optInt("correctIndex", 0).coerceIn(0, opts.lastIndex)
                    add(
                        QuizQuestion(
                            questionHindi = q.optString("questionHindi", if (language == AppLanguage.HINDI) "प्रश्न ${i + 1}" else "Question ${i + 1}"),
                            options = opts,
                            correctIndex = correctIdx,
                            explanationHindi = q.optString("explanationHindi", "")
                        )
                    )
                }
            }
        }

        val storedLang = json.optString("languageCode").takeIf { it.isNotBlank() }
            ?.let(AppLanguage::fromCode) ?: language

        val parsedCtx = json.optJSONObject("curriculumContext")?.let { c ->
            CurriculumContext(
                academicSession = c.optString("academicSession", "2026–27"),
                board = c.optString("board", "CBSE").ifBlank { "CBSE" },
                classLevel = c.optInt("classLevel", 0).takeIf { it > 0 },
                textbookTitle = c.optString("textbookTitle").takeIf { it.isNotBlank() },
                chapterTitle = c.optString("chapterTitle").takeIf { it.isNotBlank() },
                topicTitle = c.optString("topicTitle").takeIf { it.isNotBlank() },
                isFromUploadedPdf = c.optBoolean("isFromUploadedPdf", false),
                pdfFileName = c.optString("pdfFileName").takeIf { it.isNotBlank() },
                learningModeCode = c.optString("learningModeCode", storedLang.code)
            )
        } ?: curriculumContext?.copy(learningModeCode = storedLang.code)

        val stableId = "${parsedSubject.id}_${storedLang.code}_${titleEnglish.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { queryText.hashCode().toString() }}"

        return TopicCourse(
            id = stableId,
            queryText = queryText,
            topicTitleHindi = titleHindi,
            topicTitleEnglish = titleEnglish,
            subject = parsedSubject,
            difficultyLevel = difficulty,
            estimatedMinutes = minutes,
            shortSummaryHindi = summaryHindi,
            visualSpec = VisualSpec(
                animationTemplate = template,
                visualTitleHindi = visualTitle,
                visualRelationLabel = visualRelation,
                cycleMode = cycleMode,
                visualNodes = nodes,
                animationPlan = validatedPlan
            ),
            lessons = lessons.ifEmpty {
                error("AI returned empty lesson list for $queryText")
            },
            quiz = quiz,
            language = storedLang,
            curriculumContext = parsedCtx
        )
    }

    fun encodeCourse(course: TopicCourse): String {
        val root = JSONObject()
        root.put("topicTitleHindi", course.topicTitleHindi)
        root.put("topicTitleEnglish", course.topicTitleEnglish)
        root.put("subject", course.subject.id)
        root.put("difficultyLevel", course.difficultyLevel)
        root.put("estimatedMinutes", course.estimatedMinutes)
        root.put("shortSummaryHindi", course.shortSummaryHindi)
        root.put("languageCode", course.language.code)

        course.curriculumContext?.let { c ->
            root.put(
                "curriculumContext",
                JSONObject().apply {
                    put("academicSession", c.academicSession)
                    put("board", c.board)
                    put("classLevel", c.classLevel ?: 0)
                    put("textbookTitle", c.textbookTitle ?: "")
                    put("chapterTitle", c.chapterTitle ?: "")
                    put("topicTitle", c.topicTitle ?: "")
                    put("isFromUploadedPdf", c.isFromUploadedPdf)
                    put("pdfFileName", c.pdfFileName ?: "")
                    put("learningModeCode", c.learningModeCode)
                }
            )
        }

        val visual = JSONObject()
        visual.put("animationTemplate", course.visualSpec.animationTemplate.wireName)
        visual.put("visualTitleHindi", course.visualSpec.visualTitleHindi)
        visual.put("visualRelationLabel", course.visualSpec.visualRelationLabel)
        visual.put("cycleMode", course.visualSpec.cycleMode)
        val nodesArr = JSONArray()
        course.visualSpec.visualNodes.forEach { n ->
            nodesArr.put(
                JSONObject().apply {
                    put("id", n.id)
                    put("label", n.label)
                    put("subtitle", n.subtitle)
                    put("badge", n.badge)
                    put("colorHex", n.colorHex)
                }
            )
        }
        visual.put("visualNodes", nodesArr)
        course.visualSpec.animationPlan?.let { plan ->
            visual.put("animationPlan", AnimationPlanValidator.toJson(plan))
        }
        root.put("visualSpec", visual)

        val lessonsArr = JSONArray()
        course.lessons.forEach { l ->
            lessonsArr.put(
                JSONObject().apply {
                    put("stepNumber", l.stepNumber)
                    put("titleHindi", l.titleHindi)
                    put("explanationHindi", l.explanationHindi)
                    put("importantPoints", JSONArray(l.importantPoints))
                    put("realLifeExampleHindi", l.realLifeExampleHindi)
                    put("formulaOrEquation", l.formulaOrEquation ?: "")
                    put("learningObjective", l.learningObjective ?: "")
                    put("textbookDefinition", l.textbookDefinition ?: "")
                    put("additionalKnowledge", l.additionalKnowledge ?: "")
                    put("commonMistake", l.commonMistake ?: "")
                    put("rememberTip", l.rememberTip ?: "")
                    put("conceptCheckQuestion", l.conceptCheckQuestion ?: "")
                    put("whatWhyHowTag", l.whatWhyHowTag ?: "")
                    put("visualFocusIndex", l.visualFocusIndex)
                    val kwArr = JSONArray()
                    l.keywords.forEach { kw ->
                        kwArr.put(
                            JSONObject().apply {
                                put("term", kw.term)
                                put("simpleMeaningHindi", kw.simpleMeaningHindi)
                            }
                        )
                    }
                    put("keywords", kwArr)
                }
            )
        }
        root.put("lessons", lessonsArr)

        val quizArr = JSONArray()
        course.quiz.forEach { q ->
            quizArr.put(
                JSONObject().apply {
                    put("questionHindi", q.questionHindi)
                    put("options", JSONArray(q.options))
                    put("correctIndex", q.correctIndex)
                    put("explanationHindi", q.explanationHindi)
                }
            )
        }
        root.put("quiz", quizArr)

        return root.toString()
    }
}
