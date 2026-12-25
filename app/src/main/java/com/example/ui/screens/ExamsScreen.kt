package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.BoardExamItem
import com.example.ui.StudyUiState
import com.example.ui.components.LiveExamCountdownWidget
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.subjectColor
import com.example.util.PacingEngine

@Composable
fun ExamsScreen(
    state: StudyUiState,
    onUpdateExamGoal: (id: String, goal: String, reportingTime: String) -> Unit,
    onAddExam: (subject: String, date: String, reportingTime: String, gapDays: Int, gapGoal: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeDay = PacingEngine.activeDayNumber(state.plan)
    val refDate = state.plan.schedule44Days.firstOrNull { it.day == activeDay }?.date ?: state.plan.appMetadata.startDate
    val exams = state.plan.boardExamTimetable.sortedBy { it.date }

    var editingExam by remember { mutableStateOf<BoardExamItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "OFFICIAL TIMETABLE",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberBright
                    )
                    Text(
                        text = "Exams & Gap-Day Planner",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_exam_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add")
                }
            }
        }

        item {
            LiveExamCountdownWidget(countdown = state.liveCountdown)
        }

        items(exams, key = { it.id }) { exam ->
            val accent = subjectColor(exam.subject)
            val daysAway = PacingEngine.daysBetween(refDate, exam.date)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .background(accent.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (daysAway >= 0) "${daysAway}d" else "DONE",
                                    fontFamily = JetBrainsMonoFontFamily,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = accent
                                )
                            }
                            Column {
                                Text(
                                    text = exam.subject,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = PacingEngine.formatFullPrettyDate(exam.date),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(onClick = { editingExam = exam }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit ${exam.subject} exam goal", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.AccessTime, contentDescription = null, tint = CyanBright, modifier = Modifier.size(15.dp))
                            Text(
                                text = "Report: ${exam.reportingTime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanBright
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Filled.EventNote, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(15.dp))
                            Text(
                                text = "${exam.gapDaysBefore} gap day${if (exam.gapDaysBefore == 1) "" else "s"} before",
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldBright
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = null, tint = AmberBright, modifier = Modifier.size(16.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("Gap-Day Revision Goal", style = MaterialTheme.typography.labelSmall, color = AmberBright)
                                Text(
                                    text = exam.gapGoal.ifBlank { "Add revision checklist for gap days." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    editingExam?.let { ex ->
        var goal by remember(ex.id) { mutableStateOf(ex.gapGoal) }
        var reporting by remember(ex.id) { mutableStateOf(ex.reportingTime) }
        Dialog(onDismissRequest = { editingExam = null }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("${ex.subject} Exam Plan", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(
                        value = reporting,
                        onValueChange = { reporting = it },
                        label = { Text("Reporting Time") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = goal,
                        onValueChange = { goal = it },
                        label = { Text("Gap-Day Revision Goals") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { editingExam = null }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            onUpdateExamGoal(ex.id, goal, reporting)
                            editingExam = null
                        }) { Text("Save") }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var subject by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("2027-03-05") }
        var reporting by remember { mutableStateOf("10:30 AM") }
        var gapDaysText by remember { mutableStateOf("2") }
        var goal by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showAddDialog = false }) {
            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Add Board Exam", style = MaterialTheme.typography.titleLarge)
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Exam Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = reporting, onValueChange = { reporting = it }, label = { Text("Reporting") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = gapDaysText, onValueChange = { gapDaysText = it.filter(Char::isDigit) }, label = { Text("Gap Days") }, singleLine = true, modifier = Modifier.weight(0.7f))
                    }
                    OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text("Gap-Day Revision Goal") }, modifier = Modifier.fillMaxWidth())
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onAddExam(subject, date, reporting, gapDaysText.toIntOrNull() ?: 2, goal)
                                showAddDialog = false
                            },
                            enabled = subject.isNotBlank() && date.isNotBlank()
                        ) { Text("Add Exam") }
                    }
                }
            }
        }
    }
}
