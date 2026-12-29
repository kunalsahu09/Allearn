package com.example.data

/**
 * Class 9 ICSE (CISCE) Starter Curriculum Map.
 * Note: Exact textbook numbering varies by publisher (e.g., Selina, Frank, Dalal, Oxford).
 * Students are encouraged to upload their official school textbook PDF for verbatim chapter matching.
 */
val ICSE_CLASS_9_TEXTBOOKS: List<NcertTextbook> = listOf(
    NcertTextbook(
        id = "icse9_physics",
        classLevel = 9,
        subject = Subject.PHYSICS,
        title = "ICSE Class 9 Physics",
        editionNote = "CISCE Starter Map • Verify with textbook PDF",
        isNewNcfEdition = false,
        chaptersVerified = false,
        verificationNote = "Topic map covers core CISCE Class 9 Physics areas. Upload your school PDF for exact publisher chapter numbers.",
        chapters = listOf(
            NcertChapter(
                1, "Measurements and Experimentation", strand = "Core Mechanics",
                topics = listOf(
                    NcertTopic("SI Units & Measuring Instruments"),
                    NcertTopic("Simple Pendulum & Time Period", AnimationTemplate.PENDULUM_OSCILLATION)
                )
            ),
            NcertChapter(
                2, "Motion in One Dimension", strand = "Kinematics",
                topics = listOf(
                    NcertTopic("Distance and Displacement", AnimationTemplate.DISTANCE_MOTION),
                    NcertTopic("Speed, Velocity & Acceleration", AnimationTemplate.DISTANCE_MOTION)
                )
            ),
            NcertChapter(
                3, "Laws of Motion", strand = "Dynamics",
                topics = listOf(
                    NcertTopic("Newton's First & Second Laws"),
                    NcertTopic("Newton's Third Law: Action & Reaction", AnimationTemplate.NEWTON_ACTION_REACTION),
                    NcertTopic("Gravity and Free Fall", AnimationTemplate.GRAVITY_FREE_FALL)
                )
            ),
            NcertChapter(
                4, "Sound", strand = "Waves & Acoustics",
                topics = listOf(
                    NcertTopic("Production & Propagation of Sound", AnimationTemplate.SOUND_WAVE),
                    NcertTopic("Compression, Rarefaction, Frequency & Amplitude", AnimationTemplate.SOUND_WAVE)
                )
            ),
            NcertChapter(
                5, "Pressure in Fluids, Heat & Energy", strand = "Applied Physics",
                topics = listOf(
                    NcertTopic("Pressure, Archimedes' Principle & Buoyancy"),
                    NcertTopic("Energy Flow & Conservation")
                )
            ),
            NcertChapter(
                6, "Light, Electricity & Magnetism", strand = "Optics & EM",
                topics = listOf(
                    NcertTopic("Reflection of Light & Spherical Mirrors", AnimationTemplate.LIGHT_OPTICS),
                    NcertTopic("Current Electricity & Simple Circuits", AnimationTemplate.ELECTRIC_CIRCUIT),
                    NcertTopic("Magnetism & Earth's Magnetic Field")
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_chemistry",
        classLevel = 9,
        subject = Subject.CHEMISTRY,
        title = "ICSE Class 9 Chemistry",
        editionNote = "CISCE Starter Map • Verify with textbook PDF",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "Language of Chemistry", strand = "Foundations",
                topics = listOf(
                    NcertTopic("Symbols, Valency & Chemical Formulae", AnimationTemplate.CHEMICAL_REACTION),
                    NcertTopic("Balancing Chemical Equations", AnimationTemplate.CHEMICAL_REACTION)
                )
            ),
            NcertChapter(
                2, "Atomic Structure & Chemical Bonding", strand = "Structure of Matter",
                topics = listOf(
                    NcertTopic("Protons, Neutrons, Electrons & Bohr Shells", AnimationTemplate.ATOMIC_STRUCTURE),
                    NcertTopic("Electrovalent & Covalent Bonding", AnimationTemplate.ATOMIC_STRUCTURE)
                )
            ),
            NcertChapter(
                3, "Chemical Changes, Water & Periodic Table", strand = "Core Chemistry",
                topics = listOf(
                    NcertTopic("Types of Chemical Reactions", AnimationTemplate.CHEMICAL_REACTION),
                    NcertTopic("Water: Hard & Soft Water, Solubility"),
                    NcertTopic("Periodic Table & Trends")
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_biology",
        classLevel = 9,
        subject = Subject.BIOLOGY,
        title = "ICSE Class 9 Biology",
        editionNote = "CISCE Starter Map • Verify with textbook PDF",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "Cell: The Unit of Life", strand = "Cytology",
                topics = listOf(
                    NcertTopic("Plant Cell vs Animal Cell Organelles", AnimationTemplate.PLANT_ANIMAL_CELL),
                    NcertTopic("Prokaryotic vs Eukaryotic Cells", AnimationTemplate.PLANT_ANIMAL_CELL)
                )
            ),
            NcertChapter(
                2, "Tissues: Plant and Animal Tissues", strand = "Histology • Core ICSE Topic",
                topics = listOf(
                    NcertTopic("Plant Tissues: Meristematic & Permanent (Parenchyma, Collenchyma, Sclerenchyma, Xylem, Phloem)", AnimationTemplate.PLANT_ANIMAL_TISSUES),
                    NcertTopic("Animal Tissues: Epithelial, Connective, Muscular & Nervous", AnimationTemplate.PLANT_ANIMAL_TISSUES)
                )
            ),
            NcertChapter(
                3, "Nutrition, Digestion & Circulation", strand = "Human Physiology",
                topics = listOf(
                    NcertTopic("Human Digestive System", AnimationTemplate.DIGESTIVE_SYSTEM),
                    NcertTopic("Human Heart & Blood Circulation", AnimationTemplate.HUMAN_HEART)
                )
            ),
            NcertChapter(
                4, "Plant Physiology & Ecosystems", strand = "Botany & Ecology",
                topics = listOf(
                    NcertTopic("Photosynthesis in Plants", AnimationTemplate.PHOTOSYNTHESIS),
                    NcertTopic("Flower, Pollination & Fertilisation"),
                    NcertTopic("Respiration in Plants")
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_maths",
        classLevel = 9,
        subject = Subject.MATHEMATICS,
        title = "ICSE Class 9 Mathematics",
        editionNote = "CISCE Starter Map • Verify with textbook PDF",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "Number Systems & Algebra", strand = "Pure Maths",
                topics = listOf(
                    NcertTopic("Rational and Irrational Numbers"),
                    NcertTopic("Expansions, Factorisation & Simultaneous Linear Equations")
                )
            ),
            NcertChapter(
                2, "Geometry & Pythagoras Theorem", strand = "Geometry",
                topics = listOf(
                    NcertTopic("Triangles, Congruence & Mid-point Theorem"),
                    NcertTopic("Pythagoras Theorem & Visual Proof", AnimationTemplate.PYTHAGORAS_TRIANGLE),
                    NcertTopic("Rectilinear Figures & Circles")
                )
            ),
            NcertChapter(
                3, "Coordinate Geometry, Mensuration & Statistics", strand = "Applied Maths",
                topics = listOf(
                    NcertTopic("Cartesian Plane & Distance Formula"),
                    NcertTopic("Area, Volume & Surface Area of Solids"),
                    NcertTopic("Statistics: Mean, Median & Frequency Polygon")
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_history",
        classLevel = 9,
        subject = Subject.HISTORY,
        title = "ICSE Class 9 History & Civics",
        editionNote = "CISCE Starter Map • Verify with textbook PDF",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "Harappan, Vedic & Early Indian Civilisations", strand = "Ancient History",
                topics = listOf(
                    NcertTopic("Harappan Civilisation Town Planning", AnimationTemplate.HISTORICAL_TIMELINE),
                    NcertTopic("Jainism, Buddhism & The Mauryan Empire", AnimationTemplate.HISTORICAL_TIMELINE)
                )
            ),
            NcertChapter(
                2, "Medieval & Modern World", strand = "World History",
                topics = listOf(
                    NcertTopic("Renaissance & Reformation", AnimationTemplate.HISTORICAL_TIMELINE),
                    NcertTopic("Industrial Revolution & French Revolution", AnimationTemplate.HISTORICAL_TIMELINE)
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_civics",
        classLevel = 9,
        subject = Subject.CIVICS,
        title = "ICSE Class 9 Civics",
        editionNote = "CISCE Starter Map • Verify with textbook PDF",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "Our Constitution & Elections", strand = "Civics",
                topics = listOf(
                    NcertTopic("Salient Features of the Indian Constitution"),
                    NcertTopic("Fundamental Rights, Duties & Directive Principles"),
                    NcertTopic("Elections & Local Self-Government")
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_geography",
        classLevel = 9,
        subject = Subject.GEOGRAPHY,
        title = "ICSE Class 9 Geography",
        editionNote = "CISCE Starter Map • Verify with textbook PDF",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "Earth as a Planet & Structure of the Earth", strand = "Physical Geography",
                topics = listOf(
                    NcertTopic("Solar System & Earth's Motions", AnimationTemplate.SOLAR_SYSTEM),
                    NcertTopic("Volcanoes, Earthquakes & Landforms", AnimationTemplate.VOLCANO_ERUPTION)
                )
            ),
            NcertChapter(
                2, "Atmosphere, Hydrosphere & Climate", strand = "Environmental Geography",
                topics = listOf(
                    NcertTopic("Composition & Layers of the Atmosphere"),
                    NcertTopic("Ocean Currents, Tides & Natural Regions")
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_economics",
        classLevel = 9,
        subject = Subject.ECONOMICS,
        title = "ICSE Class 9 Economics",
        editionNote = "CISCE Starter Map • Verify with textbook PDF",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "Basic Concepts & Market Demand-Supply", strand = "Economics",
                topics = listOf(
                    NcertTopic("Scarcity, Economic Activities & Sectors"),
                    NcertTopic("Law of Demand and Supply Equilibrium", AnimationTemplate.SUPPLY_DEMAND_GRAPH)
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_english",
        classLevel = 9,
        subject = Subject.ENGLISH,
        title = "ICSE Class 9 English (Grammar & Reading)",
        editionNote = "CISCE Starter Map • Upload PDF for Literature",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "Core English Grammar & Writing", strand = "Language",
                topics = listOf(
                    NcertTopic("Tenses & Sequence of Tenses (explained in Hindi)"),
                    NcertTopic("Parts of Speech, Active & Passive Voice"),
                    NcertTopic("Direct & Indirect Speech, Letter & Essay Writing")
                )
            )
        )
    ),
    NcertTextbook(
        id = "icse9_hindi",
        classLevel = 9,
        subject = Subject.HINDI,
        title = "ICSE Class 9 Hindi (व्याकरण व साहित्य)",
        editionNote = "CISCE Starter Map • Upload PDF for Sahitya",
        isNewNcfEdition = false,
        chaptersVerified = false,
        chapters = listOf(
            NcertChapter(
                1, "हिंदी व्याकरण (Grammar Essentials)", strand = "व्याकरण",
                topics = listOf(
                    NcertTopic("संधि, समास और उपसर्ग-प्रत्यय"),
                    NcertTopic("अलंकार, रस, मुहावरे और लोकोक्तियाँ"),
                    NcertTopic("गद्य एवं पद्य व्याख्या (Prose & Poetry)")
                )
            )
        )
    )
)

fun subjectsForBoardAndClass(board: CurriculumBoard, classLevel: Int): List<Subject> =
    if (board == CurriculumBoard.ICSE && classLevel == 9) {
        listOf(
            Subject.PHYSICS,
            Subject.CHEMISTRY,
            Subject.BIOLOGY,
            Subject.MATHEMATICS,
            Subject.HISTORY,
            Subject.CIVICS,
            Subject.GEOGRAPHY,
            Subject.ECONOMICS,
            Subject.ENGLISH,
            Subject.HINDI
        )
    } else {
        subjectsForClass(classLevel)
    }
