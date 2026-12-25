package com.example.data

import org.json.JSONArray
import org.json.JSONObject

object AppStateJson {

    fun toJsonString(plan: StudyPlanData, pretty: Boolean = true): String {
        val root = JSONObject()

        root.put("appMetadata", JSONObject().apply {
            put("appName", plan.appMetadata.appName)
            put("studentName", plan.appMetadata.studentName)
            put("startDate", plan.appMetadata.startDate)
            put("targetDeadline", plan.appMetadata.targetDeadline)
            put("totalDays", plan.appMetadata.totalDays)
            put("dailyStudyHoursTarget", plan.appMetadata.dailyStudyHoursTarget)
            put("activeDayNumber", plan.appMetadata.activeDayNumber)
            put("version", plan.appMetadata.version)
        })

        root.put("dailyRoutine", JSONArray().apply {
            plan.dailyRoutine.forEach { b ->
                put(JSONObject().apply {
                    put("id", b.id)
                    put("timeSlot", b.timeSlot)
                    put("title", b.title)
                    put("category", b.category)
                    put("durationHours", b.durationHours)
                    put("isMaths", b.isMaths)
                    put("isRecallBuffer", b.isRecallBuffer)
                    put("isCustom", b.isCustom)
                    put("subjectTag", b.subjectTag)
                })
            }
        })

        root.put("subjectAllocation", JSONArray().apply {
            plan.subjectAllocation.forEach { s ->
                put(JSONObject().apply {
                    put("subject", s.subject)
                    put("totalChapters", s.totalChapters)
                    put("targetHours", s.targetHours)
                    put("priority", s.priority)
                })
            }
        })

        root.put("schedule44Days", JSONArray().apply {
            plan.schedule44Days.forEach { d ->
                put(JSONObject().apply {
                    put("day", d.day)
                    put("date", d.date)
                    put("dayOfWeek", d.dayOfWeek)
                    put("mathsFocus", d.mathsFocus)
                    put("rotatedSubject", d.rotatedSubject)
                    put("rotatedFocus", d.rotatedFocus)
                    put("isCheckpoint", d.isCheckpoint)
                    put("isFinalRevision", d.isFinalRevision)
                    put("extraTasks", JSONArray(d.extraTasks))
                    put("catchUpTasks", JSONArray().apply {
                        d.catchUpTasks.forEach { c ->
                            put(JSONObject().apply {
                                put("id", c.id)
                                put("sourceDay", c.sourceDay)
                                put("subject", c.subject)
                                put("title", c.title)
                                put("estimatedMinutes", c.estimatedMinutes)
                                put("slotType", c.slotType)
                                put("isDone", c.isDone)
                            })
                        }
                    })
                })
            }
        })

        root.put("boardExamTimetable", JSONArray().apply {
            plan.boardExamTimetable.forEach { e ->
                put(JSONObject().apply {
                    put("id", e.id)
                    put("subject", e.subject)
                    put("date", e.date)
                    put("reportingTime", e.reportingTime)
                    put("gapDaysBefore", e.gapDaysBefore)
                    put("gapGoal", e.gapGoal)
                })
            }
        })

        val p = plan.userProgress
        root.put("userProgress", JSONObject().apply {
            put("taskStatuses", JSONObject().apply {
                p.taskStatuses.forEach { (k, v) -> put(k, v.name) }
            })
            put("loggedLaterKeys", JSONArray(p.loggedLaterKeys.toList()))
            put("completedAtMillis", JSONObject().apply {
                p.completedAtMillis.forEach { (k, v) -> put(k, v) }
            })
            put("loggedHoursBySubject", JSONObject().apply {
                p.loggedHoursBySubject.forEach { (k, v) -> put(k, v) }
            })
            put("bonusXp", p.bonusXp)
            put("completedMathsBlocks", p.completedMathsBlocks)
            put("speedFocusBonusCount", p.speedFocusBonusCount)
            put("pulledForwardKeys", JSONArray(p.pulledForwardKeys.toList()))
            put("clearedBacklogCount", p.clearedBacklogCount)
            put("currentStreak", p.currentStreak)
            put("bestStreak", p.bestStreak)
            put("lastStudyDate", p.lastStudyDate)
            put("unlockedTitleIds", JSONArray(p.unlockedTitleIds.toList()))
            put("equippedTitleId", p.equippedTitleId)
            put("tuitionMode", p.tuitionMode.id)
            put("isDarkMode", p.isDarkMode)
            put("eveningRemindersEnabled", p.eveningRemindersEnabled)
            put("reminderSentForDate", p.reminderSentForDate)
            put("lastCelebratedLevel", p.lastCelebratedLevel)
            put("customTasks", JSONArray().apply {
                p.customTasks.forEach { ct ->
                    put(JSONObject().apply {
                        put("id", ct.id)
                        put("day", ct.day)
                        put("timeSlot", ct.timeSlot)
                        put("title", ct.title)
                        put("subject", ct.subject)
                        put("durationHours", ct.durationHours)
                    })
                }
            })
        })

        return if (pretty) root.toString(2) else root.toString()
    }

