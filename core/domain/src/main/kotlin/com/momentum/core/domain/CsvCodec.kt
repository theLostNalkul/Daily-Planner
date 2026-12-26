package com.momentum.core.domain

import com.momentum.core.model.TaskItem

/**
 * Strict RFC-4180 CSV encoder for offline task exports.
 */
object CsvCodec {
    private val header = listOf(
        "id",
        "title",
        "notes",
        "category",
        "status",
        "priority",
        "scheduled_date",
        "scheduled_time",
        "deadline_date",
        "deadline_time",
        "recurrence_type",
        "recurrence_interval",
        "recurrence_days_mask",
        "recurrence_end_date",
        "is_archived",
        "created_at_epoch_ms",
        "updated_at_epoch_ms",
    )

    fun escapeField(raw: String): String {
        val needsQuotes = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
        if (!needsQuotes) return raw
        return "\"${raw.replace("\"", "\"\"")}\""
    }

    fun exportTasksCsv(tasks: List<TaskItem>): String {
        val sb = StringBuilder()
        sb.append(header.joinToString(",")).append("\r\n")
        for (t in tasks) {
            val row = listOf(
                t.id,
                t.title,
                t.notes,
                t.category.name,
                t.status.name,
                t.priority.name,
                t.scheduledDate.orEmpty(),
                t.scheduledTime.orEmpty(),
                t.deadlineDate.orEmpty(),
                t.deadlineTime.orEmpty(),
                t.recurrenceType.name,
                t.recurrenceInterval.toString(),
                t.recurrenceDaysMask.toString(),
                t.recurrenceEndDate.orEmpty(),
                t.isArchived.toString(),
                t.createdAtEpochMillis.toString(),
                t.updatedAtEpochMillis.toString(),
            )
            sb.append(row.joinToString(",") { escapeField(it) }).append("\r\n")
        }
        return sb.toString()
    }
}
