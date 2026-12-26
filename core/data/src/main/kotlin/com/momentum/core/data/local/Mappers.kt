package com.momentum.core.data.local

import com.momentum.core.model.AcademicSnapshot
import com.momentum.core.model.AssessmentItem
import com.momentum.core.model.AssignmentItem
import com.momentum.core.model.CalendarEventItem
import com.momentum.core.model.DailyHealthLog
import com.momentum.core.model.StreakFreezeEvent
import com.momentum.core.model.SubjectItem
import com.momentum.core.model.SyllabusTopicItem
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskOccurrence
import com.momentum.core.model.WaterEntry

fun TaskEntity.toModel() = TaskItem(
    id = id, title = title, notes = notes, category = category, status = status,
    priority = priority, scheduledDate = scheduledDate, scheduledTime = scheduledTime,
    deadlineDate = deadlineDate, deadlineTime = deadlineTime,
    reminderAtEpochMillis = reminderAtEpochMillis, recurrenceType = recurrenceType,
    recurrenceInterval = recurrenceInterval, recurrenceDaysMask = recurrenceDaysMask,
    recurrenceEndDate = recurrenceEndDate, createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis, isArchived = isArchived,
)

fun TaskItem.toEntity() = TaskEntity(
    id = id, title = title, notes = notes, category = category, status = status,
    priority = priority, scheduledDate = scheduledDate, scheduledTime = scheduledTime,
    deadlineDate = deadlineDate, deadlineTime = deadlineTime,
    reminderAtEpochMillis = reminderAtEpochMillis, recurrenceType = recurrenceType,
    recurrenceInterval = recurrenceInterval, recurrenceDaysMask = recurrenceDaysMask,
    recurrenceEndDate = recurrenceEndDate, createdAtEpochMillis = createdAtEpochMillis,
    updatedAtEpochMillis = updatedAtEpochMillis, isArchived = isArchived,
)

fun TaskOccurrenceEntity.toModel() = TaskOccurrence(
    taskId = taskId, occurrenceDate = occurrenceDate, status = status,
    overrideDate = overrideDate, overrideTime = overrideTime, isSkipped = isSkipped,
    completedAtEpochMillis = completedAtEpochMillis, updatedAtEpochMillis = updatedAtEpochMillis,
)

fun TaskOccurrence.toEntity() = TaskOccurrenceEntity(
    taskId = taskId, occurrenceDate = occurrenceDate, status = status,
    overrideDate = overrideDate, overrideTime = overrideTime, isSkipped = isSkipped,
    completedAtEpochMillis = completedAtEpochMillis, updatedAtEpochMillis = updatedAtEpochMillis,
)

fun SubjectEntity.toModel() = SubjectItem(
    id = id, name = name, code = code, instructor = instructor, accent = accent,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun SubjectItem.toEntity() = SubjectEntity(
    id = id, name = name, code = code, instructor = instructor, accent = accent,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun SyllabusTopicEntity.toModel() = SyllabusTopicItem(
    id = id, subjectId = subjectId, unitTitle = unitTitle, topicTitle = topicTitle,
    sortOrder = sortOrder, isCompleted = isCompleted, completedAtEpochMillis = completedAtEpochMillis,
)

fun SyllabusTopicItem.toEntity() = SyllabusTopicEntity(
    id = id, subjectId = subjectId, unitTitle = unitTitle, topicTitle = topicTitle,
    sortOrder = sortOrder, isCompleted = isCompleted, completedAtEpochMillis = completedAtEpochMillis,
)

fun AssessmentEntity.toModel() = AssessmentItem(
    id = id, subjectId = subjectId, title = title, kind = kind,
    earnedMarks = earnedMarks, maxMarks = maxMarks, weightPercent = weightPercent, date = date,
)

fun AssessmentItem.toEntity() = AssessmentEntity(
    id = id, subjectId = subjectId, title = title, kind = kind,
    earnedMarks = earnedMarks, maxMarks = maxMarks, weightPercent = weightPercent, date = date,
)

fun AssignmentEntity.toModel() = AssignmentItem(
    id = id, subjectId = subjectId, title = title, notes = notes, dueDate = dueDate,
    dueTime = dueTime, isCompleted = isCompleted, completedAtEpochMillis = completedAtEpochMillis,
    reminderAtEpochMillis = reminderAtEpochMillis,
)

fun AssignmentItem.toEntity() = AssignmentEntity(
    id = id, subjectId = subjectId, title = title, notes = notes, dueDate = dueDate,
    dueTime = dueTime, isCompleted = isCompleted, completedAtEpochMillis = completedAtEpochMillis,
    reminderAtEpochMillis = reminderAtEpochMillis,
)

fun AcademicSnapshotEntity.toModel() = AcademicSnapshot(
    weekStartDate = weekStartDate, syllabusCompletionPct = syllabusCompletionPct,
    assessmentPerformancePct = assessmentPerformancePct,
    assignmentCompletionPct = assignmentCompletionPct, recordedAtEpochMillis = recordedAtEpochMillis,
)

fun AcademicSnapshot.toEntity() = AcademicSnapshotEntity(
    weekStartDate = weekStartDate, syllabusCompletionPct = syllabusCompletionPct,
    assessmentPerformancePct = assessmentPerformancePct,
    assignmentCompletionPct = assignmentCompletionPct, recordedAtEpochMillis = recordedAtEpochMillis,
)

fun DailyHealthLogEntity.toModel() = DailyHealthLog(
    date = date, wakeCompleted = wakeCompleted, exerciseCompleted = exerciseCompleted,
    brushingCompleted = brushingCompleted, waterCompletedManual = waterCompletedManual,
    studyMinutes = studyMinutes, workoutMinutes = workoutMinutes, freezeUsed = freezeUsed,
    freezeNote = freezeNote, updatedAtEpochMillis = updatedAtEpochMillis,
)

fun DailyHealthLog.toEntity() = DailyHealthLogEntity(
    date = date, wakeCompleted = wakeCompleted, exerciseCompleted = exerciseCompleted,
    brushingCompleted = brushingCompleted, waterCompletedManual = waterCompletedManual,
    studyMinutes = studyMinutes, workoutMinutes = workoutMinutes, freezeUsed = freezeUsed,
    freezeNote = freezeNote, updatedAtEpochMillis = updatedAtEpochMillis,
)

fun WaterEntryEntity.toModel() = WaterEntry(
    id = id, date = date, amountMl = amountMl, timestampEpochMillis = timestampEpochMillis,
)

fun WaterEntry.toEntity() = WaterEntryEntity(
    id = id, date = date, amountMl = amountMl, timestampEpochMillis = timestampEpochMillis,
)

fun StreakFreezeEntity.toModel() = StreakFreezeEvent(
    id = id, type = type, date = date, delta = delta, note = note,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun StreakFreezeEvent.toEntity() = StreakFreezeEntity(
    id = id, type = type, date = date, delta = delta, note = note,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun CalendarEventEntity.toModel() = CalendarEventItem(
    id = id, title = title, date = date, startTime = startTime, endTime = endTime,
    notes = notes, reminderAtEpochMillis = reminderAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
)

fun CalendarEventItem.toEntity() = CalendarEventEntity(
    id = id, title = title, date = date, startTime = startTime, endTime = endTime,
    notes = notes, reminderAtEpochMillis = reminderAtEpochMillis,
    createdAtEpochMillis = createdAtEpochMillis,
)