    /**
     * Checks whether rawJson natively matches the exact 44Days backup schema
     * (`appMetadata`, `dailyRoutine`, `subjectAllocation`, `schedule44Days`, `boardExamTimetable`).
     * Unrecognized JSON structures return [JsonImportParseResult.NeedsAiConversion].
     */
    fun parseForImport(rawJson: String, fallbackPlan: StudyPlanData? = null): JsonImportParseResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return JsonImportParseResult.Invalid("JSON content is empty.")

        val root = try {
            JSONObject(trimmed)
        } catch (_: Exception) {
            return JsonImportParseResult.Invalid("Could not parse valid JSON object.")
        }

        val hasCoreSchema = root.has("schedule44Days") &&
            root.optJSONArray("schedule44Days") != null &&
            (root.has("appMetadata") || root.has("dailyRoutine") ||
                root.has("subjectAllocation") || root.has("boardExamTimetable"))

        if (!hasCoreSchema) {
            return JsonImportParseResult.NeedsAiConversion(trimmed)
        }

        return try {
            val mapped = mapNativeSchema(root, fallbackPlan ?: DefaultPlanData.createDefaultPlan())
            JsonImportParseResult.NativeMapped(mapped)
        } catch (e: Exception) {
            JsonImportParseResult.NeedsAiConversion(trimmed)
        }
    }

    fun mapNativeSchema(root: JSONObject, fallback: StudyPlanData): StudyPlanData {
        val metaObj = root.optJSONObject("appMetadata")
        val schedArr = root.optJSONArray("schedule44Days")

        val schedule = if (schedArr != null && schedArr.length() > 0) {
            (0 until schedArr.length()).mapNotNull { idx ->
                val obj = schedArr.optJSONObject(idx) ?: return@mapNotNull null
                val day = obj.optInt("day", idx + 1)
                val catchUpsArr = obj.optJSONArray("catchUpTasks")
                val catchUps = if (catchUpsArr != null) {
                    (0 until catchUpsArr.length()).mapNotNull { cIdx ->
                        val cObj = catchUpsArr.optJSONObject(cIdx) ?: return@mapNotNull null
                        CatchUpItem(
                            id = cObj.optString("id", "cu_${day}_${cIdx}"),
                            sourceDay = cObj.optInt("sourceDay", day),
                            subject = cObj.optString("subject", "General"),
                            title = cObj.optString("title", "Revision Task"),
                            estimatedMinutes = cObj.optInt("estimatedMinutes", 30),
                            slotType = cObj.optString("slotType", "Active Recall"),
                            isDone = cObj.optBoolean("isDone", false)
                        )
                    }
                } else emptyList()

                val extrasArr = obj.optJSONArray("extraTasks")
                val extras = if (extrasArr != null) {
                    (0 until extrasArr.length()).mapNotNull { eIdx ->
                        extrasArr.optString(eIdx).takeIf { it.isNotBlank() }
                    }
                } else emptyList()

                DaySchedule(
                    day = day,
                    date = obj.optString("date", fallback.schedule44Days.getOrNull(idx)?.date ?: "2026-12-26"),
                    dayOfWeek = obj.optString("dayOfWeek", fallback.schedule44Days.getOrNull(idx)?.dayOfWeek ?: "Day"),
                    mathsFocus = obj.optString("mathsFocus", "Daily Maths Drill"),
                    rotatedSubject = obj.optString("rotatedSubject", "Revision"),
                    rotatedFocus = obj.optString("rotatedFocus", "Core chapter focus"),
                    isCheckpoint = obj.optBoolean("isCheckpoint", false),
                    isFinalRevision = obj.optBoolean("isFinalRevision", day == 44 && obj.optString("rotatedSubject").contains("Revision", true)),
                    extraTasks = extras,
                    catchUpTasks = catchUps
                )
            }
        } else {
            fallback.schedule44Days
        }

        val routineArr = root.optJSONArray("dailyRoutine")
        val routine = if (routineArr != null && routineArr.length() > 0) {
            (0 until routineArr.length()).mapNotNull { idx ->
                val obj = routineArr.optJSONObject(idx) ?: return@mapNotNull null
                val title = obj.optString("title", obj.optString("activity", "Study Block"))
                val time = obj.optString("timeSlot", obj.optString("time", ""))
                val duration = obj.optDouble("durationHours", obj.optDouble("hours", 0.0)).coerceAtLeast(0.0)
                val inferredCategory = obj.optString("category", "").ifBlank {
                    when {
                        title.contains("tuition", true) -> "tuition"
                        title.contains("recall", true) -> "recall"
                        title.contains("yoga", true) || title.contains("meditation", true) || title.contains("tennis", true) -> "wellness"
                        duration > 0.0 -> "study"
                        else -> "routine"
                    }
                }
                RoutineBlock(
                    id = obj.optString("id", "blk_${idx + 1}"),
                    timeSlot = time,
                    title = title,
                    category = inferredCategory,
                    durationHours = duration,
                    isMaths = obj.optBoolean("isMaths", title.contains("math", true)),
                    isRecallBuffer = obj.optBoolean("isRecallBuffer", inferredCategory == "recall"),
                    isCustom = obj.optBoolean("isCustom", false),
                    subjectTag = obj.optString("subjectTag", "")
                )
            }
        } else {
            fallback.dailyRoutine
        }

        val subjArr = root.optJSONArray("subjectAllocation")
        val subjects = parseSubjectAllocation(subjArr, fallback.subjectAllocation)

        val examArr = root.optJSONArray("boardExamTimetable")
        val exams = if (examArr != null && examArr.length() > 0) {
            (0 until examArr.length()).mapNotNull { idx ->
                val obj = examArr.optJSONObject(idx) ?: return@mapNotNull null
                val subj = obj.optString("subject", "Exam ${idx + 1}")
                BoardExamItem(
                    id = obj.optString("id", "exam_${subj.lowercase().replace(" ", "_")}_$idx"),
                    subject = subj,
                    date = obj.optString("date", "2027-02-11"),
                    reportingTime = obj.optString("reportingTime", "10:30 AM"),
                    gapDaysBefore = obj.optInt("gapDaysBefore", 2),
                    gapGoal = obj.optString("gapGoal", "Targeted revision & past papers")
                )
            }
        } else {
            fallback.boardExamTimetable
        }

        val metadata = AppMetadata(
            appName = metaObj?.optString("appName", "44Days").orEmpty().ifBlank { "44Days" },
            studentName = metaObj?.optString("studentName", fallback.appMetadata.studentName).orEmpty().ifBlank { fallback.appMetadata.studentName },
            startDate = metaObj?.optString("startDate", schedule.firstOrNull()?.date ?: fallback.appMetadata.startDate).orEmpty(),
            targetDeadline = metaObj?.optString("targetDeadline", schedule.lastOrNull()?.date ?: fallback.appMetadata.targetDeadline).orEmpty(),
            totalDays = metaObj?.optInt("totalDays", schedule.size) ?: schedule.size,
            dailyStudyHoursTarget = metaObj?.optDouble("dailyStudyHoursTarget", 6.5) ?: 6.5,
            activeDayNumber = (metaObj?.optInt("activeDayNumber", fallback.appMetadata.activeDayNumber) ?: fallback.appMetadata.activeDayNumber)
                .coerceIn(1, schedule.size.coerceAtLeast(1)),
            version = metaObj?.optString("version", "1.0").orEmpty().ifBlank { "1.0" }
        )

        val progressObj = root.optJSONObject("userProgress")
        val progress = if (progressObj != null) {
            val statusMap = mutableMapOf<String, TaskStatus>()
            val statusesJson = progressObj.optJSONObject("taskStatuses")
            statusesJson?.keys()?.forEach { key ->
                val raw = statusesJson.optString(key, "PENDING")
                statusMap[key] = TaskStatus.entries.firstOrNull { it.name == raw } ?: TaskStatus.PENDING
            }

            val hoursMap = mutableMapOf<String, Double>()
            val hoursJson = progressObj.optJSONObject("loggedHoursBySubject")
            hoursJson?.keys()?.forEach { key ->
                hoursMap[key] = hoursJson.optDouble(key, 0.0).coerceAtLeast(0.0)
            }

            val unlocked = mutableSetOf("novice_planner")
            val unlockedArr = progressObj.optJSONArray("unlockedTitleIds")
            if (unlockedArr != null) {
                for (i in 0 until unlockedArr.length()) {
                    unlockedArr.optString(i).takeIf { it.isNotBlank() }?.let { unlocked.add(it) }
                }
            }

            val customArr = progressObj.optJSONArray("customTasks")
            val customTasks = if (customArr != null) {
                (0 until customArr.length()).mapNotNull { i ->
                    val c = customArr.optJSONObject(i) ?: return@mapNotNull null
                    CustomTask(
                        id = c.optString("id", "custom_$i"),
                        day = c.optInt("day", 1),
                        timeSlot = c.optString("timeSlot", "Flexible"),
                        title = c.optString("title", "Extra Study"),
                        subject = c.optString("subject", "General"),
                        durationHours = c.optDouble("durationHours", 1.0)
                    )
                }
            } else emptyList()

            val modeId = progressObj.optString("tuitionMode", TuitionSlotMode.AFTERNOON.id)
            val tuitionMode = TuitionSlotMode.entries.firstOrNull { it.id == modeId } ?: TuitionSlotMode.AFTERNOON

            val pulledSet = mutableSetOf<String>()
            val pulledArr = progressObj.optJSONArray("pulledForwardKeys")
            if (pulledArr != null) {
                for (i in 0 until pulledArr.length()) {
                    pulledArr.optString(i).takeIf { it.isNotBlank() }?.let { pulledSet.add(it) }
                }
            }

            val loggedLaterSet = mutableSetOf<String>()
            val loggedLaterArr = progressObj.optJSONArray("loggedLaterKeys")
            if (loggedLaterArr != null) {
                for (i in 0 until loggedLaterArr.length()) {
                    loggedLaterArr.optString(i).takeIf { it.isNotBlank() }?.let { loggedLaterSet.add(it) }
                }
            }

            val completedAtMap = mutableMapOf<String, Long>()
            val completedAtJson = progressObj.optJSONObject("completedAtMillis")
            completedAtJson?.keys()?.forEach { key ->
                val ts = completedAtJson.optLong(key, 0L)
                if (ts > 0L) completedAtMap[key] = ts
            }

            UserProgress(
                taskStatuses = statusMap,
                loggedLaterKeys = loggedLaterSet,
                completedAtMillis = completedAtMap,
                loggedHoursBySubject = hoursMap,
                bonusXp = progressObj.optInt("bonusXp", 0),
                completedMathsBlocks = progressObj.optInt("completedMathsBlocks", 0),
                speedFocusBonusCount = progressObj.optInt("speedFocusBonusCount", 0),
                pulledForwardKeys = pulledSet,
                clearedBacklogCount = progressObj.optInt("clearedBacklogCount", 0),
                currentStreak = progressObj.optInt("currentStreak", 0).coerceAtLeast(0),
                bestStreak = progressObj.optInt("bestStreak", 0).coerceAtLeast(0),
                lastStudyDate = progressObj.optString("lastStudyDate", ""),
                unlockedTitleIds = unlocked,
                equippedTitleId = progressObj.optString("equippedTitleId", "novice_planner").ifBlank { "novice_planner" },
                tuitionMode = tuitionMode,
                customTasks = customTasks,
                isDarkMode = progressObj.optBoolean("isDarkMode", true),
                eveningRemindersEnabled = progressObj.optBoolean("eveningRemindersEnabled", true),
                reminderSentForDate = progressObj.optString("reminderSentForDate", ""),
                lastCelebratedLevel = progressObj.optInt("lastCelebratedLevel", 1).coerceAtLeast(1)
            )
        } else {
            fallback.userProgress.copy(
                lastStudyDate = ""
            )
        }

        return StudyPlanData(
            appMetadata = metadata,
            dailyRoutine = routine,
            subjectAllocation = subjects,
            schedule44Days = schedule,
            boardExamTimetable = exams,
            userProgress = progress
        )
    }

    private fun parseSubjectAllocation(arr: JSONArray?, fallback: List<SubjectAllocation>): List<SubjectAllocation> {
        if (arr == null || arr.length() == 0) return fallback
        return (0 until arr.length()).mapNotNull { idx ->
            val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
            val name = obj.optString("subject", obj.optString("name", "")).trim()
            if (name.isEmpty()) return@mapNotNull null
            SubjectAllocation(
                subject = name,
                totalChapters = obj.optInt("totalChapters", obj.optInt("chapters", 8)).coerceAtLeast(1),
                targetHours = obj.optDouble("targetHours", obj.optDouble("hours", 30.0)).coerceAtLeast(1.0),
                priority = obj.optString("priority", "Core")
            )
        }.ifEmpty { fallback }
    }
}
