package com.example.data

data class NcertTopic(
    val title: String,
    val suggestedTemplate: AnimationTemplate = AnimationTemplate.DYNAMIC_FLOW_DIAGRAM
)

data class NcertChapter(
    val number: Int,
    val title: String,
    val strand: String? = null,
    val topics: List<NcertTopic> = emptyList()
)

data class NcertTextbook(
    val id: String,
    val classLevel: Int,
    val subject: Subject,
    val title: String,
    val hindiOrAltTitle: String? = null,
    val editionNote: String,
    val isNewNcfEdition: Boolean,
    val chaptersVerified: Boolean,
    val chapters: List<NcertChapter> = emptyList(),
    val verificationNote: String = ""
)

val ACADEMIC_SESSIONS = listOf("2026–27", "2027–28")
val CBSE_CLASSES = listOf(6, 7, 8, 9, 10, 11, 12)

fun subjectsForClass(classLevel: Int): List<Subject> = when (classLevel) {
    6, 7, 8, 9, 10 -> listOf(
        Subject.SCIENCE,
        Subject.MATHEMATICS,
        Subject.SOCIAL_SCIENCE,
        Subject.ENGLISH,
        Subject.HINDI
    )
    else -> listOf(
        Subject.PHYSICS,
        Subject.CHEMISTRY,
        Subject.BIOLOGY,
        Subject.MATHEMATICS,
        Subject.HISTORY,
        Subject.GEOGRAPHY,
        Subject.CIVICS,
        Subject.ECONOMICS,
        Subject.ENGLISH,
        Subject.HINDI
    )
}

