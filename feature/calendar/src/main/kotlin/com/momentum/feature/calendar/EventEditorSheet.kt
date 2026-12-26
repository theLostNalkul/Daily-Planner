package com.momentum.feature.calendar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.CalendarEventItem
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventEditorSheet(
    initialEvent: CalendarEventItem? = null,
    defaultDate: String = DateUtils.todayIso(),
    onDismiss: () -> Unit,
    onSave: (CalendarEventItem) -> Unit,
    onDelete: ((String) -> Unit)? = null,
) {
    var title by remember { mutableStateOf(initialEvent?.title ?: "") }
    var date by remember { mutableStateOf(initialEvent?.date ?: defaultDate) }
    var startTime by remember { mutableStateOf(initialEvent?.startTime ?: "") }
    var endTime by remember { mutableStateOf(initialEvent?.endTime ?: "") }
    var notes by remember { mutableStateOf(initialEvent?.notes ?: "") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
                text = if (initialEvent == null) "Add event" else "Edit event",
                style = DaybookTheme.typography.editorialHeadline,
                color = DaybookTheme.colors.inkPrimary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Title")
                DaybookTextField(value = title, onValueChange = { title = it }, placeholder = "e.g., Study group at library")
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Date")
                DaybookTextField(value = date, onValueChange = { date = it }, placeholder = "YYYY-MM-DD", textStyle = DaybookTheme.typography.monoBody)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Start time")
                    DaybookTextField(value = startTime, onValueChange = { startTime = it }, placeholder = "09:00", textStyle = DaybookTheme.typography.monoBody)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("End time")
                    DaybookTextField(value = endTime, onValueChange = { endTime = it }, placeholder = "10:30", textStyle = DaybookTheme.typography.monoBody)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Notes")
                DaybookTextField(value = notes, onValueChange = { notes = it }, placeholder = "Optional details", singleLine = false, minLines = 2)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (initialEvent != null && onDelete != null) {
                    DaybookSecondaryButton(
                        text = "Delete",
                        onClick = { onDelete(initialEvent.id); onDismiss() },
                        borderColor = DaybookTheme.colors.accentSignal,
                        contentColor = DaybookTheme.colors.accentSignal,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                DaybookSecondaryButton(text = "Cancel", onClick = onDismiss)
                DaybookPrimaryButton(
                    text = "Save event",
                    enabled = title.trim().isNotEmpty(),
                    onClick = {
                        val validDate = runCatching { DateUtils.parseDate(date.trim()); date.trim() }
                            .getOrElse { defaultDate }
                        onSave(
                            CalendarEventItem(
                                id = initialEvent?.id ?: UUID.randomUUID().toString(),
                                title = title.trim(),
                                date = validDate,
                                startTime = startTime.trim().takeIf { it.matches(Regex("^\\d{2}:\\d{2}$")) },
                                endTime = endTime.trim().takeIf { it.matches(Regex("^\\d{2}:\\d{2}$")) },
                                notes = notes.trim(),
                                reminderAtEpochMillis = initialEvent?.reminderAtEpochMillis,
                                createdAtEpochMillis = initialEvent?.createdAtEpochMillis ?: System.currentTimeMillis(),
                            )
                        )
                        onDismiss()
                    },
                )
            }
        }
    }
}
