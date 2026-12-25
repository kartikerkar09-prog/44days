package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.LiveExamCountdownSnapshot
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoseBright
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.util.PacingEngine
import java.util.Locale

/**
 * Large, unmistakable, high-contrast rounded-square Checkbox Button (48dp touch target).
 * Works anytime (even before a scheduled time slot begins or without starting the timer).
 */
@Composable
fun TaskCheckButton(
    checked: Boolean,
    isMissed: Boolean = false,
    onToggle: () -> Unit,
    contentDesc: String,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = when {
            checked -> EmeraldBright
            isMissed -> RoseBright.copy(alpha = 0.14f)
            else -> MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.55f)
        },
        animationSpec = tween(180),
        label = "chk_bg"
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            checked -> EmeraldBright
            isMissed -> RoseBright
            else -> CyanBright.copy(alpha = 0.85f)
        },
        animationSpec = tween(180),
        label = "chk_border"
    )

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onToggle)
            .testTag(testTag)
            .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(bgColor)
                .border(width = 2.dp, color = borderColor, shape = RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (checked) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color(0xFF042F2E),
                    modifier = Modifier.size(20.dp)
                )
            } else if (isMissed) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = null,
                    tint = RoseBright,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Live Multi-Stage Board Exam Countdown Widget (Days : Hrs : Mins : Secs) in IST.
 * Displays primary digital flip/card counters for the upcoming board exam (English Language I
 * on Feb 8, 2027 at 9:00 AM IST, auto-advancing to the next exam once passed), plus a secondary
 * Portion Deadline badge counting down to Feb 6, 2027.
 */
@Composable
fun LiveExamCountdownWidget(
    countdown: LiveExamCountdownSnapshot,
    modifier: Modifier = Modifier
) {
    val accent = when {
        countdown.allExamsComplete -> EmeraldBright
        countdown.days > 15 -> EmeraldBright
        countdown.days >= 7 -> AmberBright
        else -> RoseBright
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.14f),
                        Color(0xFF0E172A),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .border(1.2.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(22.dp))
            .padding(16.dp)
            .testTag("live_exam_countdown_widget")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Timer,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when {
                                countdown.allExamsComplete -> "BOARD EXAMS COMPLETE"
                                countdown.isSubsequentExam -> "NEXT UP • AUTO-ADVANCED"
                                else -> "FIRST BOARD EXAM COUNTDOWN"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                    Text(
                        text = countdown.subject,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFFF8FAFC)
                    )
                    Text(
                        text = "${PacingEngine.formatFullPrettyDate(countdown.dateIso)}, 2027 • ${countdown.reportingTime}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8)
                    )
                }

                // Secondary Portion Deadline Badge (Feb 6)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CyanBright.copy(alpha = 0.16f),
                    modifier = Modifier.border(1.dp, CyanBright.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            Icon(Icons.Filled.Flag, contentDescription = null, tint = CyanBright, modifier = Modifier.size(11.dp))
                            Text(
                                text = PacingEngine.formatPrettyDate(countdown.portionDeadlineIso),
                                style = MaterialTheme.typography.labelSmall,
                                color = CyanBright
                            )
                        }
                        Text(
                            text = "${countdown.portionDaysLeft}d to finish",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            }

            // Sleek Digital Flip Cards: Days : Hrs : Mins : Secs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CountdownFlipUnit(String.format(Locale.US, "%02d", countdown.days), "DAYS", accent, Modifier.weight(1f))
                Text(":", fontFamily = JetBrainsMonoFontFamily, fontSize = 22.sp, color = accent.copy(alpha = 0.65f))
                CountdownFlipUnit(String.format(Locale.US, "%02d", countdown.hours), "HRS", accent, Modifier.weight(1f))
                Text(":", fontFamily = JetBrainsMonoFontFamily, fontSize = 22.sp, color = accent.copy(alpha = 0.65f))
                CountdownFlipUnit(String.format(Locale.US, "%02d", countdown.minutes), "MINS", accent, Modifier.weight(1f))
                Text(":", fontFamily = JetBrainsMonoFontFamily, fontSize = 22.sp, color = accent.copy(alpha = 0.65f))
                CountdownFlipUnit(String.format(Locale.US, "%02d", countdown.seconds), "SECS", CyanBright, Modifier.weight(1f))
            }

            if (countdown.isSubsequentExam && !countdown.allExamsComplete) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberBright.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${countdown.gapDaysBefore} gap-day revision day${if (countdown.gapDaysBefore == 1) "" else "s"} before ${countdown.subject}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberBright,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CountdownFlipUnit(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF0A1020))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = Color(0xFFF8FAFC)
        )
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 9.sp,
            letterSpacing = 0.8.sp,
            color = accent
        )
    }
}

/**
 * Built-In "How to Use 44Days" Quick-Start Guide Modal opened by tapping the `?` icon in the header.
 */