val OFFICIAL_CBSE_TEXTBOOKS_2026_27: List<NcertTextbook> = listOf(
    // ================= CLASS 6 (NCF-SE 2023) =================
    NcertTextbook(
        id = "c6_sci_curiosity",
        classLevel = 6,
        subject = Subject.SCIENCE,
        title = "Curiosity",
        editionNote = "NCF-SE 2023 New Edition",
        isNewNcfEdition = true,
        chaptersVerified = true,
        chapters = listOf(
            NcertChapter(1, "The Wonderful World of Science", topics = listOf(NcertTopic("What is Science & Scientific Inquiry"))),
            NcertChapter(2, "Diversity in the Living World", topics = listOf(NcertTopic("Grouping Plants and Animals"))),
            NcertChapter(3, "Mindful Eating: A Path to a Healthy Body", topics = listOf(NcertTopic("Nutrients and Balanced Diet"))),
            NcertChapter(4, "Exploring Magnets", topics = listOf(NcertTopic("Magnetic Poles and Compass"))),
            NcertChapter(5, "Measurement of Length and Motion", topics = listOf(NcertTopic("SI Units and Types of Motion"))),
            NcertChapter(6, "Materials Around Us", topics = listOf(NcertTopic("Properties of Materials"))),
            NcertChapter(7, "Temperature and its Measurement", topics = listOf(NcertTopic("Clinical and Laboratory Thermometers"))),
            NcertChapter(8, "A Journey through States of Water", topics = listOf(NcertTopic("Evaporation, Condensation & Water Cycle"))),
            NcertChapter(9, "Methods of Separation in Everyday Life", topics = listOf(NcertTopic("Filtration, Decantation & Winnowing"))),
            NcertChapter(10, "Living Creatures: Exploring their Characteristics", topics = listOf(NcertTopic("Characteristics of Living Things"))),
            NcertChapter(11, "Nature's Treasures", topics = listOf(NcertTopic("Air, Water, Forests & Solar Energy"))),
            NcertChapter(12, "Beyond Earth", topics = listOf(NcertTopic("Solar System & Constellations", AnimationTemplate.SOLAR_SYSTEM)))
        )
    ),
    NcertTextbook(
        id = "c6_math_ganita_prakash",
        classLevel = 6,
        subject = Subject.MATHEMATICS,
        title = "Ganita Prakash",
        editionNote = "NCF-SE 2023 New Edition",
        isNewNcfEdition = true,
        chaptersVerified = true,
        chapters = listOf(
            NcertChapter(1, "Patterns in Mathematics"),
            NcertChapter(2, "Lines and Angles"),
            NcertChapter(3, "Number Play"),
            NcertChapter(4, "Data Handling and Presentation"),
            NcertChapter(5, "Prime Time"),
            NcertChapter(6, "Perimeter and Area"),
            NcertChapter(7, "Fractions"),
            NcertChapter(8, "Playing with Constructions"),
            NcertChapter(9, "Symmetry"),
            NcertChapter(10, "The Other Side of Zero")
        )
    ),
    NcertTextbook(
        id = "c6_sst_exploring",
        classLevel = 6,
        subject = Subject.SOCIAL_SCIENCE,
        title = "Exploring Society: India and Beyond",
        editionNote = "NCF-SE 2023 New Edition",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload the official NCERT PDF to browse exact chapters & topics directly from your copy."
    ),
    NcertTextbook(
        id = "c6_eng_poorvi",
        classLevel = 6,
        subject = Subject.ENGLISH,
        title = "Poorvi",
        editionNote = "NCF-SE 2023 New Edition",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload the official NCERT PDF for exact prose/poetry chapters."
    ),
    NcertTextbook(
        id = "c6_hin_malhar",
        classLevel = 6,
        subject = Subject.HINDI,
        title = "Malhar",
        editionNote = "NCF-SE 2023 New Edition",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload the official NCERT PDF for exact Hindi chapters."
    ),

    // ================= CLASS 7 (NCF-SE 2023) =================
    NcertTextbook(
        id = "c7_sci_curiosity",
        classLevel = 7,
        subject = Subject.SCIENCE,
        title = "Curiosity (Class 7)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT Class 7 PDF to ensure exact 2026–27 chapter matching."
    ),
    NcertTextbook(
        id = "c7_math_ganita",
        classLevel = 7,
        subject = Subject.MATHEMATICS,
        title = "Ganita Prakash (Class 7)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT Class 7 PDF to extract verified chapters."
    ),
    NcertTextbook(
        id = "c7_sst_exploring",
        classLevel = 7,
        subject = Subject.SOCIAL_SCIENCE,
        title = "Exploring Society: India and Beyond (Class 7)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT PDF to load exact chapters."
    ),
    NcertTextbook(
        id = "c7_eng_poorvi",
        classLevel = 7,
        subject = Subject.ENGLISH,
        title = "Poorvi (Class 7)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT PDF to load exact units."
    ),
    NcertTextbook(
        id = "c7_hin_malhar",
        classLevel = 7,
        subject = Subject.HINDI,
        title = "Malhar (Class 7)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT PDF to load exact lessons."
    ),

    // ================= CLASS 8 (NCF-SE 2023) =================
    NcertTextbook(
        id = "c8_sci_curiosity",
        classLevel = 8,
        subject = Subject.SCIENCE,
        title = "Curiosity (Class 8)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT Class 8 PDF for exact chapters."
    ),
    NcertTextbook(
        id = "c8_math_ganita",
        classLevel = 8,
        subject = Subject.MATHEMATICS,
        title = "Ganita Prakash (Class 8)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT Class 8 PDF for exact chapters."
    ),
    NcertTextbook(
        id = "c8_sst_exploring",
        classLevel = 8,
        subject = Subject.SOCIAL_SCIENCE,
        title = "Exploring Society: India and Beyond (Class 8)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT Class 8 PDF for exact chapters."
    ),
    NcertTextbook(
        id = "c8_eng_poorvi",
        classLevel = 8,
        subject = Subject.ENGLISH,
        title = "Poorvi (Class 8)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT Class 8 PDF for exact units."
    ),
    NcertTextbook(
        id = "c8_hin_malhar",
        classLevel = 8,
        subject = Subject.HINDI,
        title = "Malhar (Class 8)",
        editionNote = "NCF-SE 2023 Series",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Upload your official NCERT Class 8 PDF for exact lessons."
    ),

    // ================= CLASS 9 (NEW 2026–27 NCF-SE TEXTBOOKS!) =================
    NcertTextbook(
        id = "c9_sci_exploration",
        classLevel = 9,
        subject = Subject.SCIENCE,
        title = "Exploration",
        hindiOrAltTitle = "Anveshan",
        editionNote = "New 2026–27 NCERT Edition",
        isNewNcfEdition = true,
        chaptersVerified = true,
        chapters = listOf(
            NcertChapter(1, "Exploration: Entering the World of Secondary Science", topics = listOf(NcertTopic("Scientific Inquiry & Observation"))),
            NcertChapter(2, "Cell: The Building Block of Life", topics = listOf(NcertTopic("Cell Organelles and Functions"), NcertTopic("Prokaryotic vs Eukaryotic Cells"))),
            NcertChapter(3, "Tissues in Action", topics = listOf(NcertTopic("Plant Tissues"), NcertTopic("Animal Tissues"))),
            NcertChapter(4, "Describing Motion Around Us", topics = listOf(NcertTopic("Distance, Displacement, Speed & Velocity"), NcertTopic("Acceleration & Motion Graphs"))),
            NcertChapter(5, "Exploring Mixtures and their Separation", topics = listOf(NcertTopic("Pure Substances vs Mixtures"), NcertTopic("Separation Techniques"))),
            NcertChapter(6, "How Forces Affect Motion", topics = listOf(NcertTopic("Newton's First and Second Laws"), NcertTopic("Newton's Third Law: Action & Reaction", AnimationTemplate.NEWTON_ACTION_REACTION))),
            NcertChapter(7, "Work, Energy and Simple Machines", topics = listOf(NcertTopic("Kinetic & Potential Energy"), NcertTopic("Law of Conservation of Energy"))),
            NcertChapter(8, "Journey Inside the Atom & Atomic Foundations of Matter", topics = listOf(NcertTopic("Protons, Neutrons & Electrons", AnimationTemplate.ATOMIC_STRUCTURE), NcertTopic("Electron Shells & Valency", AnimationTemplate.ATOMIC_STRUCTURE))),
            NcertChapter(9, "Sound Waves", topics = listOf(NcertTopic("Production & Propagation of Sound"), NcertTopic("Frequency, Amplitude & Echo"))),
            NcertChapter(10, "Reproduction: How Life Continues", topics = listOf(NcertTopic("Asexual and Sexual Reproduction"))),
            NcertChapter(11, "Patterns in Life: Diversity and Classification", topics = listOf(NcertTopic("Taxonomy & Five Kingdoms"))),
            NcertChapter(12, "Earth as a System", topics = listOf(NcertTopic("Atmosphere, Hydrosphere, Lithosphere & Biosphere")))
        )
    ),
    NcertTextbook(
        id = "c9_math_ganita_manjari",
        classLevel = 9,
        subject = Subject.MATHEMATICS,
        title = "Ganita Manjari (Parts I & II)",
        editionNote = "New 2026–27 NCERT Edition",
        isNewNcfEdition = true,
        chaptersVerified = true,
        chapters = listOf(
            NcertChapter(1, "Orienting Yourself: The Use of Coordinates", strand = "Part I", topics = listOf(NcertTopic("Cartesian Plane & Plotting Points"))),
            NcertChapter(2, "Introduction to Linear Polynomials", strand = "Part I", topics = listOf(NcertTopic("Linear Expressions & Roots"))),
            NcertChapter(3, "The World of Numbers", strand = "Part I", topics = listOf(NcertTopic("Rational & Irrational Numbers"))),
            NcertChapter(4, "Exploring Algebraic Identities", strand = "Part I", topics = listOf(NcertTopic("(a+b)² and (a−b)² Visual Proof"))),
            NcertChapter(5, "I'm Up and Down, and Round and Round", strand = "Part I", topics = listOf(NcertTopic("Periodic Motion & Circles"))),
            NcertChapter(6, "Measuring Space: Perimeter and Area", strand = "Part I", topics = listOf(NcertTopic("Area of Polygons & Right Triangles", AnimationTemplate.PYTHAGORAS_TRIANGLE))),
            NcertChapter(7, "The Mathematics of Maybe: Introduction to Probability", strand = "Part I", topics = listOf(NcertTopic("Experimental & Theoretical Probability"))),
            NcertChapter(8, "Exploring Sequences and Progressions", strand = "Part II", topics = listOf(NcertTopic("Arithmetic & Pattern Sequences"))),
            NcertChapter(9, "Propositions and their Converses", strand = "Part II", topics = listOf(NcertTopic("Logical Proof & Deductive Reasoning"))),
            NcertChapter(10, "Understanding Data", strand = "Part II", topics = listOf(NcertTopic("Mean, Median, Mode & Histograms"))),
            NcertChapter(11, "The World of Algorithms", strand = "Part II", topics = listOf(NcertTopic("Flowcharts & Stepwise Thinking"))),
            NcertChapter(12, "Quadrilaterals", strand = "Part II", topics = listOf(NcertTopic("Properties of Parallelograms"))),
            NcertChapter(13, "Two Variables, One Line", strand = "Part II", topics = listOf(NcertTopic("Graphing Linear Equations"))),
            NcertChapter(14, "Surface Area and Volume", strand = "Part II", topics = listOf(NcertTopic("3D Solids: Cones, Cylinders & Spheres")))
        )
    ),
    NcertTextbook(
        id = "c9_sst_understanding_society",
        classLevel = 9,
        subject = Subject.SOCIAL_SCIENCE,
        title = "Understanding Society: India and Beyond",
        editionNote = "New 2026–27 NCERT Edition (Parts 1 & 2)",
        isNewNcfEdition = true,
        chaptersVerified = true,
        chapters = listOf(
            NcertChapter(1, "Understanding Social Science", strand = "Part 1", topics = listOf(NcertTopic("How History, Geography, Civics & Economics Connect"))),
            NcertChapter(2, "Shaping of the Earth's Surface", strand = "Part 1 • Geography", topics = listOf(NcertTopic("Plate Tectonics & Landforms"), NcertTopic("Volcanoes & Earthquakes", AnimationTemplate.VOLCANO_ERUPTION))),
            NcertChapter(3, "Atmosphere and Climate", strand = "Part 1 • Geography", topics = listOf(NcertTopic("Layers of the Atmosphere"), NcertTopic("Weather, Monsoon & Climate Patterns"))),
            NcertChapter(4, "Early Humans and Beginning of Civilisation", strand = "Part 1 • History", topics = listOf(NcertTopic("Stone Age to Early Farming", AnimationTemplate.HISTORICAL_TIMELINE))),
            NcertChapter(5, "State and Society up to 1000 CE", strand = "Part 1 • History", topics = listOf(NcertTopic("Early Empires & Administration", AnimationTemplate.HISTORICAL_TIMELINE))),
            NcertChapter(6, "Democracy", strand = "Part 1 • Political Science", topics = listOf(NcertTopic("Core Principles of Democracy"))),
            NcertChapter(7, "Elections", strand = "Part 1 • Political Science", topics = listOf(NcertTopic("How Democratic Elections Work"))),
            NcertChapter(8, "Building Blocks in Economics: The Problem of Choice", strand = "Part 1 • Economics", topics = listOf(NcertTopic("Scarcity, Choice & Opportunity Cost"))),
            NcertChapter(9, "The Price Puzzle: What Drives the Market", strand = "Part 1 • Economics", topics = listOf(NcertTopic("Demand, Supply & Market Price", AnimationTemplate.SUPPLY_DEMAND_GRAPH))),
            NcertChapter(10, "Oceans and Life", strand = "Part 2 • Geography", topics = listOf(NcertTopic("Ocean Currents & Marine Ecosystems"))),
            NcertChapter(11, "Life on Earth", strand = "Part 2 • Geography", topics = listOf(NcertTopic("Biomes & Biodiversity"))),
            NcertChapter(12, "Resistance and Resilience (1000–1700 CE)", strand = "Part 2 • History", topics = listOf(NcertTopic("Key Historical Movements", AnimationTemplate.HISTORICAL_TIMELINE))),
            NcertChapter(13, "Governance and Public Policy", strand = "Part 2 • Political Science", topics = listOf(NcertTopic("How Public Policy Serves Citizens"))),
            NcertChapter(14, "Managing Your Personal Finances", strand = "Part 2 • Economics", topics = listOf(NcertTopic("Budgeting, Saving & Banking"))),
            NcertChapter(15, "From Ideas to Startups", strand = "Part 2 • Economics", topics = listOf(NcertTopic("Innovation & Entrepreneurship")))
        )
    ),
    NcertTextbook(
        id = "c9_eng_kaveri",
        classLevel = 9,
        subject = Subject.ENGLISH,
        title = "Kaveri",
        editionNote = "New 2026–27 NCERT Edition",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Replaces Beehive & Moments. Upload your official Kaveri PDF to read verified chapters directly."
    ),
    NcertTextbook(
        id = "c9_hin_ganga",
        classLevel = 9,
        subject = Subject.HINDI,
        title = "Ganga",
        editionNote = "New 2026–27 NCERT Edition",
        isNewNcfEdition = true,
        chaptersVerified = false,
        verificationNote = "Replaces Kshitij/Kritika/Sparsh/Sanchayan. Upload your official Ganga PDF to read verified chapters."
    ),

    // ================= CLASS 10 (2026–27 EXISTING RATIONALIZED EDITIONS) =================
    NcertTextbook(
        id = "c10_sci_ncert",
        classLevel = 10,
        subject = Subject.SCIENCE,
        title = "Science Textbook for Class X",
        editionNote = "2026–27 Prescribed Edition",
        isNewNcfEdition = false,
        chaptersVerified = false,
        verificationNote = "NCF revision scheduled for 2027–28. Upload your Class 10 Science PDF or add chapters via Admin Syllabus."
    ),
    NcertTextbook(
        id = "c10_math_ncert",
        classLevel = 10,
        subject = Subject.MATHEMATICS,
        title = "Mathematics Textbook for Class X",
        editionNote = "2026–27 Prescribed Edition",
        isNewNcfEdition = false,
        chaptersVerified = false,
        verificationNote = "Upload your official Class 10 Maths PDF to study exact prescribed chapters."
    ),
    NcertTextbook(
        id = "c10_sst_ncert",
        classLevel = 10,
        subject = Subject.SOCIAL_SCIENCE,
        title = "India & Contemporary World II / Contemporary India II / Democratic Politics II / Economics",
        editionNote = "2026–27 Prescribed Editions",
        isNewNcfEdition = false,
        chaptersVerified = false,
        verificationNote = "Upload any of the 4 official Class 10 Social Science PDFs for chapter-accurate lessons."
    ),
    NcertTextbook(
        id = "c10_eng_first_flight",
        classLevel = 10,
        subject = Subject.ENGLISH,
        title = "First Flight & Footprints Without Feet",
        editionNote = "2026–27 Prescribed Edition",
        isNewNcfEdition = false,
        chaptersVerified = false,
        verificationNote = "Upload the official PDF to generate exact chapter summaries and animations."
    ),
    NcertTextbook(
        id = "c10_hin_sparsh",
        classLevel = 10,
        subject = Subject.HINDI,
        title = "Sparsh – Bhag 2 & Sanchayan – Bhag 2",
        editionNote = "2026–27 Prescribed Edition",
        isNewNcfEdition = false,
        chaptersVerified = false,
        verificationNote = "Upload the official PDF for exact chapter explanations."
    ),

    // ================= CLASS 11 =================
    NcertTextbook("c11_phy", 11, Subject.PHYSICS, "Physics Part I & II (Class XI)", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official Class 11 Physics PDF to extract verified chapters."),
    NcertTextbook("c11_chem", 11, Subject.CHEMISTRY, "Chemistry Part I & II (Class XI)", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official Class 11 Chemistry PDF to extract verified chapters."),
    NcertTextbook("c11_bio", 11, Subject.BIOLOGY, "Biology Textbook for Class XI", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official Class 11 Biology PDF to extract verified chapters."),
    NcertTextbook("c11_math", 11, Subject.MATHEMATICS, "Mathematics Textbook for Class XI", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official Class 11 Maths PDF to extract verified chapters."),
    NcertTextbook("c11_hist", 11, Subject.HISTORY, "Themes in World History", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter analysis."),
    NcertTextbook("c11_geo", 11, Subject.GEOGRAPHY, "Fundamentals of Physical Geography & India: Physical Environment", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter analysis."),
    NcertTextbook("c11_civ", 11, Subject.CIVICS, "Indian Constitution at Work & Political Theory", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter analysis."),
    NcertTextbook("c11_eco", 11, Subject.ECONOMICS, "Statistics for Economics & Indian Economic Development", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter analysis."),
    NcertTextbook("c11_eng", 11, Subject.ENGLISH, "Hornbill & Snapshots", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact unit explanations."),
    NcertTextbook("c11_hin", 11, Subject.HINDI, "Aroh & Vitan (Part I)", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter explanations."),

    // ================= CLASS 12 =================
    NcertTextbook("c12_phy", 12, Subject.PHYSICS, "Physics Part I & II (Class XII)", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official Class 12 Physics PDF for exact chapters."),
    NcertTextbook("c12_chem", 12, Subject.CHEMISTRY, "Chemistry Part I & II (Class XII)", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official Class 12 Chemistry PDF for exact chapters."),
    NcertTextbook("c12_bio", 12, Subject.BIOLOGY, "Biology Textbook for Class XII", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official Class 12 Biology PDF for exact chapters."),
    NcertTextbook("c12_math", 12, Subject.MATHEMATICS, "Mathematics Part I & II (Class XII)", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official Class 12 Maths PDF for exact chapters."),
    NcertTextbook("c12_hist", 12, Subject.HISTORY, "Themes in Indian History (Parts I–III)", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter explanations."),
    NcertTextbook("c12_geo", 12, Subject.GEOGRAPHY, "Fundamentals of Human Geography & India: People and Economy", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter explanations."),
    NcertTextbook("c12_civ", 12, Subject.CIVICS, "Contemporary World Politics & Politics in India Since Independence", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter explanations."),
    NcertTextbook("c12_eco", 12, Subject.ECONOMICS, "Introductory Microeconomics & Macroeconomics", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter explanations."),
    NcertTextbook("c12_eng", 12, Subject.ENGLISH, "Flamingo & Vistas", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter explanations."),
    NcertTextbook("c12_hin", 12, Subject.HINDI, "Aroh & Vitan (Part II)", editionNote = "2026–27 Prescribed Edition", isNewNcfEdition = false, chaptersVerified = false, verificationNote = "Upload official PDF for exact chapter explanations.")
)
