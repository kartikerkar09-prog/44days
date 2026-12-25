package com.example.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DefaultPlanData {

    private val apiDateFormat get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayOfWeekFormat get() = SimpleDateFormat("EEE", Locale.US)

    fun baseRoutine(mode: TuitionSlotMode = TuitionSlotMode.AFTERNOON): List<RoutineBlock> {
        return when (mode) {
            TuitionSlotMode.AFTERNOON -> listOf(
                RoutineBlock("wake", "5:00 AM", "Wake Up & Hydrate", "routine", 0.0),
                RoutineBlock("wellness", "5:30 AM – 6:45 AM", "Meditation & Yoga", "wellness", 0.0),
                RoutineBlock("maths", "7:00 AM – 9:00 AM", "Daily Maths Block", "study", 2.0, isMaths = true, subjectTag = "Maths"),
                RoutineBlock("session1", "9:30 AM – 12:00 PM", "Subject Session 1 (Core)", "study", 2.5, subjectTag = "Rotated"),
                RoutineBlock("tuition", "1:30 PM – 4:30 PM", "Tuition Classes", "tuition", 0.0),
                RoutineBlock("sports", "4:30 PM – 6:00 PM", "Table Tennis & Reset", "wellness", 0.0),
                RoutineBlock("session2", "6:00 PM – 8:00 PM", "Subject Session 2 (Practice)", "study", 2.0, subjectTag = "Rotated"),
                RoutineBlock("recall", "9:00 PM – 9:45 PM", "Active Recall & Buffer", "recall", 0.0, isRecallBuffer = true, subjectTag = "Recall")
            )
            TuitionSlotMode.MORNING -> listOf(
                RoutineBlock("wake", "5:00 AM", "Wake Up & Hydrate", "routine", 0.0),
                RoutineBlock("wellness", "5:30 AM – 6:30 AM", "Meditation & Yoga", "wellness", 0.0),
                RoutineBlock("maths", "6:45 AM – 8:45 AM", "Daily Maths Block", "study", 2.0, isMaths = true, subjectTag = "Maths"),
                RoutineBlock("tuition", "9:30 AM – 12:30 PM", "Tuition Classes (Shifted)", "tuition", 0.0),
                RoutineBlock("session1", "1:30 PM – 4:00 PM", "Subject Session 1 (Core)", "study", 2.5, subjectTag = "Rotated"),
                RoutineBlock("sports", "4:30 PM – 6:00 PM", "Table Tennis & Reset", "wellness", 0.0),
                RoutineBlock("session2", "6:00 PM – 8:00 PM", "Subject Session 2 (Practice)", "study", 2.0, subjectTag = "Rotated"),
                RoutineBlock("recall", "9:00 PM – 9:45 PM", "Active Recall & Buffer", "recall", 0.0, isRecallBuffer = true, subjectTag = "Recall")
            )
            TuitionSlotMode.EVENING -> listOf(
                RoutineBlock("wake", "5:00 AM", "Wake Up & Hydrate", "routine", 0.0),
                RoutineBlock("wellness", "5:30 AM – 6:30 AM", "Meditation & Yoga", "wellness", 0.0),
                RoutineBlock("maths", "6:45 AM – 8:45 AM", "Daily Maths Block", "study", 2.0, isMaths = true, subjectTag = "Maths"),
                RoutineBlock("session1", "9:15 AM – 11:45 AM", "Subject Session 1 (Core)", "study", 2.5, subjectTag = "Rotated"),
                RoutineBlock("session2", "1:30 PM – 3:30 PM", "Subject Session 2 (Practice)", "study", 2.0, subjectTag = "Rotated"),
                RoutineBlock("tuition", "4:30 PM – 7:30 PM", "Tuition Classes (Shifted)", "tuition", 0.0),
                RoutineBlock("sports", "7:45 PM – 8:30 PM", "Light Stretch & Walk", "wellness", 0.0),
                RoutineBlock("recall", "9:00 PM – 9:45 PM", "Active Recall & Buffer", "recall", 0.0, isRecallBuffer = true, subjectTag = "Recall")
            )
        }
    }

    fun defaultSubjects(): List<SubjectAllocation> = listOf(
        SubjectAllocation("Maths", totalChapters = 14, targetHours = 88.0, priority = "Daily Core"),
        SubjectAllocation("Accountancy", totalChapters = 10, targetHours = 64.0, priority = "High Weightage"),
        SubjectAllocation("Economics", totalChapters = 10, targetHours = 54.0, priority = "High Weightage"),
        SubjectAllocation("Co-operation", totalChapters = 8, targetHours = 36.0, priority = "Theory Scoring"),
        SubjectAllocation("Hindi", totalChapters = 8, targetHours = 22.0, priority = "Language"),
        SubjectAllocation("English", totalChapters = 8, targetHours = 22.0, priority = "Language")
    )

    fun createDefaultPlan(): StudyPlanData {
        val startCal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 26, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val mathsTopics = listOf(
            "Mathematical Logic: Statements & Truth Tables",
            "Mathematical Logic: Quantifiers & Switching",
            "Matrices: Inverse by Row Transformations",
            "Matrices: Solving Linear Equations",
            "Differentiation: Chain & Implicit Rules",
            "Differentiation: Logarithmic & Parametric",
            "Applications of Derivatives: Maxima & Minima",
            "Applications of Derivatives: Elasticity & Cost",
            "Indefinite Integration: Substitution Method",
            "Indefinite Integration: Integration by Parts",
            "Definite Integration & Area Under Curve",
            "Differential Equations: Order, Degree & Linear",
            "Linear Programming: Graphical Optimization",
            "Probability Distributions & Binomial Model",
            "Commission, Brokerage & Discount Practice",
            "Insurance & Annuity Formula Drill",
            "Index Numbers: Laspeyres & Paasche",
            "Time Series & Assignment Problem"
        )

        val rotationPairs = listOf(
            "Accountancy" to "Partnership Final Accounts: Trading & P&L",
            "Economics" to "Micro Economics: Elasticity of Demand",
            "Accountancy" to "Not-for-Profit Concerns: Income & Expenditure",
            "Co-operation" to "Organisation of Co-op Society & Bylaws",
            "Economics" to "National Income: Output & Income Methods",
            "Hindi" to "Prose Analysis & Grammar Alankar Drill",
            "Accountancy" to "Admission of Partner: Goodwill & Revaluation",
            "English" to "Unseen Passage, Summary & Mind-Mapping",
            "Economics" to "Public Finance in India: Budget & Revenue",
            "Co-operation" to "Commissioner & Registrar Powers & Duties",
            "Accountancy" to "Retirement & Death of Partner Numericals",
            "Economics" to "Money Market & Capital Market Instruments",
            "Hindi" to "Poetry Appreciation & Essay Writing",
            "Accountancy" to "Dissolution of Partnership Firm Ledger",
            "Co-operation" to "Co-operative Banks & Urban Credit Systems",
            "English" to "Novel Section: Character & Plot Essays",
            "Accountancy" to "Bills of Exchange: Dishonour & Renewal",
            "Economics" to "Foreign Trade of India & Balance of Payments",
            "Co-operation" to "Audit of Co-operative Societies & Reports",
            "Accountancy" to "Company Accounts: Issue & Forfeiture of Shares",
            "Hindi" to "Applied Writing & Functional Correspondence",
            "Economics" to "Law of Supply & Market Equilibrium Revision",
            "English" to "Formal Letters, Drafting & Speech Format",
            "Accountancy" to "Financial Statement Analysis & Cash Ratios",
            "Co-operation" to "Maharashtra Co-op Act Key Sections Drill",
            "Accountancy" to "Computerised Accounting & Tally Concepts",
            "Economics" to "Index Numbers & Aggregative Expenditure",
            "Co-operation" to "Marketing & Processing Co-op Federations",
            "Hindi" to "Full Mock Paper & Time Management Drill",
            "English" to "Grammar Tenses, Clauses & Mock Paper",
            "Accountancy" to "Timed Full Board Paper #1 + Error Log",
            "Economics" to "Timed Full Board Paper #1 + Graphs Audit",
            "Co-operation" to "Short Notes & Long Answer Blueprints",
            "Accountancy" to "Timed Full Board Paper #2 + Format Polish",
            "Economics" to "Timed Full Board Paper #2 + Distinguish Between",
            "Maths" to "Mixed Calculus & Commerce Timed Paper",
            "Accountancy" to "Rapid Ledger Format & Formula Recall",
            "Economics" to "Final High-Yield Definitions & Diagrams"
        )

        val schedule = mutableListOf<DaySchedule>()
        var pairIdx = 0
        for (day in 1..44) {
            val cal = startCal.clone() as Calendar
            cal.add(Calendar.DAY_OF_YEAR, day - 1)
            val dateStr = apiDateFormat.format(cal.time)
            val dow = dayOfWeekFormat.format(cal.time)
            val isSunday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY
            val isFinal = day == 44

            val mathsFocus = when {
                isFinal -> "Final 2-Hr Formula Vault & Past Board Mistakes"
                isSunday -> "Weekly Timed Maths Checkpoint & Error Review"
                else -> mathsTopics[(day - 1) % mathsTopics.size]
            }

            val (rotSub, rotFocus) = when {
                isFinal -> "Revision" to "Full Syllabus Rapid Revision & Exam Kit Check"
                isSunday -> "Checkpoint" to "Weekly Sunday Active Recall & Backlog Buffer"
                else -> {
                    val p = rotationPairs[pairIdx % rotationPairs.size]
                    pairIdx++
                    p
                }
            }

            schedule.add(
                DaySchedule(
                    day = day,
                    date = dateStr,
                    dayOfWeek = dow,
                    mathsFocus = mathsFocus,
                    rotatedSubject = rotSub,
                    rotatedFocus = rotFocus,
                    isCheckpoint = isSunday && !isFinal,
                    isFinalRevision = isFinal
                )
            )
        }

        val exams = officialBoardExamTimetable()

        return StudyPlanData(
            appMetadata = AppMetadata(
                appName = "44Days",
                studentName = "Board Aspirant",
                startDate = schedule.first().date,
                targetDeadline = "2027-02-06",
                totalDays = 44,
                dailyStudyHoursTarget = 6.5,
                activeDayNumber = 1,
                version = "1.1"
            ),
            dailyRoutine = baseRoutine(TuitionSlotMode.AFTERNOON),
            subjectAllocation = defaultSubjects(),
            schedule44Days = schedule,
            boardExamTimetable = exams,
            userProgress = UserProgress(
                lastStudyDate = ""
            )
        )
    }

    fun officialBoardExamTimetable(): List<BoardExamItem> = listOf(
        BoardExamItem(
            id = "exam_english",
            subject = "English Language I",
            date = "2027-02-08",
            reportingTime = "9:00 AM IST",
            gapDaysBefore = 1,
            gapGoal = "Novel themes, unseen summary speed & writing templates"
        ),
        BoardExamItem(
            id = "exam_hindi",
            subject = "Hindi",
            date = "2027-02-10",
            reportingTime = "9:00 AM IST",
            gapDaysBefore = 1,
            gapGoal = "Poetry appreciation points, grammar drill & essay outlines"
        ),
        BoardExamItem(
            id = "exam_economics",
            subject = "Economics",
            date = "2027-02-13",
            reportingTime = "9:00 AM IST",
            gapDaysBefore = 2,
            gapGoal = "All diagrams, distinguish-between tables & national income sums"
        ),
        BoardExamItem(
            id = "exam_accountancy",
            subject = "Accountancy",
            date = "2027-02-17",
            reportingTime = "9:00 AM IST",
            gapDaysBefore = 3,
            gapGoal = "Final Accounts adjustments, NPO, Dissolution & Share forfeiture"
        ),
        BoardExamItem(
            id = "exam_maths",
            subject = "Mathematics",
            date = "2027-02-22",
            reportingTime = "9:00 AM IST",
            gapDaysBefore = 4,
            gapGoal = "2 timed mock papers, theorem proofs & calculus formula sheet"
        ),
        BoardExamItem(
            id = "exam_cooperation",
            subject = "Co-operation",
            date = "2027-02-25",
            reportingTime = "9:00 AM IST",
            gapDaysBefore = 2,
            gapGoal = "Key Act sections, Registrar powers & long-answer flowcharts"
        )
    )
}
