package com.momentum.core.data.repository

import androidx.room.withTransaction
import com.momentum.core.data.local.AcademicDao
import com.momentum.core.data.local.CalendarDao
import com.momentum.core.data.local.HealthDao
import com.momentum.core.data.local.MomentumDatabase
import com.momentum.core.data.local.TaskDao
import com.momentum.core.data.local.toEntity
import com.momentum.core.data.local.toModel
import com.momentum.core.data.preferences.PreferencesRepository
import com.momentum.core.domain.AnalyticsCalculator
import com.momentum.core.domain.CsvCodec
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.AcademicSnapshot
import com.momentum.core.model.AssessmentItem
import com.momentum.core.model.AssignmentItem
import com.momentum.core.model.CalendarEventItem
import com.momentum.core.model.DailyHealthLog
import com.momentum.core.model.FreezeEventType
import com.momentum.core.model.GlobalSearchResult
import com.momentum.core.model.LocalBackupBundle
import com.momentum.core.model.MomentumPreferences
import com.momentum.core.model.SearchResultType
import com.momentum.core.model.StreakFreezeEvent
import com.momentum.core.model.SubjectItem
import com.momentum.core.model.SyllabusTopicItem
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskOccurrence
import com.momentum.core.model.TaskStatus
import com.momentum.core.model.WaterEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MomentumRepository @Inject constructor(
    private val database: MomentumDatabase,
    private val taskDao: TaskDao,
    private val academicDao: AcademicDao,
    private val healthDao: HealthDao,
    private val calendarDao: CalendarDao,
    private val preferencesRepository: PreferencesRepository,
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val preferences: Flow<MomentumPreferences> = preferencesRepository.preferences
    val tasks: Flow<List<TaskItem>> = taskDao.observeTasks().map { list -> list.map { it.toModel() } }
    val taskOccurrences: Flow<List<TaskOccurrence>> =
        taskDao.observeOccurrences().map { list -> list.map { it.toModel() } }
    val subjects: Flow<List<SubjectItem>> = academicDao.observeSubjects().map { list -> list.map { it.toModel() } }
    val syllabusTopics: Flow<List<SyllabusTopicItem>> =
        academicDao.observeSyllabusTopics().map { list -> list.map { it.toModel() } }
    val assessments: Flow<List<AssessmentItem>> =
        academicDao.observeAssessments().map { list -> list.map { it.toModel() } }
    val assignments: Flow<List<AssignmentItem>> =
        academicDao.observeAssignments().map { list -> list.map { it.toModel() } }
    val academicSnapshots: Flow<List<AcademicSnapshot>> =
        academicDao.observeSnapshots().map { list -> list.map { it.toModel() } }
    val dailyHealthLogs: Flow<List<DailyHealthLog>> =
        healthDao.observeDailyLogs().map { list -> list.map { it.toModel() } }
    val waterEntries: Flow<List<WaterEntry>> =
        healthDao.observeWaterEntries().map { list -> list.map { it.toModel() } }
    val streakFreezes: Flow<List<StreakFreezeEvent>> =
        healthDao.observeStreakFreezes().map { list -> list.map { it.toModel() } }
    val calendarEvents: Flow<List<CalendarEventItem>> =
        calendarDao.observeEvents().map { list -> list.map { it.toModel() } }

    suspend fun updatePreferences(transform: (MomentumPreferences) -> MomentumPreferences) {
        preferencesRepository.update(transform)
    }

    // ---- Tasks & Recurring Instance Isolation ----
    suspend fun saveTask(task: TaskItem) {
        val now = System.currentTimeMillis()
        val withTimestamps = task.copy(
            id = task.id.ifBlank { UUID.randomUUID().toString() },
            createdAtEpochMillis = if (task.createdAtEpochMillis > 0L) task.createdAtEpochMillis else now,
            updatedAtEpochMillis = now,
        )
        taskDao.upsertTask(withTimestamps.toEntity())
    }

    suspend fun deleteTask(taskId: String) {
        taskDao.deleteTaskById(taskId)
    }

    /**
     * Completes or updates status for ONLY the specified occurrenceDate.
     * For recurring tasks, future occurrences remain completely untouched.
     */
    suspend fun setTaskOccurrenceStatus(
        taskId: String,
        occurrenceDate: String,
        status: TaskStatus,
    ) {
        val now = System.currentTimeMillis()
        val base = taskDao.getTaskById(taskId)?.toModel() ?: return
        if (!base.isRecurring) {
            taskDao.upsertTask(base.copy(status = status, updatedAtEpochMillis = now).toEntity())
            val existingOcc = taskDao.getOccurrence(taskId, occurrenceDate)
            if (existingOcc != null) {
                taskDao.upsertOccurrence(
                    existingOcc.copy(
                        status = status,
                        completedAtEpochMillis = if (status == TaskStatus.COMPLETED) now else null,
                        updatedAtEpochMillis = now,
                    )
                )
            }
        } else {
            val existing = taskDao.getOccurrence(taskId, occurrenceDate)
            taskDao.upsertOccurrence(
                TaskOccurrence(
                    taskId = taskId,
                    occurrenceDate = occurrenceDate,
                    status = status,
                    overrideDate = existing?.overrideDate,
                    overrideTime = existing?.overrideTime,
                    isSkipped = false,
                    completedAtEpochMillis = if (status == TaskStatus.COMPLETED) now else null,
                    updatedAtEpochMillis = now,
                ).toEntity()
            )
        }
    }

    suspend fun rescheduleOccurrence(
        taskId: String,
        occurrenceDate: String,
        newDate: String,
        newTime: String? = null,
    ) {
        val now = System.currentTimeMillis()
        val base = taskDao.getTaskById(taskId)?.toModel() ?: return
        if (!base.isRecurring) {
            taskDao.upsertTask(
                base.copy(
                    scheduledDate = newDate,
                    scheduledTime = newTime ?: base.scheduledTime,
                    updatedAtEpochMillis = now,
                ).toEntity()
            )
        } else {
            val existing = taskDao.getOccurrence(taskId, occurrenceDate)
            taskDao.upsertOccurrence(
                TaskOccurrence(
                    taskId = taskId,
                    occurrenceDate = occurrenceDate,
                    status = existing?.status ?: TaskStatus.TODO,
                    overrideDate = newDate,
                    overrideTime = newTime ?: existing?.overrideTime,
                    isSkipped = existing?.isSkipped ?: false,
                    completedAtEpochMillis = existing?.completedAtEpochMillis,
                    updatedAtEpochMillis = now,
                ).toEntity()
            )
        }
    }

    suspend fun skipOccurrence(taskId: String, occurrenceDate: String) {
        val now = System.currentTimeMillis()
        val existing = taskDao.getOccurrence(taskId, occurrenceDate)
        taskDao.upsertOccurrence(
            TaskOccurrence(
                taskId = taskId,
                occurrenceDate = occurrenceDate,
                status = existing?.status ?: TaskStatus.TODO,
                overrideDate = existing?.overrideDate,
                overrideTime = existing?.overrideTime,
                isSkipped = true,
                completedAtEpochMillis = null,
                updatedAtEpochMillis = now,
            ).toEntity()
        )
    }

    // ---- Academics ----
    suspend fun saveSubject(subject: SubjectItem) {
        val now = System.currentTimeMillis()
        academicDao.upsertSubject(
            subject.copy(
                id = subject.id.ifBlank { UUID.randomUUID().toString() },
                createdAtEpochMillis = if (subject.createdAtEpochMillis > 0L) subject.createdAtEpochMillis else now,
            ).toEntity()
        )
    }

    suspend fun deleteSubject(subjectId: String) = academicDao.deleteSubject(subjectId)

    suspend fun saveSyllabusTopic(topic: SyllabusTopicItem) {
        val now = System.currentTimeMillis()
        academicDao.upsertSyllabusTopic(
            topic.copy(
                id = topic.id.ifBlank { UUID.randomUUID().toString() },
                completedAtEpochMillis = if (topic.isCompleted) (topic.completedAtEpochMillis ?: now) else null,
            ).toEntity()
        )
        recordCurrentWeekAcademicSnapshot()
    }

    suspend fun deleteSyllabusTopic(id: String) {
        academicDao.deleteSyllabusTopic(id)
        recordCurrentWeekAcademicSnapshot()
    }

    suspend fun saveAssessment(assessment: AssessmentItem) {
        academicDao.upsertAssessment(
            assessment.copy(id = assessment.id.ifBlank { UUID.randomUUID().toString() }).toEntity()
        )
        recordCurrentWeekAcademicSnapshot()
    }

    suspend fun deleteAssessment(id: String) {
        academicDao.deleteAssessment(id)
        recordCurrentWeekAcademicSnapshot()
    }

    suspend fun saveAssignment(assignment: AssignmentItem) {
        val now = System.currentTimeMillis()
        academicDao.upsertAssignment(
            assignment.copy(
                id = assignment.id.ifBlank { UUID.randomUUID().toString() },
                completedAtEpochMillis = if (assignment.isCompleted) (assignment.completedAtEpochMillis ?: now) else null,
            ).toEntity()
        )
        recordCurrentWeekAcademicSnapshot()
    }

    suspend fun deleteAssignment(id: String) {
        academicDao.deleteAssignment(id)
        recordCurrentWeekAcademicSnapshot()
    }

    suspend fun recordCurrentWeekAcademicSnapshot() {
        val weekStart = DateUtils.formatIso(DateUtils.weekStart(LocalDate.now()))
        val metrics = AnalyticsCalculator.computeAcademicMetrics(
            topics = academicDao.getAllSyllabusTopics().map { it.toModel() },
            assessments = academicDao.getAllAssessments().map { it.toModel() },
            assignments = academicDao.getAllAssignments().map { it.toModel() },
        )
        if (metrics.syllabusTotal == 0 && metrics.assessmentCount == 0 && metrics.assignmentTotal == 0) {
            return
        }
        academicDao.upsertSnapshot(
            AcademicSnapshot(
                weekStartDate = weekStart,
                syllabusCompletionPct = metrics.syllabusCompletionPct,
                assessmentPerformancePct = metrics.assessmentPerformancePct,
                assignmentCompletionPct = metrics.assignmentCompletionPct,
                recordedAtEpochMillis = System.currentTimeMillis(),
            ).toEntity()
        )
    }

    // ---- Health, Hydration & Streak Freezes ----
    suspend fun updateDailyLog(date: String, transform: (DailyHealthLog) -> DailyHealthLog) {
        val existing = healthDao.getDailyLog(date)?.toModel() ?: DailyHealthLog(date = date)
        val updated = transform(existing).copy(
            date = date,
            updatedAtEpochMillis = System.currentTimeMillis(),
        )
        healthDao.upsertDailyLog(updated.toEntity())
    }

    suspend fun addWaterEntry(date: String, amountMl: Int) {
        if (amountMl <= 0) return
        val now = System.currentTimeMillis()
        healthDao.upsertWaterEntry(
            WaterEntry(
                id = UUID.randomUUID().toString(),
                date = date,
                amountMl = amountMl,
                timestampEpochMillis = now,
            ).toEntity()
        )
        // Auto-mark water complete once target ml is reached
        val target = preferencesRepository.getSnapshot().waterTargetMl
        val total = healthDao.getAllWaterEntries()
            .asSequence()
            .filter { it.date == date }
            .sumOf { it.amountMl }
        if (total >= target) {
            updateDailyLog(date) { it.copy(waterCompletedManual = true) }
        }
    }

    suspend fun deleteWaterEntry(entryId: String, date: String) {
        healthDao.deleteWaterEntry(entryId)
        val target = preferencesRepository.getSnapshot().waterTargetMl
        val total = healthDao.getAllWaterEntries()
            .asSequence()
            .filter { it.date == date }
            .sumOf { it.amountMl }
        if (total < target) {
            updateDailyLog(date) { it.copy(waterCompletedManual = false) }
        }
    }

    suspend fun useStreakFreeze(date: String, note: String = "Streak freeze applied"): Boolean {
        return database.withTransaction {
            val allFreezes = healthDao.getAllStreakFreezes()
            val balance = allFreezes.sumOf { it.delta }
            val existing = healthDao.getDailyLog(date)?.toModel() ?: DailyHealthLog(date = date)
            if (existing.freezeUsed || balance <= 0) return@withTransaction false
            val now = System.currentTimeMillis()
            healthDao.upsertDailyLog(
                existing.copy(
                    freezeUsed = true,
                    freezeNote = note,
                    updatedAtEpochMillis = now,
                ).toEntity()
            )
            healthDao.upsertStreakFreeze(
                StreakFreezeEvent(
                    id = UUID.randomUUID().toString(),
                    type = FreezeEventType.USED,
                    date = date,
                    delta = -1,
                    note = note,
                    createdAtEpochMillis = now,
                ).toEntity()
            )
            true
        }
    }

    /**
     * Evaluates weekly earned freezes (>= 80% habit consistency in a completed ISO week, cap 5)
     * and optionally auto-applies a freeze to yesterday if the user missed check-in at EOD.
     */
    suspend fun evaluateStreakFreezeAutomation(today: LocalDate = LocalDate.now()): String? {
        val prefs = preferencesRepository.getSnapshot()
        var message: String? = null
        database.withTransaction {
            val allFreezes = healthDao.getAllStreakFreezes().map { it.toModel() }
            val logsByDate = healthDao.getAllDailyLogs().associate { it.date to it.toModel() }
            var balance = allFreezes.sumOf { it.delta }.coerceAtLeast(0)
            val now = System.currentTimeMillis()

            // 1. Check previous completed full ISO week for >= 80% habit consistency
            val lastWeekStart = DateUtils.weekStart(today).minusWeeks(1)
            val earnId = "earned-week-${DateUtils.formatIso(lastWeekStart)}"
            val alreadyEarned = allFreezes.any { it.id == earnId }
            if (!alreadyEarned && balance < MAX_STORED_FREEZES) {
                var done = 0
                var hasAnyLog = false
                repeat(7) { offset ->
                    val log = logsByDate[DateUtils.formatIso(lastWeekStart.plusDays(offset.toLong()))]
                    if (log != null) {
                        hasAnyLog = true
                        if (log.wakeCompleted) done++
                        if (log.exerciseCompleted) done++
                        if (log.brushingCompleted) done++
                    }
                }
                val consistencyPct = (done.toDouble() / 21.0) * 100.0
                if (hasAnyLog && consistencyPct >= 80.0) {
                    healthDao.upsertStreakFreeze(
                        StreakFreezeEvent(
                            id = earnId,
                            type = FreezeEventType.EARNED,
                            date = DateUtils.formatIso(lastWeekStart.plusDays(6)),
                            delta = 1,
                            note = "Earned: ${consistencyPct.toInt()}% habit consistency week of ${DateUtils.formatIso(lastWeekStart)}",
                            createdAtEpochMillis = now,
                        ).toEntity()
                    )
                    balance++
                    message = "Earned +1 streak freeze for ${consistencyPct.toInt()}% weekly consistency."
                }
            }

            // 2. Auto-apply freeze for yesterday at EOD if enabled and user missed check-in
            if (prefs.autoApplyStreakFreeze && balance > 0) {
                val yesterday = today.minusDays(1)
                val yesterdayStr = DateUtils.formatIso(yesterday)
                val dayBeforeStr = DateUtils.formatIso(today.minusDays(2))
                val yesterdayLog = logsByDate[yesterdayStr]
                val dayBeforeLog = logsByDate[dayBeforeStr]
                val hadActiveStreak = dayBeforeLog != null &&
                    (dayBeforeLog.wakeCompleted || dayBeforeLog.exerciseCompleted || dayBeforeLog.brushingCompleted || dayBeforeLog.freezeUsed)
                val missedYesterday = yesterdayLog == null ||
                    (!yesterdayLog.wakeCompleted && !yesterdayLog.exerciseCompleted && !yesterdayLog.brushingCompleted && !yesterdayLog.freezeUsed)

                if (hadActiveStreak && missedYesterday) {
                    val base = yesterdayLog ?: DailyHealthLog(date = yesterdayStr)
                    healthDao.upsertDailyLog(
                        base.copy(
                            freezeUsed = true,
                            freezeNote = "Auto-applied for missed check-in",
                            updatedAtEpochMillis = now,
                        ).toEntity()
                    )
                    healthDao.upsertStreakFreeze(
                        StreakFreezeEvent(
                            id = "auto-freeze-$yesterdayStr",
                            type = FreezeEventType.USED,
                            date = yesterdayStr,
                            delta = -1,
                            note = "Auto-applied for missed check-in on $yesterdayStr",
                            createdAtEpochMillis = now,
                        ).toEntity()
                    )
                    if (message == null) {
                        message = "Auto-applied streak freeze for missed check-in on $yesterdayStr."
                    }
                }
            }
        }
        return message
    }

    companion object {
        const val MAX_STORED_FREEZES = 5
    }

    // ---- Calendar Events ----
    suspend fun saveEvent(event: CalendarEventItem) {
        val now = System.currentTimeMillis()
        calendarDao.upsertEvent(
            event.copy(
                id = event.id.ifBlank { UUID.randomUUID().toString() },
                createdAtEpochMillis = if (event.createdAtEpochMillis > 0L) event.createdAtEpochMillis else now,
            ).toEntity()
        )
    }

    suspend fun deleteEvent(eventId: String) = calendarDao.deleteEvent(eventId)

    // ---- Global Offline Search ----
    suspend fun searchAll(query: String): List<GlobalSearchResult> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        val results = mutableListOf<GlobalSearchResult>()

        taskDao.getAllTasks().filter { !it.isArchived }.forEach { t ->
            if (t.title.lowercase().contains(q) || t.notes.lowercase().contains(q) || t.category.label.lowercase().contains(q)) {
                results += GlobalSearchResult(
                    id = "task::${t.id}",
                    title = t.title,
                    subtitle = "${t.category.label}${t.deadlineDate?.let { " · Due $it" } ?: ""}",
                    type = SearchResultType.TASK,
                    date = t.scheduledDate ?: t.deadlineDate,
                    targetId = t.id,
                )
            }
        }
        val subjectsMap = academicDao.getAllSubjects().associateBy { it.id }
        subjectsMap.values.forEach { s ->
            if (s.name.lowercase().contains(q) || s.code.lowercase().contains(q) || s.instructor.lowercase().contains(q)) {
                results += GlobalSearchResult(
                    id = "subject::${s.id}",
                    title = s.name,
                    subtitle = listOf(s.code, s.instructor).filter { it.isNotBlank() }.joinToString(" · ").ifBlank { "Subject" },
                    type = SearchResultType.SUBJECT,
                    targetId = s.id,
                )
            }
        }
        academicDao.getAllAssignments().forEach { a ->
            if (a.title.lowercase().contains(q) || a.notes.lowercase().contains(q)) {
                val subj = subjectsMap[a.subjectId]?.name ?: "Academics"
                results += GlobalSearchResult(
                    id = "assignment::${a.id}",
                    title = a.title,
                    subtitle = "$subj · Due ${a.dueDate}",
                    type = SearchResultType.ASSIGNMENT,
                    date = a.dueDate,
                    targetId = a.subjectId,
                )
            }
        }
        calendarDao.getAllEvents().forEach { e ->
            if (e.title.lowercase().contains(q) || e.notes.lowercase().contains(q)) {
                results += GlobalSearchResult(
                    id = "event::${e.id}",
                    title = e.title,
                    subtitle = "${e.date}${e.startTime?.let { " · $it" } ?: ""}",
                    type = SearchResultType.EVENT,
                    date = e.date,
                    targetId = e.id,
                )
            }
        }
        healthDao.getAllDailyLogs().forEach { l ->
            val summary = "Study ${l.studyMinutes}m · Workout ${l.workoutMinutes}m${l.freezeNote?.let { " · $it" } ?: ""}"
            if (l.date.contains(q) || summary.lowercase().contains(q)) {
                results += GlobalSearchResult(
                    id = "log::${l.date}",
                    title = "Daily log · ${l.date}",
                    subtitle = summary,
                    type = SearchResultType.DAILY_LOG,
                    date = l.date,
                    targetId = l.date,
                )
            }
        }
        return results
    }

    // ---- Offline Exports & Atomic Backup/Restore ----
    suspend fun exportTasksCsv(): String {
        val allTasks = taskDao.getAllTasks().map { it.toModel() }
        return CsvCodec.exportTasksCsv(allTasks)
    }

    suspend fun exportFullBackupJson(): String {
        val bundle = LocalBackupBundle(
            exportedAtEpochMillis = System.currentTimeMillis(),
            preferences = preferencesRepository.getSnapshot(),
            tasks = taskDao.getAllTasks().map { it.toModel() },
            taskOccurrences = taskDao.getAllOccurrences().map { it.toModel() },
            subjects = academicDao.getAllSubjects().map { it.toModel() },
            syllabusTopics = academicDao.getAllSyllabusTopics().map { it.toModel() },
            assessments = academicDao.getAllAssessments().map { it.toModel() },
            assignments = academicDao.getAllAssignments().map { it.toModel() },
            academicSnapshots = academicDao.getAllSnapshots().map { it.toModel() },
            dailyHealthLogs = healthDao.getAllDailyLogs().map { it.toModel() },
            waterEntries = healthDao.getAllWaterEntries().map { it.toModel() },
            streakFreezes = healthDao.getAllStreakFreezes().map { it.toModel() },
            calendarEvents = calendarDao.getAllEvents().map { it.toModel() },
        )
        return json.encodeToString(bundle)
    }

    suspend fun restoreFullBackupJson(rawJson: String): Result<Int> = runCatching {
        val bundle = json.decodeFromString<LocalBackupBundle>(rawJson)
        database.withTransaction {
            // Clear children before parents for clean FK safety
            taskDao.clearOccurrences()
            taskDao.clearTasks()
            academicDao.clearSyllabusTopics()
            academicDao.clearAssessments()
            academicDao.clearAssignments()
            academicDao.clearSnapshots()
            academicDao.clearSubjects()
            healthDao.clearWaterEntries()
            healthDao.clearDailyLogs()
            healthDao.clearStreakFreezes()
            calendarDao.clearEvents()

            taskDao.insertAllTasks(bundle.tasks.map { it.toEntity() })
            taskDao.insertAllOccurrences(bundle.taskOccurrences.map { it.toEntity() })
            academicDao.insertAllSubjects(bundle.subjects.map { it.toEntity() })
            academicDao.insertAllSyllabusTopics(bundle.syllabusTopics.map { it.toEntity() })
            academicDao.insertAllAssessments(bundle.assessments.map { it.toEntity() })
            academicDao.insertAllAssignments(bundle.assignments.map { it.toEntity() })
            academicDao.insertAllSnapshots(bundle.academicSnapshots.map { it.toEntity() })
            healthDao.insertAllDailyLogs(bundle.dailyHealthLogs.map { it.toEntity() })
            healthDao.insertAllWaterEntries(bundle.waterEntries.map { it.toEntity() })
            healthDao.insertAllStreakFreezes(bundle.streakFreezes.map { it.toEntity() })
            calendarDao.insertAllEvents(bundle.calendarEvents.map { it.toEntity() })
        }
        preferencesRepository.replaceAll(bundle.preferences)
        bundle.tasks.size + bundle.subjects.size + bundle.assignments.size + bundle.calendarEvents.size
    }
}
