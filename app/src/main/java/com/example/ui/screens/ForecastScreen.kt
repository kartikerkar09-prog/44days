package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.PacingTier
import com.example.data.SubjectMastery
import com.example.ui.StudyUiState
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseBright
import com.example.ui.theme.subjectColor
import com.example.util.PacingEngine
import java.util.Locale

@Composable
fun ForecastScreen(
    state: StudyUiState,
    modifier: Modifier = Modifier
) {
    val pacing = state.pacing
    val activeDay = PacingEngine.activeDayNumber(state.plan)
    val totalDays = state.plan.schedule44Days.size.coerceAtLeast(1)

    val badgeColor = when (pacing.tier) {
        PacingTier.AHEAD -> EmeraldBright
        PacingTier.ON_TRACK -> CyanBright
        PacingTier.BEHIND -> RoseBright
    }
    val badgeIcon = when (pacing.tier) {
        PacingTier.AHEAD -> Icons.Filled.TrendingUp
        PacingTier.ON_TRACK -> Icons.Filled.CheckCircle
        PacingTier.BEHIND -> Icons.Filled.TrendingDown
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "LIVE TELEMETRY",
                    style = MaterialTheme.typography.labelMedium,
                    color = CyanBright
                )
                Text(
                    text = "Pacing & Syllabus Forecast",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // 1. Prominent Pacing Status Badge Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(badgeColor.copy(alpha = 0.2f), MaterialTheme.colorScheme.surface)
                        )
                    )
                    .border(1.5.dp, badgeColor.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(badgeColor.copy(alpha = 0.2f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(badgeIcon, contentDescription = null, tint = badgeColor, modifier = Modifier.size(28.dp))
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = pacing.badgeTitle.uppercase(Locale.US),
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeColor
                        )
                        Text(
                            text = pacing.badgeDetail,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${pacing.completedTasksTotal} of ${pacing.totalTasksAllDays} blocks done (${pacing.overallProgressPercent}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 2. Completion Predictor Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Completion Predictor",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Icon(Icons.Filled.Event, contentDescription = null, tint = CyanBright)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ForecastStatBox(
                            label = "Projected Finish",
                            value = PacingEngine.formatPrettyDate(pacing.projectedFinishDate),
                            accent = if (pacing.daysPastDeadline > 0) RoseBright else EmeraldBright,
                            modifier = Modifier.weight(1f)
                        )
                        ForecastStatBox(
                            label = "Target Deadline",
                            value = PacingEngine.formatPrettyDate(pacing.targetDeadline),
                            accent = CyanBright,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ForecastStatBox(
                            label = "Daily Velocity",
                            value = String.format(Locale.US, "%.1f tasks/d", pacing.rollingDailyCompletionRate),
                            accent = AmberBright,
                            modifier = Modifier.weight(1f)
                        )
                        ForecastStatBox(
                            label = "Hours Logged",
                            value = String.format(Locale.US, "%.1f hrs", pacing.totalLoggedHours),
                            accent = EmeraldBright,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ForecastStatBox(
                            label = "Consistency",
                            value = "${pacing.consistencyPercent}%",
                            accent = CyanBright,
                            modifier = Modifier.weight(1f)
                        )
                        ForecastStatBox(
                            label = "Current Streak",
                            value = "${state.gamification.currentStreak}d",
                            accent = AmberBright,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Dynamic Warning / Recovery prescription
                    if (pacing.daysPastDeadline > 0 || pacing.extraMinutesPerDayNeeded > 0) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RoseBright.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, RoseBright.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = RoseBright)
                                Column {
                                    Text(
                                        text = if (pacing.daysPastDeadline > 0) {
                                            "Warning: Slipping +${pacing.daysPastDeadline} day${if (pacing.daysPastDeadline == 1) "" else "s"} past target"
                                        } else {
                                            "Pace tightening near deadline"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = RoseBright
                                    )
                                    Text(
                                        text = "Add ~${pacing.extraMinutesPerDayNeeded.coerceAtLeast(15)} extra min/day to finish cleanly by ${PacingEngine.formatPrettyDate(pacing.targetDeadline)}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldBright.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, EmeraldBright.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, tint = EmeraldBright)
                                Text(
                                    text = "On pace to complete the full syllabus on or before ${PacingEngine.formatPrettyDate(pacing.targetDeadline)}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Visual Pace Trajectory Chart (Canvas)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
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
                        Text("Syllabus Pace Curve", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LegendDot("Planned", CyanBright)
                            LegendDot("Actual", EmeraldBright)
                        }
                    }

                    PaceTrajectoryChart(
                        activeDay = activeDay,
                        totalDays = totalDays,
                        actualPercent = pacing.overallProgressPercent / 100f,
                        expectedPercent = (pacing.expectedTasksToDate.toFloat() / pacing.totalTasksAllDays.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                        modifier = Modifier.fillMaxWidth().height(140.dp)
                    )
                }
            }
        }

        // 4. Subject Mastery Bars
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Icon(Icons.Filled.Speed, contentDescription = null, tint = AmberBright, modifier = Modifier.size(18.dp))
                Text(
                    text = "SUBJECT MASTERY BARS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(state.subjectMastery, key = { it.subject }) { mastery ->
            SubjectMasteryCard(mastery = mastery)
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ForecastStatBox(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, fontFamily = JetBrainsMonoFontFamily, style = MaterialTheme.typography.titleMedium, color = accent)
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PaceTrajectoryChart(
    activeDay: Int,
    totalDays: Int,
    actualPercent: Float,
    expectedPercent: Float,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val pad = 12.dp.toPx()
        val chartW = w - pad * 2
        val chartH = h - pad * 2

        // Horizontal subtle guide lines
        for (i in 0..2) {
            val y = pad + (chartH / 2f) * i
            drawLine(
                color = gridColor,
                start = Offset(pad, y),
                end = Offset(w - pad, y),
                strokeWidth = 1.dp.toPx()
            )
        }

        // Planned linear diagonal (dashed cyan)
        drawLine(
            color = CyanBright.copy(alpha = 0.7f),
            start = Offset(pad, h - pad),
            end = Offset(w - pad, pad),
            strokeWidth = 2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
        )

        val dayFrac = (activeDay.toFloat() / totalDays.toFloat()).coerceIn(0.05f, 1f)
        val currX = pad + chartW * dayFrac
        val currY = h - pad - (chartH * actualPercent.coerceIn(0f, 1f))
        val expY = h - pad - (chartH * expectedPercent.coerceIn(0f, 1f))

        // Actual progress area fill
        val areaPath = Path().apply {
            moveTo(pad, h - pad)
            lineTo(currX, currY)
            lineTo(currX, h - pad)
            close()
        }
        drawPath(
            path = areaPath,
            brush = Brush.verticalGradient(listOf(EmeraldBright.copy(alpha = 0.28f), Color.Transparent))
        )

        // Actual line
        drawLine(
            color = EmeraldBright,
            start = Offset(pad, h - pad),
            end = Offset(currX, currY),
            strokeWidth = 3.5.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Expected point marker
        drawCircle(
            color = CyanBright,
            radius = 5.dp.toPx(),
            center = Offset(currX, expY),
            style = Stroke(width = 2.dp.toPx())
        )
        // Actual point glow + core
        drawCircle(
            color = EmeraldBright.copy(alpha = 0.3f),
            radius = 11.dp.toPx(),
            center = Offset(currX, currY)
        )
        drawCircle(
            color = EmeraldBright,
            radius = 5.5.dp.toPx(),
            center = Offset(currX, currY)
        )
    }
}

@Composable
private fun SubjectMasteryCard(mastery: SubjectMastery) {
    val accent = subjectColor(mastery.subject)
    val chProgress = if (mastery.totalChapters == 0) 0f else (mastery.completedChapters.toFloat() / mastery.totalChapters.toFloat()).coerceIn(0f, 1f)
    val pct = (chProgress * 100).toInt()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.size(10.dp).background(accent, CircleShape))
                    Text(mastery.subject, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                }
                Text(
                    text = "$pct%",
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }

            LinearProgressIndicator(
                progress = { chProgress },
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${mastery.completedChapters}/${mastery.totalChapters} chapters",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = String.format(Locale.US, "%.1f / %.0f hrs", mastery.loggedHours, mastery.targetHours),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${mastery.remainingDays}d left",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }
        }
    }
}
