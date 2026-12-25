package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CustomTask
import com.example.data.PacingTier
import com.example.data.RoutineBlock
import com.example.data.TaskStatus
import com.example.data.TuitionSlotMode
import com.example.ui.StudyUiState
import com.example.ui.components.AnimatedProgressRing
import com.example.ui.components.LiveExamCountdownWidget
import com.example.ui.components.TaskCheckButton
import com.example.ui.components.TaskEditorDialog
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseBright
import com.example.ui.theme.subjectColor
import com.example.util.PacingEngine
import java.util.Locale

@Composable
fun TodayScreen(
    state: StudyUiState,
    onSetActiveDay: (Int) -> Unit,
    onSetTaskStatus: (day: Int, key: String, isMaths: Boolean, subject: String, hours: Double, status: TaskStatus, timeSlot: String) -> Unit,
    onToggleCatchUpDone: (day: Int, catchUpId: String) -> Unit,
    onSwapTuition: (TuitionSlotMode) -> Unit,
    onRunCatchUp: () -> Unit,
    onPullTomorrowForward: () -> Unit,
    onDismissPullForward: () -> Unit,
    onOpenTimer: (title: String, subject: String, key: String?, minutes: Int, preset: String) -> Unit,
    onAddOrUpdateCustomTask: (existingId: String?, day: Int, timeSlot: String, title: String, subject: String, duration: Double) -> Unit,
    onDeleteCustomTask: (String) -> Unit,
    onOpenTitles: () -> Unit,
    onOpenForecast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val plan = state.plan
    val activeDayNum = PacingEngine.activeDayNumber(plan)
    val dayPlan = plan.schedule44Days.firstOrNull { it.day == activeDayNum } ?: plan.schedule44Days.first()
    val todayPct = PacingEngine.dailyCompletionPercent(plan, activeDayNum)
    val (doneCount, totalCount) = PacingEngine.countTasksForDay(plan, activeDayNum)
    val pendingCount = PacingEngine.pendingCountForDay(plan, activeDayNum)
    val nextExamName = state.liveCountdown.subject
    val nextExamDate = PacingEngine.formatPrettyDate(state.liveCountdown.dateIso)
    val nextExamDays = state.liveCountdown.days.toInt()
    val customTasksToday = plan.userProgress.customTasks.filter { it.day == activeDayNum }
    val subjectsList = plan.subjectAllocation.map { it.subject }

    var showAddDialog by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<CustomTask?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 0. Live Multi-Stage Exam Countdown Widget (Days : Hrs : Mins : Secs IST)
        item {
            LiveExamCountdownWidget(countdown = state.liveCountdown)
        }

        // 0a. Strict Dec 26 Pre-Start Preview Banner (shown when system date is before Dec 26, 2026)
        if (state.isPreStart) {
            item {
                val startHeadline = if (state.daysUntilStart <= 1) {
                    "Starts Tomorrow — Day 1 begins Dec 26, 2026"
                } else {
                    "Starts in ${state.daysUntilStart} Days — Day 1 begins Dec 26, 2026"
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    CyanBright.copy(alpha = 0.2f),
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.colorScheme.surface
                                )
                            )
                        )
                        .border(1.5.dp, CyanBright.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                        .padding(16.dp)
                        .testTag("pre_start_banner")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = CyanBright.copy(alpha = 0.18f)
                            ) {
                                Text(
                                    text = "PRE-START PREVIEW",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = CyanBright,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = String.format(Locale.US, "%02dh %02dm to Day 1", state.hoursUntilStart, state.minutesUntilStart),
                                fontFamily = JetBrainsMonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = EmeraldBright
                            )
                        }
                        Text(
                            text = startHeadline,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Today isn't counted as a missed day. Your 44-day schedule is locked from Sat, Dec 26, 2026 to Sun, Feb 7, 2027 (exam day Mon, Feb 8).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 0b. Optional "Pull Tomorrow's Task Forward" Banner after early completion
        item {
            AnimatedVisibility(visible = state.showPullForwardOffer && state.pullForwardPreview != null) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = EmeraldBright.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, EmeraldBright.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Speed Focus! +15 XP Early Bonus Earned",
                            style = MaterialTheme.typography.titleSmall,
                            color = EmeraldBright
                        )
                        Text(
                            text = "Use leftover free time to get ahead of Feb 6: ${state.pullForwardPreview.orEmpty()}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onPullTomorrowForward,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldBright,
                                    contentColor = Color(0xFF042F2E)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("pull_forward_button")
                            ) {
                                Text("Pull Tomorrow's Task Forward", style = MaterialTheme.typography.labelLarge)
                            }
                            OutlinedButton(
                                onClick = onDismissPullForward,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("Later")
                            }
                        }
                    }
                }
            }
        }

        // 1. Hero Daily Overview Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Day switcher & Date header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val dateTag = when {
                                state.isPreStart && dayPlan.day == 1 -> "PREVIEW • ${PacingEngine.formatFullPrettyDate(dayPlan.date).uppercase(Locale.US)}"
                                dayPlan.day == state.calendarDayNumber -> "TODAY • ${PacingEngine.formatFullPrettyDate(dayPlan.date).uppercase(Locale.US)}"
                                dayPlan.day == state.yesterdayDayNumber -> "YESTERDAY • 24H GRACE WINDOW"
                                else -> PacingEngine.formatFullPrettyDate(dayPlan.date).uppercase(Locale.US)
                            }
                            val dateTagColor = when {
                                dayPlan.day == state.yesterdayDayNumber -> AmberBright
                                state.isPreStart && dayPlan.day == 1 -> CyanBright
                                dayPlan.day == state.calendarDayNumber -> EmeraldBright
                                else -> CyanBright
                            }
                            Text(
                                text = dateTag,
                                style = MaterialTheme.typography.labelMedium,
                                color = dateTagColor
                            )
                            Text(
                                text = if (state.isPreStart && dayPlan.day == 1) {
                                    "Day 1 Preview of ${plan.schedule44Days.size}"
                                } else {
                                    "Day ${dayPlan.day} of ${plan.schedule44Days.size}"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onSetActiveDay(activeDayNum - 1) },
                                enabled = activeDayNum > 1,
                                modifier = Modifier.testTag("prev_day_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
                            }
                            IconButton(
                                onClick = { onSetActiveDay(activeDayNum + 1) },
                                enabled = activeDayNum < plan.schedule44Days.size,
                                modifier = Modifier.testTag("next_day_button")
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
                            }
                        }
                    }

                    // Progress Ring + Portion + Countdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AnimatedProgressRing(
                            progress = todayPct / 100f,
                            size = 104.dp,
                            strokeWidth = 10.dp
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$todayPct%",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "$doneCount/$totalCount",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Equipped Title Badge
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = AmberBright.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .clickable(onClick = onOpenTitles)
                                    .testTag("equipped_title_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.EmojiEvents,
                                        contentDescription = null,
                                        tint = AmberBright,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = state.gamification.equippedTitle.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AmberBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Text(
                                text = "Maths + ${dayPlan.rotatedSubject}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = dayPlan.rotatedFocus,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Bottom telemetry strip: Exam countdown + Streak + Pacing
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TelemetryPill(
                            label = "$nextExamName in",
                            value = "${nextExamDays}d",
                            sub = nextExamDate,
                            accent = CyanBright,
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryPill(
                            label = "Streak",
                            value = "${state.gamification.currentStreak}d",
                            sub = "${state.pacing.consistencyPercent}% consist.",
                            accent = AmberBright,
                            modifier = Modifier.weight(0.95f)
                        )
                        val paceColor = when {
                            state.isPreStart && state.pacing.completedTasksTotal == 0 -> CyanBright
                            state.pacing.tier == PacingTier.AHEAD -> EmeraldBright
                            state.pacing.tier == PacingTier.ON_TRACK -> CyanBright
                            else -> RoseBright
                        }
                        TelemetryPill(
                            label = "Pace",
                            value = when {
                                state.isPreStart && state.pacing.completedTasksTotal == 0 -> "Ready"
                                state.pacing.tier == PacingTier.AHEAD -> "Ahead"
                                state.pacing.tier == PacingTier.ON_TRACK -> "On Track"
                                else -> "Behind"
                            },
                            sub = "Lv.${state.gamification.level}",
                            accent = paceColor,
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = onOpenForecast)
                                .testTag("today_pace_pill")
                        )
                    }
                }
            }
        }

        // 2. Unfinished Tasks Banner + Quick Catch-Up (hidden during Pre-Start unless something is Missed)
        item {
            AnimatedVisibility(visible = (!state.isPreStart && pendingCount > 0) || state.pacing.missedTasksCount > 0) {
                val hasMissed = state.pacing.missedTasksCount > 0
                val bannerAccent = if (hasMissed) RoseBright else AmberBright
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bannerAccent.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, bannerAccent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = bannerAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (hasMissed) {
                                    "${state.pacing.missedTasksCount} Missed Task${if (state.pacing.missedTasksCount == 1) "" else "s"} Need Catch-Up"
                                } else {
                                    "Today's Unfinished Tasks ($pendingCount left)"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (hasMissed) {
                                    "Auto-slot into 9 PM recall & Sunday checkpoints."
                                } else {
                                    "Complete your blocks or mark missed to reschedule."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (hasMissed) {
                            Button(
                                onClick = onRunCatchUp,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldBright,
                                    contentColor = Color(0xFF042F2E)
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("today_schedule_catchup_button")
                            ) {
                                Icon(Icons.Filled.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Catch-Up", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // 3. One-Tap Tuition Slot Swapper
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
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
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = CyanBright, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Tuition Slot Swapper",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "6.5 hrs study preserved",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TuitionSlotMode.entries.forEach { mode ->
                            val selected = plan.userProgress.tuitionMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = { onSwapTuition(mode) },
                                label = {
                                    Text("${mode.label} • ${mode.tuitionWindow.substringBefore(" –")}")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanBright.copy(alpha = 0.2f),
                                    selectedLabelColor = CyanBright
                                ),
                                modifier = Modifier.testTag("tuition_swap_${mode.id}")
                            )
                        }
                    }
                }
            }
        }

        // 4. Section header for Modular Daily Routine
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DAILY ROUTINE",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Day ${dayPlan.day} Execution Timeline",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                OutlinedButton(
                    onClick = { showAddDialog = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_task_today_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Task")
                }
            }
        }

        // 5. Routine Blocks List
        items(plan.dailyRoutine, key = { "routine_${it.id}" }) { block ->
            val key = PacingEngine.taskKey(activeDayNum, block.id)
            val status = plan.userProgress.taskStatuses[key] ?: TaskStatus.PENDING
            val blockSubject = when {
                block.isMaths -> "Maths"
                block.category == "study" -> dayPlan.rotatedSubject
                block.isRecallBuffer -> "Recall"
                else -> ""
            }
            val blockSubtitle = when {
                block.isMaths -> dayPlan.mathsFocus
                block.category == "study" -> "${dayPlan.rotatedSubject}: ${dayPlan.rotatedFocus}"
                block.isRecallBuffer && dayPlan.catchUpTasks.isNotEmpty() -> {
                    "${dayPlan.catchUpTasks.size} catch-up item(s) queued in this buffer"
                }
                block.isRecallBuffer -> "Blurting, flashcards & error log"
                else -> block.timeSlot
            }

            RoutineBlockCard(
                block = block,
                subtitle = blockSubtitle,
                subjectTag = blockSubject,
                status = status,
                isLoggedLater = status == TaskStatus.DONE && key in plan.userProgress.loggedLaterKeys,
                onToggleDone = {
                    val next = if (status == TaskStatus.DONE) TaskStatus.PENDING else TaskStatus.DONE
                    onSetTaskStatus(activeDayNum, key, block.isMaths, blockSubject, block.durationHours, next, block.timeSlot)
                },
                onToggleMissed = {
                    val next = if (status == TaskStatus.MISSED) TaskStatus.PENDING else TaskStatus.MISSED
                    onSetTaskStatus(activeDayNum, key, block.isMaths, blockSubject, block.durationHours, next, block.timeSlot)
                },
                onLaunchTimer = {
                    val mins = (block.durationHours * 60).toInt().coerceAtLeast(45)
                    val preset = when {
                        block.isMaths -> "2 hr Maths"
                        mins >= 150 -> "2.5 hr Deep"
                        mins >= 120 -> "2 hr Session"
                        else -> "50/10 Pomodoro"
                    }
                    onOpenTimer(blockSubtitle, blockSubject.ifBlank { "Maths" }, key, mins, preset)
                }
            )
        }

        // 6. Queued Catch-Up Buffer Tasks for Today
        if (dayPlan.catchUpTasks.isNotEmpty()) {
            item {
                Text(
                    text = "CATCH-UP BUFFER SLOTS (${dayPlan.catchUpTasks.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberBright,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(dayPlan.catchUpTasks, key = { it.id }) { cu ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AmberBright.copy(alpha = 0.08f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberBright.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                        .clickable { onToggleCatchUpDone(activeDayNum, cu.id) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TaskCheckButton(
                            checked = cu.isDone,
                            onToggle = { onToggleCatchUpDone(activeDayNum, cu.id) },
                            contentDesc = "Mark catch-up task done",
                            testTag = "catchup_check_${cu.id}"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cu.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (cu.isDone) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "From Day ${cu.sourceDay} • ${cu.slotType} • ${cu.estimatedMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberBright
                            )
                        }
                    }
                }
            }
        }

        // 7. Custom Manual Tasks for Today
        if (customTasksToday.isNotEmpty()) {
            item {
                Text(
                    text = "CUSTOM TASKS (${customTasksToday.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanBright,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(customTasksToday, key = { "custom_${it.id}" }) { ct ->
                val key = PacingEngine.customTaskKey(activeDayNum, ct.id)
                val status = plan.userProgress.taskStatuses[key] ?: TaskStatus.PENDING
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TaskCheckButton(
                            checked = status == TaskStatus.DONE,
                            isMissed = status == TaskStatus.MISSED,
                            onToggle = {
                                val next = if (status == TaskStatus.DONE) TaskStatus.PENDING else TaskStatus.DONE
                                onSetTaskStatus(activeDayNum, key, false, ct.subject, ct.durationHours, next, ct.timeSlot)
                            },
                            contentDesc = "Mark ${ct.title} complete",
                            testTag = "custom_check_${ct.id}"
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ct.title,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    textDecoration = if (status == TaskStatus.DONE) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "${ct.subject} • ${ct.timeSlot} • ${ct.durationHours}h",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subjectColor(ct.subject)
                                )
                                if (status == TaskStatus.DONE && key in plan.userProgress.loggedLaterKeys) {
                                    LoggedLaterBadge()
                                }
                            }
                        }
                        IconButton(onClick = { editingTask = ct }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit task", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        }
                        IconButton(onClick = { onDeleteCustomTask(ct.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete task", tint = RoseBright, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (showAddDialog) {
        TaskEditorDialog(
            dayNumber = activeDayNum,
            subjects = subjectsList,
            onSave = { title, subj, slot, dur ->
                onAddOrUpdateCustomTask(null, activeDayNum, slot, title, subj, dur)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }

    editingTask?.let { task ->
        TaskEditorDialog(
            dayNumber = activeDayNum,
            subjects = subjectsList,
            initialTitle = task.title,
            initialSubject = task.subject,
            initialTimeSlot = task.timeSlot,
            initialDuration = task.durationHours,
            isEditing = true,
            onSave = { title, subj, slot, dur ->
                onAddOrUpdateCustomTask(task.id, activeDayNum, slot, title, subj, dur)
                editingTask = null
            },
            onDismiss = { editingTask = null }
        )
    }
}

@Composable
private fun TelemetryPill(
    label: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = accent, maxLines = 1)
            Text(text = sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
fun LoggedLaterBadge(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = AmberBright.copy(alpha = 0.16f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.History,
                contentDescription = null,
                tint = AmberBright,
                modifier = Modifier.size(10.dp)
            )
            Text(
                text = "Logged Later",
                style = MaterialTheme.typography.labelSmall,
                color = AmberBright,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun RoutineBlockCard(
    block: RoutineBlock,
    subtitle: String,
    subjectTag: String,
    status: TaskStatus,
    isLoggedLater: Boolean,
    onToggleDone: () -> Unit,
    onToggleMissed: () -> Unit,
    onLaunchTimer: () -> Unit
) {
    val isInteractiveStudy = block.category == "study" || block.category == "recall"
    val accent = when {
        status == TaskStatus.DONE -> EmeraldBright
        status == TaskStatus.MISSED -> RoseBright
        block.isMaths -> CyanBright
        block.category == "study" -> subjectColor(subjectTag)
        block.category == "tuition" -> AmberBright
        block.category == "recall" -> AmberBright
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val leadingIcon = when (block.category) {
        "wellness" -> Icons.Filled.SelfImprovement
        "tuition" -> Icons.Filled.School
        "study" -> Icons.Filled.LocalFireDepartment
        "recall" -> Icons.Filled.EventAvailable
        else -> Icons.Filled.WbSunny
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = when (status) {
            TaskStatus.DONE -> EmeraldBright.copy(alpha = 0.08f)
            TaskStatus.MISSED -> RoseBright.copy(alpha = 0.09f)
            else -> MaterialTheme.colorScheme.surface
        },
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = when (status) {
                    TaskStatus.DONE -> EmeraldBright.copy(alpha = 0.45f)
                    TaskStatus.MISSED -> RoseBright.copy(alpha = 0.45f)
                    else -> MaterialTheme.colorScheme.outlineVariant
                },
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isInteractiveStudy) {
                TaskCheckButton(
                    checked = status == TaskStatus.DONE,
                    isMissed = status == TaskStatus.MISSED,
                    onToggle = onToggleDone,
                    contentDesc = if (status == TaskStatus.DONE) "Mark ${block.title} pending" else "Mark ${block.title} completed",
                    testTag = "toggle_done_${block.id}"
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(10.dp)
                        .background(accent.copy(alpha = 0.14f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = block.timeSlot,
                        fontFamily = JetBrainsMonoFontFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                    if (block.durationHours > 0.0) {
                        Text(
                            text = "• ${block.durationHours}h",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isLoggedLater) {
                        LoggedLaterBadge(modifier = Modifier.testTag("logged_later_${block.id}"))
                    }
                }

                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        textDecoration = if (status == TaskStatus.DONE) TextDecoration.LineThrough else TextDecoration.None
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (isInteractiveStudy || block.category == "tuition") {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isInteractiveStudy) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onLaunchTimer,
                        modifier = Modifier.testTag("launch_timer_${block.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = "Launch focus timer for ${block.title}",
                            tint = CyanBright,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onToggleMissed,
                        modifier = Modifier.testTag("toggle_missed_${block.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Cancel,
                            contentDescription = "Mark ${block.title} as missed",
                            tint = if (status == TaskStatus.MISSED) RoseBright else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
