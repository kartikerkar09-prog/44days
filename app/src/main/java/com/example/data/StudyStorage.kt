package com.example.data

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val TAG = "StudyStorage"
private const val STATE_FILENAME = "44days_state.json"

class StudyStorage(private val context: Context) {

    private val stateFile: File
        get() = File(context.filesDir, STATE_FILENAME)

    suspend fun load(): StudyPlanData = withContext(Dispatchers.IO) {
        try {
            if (!stateFile.exists()) {
                val defaultPlan = DefaultPlanData.createDefaultPlan()
                save(defaultPlan)
                return@withContext defaultPlan
            }
            val raw = stateFile.readText(Charsets.UTF_8)
            when (val result = AppStateJson.parseForImport(raw)) {
                is JsonImportParseResult.NativeMapped -> migrateLegacyDatesIfNeeded(result.plan)
                else -> DefaultPlanData.createDefaultPlan()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to load state from disk, using default plan", e)
            DefaultPlanData.createDefaultPlan()
        }
    }

    /**
     * Smoothly updates the old starter exam dates (Feb 11 template) to the exact
     * official Feb 8 - Feb 25 2027 IST board timetable without touching user progress.
     */
    private suspend fun migrateLegacyDatesIfNeeded(plan: StudyPlanData): StudyPlanData {
        var current = plan
        var changed = false

        val hasOldTemplateEnglish = current.boardExamTimetable.any {
            it.id == "exam_english" && it.date == "2027-02-11"
        }
        if (hasOldTemplateEnglish) {
            current = current.copy(
                appMetadata = current.appMetadata.copy(
                    targetDeadline = "2027-02-06",
                    version = "1.2"
                ),
                boardExamTimetable = DefaultPlanData.officialBoardExamTimetable()
            )
            changed = true
        }

        val firstDayDate = current.schedule44Days.firstOrNull()?.date
        if (current.appMetadata.startDate == "2026-12-25" || firstDayDate == "2026-12-25") {
            val anchored = DefaultPlanData.createDefaultPlan().schedule44Days
            val reanchored = current.schedule44Days.mapIndexed { idx, dayItem ->
                val ref = anchored.getOrNull(idx)
                if (ref != null) {
                    dayItem.copy(
                        date = ref.date,
                        dayOfWeek = ref.dayOfWeek,
                        isCheckpoint = ref.isCheckpoint,
                        isFinalRevision = ref.isFinalRevision
                    )
                } else dayItem
            }
            val cleanedLastStudy = if (current.userProgress.taskStatuses.values.none { it == TaskStatus.DONE }) {
                ""
            } else {
                current.userProgress.lastStudyDate
            }
            current = current.copy(
                appMetadata = current.appMetadata.copy(
                    startDate = "2026-12-26",
                    targetDeadline = "2027-02-06",
                    version = "1.2"
                ),
                schedule44Days = reanchored,
                userProgress = current.userProgress.copy(lastStudyDate = cleanedLastStudy)
            )
            changed = true
        }

        if (changed) save(current)
        return current
    }

    suspend fun save(plan: StudyPlanData) = withContext(Dispatchers.IO) {
        try {
            val serialized = AppStateJson.toJsonString(plan, pretty = false)
            val tmpFile = File(context.filesDir, "$STATE_FILENAME.tmp")
            tmpFile.writeText(serialized, Charsets.UTF_8)
            if (!tmpFile.renameTo(stateFile)) {
                stateFile.writeText(serialized, Charsets.UTF_8)
                tmpFile.delete()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to persist state", e)
        }
    }
}
