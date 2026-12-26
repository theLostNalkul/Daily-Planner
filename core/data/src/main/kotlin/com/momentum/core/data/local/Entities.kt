package com.momentum.core.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.momentum.core.model.AssessmentKind
import com.momentum.core.model.FreezeEventType
import com.momentum.core.model.RecurrenceType
import com.momentum.core.model.SubjectAccent
import com.momentum.core.model.TaskCategory
import com.momentum.core.model.TaskPriority
import com.momentum.core.model.TaskStatus

@Entity(
    tableName = "tasks",
    indices = [
        Index(value = ["scheduledDate"]),
        Index(value = ["deadlineDate"]),
        Index(value = ["category"]),
    ],
)
data class TaskEntity(
    @PrimaryKey val id: String,
    val title: String,
    val notes: String,
    val category: TaskCategory,
    val status: TaskStatus,
    val priority: TaskPriority,
    val scheduledDate: String?,
    val scheduledTime: String?,
    val deadlineDate: String?,
    val deadlineTime: String?,
    val reminderAtEpochMillis: Long?,
    val recurrenceType: RecurrenceType,
    val recurrenceInterval: Int,
    val recurrenceDaysMask: Int,
    val recurrenceEndDate: String?,
    val createdAtEpochMillis: Long,
    val updatedAtEpochMillis: Long,
    val isArchived: Boolean,
)

@Entity(
    tableName = "task_occurrences",
    primaryKeys = ["taskId", "occurrenceDate"],
    foreignKeys = [
        ForeignKey(
            entity = TaskEntity::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["taskId"]),
        Index(value = ["occurrenceDate"]),
        Index(value = ["overrideDate"]),
    ],
)
data class TaskOccurrenceEntity(
    val taskId: String,
    val occurrenceDate: String,
    val status: TaskStatus,
    val overrideDate: String?,
    val overrideTime: String?,
    val isSkipped: Boolean,
    val completedAtEpochMillis: Long?,
    val updatedAtEpochMillis: Long,
)

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val code: String,
    val instructor: String,
    val accent: SubjectAccent,
    val createdAtEpochMillis: Long,
)

@Entity(
    tableName = "syllabus_topics",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["subjectId"])],
)
data class SyllabusTopicEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val unitTitle: String,
    val topicTitle: String,
    val sortOrder: Int,
    val isCompleted: Boolean,
    val completedAtEpochMillis: Long?,
)

@Entity(
    tableName = "assessments",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["subjectId"])],
)
data class AssessmentEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val title: String,
    val kind: AssessmentKind,
    val earnedMarks: Double,
    val maxMarks: Double,
    val weightPercent: Double?,
    val date: String,
)

@Entity(
    tableName = "assignments",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["subjectId"]),
        Index(value = ["dueDate"]),
    ],
)
data class AssignmentEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val title: String,
    val notes: String,
    val dueDate: String,
    val dueTime: String?,
    val isCompleted: Boolean,
    val completedAtEpochMillis: Long?,
    val reminderAtEpochMillis: Long?,
)

@Entity(tableName = "academic_snapshots")
data class AcademicSnapshotEntity(
    @PrimaryKey val weekStartDate: String,
    val syllabusCompletionPct: Double?,
    val assessmentPerformancePct: Double?,
    val assignmentCompletionPct: Double?,
    val recordedAtEpochMillis: Long,
)

@Entity(tableName = "daily_health_logs")
data class DailyHealthLogEntity(
    @PrimaryKey val date: String,
    val wakeCompleted: Boolean,
    val exerciseCompleted: Boolean,
    val brushingCompleted: Boolean,
    val waterCompletedManual: Boolean,
    val studyMinutes: Int,
    val workoutMinutes: Int,
    val freezeUsed: Boolean,
    val freezeNote: String?,
    val updatedAtEpochMillis: Long,
)

@Entity(
    tableName = "water_entries",
    indices = [Index(value = ["date"])],
)
data class WaterEntryEntity(
    @PrimaryKey val id: String,
    val date: String,
    val amountMl: Int,
    val timestampEpochMillis: Long,
)

@Entity(tableName = "streak_freezes")
data class StreakFreezeEntity(
    @PrimaryKey val id: String,
    val type: FreezeEventType,
    val date: String,
    val delta: Int,
    val note: String,
    val createdAtEpochMillis: Long,
)

@Entity(
    tableName = "calendar_events",
    indices = [Index(value = ["date"])],
)
data class CalendarEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val date: String,
    val startTime: String?,
    val endTime: String?,
    val notes: String,
    val reminderAtEpochMillis: Long?,
    val createdAtEpochMillis: Long,
)