@Composable
fun QuickStartGuideModal(
    onStartTour: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "QUICK-START GUIDE",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldBright
                        )
                        Text(
                            text = "How to Use 44Days",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close guide")
                    }
                }

                GuideFeatureRow(
                    icon = Icons.Filled.CheckBox,
                    accent = EmeraldBright,
                    title = "Checking Off Tasks Early",
                    body = "Tap the big checkbox on the left of any block anytime (no timer required!). Finishing ahead of schedule awards +15 XP Speed Focus bonus."
                )
                GuideFeatureRow(
                    icon = Icons.Filled.SwapHoriz,
                    accent = CyanBright,
                    title = "Swapping Tuition Slots",
                    body = "Tap the Standard, Early, or Late chip in Tuition Slot Swapper on Today's timeline to keep all 6.5 daily study hours intact."
                )
                GuideFeatureRow(
                    icon = Icons.Filled.AutoFixHigh,
                    accent = RoseBright,
                    title = "Catching Up on Missed Work",
                    body = "Mark any unfinished item as Missed (× icon) and tap Schedule Catch-Up to auto-fill upcoming 9:00 PM recall & Sunday buffers."
                )
                GuideFeatureRow(
                    icon = Icons.Filled.UploadFile,
                    accent = CyanBright,
                    title = "Importing & Backing Up",
                    body = "Open the Profile tab (bottom right) to upload your PDF/JSON timetable via Gemini or export a safe JSON backup anytime."
                )
                GuideFeatureRow(
                    icon = Icons.Filled.Functions,
                    accent = AmberBright,
                    title = "Maths Formula Vault",
                    body = "Open the Formulas tab for clean stacked GBSHSE formulas grouped by today's 7:00 AM topic, with Blur mode for closed-book warm-ups."
                )
                GuideFeatureRow(
                    icon = Icons.Filled.EmojiEvents,
                    accent = AmberBright,
                    title = "Earning Titles & XP",
                    body = "Complete blocks, log timer hours, and maintain streaks to unlock prestige titles all the way up to \"Board Exam Monarch\"."
                )

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onStartTour,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldBright,
                        contentColor = Color(0xFF042F2E)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("start_interactive_tour_button")
                ) {
                    Icon(Icons.Filled.Explore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Take a 30-Second Interactive Tour")
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Got it, back to studying")
                }
            }
        }
    }
}

@Composable
private fun GuideFeatureRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.16f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

data class TourStepInfo(
    val title: String,
    val tip: String,
    val tabLabel: String
)

private val TourSteps = listOf(
    TourStepInfo(
        title = "Today Dashboard & Big Checkboxes",
        tip = "Check off any study block early using the large checkbox on the left for +15 XP Speed Focus bonus, swap tuition hours, or pull tomorrow's tasks forward.",
        tabLabel = "1/6 • Today"
    ),
    TourStepInfo(
        title = "44-Day Rotation Schedule",
        tip = "Browse all 44 days, filter Weekly Checkpoints or Missed blocks, tick off full days quickly, and auto-schedule Catch-Up into buffer slots.",
        tabLabel = "2/6 • Schedule"
    ),
    TourStepInfo(
        title = "Maths Formula Vault & Warm-Up",
        tip = "Review clean stacked GBSHSE Class 12 Commerce Maths formulas auto-matched to today's 7:00 AM topic. Toggle Blur Formulas for closed-book practice.",
        tabLabel = "3/6 • Formulas"
    ),
    TourStepInfo(
        title = "Live Pacing & Forecast",
        tip = "Track whether you are Ahead, On Track, or Behind, check your projected finish date vs Feb 6, and monitor Subject Mastery bars.",
        tabLabel = "4/6 • Forecast"
    ),
    TourStepInfo(
        title = "Board Exams & Gap-Day Planner",
        tip = "Watch the live IST countdown auto-advance from English (Feb 8) through Co-operation (Feb 25) and customize each gap-day goal.",
        tabLabel = "5/6 • Exams"
    ),
    TourStepInfo(
        title = "Profile, AI Import & Backups",
        tip = "View XP & equip unlockable Titles, upload PDF timetables via Gemini, paste text/JSON, or export your backup so progress never resets.",
        tabLabel = "6/6 • Profile"
    )
)

@Composable
fun InteractiveTourOverlay(
    stepIndex: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val safeIdx = stepIndex.coerceIn(0, TourSteps.lastIndex)
    val step = TourSteps[safeIdx]
    val progress = (safeIdx + 1).toFloat() / TourSteps.size.toFloat()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        tonalElevation = 10.dp,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(EmeraldBright, CyanBright)),
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("interactive_tour_banner")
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
                Text(
                    text = "TOUR • ${step.tabLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EmeraldBright
                )
                TextButton(onClick = onSkip) {
                    Text("Skip", style = MaterialTheme.typography.labelLarge)
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = EmeraldBright,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
            )

            Text(step.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
            Text(step.tip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPrev,
                    enabled = safeIdx > 0
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Back")
                }

                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldBright,
                        contentColor = Color(0xFF042F2E)
                    ),
                    modifier = Modifier.testTag("tour_next_button")
                ) {
                    Text(if (safeIdx == TourSteps.lastIndex) "Finish" else "Next")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = if (safeIdx == TourSteps.lastIndex) Icons.Filled.PlayArrow else Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
