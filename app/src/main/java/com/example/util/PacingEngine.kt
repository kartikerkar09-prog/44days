package com.example.util

import com.example.data.CatchUpItem
import com.example.data.DaySchedule
import com.example.data.GamificationSnapshot
import com.example.data.LiveExamCountdownSnapshot
import com.example.data.PacingSummary
import com.example.data.PacingTier
import com.example.data.RoutineBlock
import com.example.data.StudyPlanData
import com.example.data.SubjectMastery
import com.example.data.TaskStatus
import com.example.data.TitlesCatalog
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

object PacingEngine {

    private fun apiDateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun prettyDateFormat() = SimpleDateFormat("MMM d", Locale.US)
    private fun fullPrettyDateFormat() = SimpleDateFormat("EEE, MMM d", Locale.US)

    fun taskKey(day: Int, blockId: String): String = "d${day}_$blockId"

    fun customTaskKey(day: Int, customId: String): String = "d${day}_custom_$customId"

    fun formatPrettyDate(isoDate: String): String {
        return try {
            val d = apiDateFormat().parse(isoDate) ?: return isoDate
            prettyDateFormat().format(d)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatFullPrettyDate(isoDate: String): String {
        return try {
            val d = apiDateFormat().parse(isoDate) ?: return isoDate
            fullPrettyDateFormat().format(d)
        } catch (_: Exception) {
            isoDate
        }
    }

    private val UTC_ZONE: TimeZone get() = TimeZone.getTimeZone("UTC")
    private fun utcDateFormat() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = UTC_ZONE }

    fun daysBetween(fromIso: String, toIso: String): Int {
        if (fromIso.isBlank() || toIso.isBlank()) return 999
        return try {
            val fmt = utcDateFormat()
            val d1 = fmt.parse(fromIso)?.time ?: return 999
            val d2 = fmt.parse(toIso)?.time ?: return 999
            ((d2 - d1) / (1000L * 60 * 60 * 24)).toInt()
        } catch (_: Exception) {
            999
        }
    }

    fun resolveTodayIso(nowMillis: Long = System.currentTimeMillis()): String =
        apiDateFormat().format(nowMillis)

    /**
     * Strict anchor date for Day 1 (defaults to Saturday, December 26, 2026).
     */
    fun planStartIso(plan: StudyPlanData): String {
        return plan.schedule44Days.firstOrNull()?.date?.takeIf { it.isNotBlank() }
            ?: plan.appMetadata.startDate.ifBlank { "2026-12-26" }
    }

    /**
     * Returns true when the current local system date is strictly before Day 1 (Dec 26, 2026).
     */
    fun isPreStart(plan: StudyPlanData, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val todayIso = resolveTodayIso(nowMillis)
        return daysBetween(todayIso, planStartIso(plan)) > 0
    }

    /**
     * Remaining (days, hours, minutes) until Day 1 starts at 00:00 local time on Dec 26, 2026.
     */
    fun timeUntilStart(plan: StudyPlanData, nowMillis: Long = System.currentTimeMillis()): Triple<Int, Long, Long> {
        val startIso = planStartIso(plan)
        val todayIso = resolveTodayIso(nowMillis)
        val dayGap = daysBetween(todayIso, startIso).coerceAtLeast(0)
        if (dayGap == 0) return Triple(0, 0L, 0L)
        val startMillis = try {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("$startIso 00:00")?.time ?: nowMillis
        } catch (_: Exception) {
            nowMillis
        }
        val remMs = (startMillis - nowMillis).coerceAtLeast(0L)
        val hours = (remMs % (1000L * 60 * 60 * 24)) / (1000L * 60 * 60)
        val minutes = (remMs % (1000L * 60 * 60)) / (1000L * 60)
        return Triple(dayGap, hours, minutes)
    }

    /**
     * Exact calendar-locked day number:
     * - Returns 0 before Day 1 (e.g., Dec 25, 2026 pre-start)
     * - Returns 1..totalDays matching Dec 26, 2026 – Feb 7, 2027
     * - Returns totalDays after Day 44
     */
    fun calendarDayNumber(plan: StudyPlanData, nowMillis: Long = System.currentTimeMillis()): Int {
        val total = plan.schedule44Days.size.coerceAtLeast(1)
        val todayIso = resolveTodayIso(nowMillis)
        val offset = daysBetween(planStartIso(plan), todayIso)
        return when {
            offset < 0 -> 0
            offset >= total -> total
            else -> offset + 1
        }
    }

    /**
     * Returns Yesterday's day number if it falls inside the 44-day schedule (24-hour grace window).
     */
    fun yesterdayDayNumber(plan: StudyPlanData, nowMillis: Long = System.currentTimeMillis()): Int? {
        val todayCal = calendarDayNumber(plan, nowMillis)
        val total = plan.schedule44Days.size
        val y = todayCal - 1
        return if (y in 1..total) y else null
    }

    /**
     * Returns true if the given scheduled date is Yesterday (eligible for the 24-hour grace window).
     */
    fun isWithin24HourGraceWindow(dayDateIso: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val todayIso = resolveTodayIso(nowMillis)
        return daysBetween(dayDateIso, todayIso) == 1
    }

    fun activeDayNumber(plan: StudyPlanData): Int {
        return plan.appMetadata.activeDayNumber.coerceIn(1, plan.schedule44Days.size.coerceAtLeast(1))
    }

    fun studyBlocks(plan: StudyPlanData): List<RoutineBlock> {
        return plan.dailyRoutine.filter { it.category == "study" || it.category == "recall" }
    }

    fun countTasksForDay(plan: StudyPlanData, dayNum: Int): Pair<Int, Int> {
        val blocks = studyBlocks(plan)
        val customs = plan.userProgress.customTasks.filter { it.day == dayNum }
        val total = blocks.size + customs.size
        var done = 0
        blocks.forEach { b ->
            if (plan.userProgress.taskStatuses[taskKey(dayNum, b.id)] == TaskStatus.DONE) done++
        }
        customs.forEach { c ->
            if (plan.userProgress.taskStatuses[customTaskKey(dayNum, c.id)] == TaskStatus.DONE) done++
        }
        return done to total
    }

    fun dailyCompletionPercent(plan: StudyPlanData, dayNum: Int): Int {
        val (done, total) = countTasksForDay(plan, dayNum)
        if (total == 0) return 0
        return ((done.toDouble() / total.toDouble()) * 100.0).roundToInt().coerceIn(0, 100)
    }

    fun pendingCountForDay(plan: StudyPlanData, dayNum: Int): Int {
        val blocks = studyBlocks(plan)
        val customs = plan.userProgress.customTasks.filter { it.day == dayNum }
        var pending = 0
        blocks.forEach { b ->
            val st = plan.userProgress.taskStatuses[taskKey(dayNum, b.id)] ?: TaskStatus.PENDING
            if (st != TaskStatus.DONE) pending++
        }
        customs.forEach { c ->
            val st = plan.userProgress.taskStatuses[customTaskKey(dayNum, c.id)] ?: TaskStatus.PENDING
            if (st != TaskStatus.DONE) pending++
        }
        return pending
    }

    private val IST_ZONE: TimeZone get() = TimeZone.getTimeZone("Asia/Kolkata")

    /**
     * Computes live Days : Hrs : Mins : Secs countdown to the next upcoming board exam
     * (defaulting to English Language I on Feb 8, 2027 at 9:00 AM IST, and auto-advancing
     * through Hindi → Economics → Accountancy → Mathematics → Co-operation once passed).
     */
    fun computeLiveExamCountdown(plan: StudyPlanData, nowMillis: Long = System.currentTimeMillis()): LiveExamCountdownSnapshot {
        val sortedExams = plan.boardExamTimetable.sortedBy { it.date }
        val istFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = IST_ZONE }
        val dateOnlyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = IST_ZONE }

