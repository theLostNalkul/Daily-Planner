package com.momentum.core.model

import kotlinx.serialization.Serializable

@Serializable
data class TaskItem(
    val id: String,
    val title: String,
    val notes: String = "",
    val category: TaskCategory = TaskCategory.GENERAL,
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val scheduledDate: String? = null,
    val scheduledTime: String? = null,
    val deadlineDate: String? = null,
    val deadlineTime: String? = null,
    val reminderAtEpochMillis: Long? = null,
    val recurrenceType: RecurrenceType = RecurrenceType.NONE,
    val recurrenceInterval: Int = 1,
    val recurrenceDaysMask: Int = 0, // Mon=1, Tue=2, Wed=4, Thu=8, Fri=16, Sat=32, Sun=64
    val recurrenceEndDate: String? = null,
    val createdAtEpochMillis: Long = 0L,
    val updatedAtEpochMillis: Long = 0L,
    val isArchived: Boolean = false,
) {
    val isRecurring: Boolean get() = recurrenceType != RecurrenceType.NONE
}

@Serializable
data class TaskOccurrence(
    val taskId: String,
    val occurrenceDate: String, // YYYY-MM-DD (the original scheduled occurrence key)
    val status: TaskStatus = TaskStatus.TODO,
    val overrideDate: String? = null,
    val overrideTime: String? = null,
    val isSkipped: Boolean = false,
    val completedAtEpochMillis: Long? = null,
    val updatedAtEpochMillis: Long = 0L,
)

/**
 * Materialized view of a single task instance for a specific calendar date.
 * For non-recurring tasks, occurrenceDate equals scheduledDate ?: deadlineDate ?: createdDate.
 * For recurring tasks, mutations update only TaskOccurrence for (taskId, occurrenceDate).
 */
data class TaskInstance(
    val task: TaskItem,
    val occurrenceDate: String,
    val effectiveDate: String,
    val effectiveTime: String?,
    val status: TaskStatus,
    val isSkipped: Boolean,
    val isRecurringInstance: Boolean,
) {
    val isCompleted: Boolean get() = status == TaskStatus.COMPLETED
    val key: String get() = "${task.id}::$occurrenceDate"
}

@Serializable
data class SubjectItem(
    val id: String,
    val name: String,
    val code: String = "",
    val instructor: String = "",
    val accent: SubjectAccent = SubjectAccent.OCHRE,
    val createdAtEpochMillis: Long = 0L,
)

@Serializable
data class SyllabusTopicItem(
    val id: String,
    val subjectId: String,
    val unitTitle: String,
    val topicTitle: String,
    val sortOrder: Int = 0,
    val isCompleted: Boolean = false,
    val completedAtEpochMillis: Long? = null,
)

@Serializable
data class AssessmentItem(
    val id: String,
    val subjectId: String,
    val title: String,
    val kind: AssessmentKind = AssessmentKind.EXAM,
    val earnedMarks: Double = 0.0,
    val maxMarks: Double = 100.0,
    val weightPercent: Double? = null,
    val date: String,
)

@Serializable
data class AssignmentItem(
    val id: String,
    val subjectId: String,
    val title: String,
    val notes: String = "",
    val dueDate: String,
    val dueTime: String? = null,
    val isCompleted: Boolean = false,
    val completedAtEpochMillis: Long? = null,
    val reminderAtEpochMillis: Long? = null,
)

@Serializable
data class AcademicSnapshot(
    val weekStartDate: String, // ISO Monday YYYY-MM-DD
    val syllabusCompletionPct: Double?,
    val assessmentPerformancePct: Double?,
    val assignmentCompletionPct: Double?,
    val recordedAtEpochMillis: Long,
)

/**
 * Deliberately separate academic metrics — never blended into one score.
 */
data class AcademicMetrics(
    val syllabusCompleted: Int,
    val syllabusTotal: Int,
    val syllabusCompletionPct: Double?,
    val assessmentCount: Int,
    val assessmentPerformancePct: Double?,
    val assignmentCompleted: Int,
    val assignmentTotal: Int,
    val assignmentCompletionPct: Double?,
)

@Serializable
data class DailyHealthLog(
    val date: String, // YYYY-MM-DD
    val wakeCompleted: Boolean = false,
    val exerciseCompleted: Boolean = false,
    val brushingCompleted: Boolean = false,
    val waterCompletedManual: Boolean = false,
    val studyMinutes: Int = 0,
    val workoutMinutes: Int = 0,
    val freezeUsed: Boolean = false,
    val freezeNote: String? = null,
    val updatedAtEpochMillis: Long = 0L,
)

@Serializable
data class WaterEntry(
    val id: String,
    val date: String,
    val amountMl: Int,
    val timestampEpochMillis: Long,
)

@Serializable
data class StreakFreezeEvent(
    val id: String,
    val type: FreezeEventType,
    val date: String,
    val delta: Int,
    val note: String = "",
    val createdAtEpochMillis: Long = 0L,
)

@Serializable
data class CalendarEventItem(
    val id: String,
    val title: String,
    val date: String,
    val startTime: String? = null,
    val endTime: String? = null,
    val notes: String = "",
    val reminderAtEpochMillis: Long? = null,
    val createdAtEpochMillis: Long = 0L,
)

@Serializable
data class MomentumPreferences(
    val wakeTarget: String = "07:00",
    val bedtimeTarget: String = "22:30",
    val waterTargetMl: Int = 3000,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val customAccentHex: String? = null,
    val autoApplyStreakFreeze: Boolean = true,
    val hasCompletedOnboarding: Boolean = false,
    val enabledModules: Set<FocusModule> = FocusModule.entries.toSet(),
    val hasCompletedWalkthrough: Boolean = false,
    val soundEffectsEnabled: Boolean = true,
    val customIconPreviewUri: String? = null,
    val remindersEnabled: Boolean = false,
    val channelWakeEnabled: Boolean = true,
    val channelBedtimeEnabled: Boolean = true,
    val channelHydrationEnabled: Boolean = true,
    val channelDeadlinesEnabled: Boolean = true,
    val channelEventsEnabled: Boolean = true,
    val hydrationIntervalMinutes: Int = 120,
    val lastSnapshotWeek: String? = null,
)

@Serializable
data class LocalBackupBundle(
    val schemaVersion: Int = 1,
    val exportedAtEpochMillis: Long,
    val appName: String = "Momentum",
    val preferences: MomentumPreferences,
    val tasks: List<TaskItem>,
    val taskOccurrences: List<TaskOccurrence>,
    val subjects: List<SubjectItem>,
    val syllabusTopics: List<SyllabusTopicItem>,
    val assessments: List<AssessmentItem>,
    val assignments: List<AssignmentItem>,
    val academicSnapshots: List<AcademicSnapshot>,
    val dailyHealthLogs: List<DailyHealthLog>,
    val waterEntries: List<WaterEntry>,
    val streakFreezes: List<StreakFreezeEvent>,
    val calendarEvents: List<CalendarEventItem>,
)
