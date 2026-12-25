package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.DaySchedule
import com.example.data.TaskStatus
import com.example.ui.StudyUiState
import com.example.ui.components.TaskCheckButton
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.RoseBright
import com.example.ui.theme.subjectColor
import com.example.util.PacingEngine

private enum class ScheduleFilter(val label: String) {
    ALL("All 44"),
    CHECKPOINTS("Checkpoints"),
    MISSED("Missed"),
    CATCH_UP("Catch-Up"),
    PENDING("Pending")
}

@Composable
fun ScheduleScreen(
    state: StudyUiState,
    onJumpToDay: (Int) -> Unit,
    onToggleDayQuick: (Int) -> Unit,
    onSetTaskStatus: (day: Int, key: String, isMaths: Boolean, subject: String, hours: Double, status: TaskStatus, timeSlot: String) -> Unit,
    onRunAutoCatchUp: () -> Unit,
    onUpdateDayFocus: (day: Int, mathsFocus: String, rotatedSubject: String, rotatedFocus: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val plan = state.plan
    val activeDay = PacingEngine.activeDayNumber(plan)
    val calDay = state.calendarDayNumber
    val yesterdayNum = state.yesterdayDayNumber
    val yesterdayDay = yesterdayNum?.let { y -> plan.schedule44Days.firstOrNull { it.day == y } }
    val studyBlocks = remember(plan.dailyRoutine) { PacingEngine.studyBlocks(plan) }

    var selectedFilter by remember { mutableStateOf(ScheduleFilter.ALL) }
    var editingDay by remember { mutableStateOf<DaySchedule?>(null) }
    var expandedDayNumbers by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var showYesterdayPanel by remember { mutableStateOf(true) }

    val filteredDays = remember(plan, selectedFilter) {
        val studyBlocks = PacingEngine.studyBlocks(plan)
        plan.schedule44Days.filter { day ->
            when (selectedFilter) {
                ScheduleFilter.ALL -> true
                ScheduleFilter.CHECKPOINTS -> day.isCheckpoint || day.isFinalRevision
                ScheduleFilter.MISSED -> studyBlocks.any { b ->
                    plan.userProgress.taskStatuses[PacingEngine.taskKey(day.day, b.id)] == TaskStatus.MISSED
                }
                ScheduleFilter.CATCH_UP -> day.catchUpTasks.isNotEmpty()
                ScheduleFilter.PENDING -> PacingEngine.pendingCountForDay(plan, day.day) > 0
            }
        }
    }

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
                        text = "44-DAY ROTATION",
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanBright
                    )
                    Text(
                        text = "Master Syllabus Roadmap",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Button(
                    onClick = onRunAutoCatchUp,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldBright,
                        contentColor = Color(0xFF042F2E)
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("schedule_auto_catchup_button")
                ) {
                    Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Catch-Up", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // Date Anchor & Streak/Consistency Strip
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyanBright.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dec 26, 2026 – Feb 7, 2027 • 44d Locked",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanBright
                    )
                    Text(
                        text = "${state.gamification.currentStreak}d • ${state.pacing.consistencyPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldBright
                    )
                }
            }
        }

        // 24-Hour Grace Window Panel for Yesterday's Tasks (visible when Day 2+ arrives)
        if (yesterdayDay != null) {
            item {
                val (yDone, yTotal) = PacingEngine.countTasksForDay(plan, yesterdayDay.day)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AmberBright.copy(alpha = 0.1f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberBright.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .testTag("yesterday_grace_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showYesterdayPanel = !showYesterdayPanel },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.History, contentDescription = null, tint = AmberBright, modifier = Modifier.size(20.dp))
                                Column {
                                    Text(
                                        text = "YESTERDAY • 24H GRACE WINDOW",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberBright
                                    )
                                    Text(
                                        text = "Day ${yesterdayDay.day} (${PacingEngine.formatPrettyDate(yesterdayDay.date)}) • $yDone/$yTotal done",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showYesterdayPanel) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = if (showYesterdayPanel) "Collapse yesterday tasks" else "Expand yesterday tasks",
                                tint = AmberBright
                            )
                        }

                        AnimatedVisibility(visible = showYesterdayPanel) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Tick any task completed in the last 24 hours (like 9:00 PM Active Recall). Streak & Consistency % update automatically.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                DayInlineTasksList(
                                    day = yesterdayDay,
                                    studyBlocks = studyBlocks,
                                    plan = plan,
                                    onSetTaskStatus = onSetTaskStatus
                                )
                            }
                        }
                    }
                }
            }
        }

        // Filter Chips
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScheduleFilter.entries.forEach { f ->
                    FilterChip(
                        selected = selectedFilter == f,
                        onClick = { selectedFilter = f },
                        label = { Text(f.label) },
                        modifier = Modifier.testTag("schedule_filter_${f.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredDays.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldBright, modifier = Modifier.size(36.dp))
                        Text("No days match '${selectedFilter.label}'", style = MaterialTheme.typography.titleMedium)
                        Text("Keep momentum going on your active day.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(filteredDays, key = { it.day }) { day ->
            val pct = PacingEngine.dailyCompletionPercent(plan, day.day)
            val isToday = if (calDay == 0) day.day == 1 else day.day == calDay
            val isYesterday = yesterdayNum != null && day.day == yesterdayNum
            val isExpanded = day.day in expandedDayNumbers
            val hasMissed = studyBlocks.any { b ->
                plan.userProgress.taskStatuses[PacingEngine.taskKey(day.day, b.id)] == TaskStatus.MISSED
            }
            val accent = when {
                day.isFinalRevision -> AmberBright
                day.isCheckpoint -> CyanBright
                hasMissed -> RoseBright
                pct == 100 -> EmeraldBright
                else -> subjectColor(day.rotatedSubject)
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isToday) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isToday) 1.5.dp else if (isYesterday) 1.2.dp else 1.dp,
                        color = when {
                            isToday && state.isPreStart -> CyanBright
                            isToday -> EmeraldBright
                            isYesterday -> AmberBright.copy(alpha = 0.7f)
                            else -> MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = RoundedCornerShape(18.dp)
                    )
                    .clickable {
                        expandedDayNumbers = if (isExpanded) expandedDayNumbers - day.day else expandedDayNumbers + day.day
                    }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TaskCheckButton(
                                checked = pct == 100,
                                isMissed = hasMissed && pct < 100,
                                onToggle = { onToggleDayQuick(day.day) },
                                contentDesc = if (pct == 100) "Reopen Day ${day.day}" else "Complete Day ${day.day}",
                                testTag = "schedule_day_check_${day.day}"
                            )
                            Box(
                                modifier = Modifier
                                    .background(accent.copy(alpha = 0.18f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "DAY ${day.day}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent
                                )
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                            Column {
                                Text(
                                    text = "${day.dayOfWeek} • ${PacingEngine.formatPrettyDate(day.date)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                when {
                                    state.isPreStart && day.day == 1 -> Text("STARTS DEC 26", style = MaterialTheme.typography.labelSmall, color = CyanBright)
                                    isToday -> Text("TODAY", style = MaterialTheme.typography.labelSmall, color = EmeraldBright)
                                    isYesterday -> Text("YESTERDAY • 24H GRACE", style = MaterialTheme.typography.labelSmall, color = AmberBright)
                                    day.day == plan.schedule44Days.size -> Text("ENDS FEB 7", style = MaterialTheme.typography.labelSmall, color = AmberBright)
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (pct == 100) EmeraldBright else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { editingDay = day }) {
                                Icon(
                                    Icons.Filled.Edit,
                                    contentDescription = "Edit Day ${day.day}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    if (day.isCheckpoint || day.isFinalRevision) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (day.isFinalRevision) Icons.Filled.Flag else Icons.Filled.Star,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (day.isFinalRevision) "Final Revision Day" else "Weekly Sunday Recall Checkpoint",
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                    }

                    Text(
                        text = "Maths: ${day.mathsFocus}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyanBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${day.rotatedSubject}: ${day.rotatedFocus}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (day.catchUpTasks.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = AmberBright.copy(alpha = 0.14f)
                        ) {
                            Text(
                                text = "${day.catchUpTasks.size} Catch-Up task${if (day.catchUpTasks.size == 1) "" else "s"} assigned (${day.catchUpTasks.count { it.isDone }} done)",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberBright,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isExpanded) {
                        DayInlineTasksList(
                            day = day,
                            studyBlocks = studyBlocks,
                            plan = plan,
                            onSetTaskStatus = onSetTaskStatus
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                expandedDayNumbers = if (isExpanded) expandedDayNumbers - day.day else expandedDayNumbers + day.day
                            },
                            modifier = Modifier.testTag("expand_day_tasks_${day.day}")
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isExpanded) "Hide Tasks" else "Tasks", style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onJumpToDay(day.day) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Open in Today", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    editingDay?.let { target ->
        EditDayDialog(
            day = target,
            onSave = { m, s, f ->
                onUpdateDayFocus(target.day, m, s, f)
                editingDay = null
            },
            onDismiss = { editingDay = null }
        )
    }
}

@Composable
private fun EditDayDialog(
    day: DaySchedule,
    onSave: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var mathsFocus by remember { mutableStateOf(day.mathsFocus) }
    var rotatedSubject by remember { mutableStateOf(day.rotatedSubject) }
    var rotatedFocus by remember { mutableStateOf(day.rotatedFocus) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Edit Day ${day.day} • ${PacingEngine.formatPrettyDate(day.date)}",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = mathsFocus,
                    onValueChange = { mathsFocus = it },
                    label = { Text("Daily Maths Focus") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rotatedSubject,
                    onValueChange = { rotatedSubject = it },
                    label = { Text("Rotated Subject") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = rotatedFocus,
                    onValueChange = { rotatedFocus = it },
                    label = { Text("Chapters / Tasks") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(mathsFocus, rotatedSubject, rotatedFocus) },
                        enabled = mathsFocus.isNotBlank() && rotatedFocus.isNotBlank()
                    ) {
                        Text("Save Day")
                    }
                }
            }
        }
    }
}

@Composable
private fun DayInlineTasksList(
    day: DaySchedule,
    studyBlocks: List<com.example.data.RoutineBlock>,
    plan: com.example.data.StudyPlanData,
    onSetTaskStatus: (day: Int, key: String, isMaths: Boolean, subject: String, hours: Double, status: TaskStatus, timeSlot: String) -> Unit
) {
    val customTasks = plan.userProgress.customTasks.filter { it.day == day.day }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        studyBlocks.forEach { block ->
            val key = PacingEngine.taskKey(day.day, block.id)
            val status = plan.userProgress.taskStatuses[key] ?: TaskStatus.PENDING
            val subj = when {
                block.isMaths -> "Maths"
                block.category == "study" -> day.rotatedSubject
                else -> "Recall"
            }
            val label = when {
                block.isMaths -> day.mathsFocus
                block.category == "study" -> "${day.rotatedSubject}: ${day.rotatedFocus}"
                else -> block.title
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TaskCheckButton(
                        checked = status == TaskStatus.DONE,
                        isMissed = status == TaskStatus.MISSED,
                        onToggle = {
                            val next = if (status == TaskStatus.DONE) TaskStatus.PENDING else TaskStatus.DONE
                            onSetTaskStatus(day.day, key, block.isMaths, subj, block.durationHours, next, block.timeSlot)
                        },
                        contentDesc = "Toggle ${block.title} on Day ${day.day}",
                        testTag = "inline_check_d${day.day}_${block.id}"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = block.timeSlot,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (status == TaskStatus.DONE && key in plan.userProgress.loggedLaterKeys) {
                                LoggedLaterBadge()
                            }
                        }
                    }
                }
            }
        }
        customTasks.forEach { ct ->
            val key = PacingEngine.customTaskKey(day.day, ct.id)
            val status = plan.userProgress.taskStatuses[key] ?: TaskStatus.PENDING
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TaskCheckButton(
                        checked = status == TaskStatus.DONE,
                        isMissed = status == TaskStatus.MISSED,
                        onToggle = {
                            val next = if (status == TaskStatus.DONE) TaskStatus.PENDING else TaskStatus.DONE
                            onSetTaskStatus(day.day, key, false, ct.subject, ct.durationHours, next, ct.timeSlot)
                        },
                        contentDesc = "Toggle ${ct.title}",
                        testTag = "inline_custom_check_${ct.id}"
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ct.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "${ct.subject} • ${ct.timeSlot}",
                                style = MaterialTheme.typography.labelSmall,
                                color = subjectColor(ct.subject)
                            )
                            if (status == TaskStatus.DONE && key in plan.userProgress.loggedLaterKeys) {
                                LoggedLaterBadge()
                            }
                        }
                    }
                }
            }
        }
    }
}
