package com.momentum.feature.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.components.DaybookChip
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.RecurrenceType
import com.momentum.core.model.TaskCategory
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskPriority
import com.momentum.core.model.TaskStatus
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TaskEditorSheet(
    initialTask: TaskItem? = null,
    defaultDate: String = DateUtils.todayIso(),
    onDismiss: () -> Unit,
    onSave: (TaskItem) -> Unit,
    onDelete: ((String) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf(initialTask?.title ?: "") }
    var notes by remember { mutableStateOf(initialTask?.notes ?: "") }
    var category by remember { mutableStateOf(initialTask?.category ?: TaskCategory.GENERAL) }
    var status by remember { mutableStateOf(initialTask?.status ?: TaskStatus.TODO) }
    var priority by remember { mutableStateOf(initialTask?.priority ?: TaskPriority.MEDIUM) }
    var scheduledDate by remember { mutableStateOf(initialTask?.scheduledDate ?: defaultDate) }
    var scheduledTime by remember { mutableStateOf(initialTask?.scheduledTime ?: "") }
    var deadlineDate by remember { mutableStateOf(initialTask?.deadlineDate ?: "") }
    var recurrenceType by remember { mutableStateOf(initialTask?.recurrenceType ?: RecurrenceType.NONE) }
    var recurrenceInterval by remember { mutableStateOf((initialTask?.recurrenceInterval ?: 1).toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DaybookTheme.colors.bgSurface1,
        shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (initialTask == null) "New task" else "Edit task",
                style = DaybookTheme.typography.editorialHeadline,
                color = DaybookTheme.colors.inkPrimary,
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Title")
                DaybookTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = "e.g., Complete OS lab report",
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Notes")
                DaybookTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    placeholder = "Optional context or checklist notes",
                    singleLine = false,
                    minLines = 2,
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Category")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TaskCategory.entries.forEach { cat ->
                        DaybookChip(
                            label = cat.label,
                            selected = category == cat,
                            onClick = { category = cat },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Status")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TaskStatus.entries.forEach { s ->
                        DaybookChip(
                            label = s.label,
                            selected = status == s,
                            onClick = { status = s },
                            selectedAccent = DaybookTheme.colors.accentSage,
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Priority")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TaskPriority.entries.forEach { p ->
                        DaybookChip(
                            label = p.label,
                            selected = priority == p,
                            onClick = { priority = p },
                            selectedAccent = DaybookTheme.colors.accentOchre,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Scheduled date")
                    DaybookTextField(
                        value = scheduledDate,
                        onValueChange = { scheduledDate = it },
                        placeholder = "YYYY-MM-DD",
                        textStyle = DaybookTheme.typography.monoBody,
                    )
                }
                Column(modifier = Modifier.weight(0.8f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Time")
                    DaybookTextField(
                        value = scheduledTime,
                        onValueChange = { scheduledTime = it },
                        placeholder = "HH:mm",
                        textStyle = DaybookTheme.typography.monoBody,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Deadline (optional)")
                    DaybookTextField(
                        value = deadlineDate,
                        onValueChange = { deadlineDate = it },
                        placeholder = "YYYY-MM-DD",
                        textStyle = DaybookTheme.typography.monoBody,
                    )
                }
                Row(
                    modifier = Modifier.padding(top = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DaybookChip(
                        label = "Today",
                        selected = scheduledDate == DateUtils.todayIso(),
                        onClick = { scheduledDate = DateUtils.todayIso() },
                    )
                    DaybookChip(
                        label = "+1d",
                        selected = false,
                        onClick = {
                            scheduledDate = DateUtils.formatIso(LocalDate.now().plusDays(1))
                        },
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Recurrence rule")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    RecurrenceType.entries.forEach { r ->
                        DaybookChip(
                            label = r.label,
                            selected = recurrenceType == r,
                            onClick = { recurrenceType = r },
                            selectedAccent = DaybookTheme.colors.accentSlate,
                        )
                    }
                }
                if (recurrenceType == RecurrenceType.CUSTOM) {
                    Spacer(modifier = Modifier.height(4.dp))
                    DaybookTextField(
                        value = recurrenceInterval,
                        onValueChange = { v -> recurrenceInterval = v.filter { it.isDigit() } },
                        placeholder = "Repeat every N days (e.g. 3)",
                        textStyle = DaybookTheme.typography.monoBody,
                    )
                }
                if (recurrenceType != RecurrenceType.NONE) {
                    Text(
                        text = "Completing or rescheduling one occurrence leaves all future instances untouched.",
                        style = DaybookTheme.typography.bodySmall,
                        color = DaybookTheme.colors.inkSecondary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (initialTask != null && onDelete != null) {
                    DaybookSecondaryButton(
                        text = "Delete",
                        onClick = {
                            onDelete(initialTask.id)
                            onDismiss()
                        },
                        borderColor = DaybookTheme.colors.accentSignal,
                        contentColor = DaybookTheme.colors.accentSignal,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                DaybookSecondaryButton(text = "Cancel", onClick = onDismiss)
                DaybookPrimaryButton(
                    text = "Save task",
                    enabled = title.trim().isNotEmpty(),
                    onClick = {
                        val validDate = runCatching { DateUtils.parseDate(scheduledDate.trim()); scheduledDate.trim() }
                            .getOrElse { DateUtils.todayIso() }
                        val validDeadline = deadlineDate.trim().takeIf { d ->
                            d.isNotEmpty() && runCatching { DateUtils.parseDate(d) }.isSuccess
                        }
                        val validTime = scheduledTime.trim().takeIf { it.matches(Regex("^\\d{2}:\\d{2}$")) }
                        val now = System.currentTimeMillis()
                        val item = TaskItem(
                            id = initialTask?.id ?: UUID.randomUUID().toString(),
                            title = title.trim(),
                            notes = notes.trim(),
                            category = category,
                            status = status,
                            priority = priority,
                            scheduledDate = validDate,
                            scheduledTime = validTime,
                            deadlineDate = validDeadline,
                            deadlineTime = initialTask?.deadlineTime,
                            reminderAtEpochMillis = initialTask?.reminderAtEpochMillis,
                            recurrenceType = recurrenceType,
                            recurrenceInterval = recurrenceInterval.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                            recurrenceDaysMask = initialTask?.recurrenceDaysMask ?: 0,
                            recurrenceEndDate = initialTask?.recurrenceEndDate,
                            createdAtEpochMillis = initialTask?.createdAtEpochMillis ?: now,
                            updatedAtEpochMillis = now,
                            isArchived = false,
                        )
                        onSave(item)
                        onDismiss()
                    },
                )
            }
        }
    }
}
