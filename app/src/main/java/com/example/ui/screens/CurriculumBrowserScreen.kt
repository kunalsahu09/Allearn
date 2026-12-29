package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ACADEMIC_SESSIONS
import com.example.data.AppLanguage
import com.example.data.CBSE_CLASSES
import com.example.data.CurriculumBoard
import com.example.data.CurriculumContext
import com.example.data.CustomSyllabusItem
import com.example.data.ICSE_CLASS_9_TEXTBOOKS
import com.example.data.NcertChapter
import com.example.data.NcertTextbook
import com.example.data.OFFICIAL_CBSE_TEXTBOOKS_2026_27
import com.example.data.Subject
import com.example.data.subjectsForBoardAndClass

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CurriculumBrowserScreen(
    academicSession: String,
    selectedClassLevel: Int,
    selectedBoard: CurriculumBoard = CurriculumBoard.ICSE,
    customEntries: List<CustomSyllabusItem>,
    language: AppLanguage,
    onBoardSelected: (CurriculumBoard) -> Unit = {},
    onSessionSelected: (String) -> Unit,
    onClassSelected: (Int) -> Unit,
    onBack: () -> Unit,
    onOpenPdfUpload: () -> Unit,
    onOpenAdminSyllabus: () -> Unit,
    onOpenSoundWavesHub: () -> Unit = {},
    onLearnWithAnimation: (query: String, subject: Subject, ctx: CurriculumContext) -> Unit
) {
    BackHandler(onBack = onBack)

    val isHi = language == AppLanguage.HINDI
    val availableSubjects = remember(selectedBoard, selectedClassLevel) {
        subjectsForBoardAndClass(selectedBoard, selectedClassLevel)
    }
    var selectedSubject by remember(selectedBoard, selectedClassLevel) {
        mutableStateOf(availableSubjects.first())
    }

    val icseUnavailableForClass = selectedBoard == CurriculumBoard.ICSE && selectedClassLevel != 9

    val matchingBooks = remember(selectedBoard, selectedClassLevel, selectedSubject) {
        when {
            selectedBoard == CurriculumBoard.ICSE && selectedClassLevel == 9 ->
                ICSE_CLASS_9_TEXTBOOKS.filter { it.subject == selectedSubject }
            selectedBoard == CurriculumBoard.ICSE ->
                emptyList()
            else ->
                OFFICIAL_CBSE_TEXTBOOKS_2026_27.filter {
                    it.classLevel == selectedClassLevel && it.subject == selectedSubject
                }
        }
    }

    val customForSelection = remember(customEntries, selectedBoard, academicSession, selectedClassLevel, selectedSubject) {
        customEntries.filter {
            it.boardLabel.equals(selectedBoard.label, ignoreCase = true) &&
                it.academicSession == academicSession &&
                it.classLevel == selectedClassLevel &&
                it.subject == selectedSubject
        }
    }

    var expandedChapterNumber by remember(selectedBoard, selectedClassLevel, selectedSubject) {
        mutableIntStateOf(matchingBooks.firstOrNull()?.chapters?.firstOrNull()?.number ?: -1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("curriculum_back_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHi) "${selectedBoard.label} पाठ्यक्रम" else "${selectedBoard.label} Curriculum",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isHi) "सत्र $academicSession • कक्षा $selectedClassLevel" else "Session $academicSession • Class $selectedClassLevel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(
                onClick = onOpenAdminSyllabus,
                modifier = Modifier.testTag("open_admin_syllabus_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AdminPanelSettings,
                    contentDescription = "Manage syllabus",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Step 1: Academic Session + Class Selector Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (isHi) "बोर्ड चुनें" else "Board (ICSE / CBSE)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CurriculumBoard.entries.forEach { board ->
                                    val selected = board == selectedBoard
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onBoardSelected(board) },
                                        label = { Text(board.label) },
                                        leadingIcon = if (selected) {
                                            { Icon(Icons.Rounded.Verified, null, modifier = Modifier.size(16.dp)) }
                                        } else null,
                                        modifier = Modifier.testTag("board_chip_${board.id}")
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isHi) "1. शैक्षणिक सत्र" else "1. Academic Session",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ACADEMIC_SESSIONS.forEach { session ->
                                    val selected = session == academicSession
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSessionSelected(session) },
                                        label = { Text(session) },
                                        leadingIcon = if (selected) {
                                            { Icon(Icons.Rounded.Verified, null, modifier = Modifier.size(16.dp)) }
                                        } else null,
                                        modifier = Modifier.testTag("session_chip_$session")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isHi) "2. अपनी कक्षा चुनें" else "2. Select Your Class",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CBSE_CLASSES) { cls ->
                                    val selected = cls == selectedClassLevel
                                    Surface(
                                        onClick = { onClassSelected(cls) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("class_chip_$cls")
                                    ) {
                                        Text(
                                            text = if (isHi) "कक्षा $cls" else "Class $cls",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (isHi) "3. विषय चुनें" else "3. Select Subject",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(availableSubjects) { subj ->
                                    val selected = subj == selectedSubject
                                    val accent = subjectColor(subj)
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedSubject = subj },
                                        label = { Text(subj.displayLabel(language)) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = subjectIcon(subj),
                                                contentDescription = null,
                                                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = accent.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier.testTag("curr_subject_${subj.id}")
                                    )
                                }
                            }
                        }
                    }
                }

                if (icseUnavailableForClass) {
                    item {
                        Card(
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isHi) "ICSE कक्षा $selectedClassLevel डेटा अभी उपलब्ध नहीं है" else "ICSE Class $selectedClassLevel Starter Map Not Available Yet",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isHi) {
                                        "अभी ICSE का स्टार्टर पाठ्यक्रम केवल कक्षा 9 के लिए उपलब्ध है। कक्षा $selectedClassLevel के लिए आप अपनी स्कूल PDF अपलोड कर सकते हैं, अध्याय जोड़ सकते हैं, या CBSE पाठ्यक्रम देख सकते हैं।"
                                    } else {
                                        "The built-in ICSE starter map currently covers Class 9 only. We do not show CBSE chapters under ICSE. For Class $selectedClassLevel, upload your school textbook PDF, add chapters below, switch to Class 9 ICSE, or switch to CBSE."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onClassSelected(9) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (isHi) "ICSE कक्षा 9" else "Class 9 ICSE")
                                    }
                                    OutlinedButton(
                                        onClick = { onBoardSelected(CurriculumBoard.CBSE) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (isHi) "CBSE देखें" else "Switch to CBSE")
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onOpenPdfUpload,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.UploadFile, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isHi) "PDF अपलोड" else "Upload PDF")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenAdminSyllabus,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(if (isHi) "अध्याय जोड़ें" else "Add Chapter")
                                    }
                                }
                            }
                        }
                    }
                }

                // Textbook Card(s)
                items(matchingBooks, key = { it.id }) { book ->
                    TextbookHeaderCard(
                        book = book,
                        academicSession = academicSession,
                        language = language,
                        onUploadPdf = onOpenPdfUpload
                    )
                }

                // Verified Official Chapters
                val primaryBook = matchingBooks.firstOrNull()
                if (primaryBook != null && primaryBook.chapters.isNotEmpty()) {
                    item {
                        Text(
                            text = if (isHi) {
                                "4. अध्याय चुनें (${primaryBook.chapters.size})"
                            } else {
                                "4. Select Chapter (${primaryBook.chapters.size})"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }

                    if (selectedClassLevel == 9 && (primaryBook.subject == Subject.PHYSICS || primaryBook.subject == Subject.SCIENCE)) {
                        item {
                            Card(
                                onClick = onOpenSoundWavesHub,
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("curriculum_sound_waves_hub_button")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Sound Waves 2.0 Full Chapter (25 Topics)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "Includes 12-Scene Anime Sound Story & 10-Question Test",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(primaryBook.chapters, key = { "${primaryBook.id}_${it.number}" }) { chapter ->
                        val expanded = expandedChapterNumber == chapter.number
                        ChapterCard(
                            chapter = chapter,
                            book = primaryBook,
                            academicSession = academicSession,
                            expanded = expanded,
                            language = language,
                            onToggle = {
                                expandedChapterNumber = if (expanded) -1 else chapter.number
                            },
                            onLearnTopic = { topicTitle ->
                                val ctx = CurriculumContext(
                                    academicSession = academicSession,
                                    board = selectedBoard.label,
                                    classLevel = selectedClassLevel,
                                    textbookTitle = primaryBook.title,
                                    chapterTitle = "Chapter ${chapter.number}: ${chapter.title}",
                                    topicTitle = topicTitle,
                                    learningModeCode = language.code
                                )
                                val q = "$topicTitle — Chapter ${chapter.number}: ${chapter.title}"
                                onLearnWithAnimation(q, primaryBook.subject, ctx)
                            }
                        )
                    }
                } else if (primaryBook != null) {
                    item {
                        Card(
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isHi) "सटीकता सूचना" else "Textbook Accuracy Notice",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = primaryBook.verificationNote.ifBlank {
                                        "Upload the official NCERT PDF to load exact chapters without guessing."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onOpenPdfUpload,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.UploadFile, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isHi) "PDF अपलोड करें" else "Upload PDF")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenAdminSyllabus,
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Text(if (isHi) "अध्याय जोड़ें" else "Add Chapter")
                                    }
                                }
                            }
                        }
                    }
                }

                // Custom Admin-Added Syllabus Entries
                if (customForSelection.isNotEmpty()) {
                    item {
                        Text(
                            text = if (isHi) "एडमिन द्वारा जोड़े गए अध्याय" else "Custom Added Chapters",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(customForSelection, key = { it.id }) { custom ->
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Ch ${custom.chapterNumber}: ${custom.chapterTitle}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "${custom.boardLabel} • ${custom.displayTextbookTitle} • ${custom.topicTitle}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Button(
                                    onClick = {
                                        val ctx = CurriculumContext(
                                            academicSession = custom.academicSession,
                                            board = custom.boardLabel,
                                            classLevel = custom.classLevel,
                                            textbookTitle = custom.displayTextbookTitle,
                                            chapterTitle = "Chapter ${custom.chapterNumber}: ${custom.chapterTitle}",
                                            topicTitle = custom.topicTitle,
                                            learningModeCode = language.code
                                        )
                                        onLearnWithAnimation(
                                            "${custom.topicTitle} — ${custom.chapterTitle}",
                                            custom.subject,
                                            ctx
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isHi) "एनीमेशन से सीखें" else "Learn with Animation")
                                }
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun TextbookHeaderCard(
    book: NcertTextbook,
    academicSession: String,
    language: AppLanguage,
    onUploadPdf: () -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    val accent = subjectColor(book.subject)
    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = 0.16f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.MenuBook, null, tint = accent, modifier = Modifier.size(24.dp))
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    val altSuffix = book.hindiOrAltTitle?.let { " / $it" }.orEmpty()
                    Text(
                        text = "${book.title}$altSuffix",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Class ${book.classLevel} • ${book.editionNote} • $academicSession",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isIcseBook = book.id.startsWith("icse", ignoreCase = true)
                val badgeBg = when {
                    book.isNewNcfEdition -> Color(0xFF10B981).copy(0.15f)
                    isIcseBook -> Color(0xFF0284C7).copy(0.14f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val badgeFg = when {
                    book.isNewNcfEdition -> Color(0xFF047857)
                    isIcseBook -> Color(0xFF0369A1)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val badgeLabel = when {
                    book.isNewNcfEdition -> "NEP 2020 / NCF-SE 2023"
                    isIcseBook -> if (isHi) "ICSE स्टार्टर मैप" else "ICSE Starter Map"
                    else -> "CBSE Prescribed"
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(0.6f),
                    modifier = Modifier.clickable(onClick = onUploadPdf)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.UploadFile, null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isHi) "PDF जोड़ें" else "Use PDF Copy",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChapterCard(
    chapter: NcertChapter,
    book: NcertTextbook,
    academicSession: String,
    expanded: Boolean,
    language: AppLanguage,
    onToggle: () -> Unit,
    onLearnTopic: (String) -> Unit
) {
    val isHi = language == AppLanguage.HINDI
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (expanded) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("chapter_card_${chapter.number}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = subjectColor(book.subject).copy(alpha = 0.14f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${chapter.number}",
                            style = MaterialTheme.typography.titleSmall,
                            color = subjectColor(book.subject),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = chapter.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!chapter.strand.isNullOrBlank()) {
                        Text(
                            text = chapter.strand,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    if (chapter.topics.isNotEmpty()) {
                        Text(
                            text = if (isHi) "5. विषय चुनें:" else "5. Pick a topic inside this chapter:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            chapter.topics.forEach { topic ->
                                Surface(
                                    onClick = { onLearnTopic(topic.title) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        text = topic.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    Button(
                        onClick = {
                            onLearnTopic(chapter.topics.firstOrNull()?.title ?: chapter.title)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("learn_chapter_button_${chapter.number}")
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isHi) "एनीमेशन के साथ सीखें" else "Learn with Animation")
                    }
                }
            }
        }
    }
}
