package com.example.data

enum class TaskStatus {
    PENDING,
    DONE,
    MISSED
}

enum class TuitionSlotMode(
    val id: String,
    val label: String,
    val tuitionWindow: String,
    val description: String
) {
    AFTERNOON(
        id = "afternoon",
        label = "Standard",
        tuitionWindow = "1:30 PM – 4:30 PM",
        description = "Balanced split • 6.5h study preserved"
    ),
    MORNING(
        id = "morning",
        label = "Early Tuition",
        tuitionWindow = "9:30 AM – 12:30 PM",
        description = "Deep sessions shifted post-lunch • 6.5h preserved"
    ),
    EVENING(
        id = "evening",
        label = "Late Tuition",
        tuitionWindow = "4:30 PM – 7:30 PM",
        description = "Heavy study completed before 4:00 PM • 6.5h preserved"
    )
}

enum class PacingTier {
    AHEAD,
    ON_TRACK,
    BEHIND
}

data class AppMetadata(
    val appName: String = "44Days",
    val studentName: String = "Scholar",
    val startDate: String = "2026-12-26",
    val targetDeadline: String = "2027-02-06",
    val totalDays: Int = 44,
    val dailyStudyHoursTarget: Double = 6.5,
    val activeDayNumber: Int = 1,
    val version: String = "1.0"
)

data class RoutineBlock(
    val id: String,
    val timeSlot: String,
    val title: String,
    val category: String, // "routine", "study", "tuition", "wellness", "recall"
    val durationHours: Double,
    val isMaths: Boolean = false,
    val isRecallBuffer: Boolean = false,
    val isCustom: Boolean = false,
    val subjectTag: String = ""
)

data class SubjectAllocation(
    val subject: String,
    val totalChapters: Int,
    val targetHours: Double,
    val priority: String = "Core"
)

data class DaySchedule(
    val day: Int,
    val date: String, // yyyy-MM-dd
    val dayOfWeek: String,
    val mathsFocus: String,
    val rotatedSubject: String,
    val rotatedFocus: String,
    val isCheckpoint: Boolean = false,
    val isFinalRevision: Boolean = false,
    val extraTasks: List<String> = emptyList(),
    val catchUpTasks: List<CatchUpItem> = emptyList()
)

data class CatchUpItem(
    val id: String,
    val sourceDay: Int,
    val subject: String,
    val title: String,
    val estimatedMinutes: Int,
    val slotType: String, // "Active Recall" or "Sunday Checkpoint"
    val isDone: Boolean = false
)

data class BoardExamItem(
    val id: String,
    val subject: String,
    val date: String, // yyyy-MM-dd
    val reportingTime: String,
    val gapDaysBefore: Int,
    val gapGoal: String
)

data class TitleDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val requirement: String,
    val iconKey: String,
    val xpReward: Int = 50
)

data class CustomTask(
    val id: String,
    val day: Int,
    val timeSlot: String,
    val title: String,
    val subject: String,
    val durationHours: Double
)

data class UserProgress(
    val taskStatuses: Map<String, TaskStatus> = emptyMap(),
    val loggedLaterKeys: Set<String> = emptySet(),
    val completedAtMillis: Map<String, Long> = emptyMap(),
    val loggedHoursBySubject: Map<String, Double> = emptyMap(),
    val bonusXp: Int = 0,
    val completedMathsBlocks: Int = 0,
    val speedFocusBonusCount: Int = 0,
    val pulledForwardKeys: Set<String> = emptySet(),
    val clearedBacklogCount: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val lastStudyDate: String = "",
    val unlockedTitleIds: Set<String> = setOf("novice_planner"),
    val equippedTitleId: String = "novice_planner",
    val tuitionMode: TuitionSlotMode = TuitionSlotMode.AFTERNOON,
    val customTasks: List<CustomTask> = emptyList(),
    val isDarkMode: Boolean = true,
    val eveningRemindersEnabled: Boolean = true,
    val reminderSentForDate: String = "",
    val lastCelebratedLevel: Int = 1
)

data class LiveExamCountdownSnapshot(
    val subject: String,
    val dateIso: String,
    val reportingTime: String,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isExamDayOrPast: Boolean,
    val allExamsComplete: Boolean,
    val gapDaysBefore: Int,
    val portionDaysLeft: Long,
    val portionDeadlineIso: String,
    val isSubsequentExam: Boolean
)

data class StudyPlanData(
    val appMetadata: AppMetadata,
    val dailyRoutine: List<RoutineBlock>,
    val subjectAllocation: List<SubjectAllocation>,
    val schedule44Days: List<DaySchedule>,
    val boardExamTimetable: List<BoardExamItem>,
    val userProgress: UserProgress = UserProgress()
)

