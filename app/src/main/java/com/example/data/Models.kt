package com.example.data

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "EN"),
    HINDI("hi", "हिन्दी"),
    BILINGUAL("bi", "EN+हिं");

    val usesHindiExplanation: Boolean
        get() = this == HINDI || this == BILINGUAL

    val usesEnglishLabels: Boolean
        get() = this == ENGLISH || this == BILINGUAL

    val firestoreCode: String
        get() = if (usesHindiExplanation) "hi" else "en"

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BILINGUAL
    }
}

enum class CurriculumBoard(val id: String, val label: String, val subtitle: String) {
    ICSE("icse", "ICSE", "CISCE • Class 9 Starter Map"),
    CBSE("cbse", "CBSE", "NCERT • 2026–27 Session");

    companion object {
        fun fromId(id: String): CurriculumBoard =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: CBSE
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
    PENDULUM_OSCILLATION("PENDULUM_OSCILLATION", "Simple Pendulum & Energy", "सरल लोलक व ऊर्जा"),
    SOUND_WAVE("SOUND_WAVE", "Sound Waves Lab", "ध्वनि तरंग प्रयोगशाला"),
    SOUND_ANIME_STORY("SOUND_ANIME_STORY", "Anime Sound Pulse Story", "एनीमे ध्वनि तरंग कथा"),
    NEWTON_ACTION_REACTION("NEWTON_ACTION_REACTION", "Force & Motion Animation", "गति व बल एनीमेशन"),
    ELECTRIC_CIRCUIT("ELECTRIC_CIRCUIT", "Electric Circuit & Current", "विद्युत परिपथ और धारा"),
    CHEMICAL_REACTION("CHEMICAL_REACTION", "Chemical Reaction Lab", "रासायनिक अभिक्रिया"),
    LIGHT_OPTICS("LIGHT_OPTICS", "Light Rays & Reflection", "प्रकाश किरण और परावर्तन"),
    HUMAN_HEART("HUMAN_HEART", "Live Heart Model", "जीवित हृदय मॉडल"),
    PLANT_ANIMAL_TISSUES("PLANT_ANIMAL_TISSUES", "Plant & Animal Tissues", "पादप व जंतु ऊतक"),
    PLANT_ANIMAL_CELL("PLANT_ANIMAL_CELL", "Plant & Animal Cell", "पादप व जंतु कोशिका"),
    VOLCANO_ERUPTION("VOLCANO_ERUPTION", "Volcano Eruption", "ज्वालामुखी विस्फोट"),
    WATER_CYCLE_MAP("WATER_CYCLE_MAP", "Water Cycle & Geography", "जल चक्र और भूगोल"),
    HISTORICAL_TIMELINE("HISTORICAL_TIMELINE", "Historical Timeline", "ऐतिहासिक समयरेखा"),
    CIVICS_DEMOCRACY("CIVICS_DEMOCRACY", "Democracy & Institutions", "लोकतंत्र और संस्थाएँ"),
    PYTHAGORAS_TRIANGLE("PYTHAGORAS_TRIANGLE", "Geometry Animation", "ज्यामितीय एनीमेशन"),
    SOLAR_SYSTEM("SOLAR_SYSTEM", "Solar System Orbit", "सौर मंडल कक्षा"),
    PHOTOSYNTHESIS("PHOTOSYNTHESIS", "Photosynthesis", "प्रकाश संश्लेषण"),
    ATOMIC_STRUCTURE("ATOMIC_STRUCTURE", "Atomic Structure", "परमाणु संरचना"),
    SUPPLY_DEMAND_GRAPH("SUPPLY_DEMAND_GRAPH", "Supply & Demand Graph", "माँग-आपूर्ति ग्राफ़"),
    DIGESTIVE_SYSTEM("DIGESTIVE_SYSTEM", "Digestive Tract Flow", "पाचन तंत्र मार्ग"),
    GRAMMAR_BUILDER("GRAMMAR_BUILDER", "Sentence & Grammar Lab", "वाक्य व व्याकरण लैब"),
    DYNAMIC_FLOW_DIAGRAM("DYNAMIC_FLOW_DIAGRAM", "Interactive Concept Map", "इंटरैक्टिव अवधारणा आरेख");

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
    val board: String = "CBSE",
    val classLevel: Int? = null,
    val textbookTitle: String? = null,
    val chapterTitle: String? = null,
    val topicTitle: String? = null,
    val isFromUploadedPdf: Boolean = false,
    val pdfFileName: String? = null,
    val learningModeCode: String = AppLanguage.BILINGUAL.code
) {
    fun sourceBadge(language: AppLanguage): String = when {
        isFromUploadedPdf -> if (language == AppLanguage.HINDI) "अपलोडेड PDF से" else "From Uploaded PDF"
        textbookTitle != null && classLevel != null ->
            if (language == AppLanguage.HINDI) "$board कक्षा $classLevel ($academicSession)" else "$board Class $classLevel ($academicSession)"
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
    val visualNodes: List<VisualNode>,
    val animationPlan: AnimationPlan? = null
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
    val additionalKnowledge: String? = null,
    val commonMistake: String? = null,
    val rememberTip: String? = null,
    val conceptCheckQuestion: String? = null,
    val whatWhyHowTag: String? = null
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
    val language: AppLanguage = AppLanguage.BILINGUAL,
    val curriculumContext: CurriculumContext? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    /** Language-independent key so bookmarks/completion/revision stay consistent across EN/HI/EN+हिं. */
    val progressKey: String
        get() = normalizeProgressKey(id, subject.id, topicTitleEnglish)
}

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
) {
    val progressKey: String
        get() = normalizeProgressKey(id, subject.id, topicTitleEnglish)
}

private val LANG_SEGMENT_REGEX = Regex("^([a-z_]+)_(en|hi|bi)_(.+)$")

fun normalizeProgressKey(rawId: String, subjectId: String = "", titleEnglish: String = ""): String {
    val match = LANG_SEGMENT_REGEX.matchEntire(rawId)
    if (match != null) {
        return "${match.groupValues[1]}_${match.groupValues[3]}"
    }
    val slug = titleEnglish.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
    if (subjectId.isNotBlank() && slug.isNotBlank()) {
        return "${subjectId}_$slug"
    }
    return rawId
}

private val BOARD_PREFIX_REGEX = Regex("^\\[(ICSE|CBSE)]\\s*(.+)$", RegexOption.IGNORE_CASE)

fun formatTextbookTitleWithBoard(board: CurriculumBoard, textbookTitle: String): String {
    val stripped = stripBoardPrefix(textbookTitle).trim()
    return "[${board.label}] $stripped".take(200)
}

fun stripBoardPrefix(textbookTitle: String): String =
    BOARD_PREFIX_REGEX.matchEntire(textbookTitle.trim())?.groupValues?.get(2) ?: textbookTitle.trim()

fun extractBoardFromTextbookTitle(textbookTitle: String): String =
    BOARD_PREFIX_REGEX.matchEntire(textbookTitle.trim())?.groupValues?.get(1)?.uppercase() ?: CurriculumBoard.CBSE.label

data class CustomSyllabusItem(
    val id: String,
    val academicSession: String,
    val classLevel: Int,
    val subject: Subject,
    val textbookTitle: String,
    val chapterNumber: Int,
    val chapterTitle: String,
    val topicTitle: String
) {
    val boardLabel: String
        get() = extractBoardFromTextbookTitle(textbookTitle)

    val displayTextbookTitle: String
        get() = stripBoardPrefix(textbookTitle)
}

data class AudioPreferences(
    val masterSoundEnabled: Boolean = true,
    val sfxVolume: Float = 0.75f,
    val narrationVolume: Float = 0.95f
)

data class LearningProgressData(
    val completedTopicIds: Set<String> = emptySet(),
    val bookmarkedTopicIds: Set<String> = emptySet(),
    val needsRevisionTopicIds: Set<String> = emptySet()
) {
    val totalCount: Int
        get() = completedTopicIds.size + bookmarkedTopicIds.size + needsRevisionTopicIds.size
}

sealed interface AppScreen {
    data object Home : AppScreen
    data object Curriculum : AppScreen
    data object PdfUpload : AppScreen
    data object AdminSyllabus : AppScreen
    data object SoundWavesHub : AppScreen
    data class Loading(val topicQuery: String, val subject: Subject, val subtitle: String = "") : AppScreen
    data class Learning(val course: TopicCourse, val initialLessonIndex: Int = 0) : AppScreen
    data class Quiz(val course: TopicCourse) : AppScreen
    data class Error(val message: String, val lastQuery: String, val lastSubject: Subject) : AppScreen
}
