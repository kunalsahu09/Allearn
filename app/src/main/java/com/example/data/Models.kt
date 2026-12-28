package com.example.data

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "EN"),
    HINDI("hi", "हिन्दी");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class Subject(
    val id: String,
    val labelHindi: String,
    val labelEnglish: String
) {
    ALL("all", "सभी विषय", "All Subjects"),
    SCIENCE("science", "विज्ञान", "Science"),
    PHYSICS("physics", "भौतिकी", "Physics"),
    CHEMISTRY("chemistry", "रसायन विज्ञान", "Chemistry"),
    BIOLOGY("biology", "जीव विज्ञान", "Biology"),
    MATHEMATICS("mathematics", "गणित", "Mathematics"),
    SOCIAL_SCIENCE("social_science", "सामाजिक विज्ञान", "Social Science"),
    HISTORY("history", "इतिहास", "History"),
    GEOGRAPHY("geography", "भूगोल", "Geography"),
    CIVICS("civics", "नागरिक शास्त्र", "Civics"),
    ECONOMICS("economics", "अर्थशास्त्र", "Economics"),
    ENGLISH("english", "अंग्रेज़ी", "English"),
    HINDI("hindi", "हिंदी", "Hindi");

    fun displayLabel(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) labelHindi else labelEnglish

    companion object {
        fun fromIdOrName(value: String): Subject {
            val lower = value.trim().lowercase()
            return entries.firstOrNull {
                it.id == lower ||
                    it.labelEnglish.lowercase() == lower ||
                    it.labelHindi == value.trim() ||
                    lower.contains(it.id)
            } ?: SCIENCE
        }
    }
}

enum class AnimationTemplate(val wireName: String, val labelEnglish: String, val labelHindi: String) {
    DISTANCE_MOTION("DISTANCE_MOTION", "Distance, Speed & Time", "दूरी, चाल और समय"),
    GRAVITY_FREE_FALL("GRAVITY_FREE_FALL", "Gravity & Free Fall", "गुरुत्वाकर्षण और मुक्त पतन"),
    NEWTON_ACTION_REACTION("NEWTON_ACTION_REACTION", "Force & Motion Animation", "गति व बल एनीमेशन"),
    HUMAN_HEART("HUMAN_HEART", "Live Heart Model", "जीवित हृदय मॉडल"),
    VOLCANO_ERUPTION("VOLCANO_ERUPTION", "Volcano Eruption", "ज्वालामुखी विस्फोट"),
    HISTORICAL_TIMELINE("HISTORICAL_TIMELINE", "Historical Timeline", "ऐतिहासिक समयरेखा"),
    PYTHAGORAS_TRIANGLE("PYTHAGORAS_TRIANGLE", "Geometry Animation", "ज्यामितीय एनीमेशन"),
    SOLAR_SYSTEM("SOLAR_SYSTEM", "Solar System Orbit", "सौर मंडल कक्षा"),
    PHOTOSYNTHESIS("PHOTOSYNTHESIS", "Photosynthesis", "प्रकाश संश्लेषण"),
    ATOMIC_STRUCTURE("ATOMIC_STRUCTURE", "Atomic Structure", "परमाणु संरचना"),
    SUPPLY_DEMAND_GRAPH("SUPPLY_DEMAND_GRAPH", "Supply & Demand Graph", "माँग-आपूर्ति ग्राफ़"),
    DIGESTIVE_SYSTEM("DIGESTIVE_SYSTEM", "Digestive Tract Flow", "पाचन तंत्र मार्ग"),
    DYNAMIC_FLOW_DIAGRAM("DYNAMIC_FLOW_DIAGRAM", "Interactive Diagram", "इंटरैक्टिव आरेख");

    val badgeHindi: String get() = labelHindi

    fun displayBadge(language: AppLanguage): String =
        if (language == AppLanguage.HINDI) labelHindi else labelEnglish

    companion object {
        fun fromWire(value: String): AnimationTemplate =
            entries.firstOrNull { it.wireName.equals(value.trim(), ignoreCase = true) }
                ?: DYNAMIC_FLOW_DIAGRAM
    }
}

data class CurriculumContext(
    val academicSession: String = "2026–27",
    val classLevel: Int? = null,
    val textbookTitle: String? = null,
    val chapterTitle: String? = null,
    val topicTitle: String? = null,
    val isFromUploadedPdf: Boolean = false,
    val pdfFileName: String? = null
) {
    fun sourceBadge(language: AppLanguage): String = when {
        isFromUploadedPdf -> if (language == AppLanguage.HINDI) "अपलोडेड PDF से" else "From Uploaded PDF"
        textbookTitle != null && classLevel != null ->
            if (language == AppLanguage.HINDI) "NCERT कक्षा $classLevel ($academicSession)" else "NCERT Class $classLevel ($academicSession)"
        else -> if (language == AppLanguage.HINDI) "AI विज़ुअल पाठ" else "AI Visual Lesson"
    }
}

data class VisualNode(
    val id: String,
    val label: String,
    val subtitle: String,
    val badge: String,
    val colorHex: String
)

data class VisualSpec(
    val animationTemplate: AnimationTemplate,
    val visualTitleHindi: String,
    val visualRelationLabel: String,
    val cycleMode: Boolean,
    val visualNodes: List<VisualNode>
)

data class KeywordMeaning(
    val term: String,
    val simpleMeaningHindi: String
)

data class LessonStep(
    val stepNumber: Int,
    val titleHindi: String,
    val explanationHindi: String,
    val importantPoints: List<String>,
    val realLifeExampleHindi: String,
    val formulaOrEquation: String?,
    val keywords: List<KeywordMeaning>,
    val visualFocusIndex: Int,
    val learningObjective: String? = null,
    val textbookDefinition: String? = null,
    val additionalKnowledge: String? = null
)

data class QuizQuestion(
    val questionHindi: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationHindi: String
)

data class TopicCourse(
    val id: String,
    val queryText: String,
    val topicTitleHindi: String,
    val topicTitleEnglish: String,
    val subject: Subject,
    val difficultyLevel: String,
    val estimatedMinutes: Int,
    val shortSummaryHindi: String,
    val visualSpec: VisualSpec,
    val lessons: List<LessonStep>,
    val quiz: List<QuizQuestion>,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val curriculumContext: CurriculumContext? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class SuggestedTopic(
    val titleHindi: String,
    val titleEnglish: String,
    val queryPrompt: String,
    val subject: Subject,
    val tagHindi: String,
    val template: AnimationTemplate
)

data class CachedTopicSummary(
    val id: String,
    val topicTitleHindi: String,
    val topicTitleEnglish: String,
    val subject: Subject,
    val template: AnimationTemplate,
    val lastScore: Int?,
    val totalQuestions: Int,
    val updatedAtMillis: Long
)

data class CustomSyllabusItem(
    val id: String,
    val academicSession: String,
    val classLevel: Int,
    val subject: Subject,
    val textbookTitle: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val topicTitle: String
)

sealed interface AppScreen {
    data object Home : AppScreen
    data object Curriculum : AppScreen
    data object PdfUpload : AppScreen
    data object AdminSyllabus : AppScreen
    data class Loading(val topicQuery: String, val subject: Subject, val subtitle: String = "") : AppScreen
    data class Learning(val course: TopicCourse, val initialLessonIndex: Int = 0) : AppScreen
    data class Quiz(val course: TopicCourse) : AppScreen
    data class Error(val message: String, val lastQuery: String, val lastSubject: Subject) : AppScreen
}
