package com.example.ai

import android.util.Log
import com.example.data.AppStateJson
import com.example.data.StudyPlanData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "GeminiTimetableService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_INLINE_PDF_BYTES = 18 * 1024 * 1024 // Stay comfortably below 20MB inline limit

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class GeminiTimetableService {

    private val studyPlanSchema: Schema = Schema.obj(
        properties = mapOf(
            "appMetadata" to Schema.obj(
                properties = mapOf(
                    "appName" to Schema.string(description = "Always 44Days"),
                    "studentName" to Schema.string(description = "Student name if found, else Scholar"),
                    "startDate" to Schema.string(description = "Start date in YYYY-MM-DD"),
                    "targetDeadline" to Schema.string(description = "Target syllabus finish date in YYYY-MM-DD"),
                    "totalDays" to Schema.integer(description = "Total study days, e.g. 44"),
                    "dailyStudyHoursTarget" to Schema.double(description = "Target daily study hours, e.g. 6.5")
                )
            ),
            "dailyRoutine" to Schema.array(
                description = "Daily routine time blocks",
                items = Schema.obj(
                    properties = mapOf(
                        "timeSlot" to Schema.string(description = "Time window e.g. 7:00 AM - 9:00 AM"),
                        "title" to Schema.string(description = "Activity or study block name"),
                        "category" to Schema.enumeration(
                            values = listOf("routine", "study", "tuition", "wellness", "recall"),
                            description = "Block type"
                        ),
                        "durationHours" to Schema.double(description = "Study hours duration, 0.0 for breaks/tuition"),
                        "isMaths" to Schema.boolean(description = "True if daily maths block"),
                        "isRecallBuffer" to Schema.boolean(description = "True if evening active recall buffer")
                    )
                )
            ),
            "subjectAllocation" to Schema.array(
                description = "Subjects with estimated total chapters and target study hours",
                items = Schema.obj(
                    properties = mapOf(
                        "subject" to Schema.string(),
                        "totalChapters" to Schema.integer(),
                        "targetHours" to Schema.double(),
                        "priority" to Schema.string()
                    )
                )
            ),
            "schedule44Days" to Schema.array(
                description = "Day-by-day rotation schedule",
                items = Schema.obj(
                    properties = mapOf(
                        "day" to Schema.integer(),
                        "date" to Schema.string(description = "YYYY-MM-DD"),
                        "dayOfWeek" to Schema.string(description = "Mon/Tue/Wed/Thu/Fri/Sat/Sun"),
                        "mathsFocus" to Schema.string(description = "Daily maths topic or drill"),
                        "rotatedSubject" to Schema.string(description = "Subject name or Checkpoint/Revision"),
                        "rotatedFocus" to Schema.string(description = "Specific chapters or tasks"),
                        "isCheckpoint" to Schema.boolean(description = "True for weekly recall checkpoints")
                    )
                )
            ),
            "boardExamTimetable" to Schema.array(
                description = "Official board exam schedule",
                items = Schema.obj(
                    properties = mapOf(
                        "subject" to Schema.string(),
                        "date" to Schema.string(description = "YYYY-MM-DD"),
                        "reportingTime" to Schema.string(description = "e.g. 10:30 AM"),
                        "gapDaysBefore" to Schema.integer(),
                        "gapGoal" to Schema.string(description = "Revision goal for gap days before exam")
                    )
                )
            )
        )
    )

    private fun structuredConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = studyPlanSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = structuredConfig(ThinkingLevel.LOW)
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredConfig(ThinkingLevel.MINIMAL)
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun parsePdfTimetable(pdfBytes: ByteArray, currentPlan: StudyPlanData): StudyPlanData {
        require(pdfBytes.isNotEmpty()) { "Selected PDF file is empty." }
        require(pdfBytes.size <= MAX_INLINE_PDF_BYTES) { "PDF exceeds 18 MB limit. Please upload a smaller timetable PDF." }

        val instruction = """
            Extract the complete study timetable and board exam plan from the attached PDF into the exact JSON schema.
            Preserve:
            - Daily study blocks (timeSlot, title, category, durationHours, isMaths, isRecallBuffer)
            - Day-by-day rotation schedule (up to 44 days: day, date in YYYY-MM-DD, dayOfWeek, mathsFocus, rotatedSubject, rotatedFocus, isCheckpoint)
            - Weekly recall checkpoints (isCheckpoint: true) and final revision day
            - Subject allocation (Maths, Accountancy, Economics, Co-operation, Hindi, English, or subjects present in PDF)
            - Official board exam timetable (subject, date YYYY-MM-DD, reportingTime, gapDaysBefore, gapGoal)
            If dates or fields are partially missing, infer logically from context starting ${currentPlan.appMetadata.startDate}.
        """.trimIndent()

        val promptContent = content {
            inlineData(pdfBytes, "application/pdf")
            text(instruction)
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response while parsing the PDF.")
        }
        val jsonObj = JSONObject(jsonText)
        return AppStateJson.mapNativeSchema(jsonObj, currentPlan)
    }

    suspend fun parseTextOrUnrecognizedJson(
        rawText: String,
        isJsonConversion: Boolean,
        currentPlan: StudyPlanData
    ): StudyPlanData {
        val clipped = rawText.trim().take(48_000)
        require(clipped.isNotEmpty()) { "Input text is empty." }

        val taskHeader = if (isJsonConversion) {
            "Convert this unrecognized JSON study backup into the exact 44Days schema while preserving all schedules, dates, subjects, chapters, routine blocks, and exams."
        } else {
            "Parse the following study timetable text/notes into the exact 44Days schema with daily routine blocks, day-by-day rotation schedule, subject allocation, and board exam timetable."
        }

        val prompt = """
            $taskHeader
            Current fallback startDate: ${currentPlan.appMetadata.startDate}
            Current fallback targetDeadline: ${currentPlan.appMetadata.targetDeadline}

            INPUT:
            $clipped
        """.trimIndent()

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response.")
        }
        val jsonObj = JSONObject(jsonText)
        return AppStateJson.mapNativeSchema(jsonObj, currentPlan)
    }
}
