package com.momentum.core.domain

import com.momentum.core.model.RecurrenceType
import com.momentum.core.model.TaskInstance
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskOccurrence
import com.momentum.core.model.TaskStatus
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Expands base TaskItem templates + per-date TaskOccurrence override rows
 * into concrete TaskInstance values without ever mutating future instances
 * when one date is completed, skipped, or rescheduled.
 */
object RecurrenceEngine {

    fun occursOnBaseDate(task: TaskItem, targetDate: LocalDate): Boolean {
        if (task.isArchived) return false
        val anchorStr = task.scheduledDate ?: task.deadlineDate ?: DateUtils.epochToIsoDate(
            if (task.createdAtEpochMillis > 0L) task.createdAtEpochMillis else return false
        )
        val anchor = DateUtils.parseDate(anchorStr)
        if (targetDate.isBefore(anchor)) return false

        val endStr = task.recurrenceEndDate
        if (endStr != null && targetDate.isAfter(DateUtils.parseDate(endStr))) {
            return false
        }

        val interval = task.recurrenceInterval.coerceAtLeast(1)
        return when (task.recurrenceType) {
            RecurrenceType.NONE -> targetDate == anchor
            RecurrenceType.DAILY -> {
                val daysBetween = ChronoUnit.DAYS.between(anchor, targetDate)
                daysBetween % interval == 0L
            }
            RecurrenceType.WEEKDAYS -> {
                targetDate.dayOfWeek != DayOfWeek.SATURDAY &&
                    targetDate.dayOfWeek != DayOfWeek.SUNDAY
            }
            RecurrenceType.WEEKLY -> {
                val effectiveMask = if (task.recurrenceDaysMask != 0) {
                    task.recurrenceDaysMask
                } else {
                    DateUtils.dayBit(anchor.dayOfWeek)
                }
                val weeksBetween = ChronoUnit.WEEKS.between(
                    DateUtils.weekStart(anchor),
                    DateUtils.weekStart(targetDate)
                )
                weeksBetween % interval == 0L &&
                    (effectiveMask and DateUtils.dayBit(targetDate.dayOfWeek)) != 0
            }
            RecurrenceType.CUSTOM -> {
                if (task.recurrenceDaysMask != 0) {
                    val weeksBetween = ChronoUnit.WEEKS.between(
                        DateUtils.weekStart(anchor),
                        DateUtils.weekStart(targetDate)
                    )
                    weeksBetween % interval == 0L &&
                        (task.recurrenceDaysMask and DateUtils.dayBit(targetDate.dayOfWeek)) != 0
                } else {
                    val daysBetween = ChronoUnit.DAYS.between(anchor, targetDate)
                    daysBetween % interval == 0L
                }
            }
        }
    }

    /**
     * Generates all materialized task instances whose effectiveDate falls inside [startDate, endDate].
     * Handles occurrence overrides (reschedules, skips, per-day completion) cleanly.
     */
    fun expandInstancesInRange(
        tasks: List<TaskItem>,
        occurrences: List<TaskOccurrence>,
        startDate: LocalDate,
        endDate: LocalDate,
        includeSkipped: Boolean = false,
    ): List<TaskInstance> {
        if (endDate.isBefore(startDate)) return emptyList()
        val occurrencesByKey = occurrences.associateBy { "${it.taskId}::${it.occurrenceDate}" }
        val result = mutableListOf<TaskInstance>()
        val seenKeys = mutableSetOf<String>()

        for (task in tasks) {
            if (task.isArchived) continue

            if (!task.isRecurring) {
                val anchorStr = task.scheduledDate ?: task.deadlineDate
                    ?: DateUtils.epochToIsoDate(task.createdAtEpochMillis)
                val occ = occurrencesByKey["${task.id}::$anchorStr"]
                val effectiveDateStr = occ?.overrideDate ?: anchorStr
                val effectiveDate = DateUtils.parseDate(effectiveDateStr)
                if (!effectiveDate.isBefore(startDate) && !effectiveDate.isAfter(endDate)) {
                    val skipped = occ?.isSkipped == true
                    if (!skipped || includeSkipped) {
                        val instance = TaskInstance(
                            task = task,
                            occurrenceDate = anchorStr,
                            effectiveDate = effectiveDateStr,
                            effectiveTime = occ?.overrideTime ?: task.scheduledTime ?: task.deadlineTime,
                            status = occ?.status ?: task.status,
                            isSkipped = skipped,
                            isRecurringInstance = false,
                        )
                        result += instance
                        seenKeys += instance.key
                    }
                }
                continue
            }

            // 1. Regular generated occurrences within [startDate, endDate]
            var cursor = startDate
            while (!cursor.isAfter(endDate)) {
                if (occursOnBaseDate(task, cursor)) {
                    val occDateStr = DateUtils.formatIso(cursor)
                    val occ = occurrencesByKey["${task.id}::$occDateStr"]
                    val effectiveDateStr = occ?.overrideDate ?: occDateStr
                    val effectiveDate = DateUtils.parseDate(effectiveDateStr)
                    val skipped = occ?.isSkipped == true

                    if (!effectiveDate.isBefore(startDate) && !effectiveDate.isAfter(endDate) &&
                        (!skipped || includeSkipped)
                    ) {
                        val instance = TaskInstance(
                            task = task,
                            occurrenceDate = occDateStr,
                            effectiveDate = effectiveDateStr,
                            effectiveTime = occ?.overrideTime ?: task.scheduledTime ?: task.deadlineTime,
                            status = occ?.status ?: TaskStatus.TODO,
                            isSkipped = skipped,
                            isRecurringInstance = true,
                        )
                        if (seenKeys.add(instance.key)) {
                            result += instance
                        }
                    }
                }
                cursor = cursor.plusDays(1)
            }

            // 2. Rescheduled occurrences from outside [startDate, endDate] moved INTO this range
            for (occ in occurrences) {
                if (occ.taskId != task.id) continue
                val overrideStr = occ.overrideDate ?: continue
                val overrideDate = DateUtils.parseDate(overrideStr)
                if (!overrideDate.isBefore(startDate) && !overrideDate.isAfter(endDate)) {
                    val key = "${task.id}::${occ.occurrenceDate}"
                    val skipped = occ.isSkipped
                    if ((!skipped || includeSkipped) && seenKeys.add(key)) {
                        result += TaskInstance(
                            task = task,
                            occurrenceDate = occ.occurrenceDate,
                            effectiveDate = overrideStr,
                            effectiveTime = occ.overrideTime ?: task.scheduledTime ?: task.deadlineTime,
                            status = occ.status,
                            isSkipped = skipped,
                            isRecurringInstance = true,
                        )
                    }
                }
            }
        }

        return result.sortedWith(
            compareBy<TaskInstance> { it.effectiveDate }
                .thenBy { it.effectiveTime ?: "99:99" }
                .thenByDescending { it.task.priority.sortWeight }
                .thenBy { it.task.title.lowercase() }
        )
    }

    fun expandForDate(
        tasks: List<TaskItem>,
        occurrences: List<TaskOccurrence>,
        date: LocalDate,
        includeSkipped: Boolean = false,
    ): List<TaskInstance> = expandInstancesInRange(tasks, occurrences, date, date, includeSkipped)
}
