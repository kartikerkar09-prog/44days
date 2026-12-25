package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.ActiveTimerState
import com.example.data.GamificationSnapshot
import com.example.data.TitleDefinition
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.subjectColor
import java.util.Locale

private val TimerPresets = listOf(
    "2 hr Maths" to 120,
    "2.5 hr Deep" to 150,
    "2 hr Session" to 120,
    "50/10 Pomodoro" to 50
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusTimerSheet(
    timer: ActiveTimerState,
    onSelectPreset: (String, Int) -> Unit,
    onToggleRunning: () -> Unit,
    onReset: () -> Unit,
    onFinishAndLog: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        val hours = timer.remainingSeconds / 3600
        val mins = (timer.remainingSeconds % 3600) / 60
        val secs = timer.remainingSeconds % 60
        val formattedTime = if (hours > 0) {
            String.format(Locale.US, "%d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
        val progress = if (timer.totalSeconds == 0) 0f else {
            1f - (timer.remainingSeconds.toFloat() / timer.totalSeconds.toFloat())
        }
        val accent = subjectColor(timer.subject)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FOCUS TIMER",
                        style = MaterialTheme.typography.labelMedium,
                        color = accent
                    )
                    Text(
                        text = timer.taskTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close timer")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // One-tap preset strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TimerPresets.forEach { (label, minsVal) ->
                    FilterChip(
                        selected = timer.presetLabel == label,
                        onClick = { onSelectPreset(label, minsVal) },
                        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
                        modifier = Modifier.testTag("timer_preset_${label.lowercase().replace(" ", "_").replace("/", "_")}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            AnimatedProgressRing(
                progress = progress,
                size = 220.dp,
                strokeWidth = 14.dp,
                accentStart = accent,
                accentEnd = EmeraldBright
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formattedTime,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 38.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            timer.isCompleted -> "SESSION LOGGED"
                            timer.isRunning -> "FOCUSING • ${timer.subject.uppercase()}"
                            else -> "READY • ${timer.subject.uppercase()}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.height(50.dp).testTag("timer_reset_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset")
                }

                Button(
                    onClick = onToggleRunning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (timer.isRunning) AmberBright else EmeraldBright,
                        contentColor = Color(0xFF042F2E)
                    ),
                    modifier = Modifier.height(50.dp).weight(1f).testTag("timer_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (timer.isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (timer.isRunning) "Pause" else "Start Focus")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(
                onClick = onFinishAndLog,
                modifier = Modifier.testTag("timer_log_now_button")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp), tint = CyanBright)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Complete & Log Study Hours (+XP)", color = CyanBright)
            }
        }
    }
}

private fun titleIcon(key: String): ImageVector = when (key) {
    "flag" -> Icons.Filled.Flag
    "wb_sunny" -> Icons.Filled.WbSunny
    "local_fire_department" -> Icons.Filled.LocalFireDepartment
    "functions" -> Icons.Filled.Functions
    "workspace_premium" -> Icons.Filled.WorkspacePremium
    "bolt" -> Icons.Filled.Bolt
    "trending_up" -> Icons.Filled.TrendingUp
    else -> Icons.Filled.EmojiEvents
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TitlesShowcaseSheet(
    gamification: GamificationSnapshot,
    onEquipTitle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "TROPHY & TITLES",
                        style = MaterialTheme.typography.labelMedium,
                        color = AmberBright
                    )
                    Text(
                        text = "${gamification.unlockedTitles.size} of ${gamification.unlockedTitles.size + gamification.lockedTitles.size} Unlocked",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close titles showcase")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val allItems = gamification.unlockedTitles.map { it to true } +
                gamification.lockedTitles.map { it to false }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(allItems, key = { it.first.id }) { (title, isUnlocked) ->
                    val isEquipped = title.id == gamification.equippedTitle.id
                    TitleRowCard(
                        title = title,
                        isUnlocked = isUnlocked,
                        isEquipped = isEquipped,
                        onEquip = { onEquipTitle(title.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TitleRowCard(
    title: TitleDefinition,
    isUnlocked: Boolean,
    isEquipped: Boolean,
    onEquip: () -> Unit
) {
    val borderColor = when {
        isEquipped -> EmeraldBright
        isUnlocked -> AmberBright.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isUnlocked) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = if (isUnlocked) AmberBright.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isUnlocked) titleIcon(title.iconKey) else Icons.Filled.Lock,
                    contentDescription = null,
                    tint = if (isUnlocked) AmberBright else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = title.requirement,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${title.subtitle} • +${title.xpReward} XP",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) EmeraldBright else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isUnlocked) {
                Spacer(modifier = Modifier.width(8.dp))
                if (isEquipped) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EmeraldBright.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = "Equipped",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onEquip,
                        modifier = Modifier.testTag("equip_title_${title.id}")
                    ) {
                        Text("Equip", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
fun TaskEditorDialog(
    dayNumber: Int,
    subjects: List<String>,
    initialTitle: String = "",
    initialSubject: String = subjects.firstOrNull() ?: "Maths",
    initialTimeSlot: String = "8:00 PM – 8:45 PM",
    initialDuration: Double = 1.0,
    isEditing: Boolean = false,
    onSave: (title: String, subject: String, timeSlot: String, duration: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf(initialTitle) }
    var subject by remember { mutableStateOf(initialSubject) }
    var timeSlot by remember { mutableStateOf(initialTimeSlot) }
    var duration by remember { mutableDoubleStateOf(initialDuration) }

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
                    text = if (isEditing) "Edit Task • Day $dayNumber" else "Add Task • Day $dayNumber",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task / Chapter Focus") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("task_title_input")
                )

                OutlinedTextField(
                    value = timeSlot,
                    onValueChange = { timeSlot = it },
                    label = { Text("Time Slot") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("task_time_input")
                )

                Text("Subject", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    subjects.forEach { s ->
                        FilterChip(
                            selected = subject == s,
                            onClick = { subject = s },
                            label = { Text(s) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Duration", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        String.format(Locale.US, "%.2f hrs", duration),
                        style = MaterialTheme.typography.labelMedium,
                        color = CyanBright
                    )
                }
                Slider(
                    value = duration.toFloat(),
                    onValueChange = { duration = ((it * 4).toInt() / 4.0).coerceIn(0.25, 4.0) },
                    valueRange = 0.25f..4.0f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (title.isNotBlank()) onSave(title, subject, timeSlot, duration)
                        },
                        enabled = title.isNotBlank(),
                        modifier = Modifier.testTag("save_task_button")
                    ) {
                        Text(if (isEditing) "Save" else "Add Task")
                    }
                }
            }
        }
    }
}