        val portionIso = plan.appMetadata.targetDeadline.ifBlank { "2027-02-06" }
        val portionEndMillis = try {
            istFmt.parse("$portionIso 23:59")?.time ?: nowMillis
        } catch (_: Exception) {
            nowMillis
        }
        val portionDaysLeft = max(0L, ceil((portionEndMillis - nowMillis) / (1000.0 * 60 * 60 * 24)).toLong())

        if (sortedExams.isEmpty()) {
            return LiveExamCountdownSnapshot(
                subject = "Board Exams",
                dateIso = "2027-02-08",
                reportingTime = "9:00 AM IST",
                days = 0, hours = 0, minutes = 0, seconds = 0,
                isExamDayOrPast = true,
                allExamsComplete = true,
                gapDaysBefore = 0,
                portionDaysLeft = portionDaysLeft,
                portionDeadlineIso = portionIso,
                isSubsequentExam = false
            )
        }

        var chosenIndex = -1
        var targetMillis = 0L
        for (i in sortedExams.indices) {
            val exam = sortedExams[i]
            val parsedTime = parseExamStartMillis(exam.date, exam.reportingTime)
            if (parsedTime > nowMillis) {
                chosenIndex = i
                targetMillis = parsedTime
                break
            }
        }

        if (chosenIndex == -1) {
            val last = sortedExams.last()
            return LiveExamCountdownSnapshot(
                subject = last.subject,
                dateIso = last.date,
                reportingTime = last.reportingTime,
                days = 0, hours = 0, minutes = 0, seconds = 0,
                isExamDayOrPast = true,
                allExamsComplete = true,
                gapDaysBefore = 0,
                portionDaysLeft = portionDaysLeft,
                portionDeadlineIso = portionIso,
                isSubsequentExam = true
            )
        }

