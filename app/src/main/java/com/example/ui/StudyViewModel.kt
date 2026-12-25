package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiTimetableService
import com.example.data.ActiveTimerState
import com.example.data.AiImportUiState
import com.example.data.AppStateJson
import com.example.data.BoardExamItem
import com.example.data.CelebrationBanner
import com.example.data.CustomTask
import com.example.data.DefaultPlanData
import com.example.data.GamificationSnapshot
import com.example.data.JsonImportParseResult
import com.example.data.LiveExamCountdownSnapshot
import com.example.data.PacingSummary
import com.example.data.StudyPlanData
import com.example.data.StudyStorage
import com.example.data.SubjectMastery
import com.example.data.TaskStatus
import com.example.data.TitlesCatalog
import com.example.data.TuitionSlotMode
import com.example.util.PacingEngine
import com.example.util.StudyReminderHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.UUID

private const val TAG = "StudyViewModel"

enum class NavTab(val route: String, val label: String) {
    TODAY("today", "Today"),
    SCHEDULE("schedule", "Schedule"),
    FORMULAS("formulas", "Formulas"),
    FORECAST("forecast", "Forecast"),
    EXAMS("exams", "Exams"),
    PROFILE("profile", "Profile")
}

data class StudyUiState(
    val isLoading: Boolean = true,
    val selectedTab: NavTab = NavTab.TODAY,
    val plan: StudyPlanData = DefaultPlanData.createDefaultPlan(),
    val pacing: PacingSummary = PacingEngine.computePacing(DefaultPlanData.createDefaultPlan()),
    val subjectMastery: List<SubjectMastery> = PacingEngine.computeSubjectMastery(DefaultPlanData.createDefaultPlan()),
    val gamification: GamificationSnapshot = PacingEngine.evaluateGamification(
        DefaultPlanData.createDefaultPlan(),
        PacingEngine.computePacing(DefaultPlanData.createDefaultPlan()),
        PacingEngine.computeSubjectMastery(DefaultPlanData.createDefaultPlan())
    ),
    val timerState: ActiveTimerState = ActiveTimerState(),
    val aiImportState: AiImportUiState = AiImportUiState.Idle,
    val celebration: CelebrationBanner? = null,
    val showTitlesSheet: Boolean = false,
    val showGuideModal: Boolean = false,
    val tourStepIndex: Int? = null,
    val showPullForwardOffer: Boolean = false,
    val pullForwardPreview: String? = null,
    val liveCountdown: LiveExamCountdownSnapshot = PacingEngine.computeLiveExamCountdown(DefaultPlanData.createDefaultPlan()),
    val logoDaysLeft: Int = PacingEngine.logoDaysLeft(DefaultPlanData.createDefaultPlan()),
    val isPreStart: Boolean = PacingEngine.isPreStart(DefaultPlanData.createDefaultPlan()),
    val daysUntilStart: Int = PacingEngine.timeUntilStart(DefaultPlanData.createDefaultPlan()).first,
    val hoursUntilStart: Long = PacingEngine.timeUntilStart(DefaultPlanData.createDefaultPlan()).second,
    val minutesUntilStart: Long = PacingEngine.timeUntilStart(DefaultPlanData.createDefaultPlan()).third,
    val calendarDayNumber: Int = PacingEngine.calendarDayNumber(DefaultPlanData.createDefaultPlan()),
    val yesterdayDayNumber: Int? = PacingEngine.yesterdayDayNumber(DefaultPlanData.createDefaultPlan()),
    val todayIso: String = PacingEngine.resolveTodayIso(),
    val snackMessage: String? = null
)

class StudyViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = StudyStorage(application.applicationContext)
    private val geminiService = GeminiTimetableService()

    private val _uiState = MutableStateFlow(StudyUiState())
    val uiState: StateFlow<StudyUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var countdownJob: Job? = null
    private var celebrationSeq = 1L

    init {
        viewModelScope.launch {
            val loaded = storage.load()
            val now = System.currentTimeMillis()
            val calDay = PacingEngine.calendarDayNumber(loaded, now)
            val syncedDay = if (calDay == 0) 1 else calDay
            val syncedPlan = if (loaded.appMetadata.activeDayNumber != syncedDay) {
                loaded.copy(appMetadata = loaded.appMetadata.copy(activeDayNumber = syncedDay))
            } else loaded
            applyPlan(syncedPlan, checkCelebrations = false, persist = false)
            _uiState.update { it.copy(isLoading = false) }
            maybeTriggerEveningReminder(syncedPlan)
            startLiveCountdownTicker()
        }
    }

    private fun startLiveCountdownTicker() {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            while (true) {
                val now = System.currentTimeMillis()
                val plan = _uiState.value.plan
                val (dLeft, hLeft, mLeft) = PacingEngine.timeUntilStart(plan, now)
                _uiState.update {
                    it.copy(
                        liveCountdown = PacingEngine.computeLiveExamCountdown(plan, now),
                        logoDaysLeft = PacingEngine.logoDaysLeft(plan, now),
                        isPreStart = PacingEngine.isPreStart(plan, now),
                        daysUntilStart = dLeft,
                        hoursUntilStart = hLeft,
                        minutesUntilStart = mLeft,
                        calendarDayNumber = PacingEngine.calendarDayNumber(plan, now),
                        yesterdayDayNumber = PacingEngine.yesterdayDayNumber(plan, now),
                        todayIso = PacingEngine.resolveTodayIso(now)
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun maybeTriggerEveningReminder(plan: StudyPlanData) {
        if (!plan.userProgress.eveningRemindersEnabled) return
        if (PacingEngine.isPreStart(plan)) return // Never send unfinished alerts before Day 1 (Dec 26)
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val activeDay = PacingEngine.calendarDayNumber(plan).coerceAtLeast(1)
        val todayIso = PacingEngine.resolveTodayIso()
        val pending = PacingEngine.pendingCountForDay(plan, activeDay)
        if (hour >= 18 && pending > 0 && plan.userProgress.reminderSentForDate != todayIso) {
            val sent = StudyReminderHelper.sendUnfinishedTasksAlert(
                getApplication(),
                dayNumber = activeDay,
                pendingCount = pending
            )
            if (sent) {
                val updated = plan.copy(
                    userProgress = plan.userProgress.copy(reminderSentForDate = todayIso)
                )
                applyPlan(updated, checkCelebrations = false, persist = true)
            }
        }
    }

    private fun applyPlan(
        newPlan: StudyPlanData,
        checkCelebrations: Boolean = true,
        persist: Boolean = true
    ) {
        val now = System.currentTimeMillis()
        val oldTitles = _uiState.value.gamification.unlockedTitles.map { it.id }.toSet()
        val oldLevel = _uiState.value.plan.userProgress.lastCelebratedLevel

        // Always recalculate Streak & Consistency % from actual completed tasks (including 24h retroactive ticks)
        val stats = PacingEngine.recalculateStreakAndConsistency(newPlan, now)
        val syncedPlan = newPlan.copy(
            userProgress = newPlan.userProgress.copy(
                currentStreak = stats.currentStreak,
                bestStreak = stats.bestStreak,
                lastStudyDate = stats.lastStudyDate
            )
        )

        val pacing = PacingEngine.computePacing(syncedPlan, now)
        val mastery = PacingEngine.computeSubjectMastery(syncedPlan)
        val gamification = PacingEngine.evaluateGamification(syncedPlan, pacing, mastery)

        val newlyUnlocked = gamification.unlockedTitles.filter { it.id !in oldTitles }
        val newTitleIds = gamification.unlockedTitles.map { it.id }.toSet()
        val leveledUp = checkCelebrations && gamification.level > oldLevel

        var finalizedPlan = syncedPlan
        if (newTitleIds != syncedPlan.userProgress.unlockedTitleIds || (leveledUp && gamification.level != oldLevel)) {
            finalizedPlan = syncedPlan.copy(
                userProgress = syncedPlan.userProgress.copy(
                    unlockedTitleIds = newTitleIds,
                    lastCelebratedLevel = maxOf(oldLevel, gamification.level)
                )
            )
        }

        val banner = when {
            checkCelebrations && newlyUnlocked.isNotEmpty() -> {
                val t = newlyUnlocked.first()
                CelebrationBanner(
                    id = celebrationSeq++,
                    headline = "Title Unlocked: ${t.name}",
                    detail = t.requirement,
                    isLevelOrTitle = true
                )
            }
            leveledUp -> {
                CelebrationBanner(
                    id = celebrationSeq++,
                    headline = "Level ${gamification.level} Reached!",
                    detail = "Rank promoted to ${gamification.levelTitle}",
                    isLevelOrTitle = true
                )
            }
            else -> _uiState.value.celebration
        }

        val (dLeft, hLeft, mLeft) = PacingEngine.timeUntilStart(finalizedPlan, now)
        _uiState.update {
            it.copy(
                plan = finalizedPlan,
                pacing = pacing,
                subjectMastery = mastery,
                gamification = gamification,
                isPreStart = PacingEngine.isPreStart(finalizedPlan, now),
                daysUntilStart = dLeft,
                hoursUntilStart = hLeft,
                minutesUntilStart = mLeft,
                calendarDayNumber = PacingEngine.calendarDayNumber(finalizedPlan, now),
                yesterdayDayNumber = PacingEngine.yesterdayDayNumber(finalizedPlan, now),
                todayIso = PacingEngine.resolveTodayIso(now),
                celebration = banner
            )
        }

        if (persist) {
            viewModelScope.launch { storage.save(finalizedPlan) }
        }
    }

    fun selectTab(tab: NavTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleDarkMode() {
        val current = _uiState.value.plan
        val next = current.copy(
            userProgress = current.userProgress.copy(isDarkMode = !current.userProgress.isDarkMode)
        )
        applyPlan(next, checkCelebrations = false)
    }

    fun toggleEveningReminders(enabled: Boolean) {
        val current = _uiState.value.plan
        val next = current.copy(
            userProgress = current.userProgress.copy(eveningRemindersEnabled = enabled)
        )
        applyPlan(next, checkCelebrations = false)
        if (enabled) {
            val activeDay = PacingEngine.activeDayNumber(next)
            val pending = PacingEngine.pendingCountForDay(next, activeDay)
            if (pending > 0) {
                StudyReminderHelper.sendUnfinishedTasksAlert(getApplication(), activeDay, pending)
                showSnack("Evening reminders enabled. Test alert sent.")
            } else {
                showSnack("Evening reminders enabled.")
            }
        } else {
            showSnack("Evening reminders paused.")
        }
    }

    fun setActiveDay(dayNumber: Int) {
        val current = _uiState.value.plan
        val clamped = dayNumber.coerceIn(1, current.schedule44Days.size.coerceAtLeast(1))
        val next = current.copy(
            appMetadata = current.appMetadata.copy(activeDayNumber = clamped)
        )
        applyPlan(next, checkCelebrations = false)
    }

    fun setTaskStatus(
        day: Int,
        taskKey: String,
        isMaths: Boolean,
        subject: String,
        hours: Double,
        status: TaskStatus,
        timeSlot: String = ""
    ) {
        val current = _uiState.value.plan
        val oldStatus = current.userProgress.taskStatuses[taskKey] ?: TaskStatus.PENDING
        if (oldStatus == status) return

        val statuses = current.userProgress.taskStatuses.toMutableMap()
        statuses[taskKey] = status

        val loggedLater = current.userProgress.loggedLaterKeys.toMutableSet()
        val completedAt = current.userProgress.completedAtMillis.toMutableMap()
        var mathsCount = current.userProgress.completedMathsBlocks
        var bonusXp = current.userProgress.bonusXp
        var speedCount = current.userProgress.speedFocusBonusCount
        val hoursMap = current.userProgress.loggedHoursBySubject.toMutableMap()
        val now = System.currentTimeMillis()
        val dayDate = current.schedule44Days.firstOrNull { it.day == day }?.date ?: PacingEngine.resolveTodayIso(now)
        var awardedSpeedBonus = false
        var markedLoggedLater = false
        val isYesterdayGrace = PacingEngine.isWithin24HourGraceWindow(dayDate, now)

        if (status == TaskStatus.DONE) {
            if (isMaths) mathsCount++
            if (hours > 0.0 && subject.isNotBlank()) {
                hoursMap[subject] = (hoursMap[subject] ?: 0.0) + hours
            }
            completedAt[taskKey] = now

            val wasLateOrMissed = oldStatus == TaskStatus.MISSED || PacingEngine.isAfterScheduledWindow(timeSlot, dayDate, now)
            if (wasLateOrMissed) {
                loggedLater.add(taskKey)
                markedLoggedLater = true
            } else {
                loggedLater.remove(taskKey)
                if (PacingEngine.isCompletedAheadOfSchedule(timeSlot, dayDate, now)) {
                    bonusXp += 15
                    speedCount++
                    awardedSpeedBonus = true
                }
            }
        } else {
            loggedLater.remove(taskKey)
            completedAt.remove(taskKey)
            if (oldStatus == TaskStatus.DONE) {
                if (isMaths) mathsCount = (mathsCount - 1).coerceAtLeast(0)
                if (hours > 0.0 && subject.isNotBlank()) {
                    hoursMap[subject] = ((hoursMap[subject] ?: 0.0) - hours).coerceAtLeast(0.0)
                }
            }
        }

        val updated = current.copy(
            userProgress = current.userProgress.copy(
                taskStatuses = statuses,
                loggedLaterKeys = loggedLater,
                completedAtMillis = completedAt,
                completedMathsBlocks = mathsCount,
                bonusXp = bonusXp,
                speedFocusBonusCount = speedCount,
                loggedHoursBySubject = hoursMap
            )
        )
        applyPlan(updated, checkCelebrations = true)

        if (status == TaskStatus.DONE) {
            val xpLabel = if (isMaths) "+65 XP" else "+40 XP"
            if (markedLoggedLater) {
                val graceNote = if (isYesterdayGrace) " • Streak & consistency updated!" else ""
                showSnack("Logged Later • $xpLabel$graceNote")
            } else if (awardedSpeedBonus) {
                val tomorrowPreview = findNextTomorrowTaskPreview(updated, day)
                _uiState.update {
                    it.copy(
                        showPullForwardOffer = tomorrowPreview != null,
                        pullForwardPreview = tomorrowPreview
                    )
                }
                val bonusLabel = if (isMaths) "+80 XP" else "+55 XP"
                showSnack("Speed Focus! +15 XP early bonus ($bonusLabel total)")
            } else {
                val xpHint = if (isMaths) "+65 XP (Maths Bonus!)" else "+40 XP"
                showSnack("Completed • $xpHint")
            }
        } else if (status == TaskStatus.MISSED) {
            showSnack("Marked as Missed — tap checkbox anytime or 'Schedule Catch-Up'.")
        }
    }

    private fun findNextTomorrowTaskPreview(plan: StudyPlanData, currentDay: Int): String? {
        val tomorrow = plan.schedule44Days.firstOrNull { it.day == currentDay + 1 } ?: return null
        val mathsKey = "pf_${tomorrow.day}_maths"
        if (mathsKey !in plan.userProgress.pulledForwardKeys) {
            return "Day ${tomorrow.day} Maths: ${tomorrow.mathsFocus}"
        }
        val rotKey = "pf_${tomorrow.day}_rot"
        if (rotKey !in plan.userProgress.pulledForwardKeys) {
            return "Day ${tomorrow.day} ${tomorrow.rotatedSubject}: ${tomorrow.rotatedFocus}"
        }
        return null
    }

    fun pullTomorrowTaskForward() {
        val current = _uiState.value.plan
        val activeDay = PacingEngine.activeDayNumber(current)
        val tomorrow = current.schedule44Days.firstOrNull { it.day == activeDay + 1 }
        if (tomorrow == null) {
            showSnack("You're already on the final day!")
            dismissPullForwardOffer()
            return
        }

        val mathsKey = "pf_${tomorrow.day}_maths"
        val rotKey = "pf_${tomorrow.day}_rot"
        val (keyToAdd, title, subject, dur) = when {
            mathsKey !in current.userProgress.pulledForwardKeys ->
                listOf(mathsKey, "[Early] ${tomorrow.mathsFocus}", "Maths", "2.0")
            rotKey !in current.userProgress.pulledForwardKeys ->
                listOf(rotKey, "[Early] ${tomorrow.rotatedFocus}", tomorrow.rotatedSubject, "2.0")
            else -> {
                showSnack("All Day ${tomorrow.day} tasks already pulled forward!")
                dismissPullForwardOffer()
                return
            }
        }

        val newCustom = CustomTask(
            id = "pf_${UUID.randomUUID().toString().take(6)}",
            day = activeDay,
            timeSlot = "Bonus Early Slot",
            title = title,
            subject = subject,
            durationHours = dur.toDouble()
        )
        val updated = current.copy(
            userProgress = current.userProgress.copy(
                customTasks = current.userProgress.customTasks + newCustom,
                pulledForwardKeys = current.userProgress.pulledForwardKeys + keyToAdd
            )
        )
        applyPlan(updated, checkCelebrations = false)
        dismissPullForwardOffer()
        showSnack("Pulled Day ${tomorrow.day} $subject forward into Today!")
    }

    fun dismissPullForwardOffer() {
        _uiState.update { it.copy(showPullForwardOffer = false, pullForwardPreview = null) }
    }

    /**
     * Quick rounded-square checkbox on Schedule tab day cards:
     * marks all study blocks for that day DONE (or toggles back to PENDING if already 100%).
     */
    fun toggleDayCompletedQuick(day: Int) {
        val current = _uiState.value.plan
        val blocks = PacingEngine.studyBlocks(current)
        val (_, total) = PacingEngine.countTasksForDay(current, day)
        val alreadyDone = PacingEngine.dailyCompletionPercent(current, day) == 100
        val targetStatus = if (alreadyDone) TaskStatus.PENDING else TaskStatus.DONE
        val dayObj = current.schedule44Days.firstOrNull { it.day == day } ?: return

        val statuses = current.userProgress.taskStatuses.toMutableMap()
        val loggedLater = current.userProgress.loggedLaterKeys.toMutableSet()
        val completedAt = current.userProgress.completedAtMillis.toMutableMap()
        val now = System.currentTimeMillis()
        var mathsDelta = 0
        val hoursMap = current.userProgress.loggedHoursBySubject.toMutableMap()
        var speedBonusDelta = 0
        var speedCountDelta = 0
        var lateLoggedCount = 0

        blocks.forEach { b ->
            val k = PacingEngine.taskKey(day, b.id)
            val prev = statuses[k] ?: TaskStatus.PENDING
            if (prev == targetStatus) return@forEach
            statuses[k] = targetStatus
            val subj = if (b.isMaths) "Maths" else dayObj.rotatedSubject
            if (targetStatus == TaskStatus.DONE) {
                if (b.isMaths) mathsDelta++
                if (b.durationHours > 0.0) hoursMap[subj] = (hoursMap[subj] ?: 0.0) + b.durationHours
                completedAt[k] = now
                if (prev == TaskStatus.MISSED || PacingEngine.isAfterScheduledWindow(b.timeSlot, dayObj.date, now)) {
                    loggedLater.add(k)
                    lateLoggedCount++
                } else {
                    loggedLater.remove(k)
                    if (PacingEngine.isCompletedAheadOfSchedule(b.timeSlot, dayObj.date, now)) {
                        speedBonusDelta += 15
                        speedCountDelta++
                    }
                }
            } else {
                loggedLater.remove(k)
                completedAt.remove(k)
                if (prev == TaskStatus.DONE) {
                    if (b.isMaths) mathsDelta--
                    if (b.durationHours > 0.0) hoursMap[subj] = ((hoursMap[subj] ?: 0.0) - b.durationHours).coerceAtLeast(0.0)
                }
            }
        }

        val updated = current.copy(
            userProgress = current.userProgress.copy(
                taskStatuses = statuses,
                loggedLaterKeys = loggedLater,
                completedAtMillis = completedAt,
                completedMathsBlocks = (current.userProgress.completedMathsBlocks + mathsDelta).coerceAtLeast(0),
                loggedHoursBySubject = hoursMap,
                bonusXp = current.userProgress.bonusXp + speedBonusDelta,
                speedFocusBonusCount = current.userProgress.speedFocusBonusCount + speedCountDelta
            )
        )
        applyPlan(updated, checkCelebrations = true)
        showSnack(
            if (targetStatus == TaskStatus.DONE) {
                val extra = when {
                    speedBonusDelta > 0 -> " • +$speedBonusDelta Speed XP!"
                    lateLoggedCount > 0 -> " • Logged Later & streak updated"
                    else -> ""
                }
                "Day $day cleared ($total/$total)$extra"
            } else {
                "Day $day reopened."
            }
        )
    }

    // ---- Quick-Start Guide & 30-Second Interactive Tour ----
    fun openGuide() {
        _uiState.update { it.copy(showGuideModal = true) }
    }

    fun closeGuide() {
        _uiState.update { it.copy(showGuideModal = false) }
    }

    fun startTour() {
        _uiState.update {
            it.copy(
                showGuideModal = false,
                tourStepIndex = 0,
                selectedTab = NavTab.TODAY
            )
        }
    }

    fun nextTourStep() {
        val cur = _uiState.value.tourStepIndex ?: return
        val next = cur + 1
        val tabs = NavTab.entries
        if (next >= tabs.size) {
            endTour()
            showSnack("Tour complete — let's crush Day ${PacingEngine.activeDayNumber(_uiState.value.plan)}!")
        } else {
            _uiState.update { it.copy(tourStepIndex = next, selectedTab = tabs[next]) }
        }
    }

    fun prevTourStep() {
        val cur = _uiState.value.tourStepIndex ?: return
        val prev = (cur - 1).coerceAtLeast(0)
        _uiState.update { it.copy(tourStepIndex = prev, selectedTab = NavTab.entries[prev]) }
    }

    fun endTour() {
        _uiState.update { it.copy(tourStepIndex = null) }
    }

    fun toggleCatchUpDone(day: Int, catchUpId: String) {
        val current = _uiState.value.plan
        var newlyCompleted = false
        val updatedSchedule = current.schedule44Days.map { d ->
            if (d.day != day) d
            else d.copy(
                catchUpTasks = d.catchUpTasks.map { cu ->
                    if (cu.id != catchUpId) cu
                    else {
                        val nextDone = !cu.isDone
                        if (nextDone) newlyCompleted = true
                        cu.copy(isDone = nextDone)
                    }
                }
            )
        }
        val clearedCount = current.userProgress.clearedBacklogCount + if (newlyCompleted) 1 else 0
        val bonus = current.userProgress.bonusXp + if (newlyCompleted) 55 else 0
        applyPlan(
            current.copy(
                schedule44Days = updatedSchedule,
                userProgress = current.userProgress.copy(
                    clearedBacklogCount = clearedCount,
                    bonusXp = bonus
                )
            ),
            checkCelebrations = true
        )
        if (newlyCompleted) showSnack("Catch-up cleared! +55 XP")
    }

    fun runAutoCatchUp() {
        val current = _uiState.value.plan
        val (updated, count) = PacingEngine.scheduleCatchUp(current)
        if (count == 0) {
            showSnack("No unassigned missed tasks found — you're clear!")
        } else {
            applyPlan(updated, checkCelebrations = true)
            showSnack("Scheduled $count missed task${if (count == 1) "" else "s"} into Recall & Sunday buffers.")
        }
    }

    fun swapTuitionSlot(mode: TuitionSlotMode) {
        val current = _uiState.value.plan
        val customBlocks = current.dailyRoutine.filter { it.isCustom }
        val newRoutine = DefaultPlanData.baseRoutine(mode) + customBlocks
        val updated = current.copy(
            dailyRoutine = newRoutine,
            userProgress = current.userProgress.copy(tuitionMode = mode)
        )
        applyPlan(updated, checkCelebrations = false)
        showSnack("Swapped to ${mode.label} tuition (${mode.tuitionWindow}) • 6.5h preserved")
    }

    fun addOrUpdateCustomTask(
        existingId: String?,
        day: Int,
        timeSlot: String,
        title: String,
        subject: String,
        durationHours: Double
    ) {
        val current = _uiState.value.plan
        val list = current.userProgress.customTasks.toMutableList()
        if (existingId != null) {
            val idx = list.indexOfFirst { it.id == existingId }
            if (idx >= 0) {
                list[idx] = CustomTask(existingId, day, timeSlot, title.trim(), subject.trim(), durationHours)
            }
        } else {
            list.add(
                CustomTask(
                    id = UUID.randomUUID().toString().take(8),
                    day = day,
                    timeSlot = timeSlot.ifBlank { "Flexible" },
                    title = title.trim(),
                    subject = subject.ifBlank { "Revision" },
                    durationHours = durationHours.coerceIn(0.25, 4.0)
                )
            )
        }
        applyPlan(current.copy(userProgress = current.userProgress.copy(customTasks = list)), checkCelebrations = false)
        showSnack(if (existingId == null) "Task added to Day $day" else "Task updated")
    }

    fun deleteCustomTask(taskId: String) {
        val current = _uiState.value.plan
        val list = current.userProgress.customTasks.filterNot { it.id == taskId }
        applyPlan(current.copy(userProgress = current.userProgress.copy(customTasks = list)), checkCelebrations = false)
        showSnack("Task removed")
    }

    fun updateDayFocus(day: Int, mathsFocus: String, rotatedSubject: String, rotatedFocus: String) {
        val current = _uiState.value.plan
        val updatedSchedule = current.schedule44Days.map { d ->
            if (d.day == day) d.copy(
                mathsFocus = mathsFocus.trim(),
                rotatedSubject = rotatedSubject.trim(),
                rotatedFocus = rotatedFocus.trim()
            ) else d
        }
        applyPlan(current.copy(schedule44Days = updatedSchedule), checkCelebrations = false)
        showSnack("Day $day plan updated")
    }

    fun updateExamGoal(examId: String, goal: String, reportingTime: String) {
        val current = _uiState.value.plan
        val updated = current.boardExamTimetable.map { e ->
            if (e.id == examId) e.copy(gapGoal = goal.trim(), reportingTime = reportingTime.trim()) else e
        }
        applyPlan(current.copy(boardExamTimetable = updated), checkCelebrations = false)
        showSnack("Exam revision goal saved")
    }

    fun addBoardExam(subject: String, date: String, reportingTime: String, gapDays: Int, gapGoal: String) {
        val current = _uiState.value.plan
        val newItem = BoardExamItem(
            id = "exam_${UUID.randomUUID().toString().take(6)}",
            subject = subject.trim(),
            date = date.trim(),
            reportingTime = reportingTime.trim().ifBlank { "10:30 AM" },
            gapDaysBefore = gapDays.coerceAtLeast(0),
            gapGoal = gapGoal.trim()
        )
        val sorted = (current.boardExamTimetable + newItem).sortedBy { it.date }
        applyPlan(current.copy(boardExamTimetable = sorted), checkCelebrations = false)
        showSnack("Added $subject exam")
    }

    fun equipTitle(titleId: String) {
        val current = _uiState.value.plan
        if (titleId !in _uiState.value.gamification.unlockedTitles.map { it.id }) return
        applyPlan(
            current.copy(userProgress = current.userProgress.copy(equippedTitleId = titleId)),
            checkCelebrations = false
        )
        val name = TitlesCatalog.byId(titleId).name
        showSnack("Equipped title: $name")
    }

    fun setTitlesSheetOpen(open: Boolean) {
        _uiState.update { it.copy(showTitlesSheet = open) }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(celebration = null) }
    }

    fun dismissSnack() {
        _uiState.update { it.copy(snackMessage = null) }
    }

    fun showSnack(message: String) {
        _uiState.update { it.copy(snackMessage = message) }
    }

    // ---- Focus Timer ----
    fun openTimer(taskTitle: String, subject: String, taskKey: String? = null, durationMinutes: Int = 50, presetLabel: String = "50/10 Pomodoro") {
        timerJob?.cancel()
        val secs = durationMinutes * 60
        _uiState.update {
            it.copy(
                timerState = ActiveTimerState(
                    isOpen = true,
                    isRunning = false,
                    presetLabel = presetLabel,
                    taskTitle = taskTitle,
                    subject = subject,
                    taskKey = taskKey,
                    totalSeconds = secs,
                    remainingSeconds = secs,
                    isBreakPhase = false,
                    isCompleted = false
                )
            )
        }
    }

    fun selectTimerPreset(label: String, minutes: Int) {
        timerJob?.cancel()
        val secs = minutes * 60
        _uiState.update {
            it.copy(
                timerState = it.timerState.copy(
                    presetLabel = label,
                    totalSeconds = secs,
                    remainingSeconds = secs,
                    isRunning = false,
                    isCompleted = false
                )
            )
        }
    }

    fun toggleTimerRunning() {
        val current = _uiState.value.timerState
        if (current.isRunning) {
            timerJob?.cancel()
            _uiState.update { it.copy(timerState = current.copy(isRunning = false)) }
        } else {
            if (current.remainingSeconds <= 0) return
            _uiState.update { it.copy(timerState = current.copy(isRunning = true, isCompleted = false)) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_uiState.value.timerState.isRunning && _uiState.value.timerState.remainingSeconds > 0) {
                    delay(1000L)
                    _uiState.update { state ->
                        val next = (state.timerState.remainingSeconds - 1).coerceAtLeast(0)
                        state.copy(
                            timerState = state.timerState.copy(
                                remainingSeconds = next,
                                isRunning = next > 0
                            )
                        )
                    }
                }
                if (_uiState.value.timerState.remainingSeconds == 0) {
                    completeTimerSession()
                }
            }
        }
    }

    fun resetTimer() {
        timerJob?.cancel()
        _uiState.update {
            it.copy(
                timerState = it.timerState.copy(
                    remainingSeconds = it.timerState.totalSeconds,
                    isRunning = false,
                    isCompleted = false
                )
            )
        }
    }

    fun finishAndLogTimerNow() {
        timerJob?.cancel()
        completeTimerSession()
    }

    private fun completeTimerSession() {
        val t = _uiState.value.timerState
        val elapsedSeconds = (t.totalSeconds - t.remainingSeconds).coerceAtLeast(60)
        val hoursLogged = elapsedSeconds / 3600.0
        val current = _uiState.value.plan
        val hoursMap = current.userProgress.loggedHoursBySubject.toMutableMap()
        hoursMap[t.subject] = (hoursMap[t.subject] ?: 0.0) + hoursLogged
        val xpBonus = (elapsedSeconds / 60).coerceIn(10, 120)

        val statuses = current.userProgress.taskStatuses.toMutableMap()
        if (t.taskKey != null && t.remainingSeconds == 0) {
            statuses[t.taskKey] = TaskStatus.DONE
        }

        val updated = current.copy(
            userProgress = current.userProgress.copy(
                loggedHoursBySubject = hoursMap,
                bonusXp = current.userProgress.bonusXp + xpBonus,
                taskStatuses = statuses
            )
        )
        applyPlan(updated, checkCelebrations = true)
        _uiState.update {
            it.copy(
                timerState = it.timerState.copy(isRunning = false, isCompleted = true)
            )
        }
        showSnack("Session logged (${String.format("%.2f", hoursLogged)}h ${t.subject}) • +$xpBonus XP")
    }

    fun closeTimer() {
        timerJob?.cancel()
        _uiState.update { it.copy(timerState = it.timerState.copy(isOpen = false, isRunning = false)) }
    }

    // ---- Export / Import / AI PDF Parsing ----
    fun exportJsonBackup(): String = AppStateJson.toJsonString(_uiState.value.plan, pretty = true)

    fun writeBackupToUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val json = exportJsonBackup()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: throw IllegalStateException("Could not open output stream.")
                }
                showSnack("JSON backup saved successfully.")
            } catch (e: Exception) {
                Log.e(TAG, "Backup export failed", e)
                showSnack("Export failed: ${e.localizedMessage ?: "Unknown error"}")
            }
        }
    }

    fun importPdfFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(aiImportState = AiImportUiState.Loading("Reading PDF timetable...")) }
            try {
                val pdfBytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                        ?: throw IllegalStateException("Unable to read selected PDF.")
                }
                _uiState.update { it.copy(aiImportState = AiImportUiState.Loading("Gemini is extracting your 44-day schedule...")) }
                val parsed = geminiService.parsePdfTimetable(pdfBytes, _uiState.value.plan)
                applyPlan(parsed, checkCelebrations = false)
                _uiState.update {
                    it.copy(
                        aiImportState = AiImportUiState.Success(
                            "Imported ${parsed.schedule44Days.size} days, ${parsed.dailyRoutine.size} routine blocks & ${parsed.boardExamTimetable.size} exams."
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "PDF AI parse timed out", e)
                _uiState.update { it.copy(aiImportState = AiImportUiState.Error("Gemini timed out while reading the PDF. Try a smaller file or retry.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "PDF AI parse failed", e)
                _uiState.update { it.copy(aiImportState = AiImportUiState.Error(e.localizedMessage ?: "Failed to parse PDF timetable.")) }
            }
        }
    }

    fun importJsonFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            try {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                        ?: throw IllegalStateException("Unable to read selected file.")
                }
                importRawJsonOrText(raw)
            } catch (e: Exception) {
                Log.e(TAG, "JSON file read failed", e)
                _uiState.update { it.copy(aiImportState = AiImportUiState.Error(e.localizedMessage ?: "Could not read backup file.")) }
            }
        }
    }

    fun importRawJsonOrText(rawInput: String) {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) {
            _uiState.update { it.copy(aiImportState = AiImportUiState.Error("Please paste JSON or schedule text first.")) }
            return
        }

        // 1) Try native exact schema mapping (`appMetadata`, `dailyRoutine`, `subjectAllocation`, `schedule44Days`, `boardExamTimetable`)
        when (val result = AppStateJson.parseForImport(trimmed, _uiState.value.plan)) {
            is JsonImportParseResult.NativeMapped -> {
                applyPlan(result.plan, checkCelebrations = false)
                _uiState.update {
                    it.copy(
                        aiImportState = AiImportUiState.Success(
                            "Backup restored natively: ${result.plan.schedule44Days.size} days & ${result.plan.boardExamTimetable.size} exams."
                        )
                    )
                }
                return
            }
            is JsonImportParseResult.NeedsAiConversion -> {
                convertViaGemini(result.rawJson, isJsonConversion = true)
            }
            is JsonImportParseResult.Invalid -> {
                // Free-form pasted timetable text -> route to Gemini
                convertViaGemini(trimmed, isJsonConversion = false)
            }
        }
    }

    private fun convertViaGemini(rawText: String, isJsonConversion: Boolean) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    aiImportState = AiImportUiState.Loading(
                        if (isJsonConversion) "Unrecognized JSON — Gemini is auto-converting..."
                        else "Gemini is parsing your pasted schedule..."
                    )
                )
            }
            try {
                val parsed = geminiService.parseTextOrUnrecognizedJson(
                    rawText = rawText,
                    isJsonConversion = isJsonConversion,
                    currentPlan = _uiState.value.plan
                )
                applyPlan(parsed, checkCelebrations = false)
                _uiState.update {
                    it.copy(
                        aiImportState = AiImportUiState.Success(
                            "Converted & imported ${parsed.schedule44Days.size} days and ${parsed.boardExamTimetable.size} exams."
                        )
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini conversion timed out", e)
                _uiState.update { it.copy(aiImportState = AiImportUiState.Error("Gemini conversion timed out. Please retry.")) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini conversion failed", e)
                _uiState.update { it.copy(aiImportState = AiImportUiState.Error(e.localizedMessage ?: "Failed to convert schedule.")) }
            }
        }
    }

    fun clearAiStatus() {
        _uiState.update { it.copy(aiImportState = AiImportUiState.Idle) }
    }

    fun resetToDefaultPlan() {
        val fresh = DefaultPlanData.createDefaultPlan().copy(
            userProgress = DefaultPlanData.createDefaultPlan().userProgress.copy(
                isDarkMode = _uiState.value.plan.userProgress.isDarkMode
            )
        )
        applyPlan(fresh, checkCelebrations = false)
        showSnack("Plan reset to default 44-day rotation.")
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        countdownJob?.cancel()
    }
}