data class PacingSummary(
    val tier: PacingTier,
    val badgeTitle: String,
    val badgeDetail: String,
    val daysDelta: Double,
    val tasksBehindOrAhead: Int,
    val hoursDelta: Double,
    val expectedTasksToDate: Int,
    val completedTasksTotal: Int,
    val totalTasksAllDays: Int,
    val overallProgressPercent: Int,
    val rollingDailyCompletionRate: Double,
    val projectedFinishDate: String,
    val targetDeadline: String,
    val daysPastDeadline: Int,
    val extraMinutesPerDayNeeded: Int,
    val totalLoggedHours: Double,
    val missedTasksCount: Int,
    val consistencyPercent: Int = 100,
    val activeDaysCount: Int = 0,
    val elapsedDaysCount: Int = 0
)

data class SubjectMastery(
    val subject: String,
    val completedChapters: Int,
    val totalChapters: Int,
    val loggedHours: Double,
    val targetHours: Double,
    val remainingDays: Int
)

data class GamificationSnapshot(
    val totalXp: Int,
    val level: Int,
    val levelTitle: String,
    val xpIntoLevel: Int,
    val xpForNextLevel: Int,
    val streakMultiplier: Double,
    val currentStreak: Int,
    val unlockedTitles: List<TitleDefinition>,
    val lockedTitles: List<TitleDefinition>,
    val equippedTitle: TitleDefinition
)

data class ActiveTimerState(
    val isOpen: Boolean = false,
    val isRunning: Boolean = false,
    val presetLabel: String = "50/10 Pomodoro",
    val taskTitle: String = "Daily Maths Practice",
    val subject: String = "Maths",
    val taskKey: String? = null,
    val totalSeconds: Int = 50 * 60,
    val remainingSeconds: Int = 50 * 60,
    val isBreakPhase: Boolean = false,
    val isCompleted: Boolean = false
)

sealed interface AiImportUiState {
    data object Idle : AiImportUiState
    data class Loading(val statusMessage: String) : AiImportUiState
    data class Success(val message: String) : AiImportUiState
    data class Error(val message: String) : AiImportUiState
}

data class CelebrationBanner(
    val id: Long,
    val headline: String,
    val detail: String,
    val isLevelOrTitle: Boolean = true
)

sealed interface JsonImportParseResult {
    data class NativeMapped(val plan: StudyPlanData) : JsonImportParseResult
    data class NeedsAiConversion(val rawJson: String) : JsonImportParseResult
    data class Invalid(val reason: String) : JsonImportParseResult
}

object TitlesCatalog {
    val all: List<TitleDefinition> = listOf(
        TitleDefinition(
            id = "novice_planner",
            name = "Novice Planner",
            subtitle = "Starter Rank",
            requirement = "Begin Day 1 of your 44-day roadmap",
            iconKey = "flag",
            xpReward = 25
        ),
        TitleDefinition(
            id = "dawn_disciplined",
            name = "Dawn Disciplined",
            subtitle = "Consistency Spark",
            requirement = "Maintain a 3-day study streak",
            iconKey = "wb_sunny",
            xpReward = 100
        ),
        TitleDefinition(
            id = "week_one_warrior",
            name = "Week-One Warrior",
            subtitle = "Momentum Builder",
            requirement = "Maintain a 7-day study streak",
            iconKey = "local_fire_department",
            xpReward = 200
        ),
        TitleDefinition(
            id = "matrix_master",
            name = "Matrix Master",
            subtitle = "Quantitative Edge",
            requirement = "Complete 10 Daily Maths blocks",
            iconKey = "functions",
            xpReward = 250
        ),
        TitleDefinition(
            id = "subject_conqueror",
            name = "Subject Conqueror",
            subtitle = "Mastery Emblem",
            requirement = "Reach 100% completion in any full subject",
            iconKey = "workspace_premium",
            xpReward = 350
        ),
        TitleDefinition(
            id = "time_bender",
            name = "Time Bender",
            subtitle = "Velocity Elite",
            requirement = "Get ahead of schedule by 2+ days",
            iconKey = "bolt",
            xpReward = 300
        ),
        TitleDefinition(
            id = "comeback_king",
            name = "Comeback King",
            subtitle = "Resilience Crest",
            requirement = "Clear a missed-task backlog using Catch-Up",
            iconKey = "trending_up",
            xpReward = 250
        ),
        TitleDefinition(
            id = "board_exam_monarch",
            name = "Board Exam Monarch",
            subtitle = "Apex Prestige",
            requirement = "Complete all 44 days & 100% syllabus",
            iconKey = "emoji_events",
            xpReward = 1000
        )
    )

    fun byId(id: String): TitleDefinition = all.firstOrNull { it.id == id } ?: all.first()
}
