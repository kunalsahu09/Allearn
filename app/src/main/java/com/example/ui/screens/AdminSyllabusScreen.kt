package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ACADEMIC_SESSIONS
import com.example.data.CBSE_CLASSES
import com.example.data.CurriculumBoard
import com.example.data.CustomSyllabusItem
import com.example.data.Subject
import com.example.data.subjectsForBoardAndClass

@Composable
fun AdminSyllabusScreen(
    initialBoard: CurriculumBoard = CurriculumBoard.ICSE,
    customEntries: List<CustomSyllabusItem>,
    onAddEntry: (
        board: CurriculumBoard,
        session: String,
        classLevel: Int,
        subject: Subject,
        textbookTitle: String,
        chapterNumber: Int,
        chapterTitle: String,
        topicTitle: String
    ) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedBoard by remember { mutableStateOf(initialBoard) }
    var session by remember { mutableStateOf("2026–27") }
    var classLevel by remember { mutableIntStateOf(9) }
    val subjects = remember(selectedBoard, classLevel) { subjectsForBoardAndClass(selectedBoard, classLevel) }
    var subject by remember(selectedBoard, classLevel) { mutableStateOf(subjects.first()) }
    var textbookTitle by remember { mutableStateOf("") }
    var chapterNumberText by remember { mutableStateOf("1") }
    var chapterTitle by remember { mutableStateOf("") }
    var topicTitle by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Admin Syllabus Updater",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "Add ICSE or CBSE textbooks & chapters",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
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
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Add Prescribed Textbook / Chapter", style = MaterialTheme.typography.titleMedium)

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CurriculumBoard.entries.forEach { b ->
                                    FilterChip(
                                        selected = selectedBoard == b,
                                        onClick = { selectedBoard = b },
                                        label = { Text(b.label) }
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ACADEMIC_SESSIONS.forEach { s ->
                                    FilterChip(
                                        selected = session == s,
                                        onClick = { session = s },
                                        label = { Text(s) }
                                    )
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CBSE_CLASSES) { cls ->
                                    FilterChip(
                                        selected = classLevel == cls,
                                        onClick = { classLevel = cls },
                                        label = { Text("Class $cls") }
                                    )
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(subjects) { s ->
                                    FilterChip(
                                        selected = subject == s,
                                        onClick = { subject = s },
                                        label = { Text(s.labelEnglish) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = textbookTitle,
                                onValueChange = { textbookTitle = it },
                                label = { Text("${selectedBoard.label} Textbook Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = chapterNumberText,
                                    onValueChange = { chapterNumberText = it.filter(Char::isDigit) },
                                    label = { Text("Ch #") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.3f)
                                )
                                OutlinedTextField(
                                    value = chapterTitle,
                                    onValueChange = { chapterTitle = it },
                                    label = { Text("Official Chapter Title") },
                                    singleLine = true,
                                    modifier = Modifier.weight(0.7f)
                                )
                            }

                            OutlinedTextField(
                                value = topicTitle,
                                onValueChange = { topicTitle = it },
                                label = { Text("Topic Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Button(
                                onClick = {
                                    onAddEntry(
                                        selectedBoard,
                                        session,
                                        classLevel,
                                        subject,
                                        textbookTitle,
                                        chapterNumberText.toIntOrNull() ?: 1,
                                        chapterTitle,
                                        topicTitle.ifBlank { chapterTitle }
                                    )
                                    chapterTitle = ""
                                    topicTitle = ""
                                },
                                enabled = textbookTitle.isNotBlank() && chapterTitle.isNotBlank(),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Add, null)
                                Text("Save to ${selectedBoard.label} Syllabus")
                            }
                        }
                    }
                }

                if (customEntries.isNotEmpty()) {
                    item {
                        Text(
                            text = "Saved Updates (${customEntries.size})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    items(customEntries, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Ch ${item.chapterNumber}: ${item.chapterTitle}",
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${item.boardLabel} • ${item.academicSession} • Class ${item.classLevel} • ${item.subject.labelEnglish}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "${item.displayTextbookTitle} — ${item.topicTitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onDeleteEntry(item.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
