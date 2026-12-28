package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.abs

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user operation." }
        return uid
    }

    private fun sanitizeDocId(rawId: String): String {
        val cleaned = rawId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").trim('_').take(120)
        return cleaned.ifBlank { "lesson_${abs(rawId.hashCode())}" }
    }

    fun observeRecentLessons(userId: String): Flow<List<CachedTopicSummary>> = flow {
        val path = "users/$userId/lessons"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("lessons")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc -> docToSummary(doc) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getCourseById(userId: String, lessonId: String): Result<TopicCourse?> {
        val safeId = sanitizeDocId(lessonId)
        val path = "users/$userId/lessons/$safeId"
        return try {
            val uid = requireUserId(userId)
            val snap = db.collection("users")
                .document(uid)
                .collection("lessons")
                .document(safeId)
                .get()
                .await()
            if (!snap.exists()) return Result.success(null)
            Result.success(docToCourse(snap))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun upsertCourse(
        userId: String,
        course: TopicCourse,
        lastScore: Int? = null,
        totalQuestions: Int = course.quiz.size
    ): Result<String> {
        val safeId = sanitizeDocId(course.id)
        val path = "users/$userId/lessons/$safeId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users")
                .document(uid)
                .collection("lessons")
                .document(safeId)

            val existingSnap = docRef.get().await()
            val payload = buildCourseMap(
                uid = uid,
                course = course,
                lastScore = lastScore,
                totalQuestions = totalQuestions.coerceIn(0, 100),
                includeCreatedAt = !existingSnap.exists()
            )
            if (existingSnap.exists()) {
                docRef.update(payload).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(safeId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateQuizScore(
        userId: String,
        course: TopicCourse,
        score: Int,
        total: Int
    ): Result<Unit> {
        val safeId = sanitizeDocId(course.id)
        val path = "users/$userId/lessons/$safeId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users")
                .document(uid)
                .collection("lessons")
                .document(safeId)

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "lastScore" to score.coerceIn(0, 100),
                        "totalQuestions" to total.coerceIn(0, 100),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = buildCourseMap(
                    uid = uid,
                    course = course,
                    lastScore = score.coerceIn(0, 100),
                    totalQuestions = total.coerceIn(0, 100),
                    includeCreatedAt = true
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteLesson(userId: String, lessonId: String): Result<Unit> {
        val safeId = sanitizeDocId(lessonId)
        val path = "users/$userId/lessons/$safeId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users")
                .document(uid)
                .collection("lessons")
                .document(safeId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeCustomSyllabus(userId: String): Flow<List<CustomSyllabusItem>> = flow {
        val path = "users/$userId/custom_syllabus"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("custom_syllabus")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc -> docToSyllabusItem(doc) }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addCustomSyllabusEntry(
        userId: String,
        academicSession: String,
        classLevel: Int,
        subject: Subject,
        textbookTitle: String,
        chapterNumber: Int,
        chapterTitle: String,
        topicTitle: String
    ): Result<String> {
        val basePath = "users/$userId/custom_syllabus"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users")
                .document(uid)
                .collection("custom_syllabus")
                .document()

            val payload = mapOf(
                "userId" to uid,
                "academicSession" to academicSession.trim().take(20).ifBlank { "2026–27" },
                "classLevel" to classLevel.coerceIn(1, 12),
                "subjectId" to subject.id.take(50),
                "textbookTitle" to textbookTitle.trim().take(200),
                "chapterNumber" to chapterNumber.coerceIn(1, 500),
                "chapterTitle" to chapterTitle.trim().take(200),
                "topicTitle" to topicTitle.trim().take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, basePath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomSyllabusEntry(userId: String, entryId: String): Result<Unit> {
        val path = "users/$userId/custom_syllabus/$entryId"
        return try {
            val uid = requireUserId(userId)
            require(entryId.isNotBlank()) { "Entry ID must not be blank" }
            db.collection("users")
                .document(uid)
                .collection("custom_syllabus")
                .document(entryId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun buildCourseMap(
        uid: String,
        course: TopicCourse,
        lastScore: Int?,
        totalQuestions: Int,
        includeCreatedAt: Boolean
    ): Map<String, Any> {
        val visualMap = mapOf(
            "animationTemplate" to course.visualSpec.animationTemplate.wireName,
            "visualTitleHindi" to course.visualSpec.visualTitleHindi.take(300),
            "visualRelationLabel" to course.visualSpec.visualRelationLabel.take(300),
            "cycleMode" to course.visualSpec.cycleMode,
            "visualNodes" to course.visualSpec.visualNodes.take(20).map { node ->
                mapOf(
                    "id" to node.id.take(80),
                    "label" to node.label.take(160),
                    "subtitle" to node.subtitle.take(300),
                    "badge" to node.badge.take(40),
                    "colorHex" to node.colorHex.take(16)
                )
            }
        )

        val lessonsList = course.lessons.take(20).map { step ->
            mapOf(
                "stepNumber" to step.stepNumber,
                "titleHindi" to step.titleHindi.take(300),
                "explanationHindi" to step.explanationHindi.take(6000),
                "importantPoints" to step.importantPoints.take(20).map { it.take(500) },
                "realLifeExampleHindi" to step.realLifeExampleHindi.take(1500),
                "formulaOrEquation" to step.formulaOrEquation?.take(500),
                "learningObjective" to step.learningObjective?.take(500),
                "textbookDefinition" to step.textbookDefinition?.take(1500),
                "additionalKnowledge" to step.additionalKnowledge?.take(1500),
                "commonMistake" to step.commonMistake?.take(1000),
                "rememberTip" to step.rememberTip?.take(800),
                "conceptCheckQuestion" to step.conceptCheckQuestion?.take(800),
                "whatWhyHowTag" to step.whatWhyHowTag?.take(100),
                "visualFocusIndex" to step.visualFocusIndex,
                "keywords" to step.keywords.take(20).map { kw ->
                    mapOf(
                        "term" to kw.term.take(120),
                        "simpleMeaningHindi" to kw.simpleMeaningHindi.take(400)
                    )
                }
            ).filterValues { it != null }
        }

        val quizList = course.quiz.take(20).map { q ->
            mapOf(
                "questionHindi" to q.questionHindi.take(600),
                "options" to q.options.take(6).map { it.take(300) },
                "correctIndex" to q.correctIndex,
                "explanationHindi" to q.explanationHindi.take(1000)
            )
        }

        val ctxMap = (course.curriculumContext ?: CurriculumContext(learningModeCode = course.language.code)).let { c ->
            mapOf(
                "academicSession" to c.academicSession.take(20),
                "board" to c.board.take(20),
                "classLevel" to c.classLevel,
                "textbookTitle" to c.textbookTitle?.take(200),
                "chapterTitle" to c.chapterTitle?.take(200),
                "topicTitle" to c.topicTitle?.take(300),
                "isFromUploadedPdf" to c.isFromUploadedPdf,
                "pdfFileName" to c.pdfFileName?.take(200),
                "learningModeCode" to course.language.code
            ).filterValues { it != null }
        }

        val raw = mutableMapOf<String, Any?>(
            "queryText" to course.queryText.trim().take(500).ifBlank { "Topic" },
            "topicTitleHindi" to course.topicTitleHindi.trim().take(300).ifBlank { "Lesson" },
            "topicTitleEnglish" to course.topicTitleEnglish.trim().take(300).ifBlank { "Lesson" },
            "subjectId" to course.subject.id.take(50),
            "difficultyLevel" to course.difficultyLevel.trim().take(80).ifBlank { "Easy" },
            "estimatedMinutes" to course.estimatedMinutes.coerceIn(1, 120),
            "shortSummaryHindi" to course.shortSummaryHindi.take(4000),
            "languageCode" to course.language.firestoreCode,
            "animationTemplate" to course.visualSpec.animationTemplate.wireName.take(80),
            "visualSpec" to visualMap,
            "lessons" to lessonsList,
            "quiz" to quizList,
            "curriculumContext" to ctxMap,
            "lastScore" to lastScore?.coerceIn(0, 100),
            "totalQuestions" to totalQuestions.coerceIn(0, 100),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (includeCreatedAt) {
            raw["userId"] = uid
            raw["createdAt"] = FieldValue.serverTimestamp()
        }
        return raw.filterValues { it != null } as Map<String, Any>
    }

    private fun docToSummary(doc: DocumentSnapshot): CachedTopicSummary? {
        val data = doc.data ?: return null
        val updated = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?: Timestamp.now()
        return CachedTopicSummary(
            id = doc.id,
            topicTitleHindi = data["topicTitleHindi"] as? String ?: return null,
            topicTitleEnglish = data["topicTitleEnglish"] as? String ?: "",
            subject = Subject.fromIdOrName(data["subjectId"] as? String ?: "science"),
            template = AnimationTemplate.fromWire(data["animationTemplate"] as? String ?: ""),
            lastScore = (data["lastScore"] as? Number)?.toInt(),
            totalQuestions = (data["totalQuestions"] as? Number)?.toInt() ?: 0,
            updatedAtMillis = updated.toDate().time
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun docToCourse(doc: DocumentSnapshot): TopicCourse? {
        val data = doc.data ?: return null
        val visualRaw = data["visualSpec"] as? Map<String, Any?> ?: emptyMap()
        val nodesRaw = visualRaw["visualNodes"] as? List<Map<String, Any?>> ?: emptyList()
        val nodes = nodesRaw.mapIndexed { idx, n ->
            VisualNode(
                id = n["id"] as? String ?: "node_$idx",
                label = n["label"] as? String ?: "Step ${idx + 1}",
                subtitle = n["subtitle"] as? String ?: "",
                badge = n["badge"] as? String ?: "${idx + 1}",
                colorHex = n["colorHex"] as? String ?: "#3B82F6"
            )
        }

        val lessonsRaw = data["lessons"] as? List<Map<String, Any?>> ?: emptyList()
        val lessons = lessonsRaw.mapIndexed { idx, l ->
            val pts = (l["importantPoints"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            val kwRaw = l["keywords"] as? List<Map<String, Any?>> ?: emptyList()
            val kws = kwRaw.mapNotNull { kw ->
                val term = kw["term"] as? String ?: return@mapNotNull null
                val meaning = kw["simpleMeaningHindi"] as? String ?: return@mapNotNull null
                KeywordMeaning(term = term, simpleMeaningHindi = meaning)
            }
            LessonStep(
                stepNumber = (l["stepNumber"] as? Number)?.toInt() ?: (idx + 1),
                titleHindi = l["titleHindi"] as? String ?: "Lesson ${idx + 1}",
                explanationHindi = l["explanationHindi"] as? String ?: "",
                importantPoints = pts,
                realLifeExampleHindi = l["realLifeExampleHindi"] as? String ?: "",
                formulaOrEquation = l["formulaOrEquation"] as? String,
                keywords = kws,
                visualFocusIndex = (l["visualFocusIndex"] as? Number)?.toInt() ?: idx,
                learningObjective = l["learningObjective"] as? String,
                textbookDefinition = l["textbookDefinition"] as? String,
                additionalKnowledge = l["additionalKnowledge"] as? String,
                commonMistake = l["commonMistake"] as? String,
                rememberTip = l["rememberTip"] as? String,
                conceptCheckQuestion = l["conceptCheckQuestion"] as? String,
                whatWhyHowTag = l["whatWhyHowTag"] as? String
            )
        }
        if (lessons.isEmpty()) return null

        val quizRaw = data["quiz"] as? List<Map<String, Any?>> ?: emptyList()
        val quiz = quizRaw.mapNotNull { q ->
            val opts = (q["options"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
            if (opts.size < 2) return@mapNotNull null
            QuizQuestion(
                questionHindi = q["questionHindi"] as? String ?: "",
                options = opts,
                correctIndex = ((q["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, opts.lastIndex),
                explanationHindi = q["explanationHindi"] as? String ?: ""
            )
        }

        val ctxRaw = data["curriculumContext"] as? Map<String, Any?>
        val ctx = ctxRaw?.let { c ->
            CurriculumContext(
                academicSession = c["academicSession"] as? String ?: "2026–27",
                board = c["board"] as? String ?: "CBSE",
                classLevel = (c["classLevel"] as? Number)?.toInt(),
                textbookTitle = c["textbookTitle"] as? String,
                chapterTitle = c["chapterTitle"] as? String,
                topicTitle = c["topicTitle"] as? String,
                isFromUploadedPdf = c["isFromUploadedPdf"] as? Boolean ?: false,
                pdfFileName = c["pdfFileName"] as? String,
                learningModeCode = c["learningModeCode"] as? String ?: (data["languageCode"] as? String ?: "bi")
            )
        }

        val updated = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?: Timestamp.now()

        val resolvedLang = AppLanguage.fromCode(
            ctx?.learningModeCode?.takeIf { it.isNotBlank() }
                ?: (data["languageCode"] as? String ?: "bi")
        )

        return TopicCourse(
            id = doc.id,
            queryText = data["queryText"] as? String ?: "",
            topicTitleHindi = data["topicTitleHindi"] as? String ?: "",
            topicTitleEnglish = data["topicTitleEnglish"] as? String ?: "",
            subject = Subject.fromIdOrName(data["subjectId"] as? String ?: "science"),
            difficultyLevel = data["difficultyLevel"] as? String ?: "Easy",
            estimatedMinutes = (data["estimatedMinutes"] as? Number)?.toInt() ?: 6,
            shortSummaryHindi = data["shortSummaryHindi"] as? String ?: "",
            visualSpec = VisualSpec(
                animationTemplate = AnimationTemplate.fromWire(
                    visualRaw["animationTemplate"] as? String
                        ?: data["animationTemplate"] as? String
                        ?: ""
                ),
                visualTitleHindi = visualRaw["visualTitleHindi"] as? String ?: "",
                visualRelationLabel = visualRaw["visualRelationLabel"] as? String ?: "",
                cycleMode = visualRaw["cycleMode"] as? Boolean ?: false,
                visualNodes = nodes
            ),
            lessons = lessons,
            quiz = quiz,
            language = resolvedLang,
            curriculumContext = ctx,
            createdAtMillis = updated.toDate().time
        )
    }

    private fun docToSyllabusItem(doc: DocumentSnapshot): CustomSyllabusItem? {
        val data = doc.data ?: return null
        return CustomSyllabusItem(
            id = doc.id,
            academicSession = data["academicSession"] as? String ?: "2026–27",
            classLevel = (data["classLevel"] as? Number)?.toInt() ?: 9,
            subject = Subject.fromIdOrName(data["subjectId"] as? String ?: "science"),
            textbookTitle = data["textbookTitle"] as? String ?: "",
            chapterNumber = (data["chapterNumber"] as? Number)?.toInt() ?: 1,
            chapterTitle = data["chapterTitle"] as? String ?: "",
            topicTitle = data["topicTitle"] as? String ?: ""
        )
    }
}
