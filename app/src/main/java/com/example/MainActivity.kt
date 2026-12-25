package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Functions
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.ui.NavTab
import com.example.ui.StudyUiState
import com.example.ui.StudyViewModel
import com.example.ui.components.CelebrationOverlay
import com.example.ui.components.FocusTimerSheet
import com.example.ui.components.FortyFourDaysLogo
import com.example.ui.components.InteractiveTourOverlay
import com.example.ui.components.QuickStartGuideModal
import com.example.ui.components.TitlesShowcaseSheet
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.ForecastScreen
import com.example.ui.screens.FormulasScreen
import com.example.ui.screens.ProfileImportScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.theme.AmberBright
import com.example.ui.theme.CyanBright
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.FortyFourDaysTheme
import com.example.ui.theme.SpaceGroteskFontFamily

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Required App Check wiring with launch intent BEFORE UI, ViewModels, or Firebase calls
        configureAppCheck(this, intent)

        // STEP 2: Edge-to-edge Compose UI
        enableEdgeToEdge()
        setContent {
            val vm: StudyViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()

            FortyFourDaysTheme(darkTheme = state.plan.userProgress.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (state.isLoading) {
                        LoadingSplashScreen(daysLeft = state.logoDaysLeft)
                    } else {
                        FortyFourDaysAppShell(state = state, vm = vm)
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingSplashScreen(daysLeft: Int) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FortyFourDaysLogo(size = 84.dp, daysLeft = daysLeft)
            Text(
                text = "44Days",
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            CircularProgressIndicator(
                color = EmeraldBright,
                strokeWidth = 2.5.dp,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

private fun NavTab.selectedIcon(): ImageVector = when (this) {
    NavTab.TODAY -> Icons.Filled.Today
    NavTab.SCHEDULE -> Icons.Filled.CalendarMonth
    NavTab.FORMULAS -> Icons.Filled.Functions
    NavTab.FORECAST -> Icons.Filled.Insights
    NavTab.EXAMS -> Icons.Filled.EventNote
    NavTab.PROFILE -> Icons.Filled.Person
}

private fun NavTab.unselectedIcon(): ImageVector = when (this) {
    NavTab.TODAY -> Icons.Outlined.Today
    NavTab.SCHEDULE -> Icons.Outlined.CalendarMonth
    NavTab.FORMULAS -> Icons.Outlined.Functions
    NavTab.FORECAST -> Icons.Outlined.Insights
    NavTab.EXAMS -> Icons.Outlined.EventNote
    NavTab.PROFILE -> Icons.Outlined.Person
}

@Composable
private fun FortyFourDaysAppShell(
    state: StudyUiState,
    vm: StudyViewModel
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackMessage) {
        val msg = state.snackMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            vm.dismissSnack()
        }
    }

    // Back gesture from any secondary tab returns to Today
    BackHandler(enabled = state.selectedTab != NavTab.TODAY) {
        vm.selectTab(NavTab.TODAY)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.navigationBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                AppTopHeader(
                    daysLeft = state.logoDaysLeft,
                    level = state.gamification.level,
                    isDarkMode = state.plan.userProgress.isDarkMode,
                    onOpenTimer = {
                        vm.openTimer(
                            taskTitle = "Focus Study Session",
                            subject = "Maths",
                            taskKey = null,
                            durationMinutes = 50,
                            presetLabel = "50/10 Pomodoro"
                        )
                    },
                    onOpenTitles = { vm.setTitlesSheetOpen(true) },
                    onOpenGuide = vm::openGuide,
                    onToggleTheme = { vm.toggleDarkMode() }
                )
            },
            bottomBar = {
                if (!isWide) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NavTab.entries.forEach { tab ->
                                    val selected = state.selectedTab == tab
                                    val tint = if (selected) EmeraldBright else MaterialTheme.colorScheme.onSurfaceVariant
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(54.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .clickable { vm.selectTab(tab) }
                                            .testTag("nav_${tab.route}"),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (selected) EmeraldBright.copy(alpha = 0.16f) else Color.Transparent)
                                                .padding(horizontal = 10.dp, vertical = 3.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon() else tab.unselectedIcon(),
                                                contentDescription = tab.label,
                                                tint = tint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = tab.label,
                                            fontSize = 10.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            color = tint,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Clip
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        NavTab.entries.forEach { tab ->
                            val selected = state.selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { vm.selectTab(tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon() else tab.unselectedIcon(),
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    AnimatedContent(
                        targetState = state.selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_switch",
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                    ) { tab ->
                        when (tab) {
                            NavTab.TODAY -> TodayScreen(
                                state = state,
                                onSetActiveDay = vm::setActiveDay,
                                onSetTaskStatus = vm::setTaskStatus,
                                onToggleCatchUpDone = vm::toggleCatchUpDone,
                                onSwapTuition = vm::swapTuitionSlot,
                                onRunCatchUp = vm::runAutoCatchUp,
                                onPullTomorrowForward = vm::pullTomorrowTaskForward,
                                onDismissPullForward = vm::dismissPullForwardOffer,
                                onOpenTimer = vm::openTimer,
                                onAddOrUpdateCustomTask = vm::addOrUpdateCustomTask,
                                onDeleteCustomTask = vm::deleteCustomTask,
                                onOpenTitles = { vm.setTitlesSheetOpen(true) },
                                onOpenForecast = { vm.selectTab(NavTab.FORECAST) }
                            )
                            NavTab.SCHEDULE -> ScheduleScreen(
                                state = state,
                                onJumpToDay = { day ->
                                    vm.setActiveDay(day)
                                    vm.selectTab(NavTab.TODAY)
                                },
                                onToggleDayQuick = vm::toggleDayCompletedQuick,
                                onSetTaskStatus = vm::setTaskStatus,
                                onRunAutoCatchUp = vm::runAutoCatchUp,
                                onUpdateDayFocus = vm::updateDayFocus
                            )
                            NavTab.FORMULAS -> FormulasScreen(state = state)
                            NavTab.FORECAST -> ForecastScreen(state = state)
                            NavTab.EXAMS -> ExamsScreen(
                                state = state,
                                onUpdateExamGoal = vm::updateExamGoal,
                                onAddExam = vm::addBoardExam
                            )
                            NavTab.PROFILE -> ProfileImportScreen(
                                state = state,
                                onOpenTitles = { vm.setTitlesSheetOpen(true) },
                                onToggleDarkMode = vm::toggleDarkMode,
                                onToggleEveningReminders = vm::toggleEveningReminders,
                                onImportPdfUri = vm::importPdfFromUri,
                                onImportJsonUri = vm::importJsonFromUri,
                                onExportJsonUri = vm::writeBackupToUri,
                                onImportRawText = vm::importRawJsonOrText,
                                onExportJsonString = vm::exportJsonBackup,
                                onClearAiStatus = vm::clearAiStatus,
                                onResetPlan = vm::resetToDefaultPlan,
                                onNotify = vm::showSnack
                            )
                        }
                    }

                    // Celebratory Confetti & Unlock Banner Overlay
                    CelebrationOverlay(
                        banner = state.celebration,
                        onDismiss = vm::dismissCelebration
                    )

                    // Interactive 30-Second Step-by-Step Tour Overlay
                    state.tourStepIndex?.let { stepIdx ->
                        InteractiveTourOverlay(
                            stepIndex = stepIdx,
                            onPrev = vm::prevTourStep,
                            onNext = vm::nextTourStep,
                            onSkip = vm::endTour,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }
            }
        }

        if (state.timerState.isOpen) {
            FocusTimerSheet(
                timer = state.timerState,
                onSelectPreset = vm::selectTimerPreset,
                onToggleRunning = vm::toggleTimerRunning,
                onReset = vm::resetTimer,
                onFinishAndLog = vm::finishAndLogTimerNow,
                onDismiss = vm::closeTimer
            )
        }

        if (state.showTitlesSheet) {
            TitlesShowcaseSheet(
                gamification = state.gamification,
                onEquipTitle = vm::equipTitle,
                onDismiss = { vm.setTitlesSheetOpen(false) }
            )
        }

        if (state.showGuideModal) {
            QuickStartGuideModal(
                onStartTour = vm::startTour,
                onDismiss = vm::closeGuide
            )
        }
    }
}

@Composable
private fun AppTopHeader(
    daysLeft: Int,
    level: Int,
    isDarkMode: Boolean,
    onOpenTimer: () -> Unit,
    onOpenTitles: () -> Unit,
    onOpenGuide: () -> Unit,
    onToggleTheme: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FortyFourDaysLogo(size = 40.dp, daysLeft = daysLeft)
                Column {
                    Text(
                        text = "44Days",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = if (daysLeft == 0) "Exam Day! • LV.$level" else "$daysLeft Days Left • LV.$level",
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            daysLeft == 0 -> AmberBright
                            daysLeft > 15 -> EmeraldBright
                            daysLeft >= 7 -> AmberBright
                            else -> com.example.ui.theme.RoseBright
                        }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenTimer,
                    modifier = Modifier.testTag("header_timer_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = "Open focus timer",
                        tint = CyanBright
                    )
                }
                IconButton(
                    onClick = onOpenTitles,
                    modifier = Modifier.testTag("header_titles_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Open trophies and titles",
                        tint = AmberBright
                    )
                }
                IconButton(
                    onClick = onOpenGuide,
                    modifier = Modifier.testTag("header_help_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.HelpOutline,
                        contentDescription = "How to use 44Days guide",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("header_theme_toggle")
                ) {
                    Icon(
                        imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Toggle dark and light theme",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
