package com.momentum.feature.academics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import com.momentum.core.designsystem.components.DaybookChip
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.AssessmentItem
import com.momentum.core.model.AssessmentKind
import com.momentum.core.model.AssignmentItem
import com.momentum.core.model.SubjectAccent
import com.momentum.core.model.SubjectItem
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectEditorSheet(
    initialSubject: SubjectItem? = null,
    onDismiss: () -> Unit,
    onSave: (SubjectItem) -> Unit,
) {
    var name by remember { mutableStateOf(initialSubject?.name ?: "") }
    var code by remember { mutableStateOf(initialSubject?.code ?: "") }
    var instructor by remember { mutableStateOf(initialSubject?.instructor ?: "") }
    var accent by remember { mutableStateOf(initialSubject?.accent ?: SubjectAccent.OCHRE) }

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
                text = if (initialSubject == null) "Add subject" else "Edit subject",
                style = DaybookTheme.typography.editorialHeadline,
                color = DaybookTheme.colors.inkPrimary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Subject name")
                DaybookTextField(value = name, onValueChange = { name = it }, placeholder = "e.g., Operating Systems")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Code")
                    DaybookTextField(value = code, onValueChange = { code = it }, placeholder = "CS-301", textStyle = DaybookTheme.typography.monoBody)
                }
                Column(modifier = Modifier.weight(1.4f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Instructor (optional)")
                    DaybookTextField(value = instructor, onValueChange = { instructor = it }, placeholder = "Prof. Rao")
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Accent mark")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SubjectAccent.entries.forEach { a ->
                        DaybookChip(label = a.label.substringBefore(' '), selected = accent == a, onClick = { accent = a })
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Spacer(modifier = Modifier.weight(1f))
                DaybookSecondaryButton(text = "Cancel", onClick = onDismiss)
                DaybookPrimaryButton(
                    text = "Save subject",
                    enabled = name.trim().isNotEmpty(),
                    onClick = {
                        onSave(
                            SubjectItem(
                                id = initialSubject?.id ?: UUID.randomUUID().toString(),
                                name = name.trim(),
                                code = code.trim(),
                                instructor = instructor.trim(),
                                accent = accent,
                                createdAtEpochMillis = initialSubject?.createdAtEpochMillis ?: System.currentTimeMillis(),
                            )
                        )
                        onDismiss()
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentEditorSheet(
    subjects: List<SubjectItem>,
    preselectedSubjectId: String? = null,
    onDismiss: () -> Unit,
    onSave: (AssignmentItem) -> Unit,
) {
    var selectedSubjectId by remember {
        mutableStateOf(preselectedSubjectId ?: subjects.firstOrNull()?.id.orEmpty())
    }
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(DateUtils.todayIso()) }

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
                text = "New assignment",
                style = DaybookTheme.typography.editorialHeadline,
                color = DaybookTheme.colors.inkPrimary,
            )
            if (subjects.isEmpty()) {
                Text(
                    text = "Add a subject first before creating assignments.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.accentSignal,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Subject")
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        subjects.forEach { s ->
                            DaybookChip(
                                label = s.name,
                                selected = selectedSubjectId == s.id,
                                onClick = { selectedSubjectId = s.id },
                                selectedAccent = DaybookTheme.colors.accentOchre,
                            )
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Title")
                DaybookTextField(value = title, onValueChange = { title = it }, placeholder = "e.g., Problem Set 4")
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Due date")
                DaybookTextField(value = dueDate, onValueChange = { dueDate = it }, placeholder = "YYYY-MM-DD", textStyle = DaybookTheme.typography.monoBody)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Notes")
                DaybookTextField(value = notes, onValueChange = { notes = it }, placeholder = "Optional instructions", singleLine = false, minLines = 2)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Spacer(modifier = Modifier.weight(1f))
                DaybookSecondaryButton(text = "Cancel", onClick = onDismiss)
                DaybookPrimaryButton(
                    text = "Save",
                    enabled = title.trim().isNotEmpty() && selectedSubjectId.isNotEmpty(),
                    onClick = {
                        val validDue = runCatching { DateUtils.parseDate(dueDate.trim()); dueDate.trim() }
                            .getOrElse { DateUtils.todayIso() }
                        onSave(
                            AssignmentItem(
                                id = UUID.randomUUID().toString(),
                                subjectId = selectedSubjectId,
                                title = title.trim(),
                                notes = notes.trim(),
                                dueDate = validDue,
                            )
                        )
                        onDismiss()
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssessmentEditorSheet(
    subjectId: String,
    onDismiss: () -> Unit,
    onSave: (AssessmentItem) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf(AssessmentKind.EXAM) }
    var earned by remember { mutableStateOf("") }
    var maxMarks by remember { mutableStateOf("100") }
    var weight by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(DateUtils.todayIso()) }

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
                text = "Record assessment",
                style = DaybookTheme.typography.editorialHeadline,
                color = DaybookTheme.colors.inkPrimary,
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Title")
                DaybookTextField(value = title, onValueChange = { title = it }, placeholder = "e.g., Midterm Exam")
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MicroLabel("Type")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AssessmentKind.entries.forEach { k ->
                        DaybookChip(label = k.label, selected = kind == k, onClick = { kind = k })
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Earned marks")
                    DaybookTextField(value = earned, onValueChange = { earned = it }, placeholder = "42", textStyle = DaybookTheme.typography.monoBody)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Max marks")
                    DaybookTextField(value = maxMarks, onValueChange = { maxMarks = it }, placeholder = "50", textStyle = DaybookTheme.typography.monoBody)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Weight % (opt)")
                    DaybookTextField(value = weight, onValueChange = { weight = it }, placeholder = "e.g., 30", textStyle = DaybookTheme.typography.monoBody)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MicroLabel("Date")
                    DaybookTextField(value = date, onValueChange = { date = it }, placeholder = "YYYY-MM-DD", textStyle = DaybookTheme.typography.monoBody)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Spacer(modifier = Modifier.weight(1f))
                DaybookSecondaryButton(text = "Cancel", onClick = onDismiss)
                DaybookPrimaryButton(
                    text = "Save",
                    enabled = title.trim().isNotEmpty() && (maxMarks.toDoubleOrNull() ?: 0.0) > 0.0,
                    onClick = {
                        val validDate = runCatching { DateUtils.parseDate(date.trim()); date.trim() }
                            .getOrElse { DateUtils.todayIso() }
                        onSave(
                            AssessmentItem(
                                id = UUID.randomUUID().toString(),
                                subjectId = subjectId,
                                title = title.trim(),
                                kind = kind,
                                earnedMarks = earned.toDoubleOrNull() ?: 0.0,
                                maxMarks = (maxMarks.toDoubleOrNull() ?: 100.0).coerceAtLeast(1.0),
                                weightPercent = weight.toDoubleOrNull()?.takeIf { it > 0.0 },
                                date = validDate,
                            )
                        )
                        onDismiss()
                    },
                )
            }
        }
    }
}