        val chosen = sortedExams[chosenIndex]
        val remainingMs = (targetMillis - nowMillis).coerceAtLeast(0L)
        val totalSecs = remainingMs / 1000L
        val days = totalSecs / 86400L
        val hours = (totalSecs % 86400L) / 3600L
        val minutes = (totalSecs % 3600L) / 60L
        val seconds = totalSecs % 60L

        val todayIstStr = dateOnlyFmt.format(nowMillis)
        val isToday = todayIstStr == chosen.date

        return LiveExamCountdownSnapshot(
            subject = chosen.subject,
            dateIso = chosen.date,
            reportingTime = chosen.reportingTime,
            days = days,
            hours = hours,
            minutes = minutes,
            seconds = seconds,
            isExamDayOrPast = isToday || remainingMs == 0L,
            allExamsComplete = false,
            gapDaysBefore = chosen.gapDaysBefore,
            portionDaysLeft = portionDaysLeft,
            portionDeadlineIso = portionIso,
            isSubsequentExam = chosenIndex > 0
        )
    }

    /**
     * Exact calendar days remaining until the first board exam (Feb 8, 2027) for the dynamic logo:
     * 44 on Dec 26 → 43 on Dec 27 → ... → 1 on Feb 7 → 0 on Feb 8.
     */
    fun logoDaysLeft(plan: StudyPlanData, nowMillis: Long = System.currentTimeMillis()): Int {
        val firstExam = plan.boardExamTimetable.minByOrNull { it.date }
        val targetIso = firstExam?.date ?: "2027-02-08"
        val dateOnlyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = IST_ZONE }
        val todayIst = dateOnlyFmt.format(nowMillis)
        return daysBetween(todayIst, targetIso).coerceIn(0, 44)
    }

    private fun parseExamStartMillis(isoDate: String, reportingTime: String): Long {
        val istFmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply { timeZone = IST_ZONE }
        val hourMin = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)?""", RegexOption.IGNORE_CASE).find(reportingTime)
        val (h, m) = if (hourMin != null) {
            var hr = hourMin.groupValues[1].toIntOrNull() ?: 9
            val mn = hourMin.groupValues[2].toIntOrNull() ?: 0
            val ampm = hourMin.groupValues[3].uppercase(Locale.US)
            if (ampm == "PM" && hr < 12) hr += 12
            if (ampm == "AM" && hr == 12) hr = 0
            hr to mn
        } else {
            9 to 0
        }
        val ts = String.format(Locale.US, "%s %02d:%02d", isoDate, h, m)
        return try {
            istFmt.parse(ts)?.time ?: 0L
        } catch (_: Exception) {
            0L
        }
    }

    /**
     * Returns true if the current clock time is past the task's scheduled end time (or on a past day),
     * indicating it should display a subtle "Logged Later" tag instead of locking the checkbox.
     */
    fun isAfterScheduledWindow(timeSlot: String, dayDateIso: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val todayIso = resolveTodayIso(nowMillis)
        val dayGap = daysBetween(dayDateIso, todayIso)
        if (dayGap > 0) return true   // Past day (including yesterday's 24h grace window)
        if (dayGap < 0) return false  // Future / pre-start day

        val endMinutes = parseSlotEndMinutes(timeSlot) ?: return false
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowMinutes = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
        return nowMinutes >= endMinutes
    }

    /**
     * Returns true if the task is completed ahead of its scheduled end time (or on a future day),
     * qualifying the student for the +15 XP "Speed Focus" bonus.
     */
    fun isCompletedAheadOfSchedule(timeSlot: String, dayDateIso: String, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val todayIso = resolveTodayIso(nowMillis)
        val dayGap = daysBetween(todayIso, dayDateIso)
        if (dayGap > 0) return true
        if (dayGap < 0) return false

        val endMinutes = parseSlotEndMinutes(timeSlot) ?: return true
        val nowCal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowMinutes = nowCal.get(Calendar.HOUR_OF_DAY) * 60 + nowCal.get(Calendar.MINUTE)
        return nowMinutes < endMinutes
    }

    private fun parseSlotEndMinutes(timeSlot: String): Int? {
        val matches = Regex("""(\d{1,2}):(\d{2})\s*(AM|PM)""", RegexOption.IGNORE_CASE).findAll(timeSlot).toList()
        val endMatch = matches.lastOrNull() ?: return null
        var endHour = endMatch.groupValues[1].toIntOrNull() ?: return null
        val endMin = endMatch.groupValues[2].toIntOrNull() ?: 0
        val ampm = endMatch.groupValues[3].uppercase(Locale.US)
        if (ampm == "PM" && endHour < 12) endHour += 12
        if (ampm == "AM" && endHour == 12) endHour = 0
        return endHour * 60 + endMin
    }

    data class StreakConsistencyStats(
        val currentStreak: Int,
        val bestStreak: Int,
        val lastStudyDate: String,
        val consistencyPercent: Int,
        val activeDaysCount: Int,
        val elapsedDaysCount: Int
    )

    /**
     * Automatically recalculates current streak, best streak, and consistency % directly from
     * completed tasks across calendar days (including 24-hour retroactive ticks from yesterday).
     */
    fun recalculateStreakAndConsistency(
        plan: StudyPlanData,
        nowMillis: Long = System.currentTimeMillis()
    ): StreakConsistencyStats {
        val totalDays = plan.schedule44Days.size.coerceAtLeast(1)
        val calDay = calendarDayNumber(plan, nowMillis)
        val activeDayFlags = BooleanArray(totalDays + 1)
        var lastDate = ""

        for (d in plan.schedule44Days) {
            val (done, _) = countTasksForDay(plan, d.day)
            if (done > 0) {
                if (d.day in 1..totalDays) activeDayFlags[d.day] = true
                lastDate = d.date
            }
        }

        // Longest consecutive active run across all days
        var bestRun = 0
        var run = 0
        for (day in 1..totalDays) {
            if (activeDayFlags[day]) {
                run++
                if (run > bestRun) bestRun = run
            } else {
                run = 0
            }
        }

        if (calDay == 0) {
            // Pre-start state (Dec 25): do not penalize or count Dec 25 as missed!
            val earlyDoneCount = (1..totalDays).count { activeDayFlags[it] }
            val streak = if (earlyDoneCount > 0) bestRun else 0
            return StreakConsistencyStats(
                currentStreak = streak,
                bestStreak = maxOf(plan.userProgress.bestStreak, bestRun),
                lastStudyDate = lastDate,
                consistencyPercent = 100,
                activeDaysCount = earlyDoneCount,
                elapsedDaysCount = 0
            )
        }

        // Active schedule (Day 1..44): count backward from today, or from yesterday if today isn't logged yet
        var currentStreak = 0
        val startCursor = when {
            activeDayFlags[calDay] -> calDay
            calDay >= 2 && activeDayFlags[calDay - 1] -> calDay - 1
            else -> 0
        }
        var c = startCursor
        while (c >= 1 && activeDayFlags[c]) {
            currentStreak++
            c--
        }

        val activeElapsedDays = (1..calDay).count { activeDayFlags[it] }
        val consistencyPct = if (calDay == 0) 100 else {
            // If today has 0 tasks yet and we're past Day 1, give credit to yesterday's unbroken days until day ends
            val denom = if (!activeDayFlags[calDay] && calDay >= 2) calDay - 1 else calDay
            ((activeElapsedDays * 100.0) / denom.coerceAtLeast(1).toDouble()).roundToInt().coerceIn(0, 100)
        }

        return StreakConsistencyStats(
            currentStreak = currentStreak,
            bestStreak = maxOf(plan.userProgress.bestStreak, bestRun, currentStreak),
            lastStudyDate = lastDate,
            consistencyPercent = consistencyPct,
            activeDaysCount = activeElapsedDays,
            elapsedDaysCount = calDay
        )
    }

    fun firstExamCountdown(plan: StudyPlanData): Triple<String, String, Int> {
        val snap = computeLiveExamCountdown(plan)
        return Triple(snap.subject, formatPrettyDate(snap.dateIso), snap.days.toInt())
    }

    fun computePacing(plan: StudyPlanData, nowMillis: Long = System.currentTimeMillis()): PacingSummary {
        val preStart = isPreStart(plan, nowMillis)
        val calDay = calendarDayNumber(plan, nowMillis)
        val activeDay = activeDayNumber(plan)
        val totalDays = plan.schedule44Days.size.coerceAtLeast(1)
        val blocks = studyBlocks(plan)
        val tasksPerDay = blocks.size.coerceAtLeast(1)
        val totalCustomTasks = plan.userProgress.customTasks.size
        val totalTasksAll = (totalDays * tasksPerDay) + totalCustomTasks
        val stats = recalculateStreakAndConsistency(plan, nowMillis)

        var completedTotal = 0
        var missedTotal = 0
        var plannedHoursTotal = 0.0

        for (d in plan.schedule44Days) {
            blocks.forEach { b ->
                val st = plan.userProgress.taskStatuses[taskKey(d.day, b.id)] ?: TaskStatus.PENDING
                if (st == TaskStatus.DONE) {
                    completedTotal++
                    plannedHoursTotal += b.durationHours
                } else if (st == TaskStatus.MISSED) {
                    missedTotal++
                }
            }
        }
        plan.userProgress.customTasks.forEach { c ->
            val st = plan.userProgress.taskStatuses[customTaskKey(c.day, c.id)] ?: TaskStatus.PENDING
            if (st == TaskStatus.DONE) {
                completedTotal++
                plannedHoursTotal += c.durationHours
            } else if (st == TaskStatus.MISSED) {
                missedTotal++
            }
        }

        val loggedTimerHours = plan.userProgress.loggedHoursBySubject.values.sum()
        val effectiveLoggedHours = max(plannedHoursTotal, loggedTimerHours)

        // Pre-start state (Dec 25): expected tasks is 0 so today is never treated as missed or behind.
        val expectedDay = if (preStart) 0 else calDay.coerceAtLeast(1)
        val expectedTasks = if (preStart) {
            0
        } else if (expectedDay == 1 && completedTotal == 0) {
            0
        } else {
            ((expectedDay - 1) * tasksPerDay) + (tasksPerDay / 2)
        }.coerceAtMost(totalTasksAll)

        val tasksDelta = completedTotal - expectedTasks
        val daysDelta = if (preStart && completedTotal == 0) 0.0 else tasksDelta.toDouble() / tasksPerDay.toDouble()
        val avgHoursPerTask = plan.appMetadata.dailyStudyHoursTarget / tasksPerDay.toDouble()
        val hoursDelta = tasksDelta * avgHoursPerTask

        val tier = when {
            preStart && completedTotal > 0 -> PacingTier.AHEAD
            preStart -> PacingTier.ON_TRACK
            daysDelta >= 0.4 -> PacingTier.AHEAD
            daysDelta <= -0.4 || missedTotal >= 2 -> PacingTier.BEHIND
            else -> PacingTier.ON_TRACK
        }

        val badgeTitle = when {
            preStart && completedTotal == 0 -> "Starts Tomorrow"
            tier == PacingTier.AHEAD -> "Ahead of Schedule"
            tier == PacingTier.ON_TRACK -> "On Track"
            else -> "Behind / Lacking"
        }

        val badgeDetail = when {
            preStart && completedTotal == 0 -> "Day 1 begins ${formatPrettyDate(planStartIso(plan))}, 2026"
            tier == PacingTier.AHEAD -> String.format(Locale.US, "+%.1f days ahead", max(0.2, daysDelta))
            tier == PacingTier.ON_TRACK -> "Holding steady on Day ${expectedDay.coerceAtLeast(1)} of $totalDays"
            else -> {
                val behindTasks = max(1, abs(tasksDelta).coerceAtLeast(missedTotal))
                val behindHours = max(0.5, abs(hoursDelta))
                String.format(Locale.US, "%d task%s / %.1f hrs behind", behindTasks, if (behindTasks == 1) "" else "s", behindHours)
            }
        }

        // Rolling average daily completion rate (tasks/day)
        val elapsedDays = if (preStart) 1 else calDay.coerceAtLeast(1)
        val observedRate = completedTotal.toDouble() / elapsedDays.toDouble()
        val effectiveRate = when {
            preStart -> tasksPerDay.toDouble()
            completedTotal == 0 && calDay <= 1 -> tasksPerDay.toDouble()
            observedRate < 0.25 -> 0.5
            else -> observedRate
        }

        val remainingTasks = (totalTasksAll - completedTotal).coerceAtLeast(0)
        val projectedDaysNeeded = ceil(remainingTasks.toDouble() / effectiveRate).toInt()
        val refDateIso = if (preStart) {
            planStartIso(plan)
        } else {
            plan.schedule44Days.firstOrNull { it.day == activeDay }?.date ?: planStartIso(plan)
        }
        val projectedCal = Calendar.getInstance()
        try {
            apiDateFormat().parse(refDateIso)?.let { projectedCal.time = it }
        } catch (_: Exception) {
        }
        projectedCal.add(Calendar.DAY_OF_YEAR, (projectedDaysNeeded - 1).coerceAtLeast(0))
        val projectedIso = apiDateFormat().format(projectedCal.time)

        val deadlineIso = plan.appMetadata.targetDeadline
        val daysPastDeadline = if (preStart) 0 else daysBetween(deadlineIso, projectedIso).coerceAtLeast(0)

        val daysLeftUntilDeadline = max(1, daysBetween(refDateIso, deadlineIso) + 1)
        val requiredHoursPerDay = (remainingTasks * avgHoursPerTask) / daysLeftUntilDeadline.toDouble()
        val extraHoursNeeded = (requiredHoursPerDay - plan.appMetadata.dailyStudyHoursTarget).coerceAtLeast(0.0)
        val extraMinutesPerDay = if (preStart) 0 else (extraHoursNeeded * 60.0).roundToInt()

        val overallPct = if (totalTasksAll == 0) 0 else ((completedTotal * 100.0) / totalTasksAll).roundToInt().coerceIn(0, 100)

        return PacingSummary(
            tier = tier,
            badgeTitle = badgeTitle,
            badgeDetail = badgeDetail,
            daysDelta = daysDelta,
            tasksBehindOrAhead = tasksDelta,
            hoursDelta = hoursDelta,
            expectedTasksToDate = expectedTasks,
            completedTasksTotal = completedTotal,
            totalTasksAllDays = totalTasksAll,
            overallProgressPercent = overallPct,
            rollingDailyCompletionRate = effectiveRate,
            projectedFinishDate = projectedIso,
            targetDeadline = deadlineIso,
            daysPastDeadline = daysPastDeadline,
            extraMinutesPerDayNeeded = extraMinutesPerDay,
            totalLoggedHours = effectiveLoggedHours,
            missedTasksCount = missedTotal,
            consistencyPercent = stats.consistencyPercent,
            activeDaysCount = stats.activeDaysCount,
            elapsedDaysCount = stats.elapsedDaysCount
        )
    }

    fun computeSubjectMastery(plan: StudyPlanData): List<SubjectMastery> {
        val activeDay = activeDayNumber(plan)
        val blocks = studyBlocks(plan)

        return plan.subjectAllocation.map { alloc ->
            val relevantDays = plan.schedule44Days.filter { day ->
                if (alloc.subject.equals("Maths", ignoreCase = true)) true
                else day.rotatedSubject.equals(alloc.subject, ignoreCase = true)
            }

            var completedUnits = 0
            var inferredHours = 0.0
            relevantDays.forEach { day ->
                if (alloc.subject.equals("Maths", ignoreCase = true)) {
                    val mathsBlock = blocks.firstOrNull { it.isMaths }
                    if (mathsBlock != null && plan.userProgress.taskStatuses[taskKey(day.day, mathsBlock.id)] == TaskStatus.DONE) {
                        completedUnits++
                        inferredHours += mathsBlock.durationHours
                    }
                } else {
                    val studyOnly = blocks.filter { it.category == "study" && !it.isMaths }
                    val doneCount = studyOnly.count { b ->
                        plan.userProgress.taskStatuses[taskKey(day.day, b.id)] == TaskStatus.DONE
                    }
                    if (studyOnly.isNotEmpty() && doneCount == studyOnly.size) {
                        completedUnits++
                        inferredHours += studyOnly.sumOf { it.durationHours }
                    } else if (doneCount > 0) {
                        inferredHours += studyOnly.filter { b ->
                            plan.userProgress.taskStatuses[taskKey(day.day, b.id)] == TaskStatus.DONE
                        }.sumOf { it.durationHours }
                    }
                }
            }

            val ratio = if (relevantDays.isEmpty()) 0.0 else completedUnits.toDouble() / relevantDays.size.toDouble()
            val completedChapters = (ratio * alloc.totalChapters).roundToInt().coerceIn(0, alloc.totalChapters)
            val logged = max(inferredHours, plan.userProgress.loggedHoursBySubject[alloc.subject] ?: 0.0)
            val remainingDays = relevantDays.count { it.day >= activeDay }

            SubjectMastery(
                subject = alloc.subject,
                completedChapters = completedChapters,
                totalChapters = alloc.totalChapters,
                loggedHours = logged,
                targetHours = alloc.targetHours,
                remainingDays = remainingDays
            )
        }
    }

    /**
     * Automatically distributes MISSED tasks into upcoming 9:00 PM–9:45 PM Active Recall buffer slots
     * or Weekly Sunday Recall Checkpoints, capping slots so no single day is overloaded.
     */
    fun scheduleCatchUp(plan: StudyPlanData): Pair<StudyPlanData, Int> {
        val activeDay = activeDayNumber(plan)
        val blocks = studyBlocks(plan)
        val pendingCatchUps = mutableListOf<CatchUpItem>()
        val existingSourceKeys = plan.schedule44Days
            .flatMap { it.catchUpTasks }
            .map { "${it.sourceDay}_${it.title}" }
            .toSet()

        plan.schedule44Days.forEach { day ->
            blocks.forEach { b ->
                val st = plan.userProgress.taskStatuses[taskKey(day.day, b.id)]
                if (st == TaskStatus.MISSED) {
                    val subject = if (b.isMaths) "Maths" else day.rotatedSubject
                    val label = if (b.isMaths) day.mathsFocus else "${day.rotatedSubject}: ${day.rotatedFocus}"
                    val dedup = "${day.day}_$label"
                    if (dedup !in existingSourceKeys) {
                        pendingCatchUps.add(
                            CatchUpItem(
                                id = "cu_${day.day}_${b.id}",
                                sourceDay = day.day,
                                subject = subject,
                                title = label,
                                estimatedMinutes = if (b.isMaths) 45 else 40,
                                slotType = "Active Recall"
                            )
                        )
                    }
                }
            }
            plan.userProgress.customTasks.filter { it.day == day.day }.forEach { ct ->
                val st = plan.userProgress.taskStatuses[customTaskKey(day.day, ct.id)]
                if (st == TaskStatus.MISSED) {
                    val dedup = "${day.day}_${ct.title}"
                    if (dedup !in existingSourceKeys) {
                        pendingCatchUps.add(
                            CatchUpItem(
                                id = "cu_${day.day}_${ct.id}",
                                sourceDay = day.day,
                                subject = ct.subject,
                                title = ct.title,
                                estimatedMinutes = (ct.durationHours * 60).roundToInt().coerceIn(20, 60),
                                slotType = "Active Recall"
                            )
                        )
                    }
                }
            }
        }

        if (pendingCatchUps.isEmpty()) return plan to 0

        val updatedSchedule = plan.schedule44Days.toMutableList()
        var assignedCount = 0

        // Prefer upcoming Sunday checkpoints (up to 3 items) and upcoming recall buffers (up to 1 new item/day)
        val candidateIndices = updatedSchedule.indices.filter { idx ->
            updatedSchedule[idx].day >= activeDay
        }.sortedWith(
            compareByDescending<Int> { updatedSchedule[it].isCheckpoint }
                .thenBy { updatedSchedule[it].day }
        )

        for (item in pendingCatchUps) {
            val slotIdx = candidateIndices.firstOrNull { idx ->
                val d = updatedSchedule[idx]
                val maxCap = if (d.isCheckpoint) 3 else 1
                d.catchUpTasks.count { !it.isDone } < maxCap
            } ?: break

            val targetDay = updatedSchedule[slotIdx]
            val slotLabel = if (targetDay.isCheckpoint) "Sunday Checkpoint" else "Active Recall"
            updatedSchedule[slotIdx] = targetDay.copy(
                catchUpTasks = targetDay.catchUpTasks + item.copy(slotType = slotLabel)
            )
            assignedCount++
        }

        return plan.copy(schedule44Days = updatedSchedule) to assignedCount
    }

    fun evaluateGamification(
        plan: StudyPlanData,
        pacing: PacingSummary,
        mastery: List<SubjectMastery>
    ): GamificationSnapshot {
        val progress = plan.userProgress
        val doneTasks = progress.taskStatuses.values.count { it == TaskStatus.DONE }
        val completedMaths = progress.completedMathsBlocks
        val streak = progress.currentStreak.coerceAtLeast(0)

        val multiplier = when {
            streak >= 14 -> 1.5
            streak >= 7 -> 1.35
            streak >= 3 -> 1.2
            else -> 1.0
        }

        // Base XP from completed tasks + Maths morning bonus + full-day clear bonus + timer/bonus XP
        var fullDaysCleared = 0
        for (d in plan.schedule44Days) {
            val (done, total) = countTasksForDay(plan, d.day)
            if (total > 0 && done == total) fullDaysCleared++
        }
        val baseXp = (doneTasks * 40) + (completedMaths * 25) + (fullDaysCleared * 90)
        val totalXp = (baseXp * multiplier).roundToInt() + progress.bonusXp

        // Level progression: smooth escalating curve
        val xpPerLevel = 450
        val level = (totalXp / xpPerLevel) + 1
        val xpIntoLevel = totalXp % xpPerLevel
        val levelTitle = when {
            level >= 15 -> "Grandmaster Scholar"
            level >= 10 -> "Apex Strategist"
            level >= 7 -> "Momentum Tactician"
            level >= 4 -> "Focused Contender"
            level >= 2 -> "Rising Planner"
            else -> "Fresh Initiator"
        }

        // Evaluate unlocks for all 8 prestige titles
        val unlockedIds = progress.unlockedTitleIds.toMutableSet()
        unlockedIds.add("novice_planner")
        if (streak >= 3 || progress.bestStreak >= 3) unlockedIds.add("dawn_disciplined")
        if (streak >= 7 || progress.bestStreak >= 7) unlockedIds.add("week_one_warrior")
        if (completedMaths >= 10) unlockedIds.add("matrix_master")
        if (mastery.any { it.totalChapters > 0 && it.completedChapters >= it.totalChapters }) {
            unlockedIds.add("subject_conqueror")
        }
        if (pacing.daysDelta >= 2.0) unlockedIds.add("time_bender")
        if (progress.clearedBacklogCount > 0) unlockedIds.add("comeback_king")
        if (pacing.overallProgressPercent >= 100 || fullDaysCleared >= plan.schedule44Days.size) {
            unlockedIds.add("board_exam_monarch")
        }

        val unlockedList = TitlesCatalog.all.filter { it.id in unlockedIds }
        val lockedList = TitlesCatalog.all.filter { it.id !in unlockedIds }
        val equipped = unlockedList.firstOrNull { it.id == progress.equippedTitleId } ?: unlockedList.first()

        return GamificationSnapshot(
            totalXp = totalXp,
            level = level,
            levelTitle = levelTitle,
            xpIntoLevel = xpIntoLevel,
            xpForNextLevel = xpPerLevel,
            streakMultiplier = multiplier,
            currentStreak = streak,
            unlockedTitles = unlockedList,
            lockedTitles = lockedList,
            equippedTitle = equipped
        )
    }
}
