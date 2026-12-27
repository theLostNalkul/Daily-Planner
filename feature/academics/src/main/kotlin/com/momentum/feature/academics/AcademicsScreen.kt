package com.momentum.feature.academics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentum.core.designsystem.components.DaybookCheckBox
import com.momentum.core.designsystem.components.DaybookEmptyState
import com.momentum.core.designsystem.components.DaybookHairlineProgressBar
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.SubjectAccent
import com.momentum.core.model.SyllabusTopicItem
import java.util.UUID
import kotlin.math.roundToInt

private enum class DetailTab(val label: String) {
    SYLLABUS("Syllabus"),
    ASSESSMENTS("Assessments"),
    ASSIGNMENTS("Assignments"),
}

@Composable
fun AcademicsScreen(
    modifier: Modifier = Modifier,
    viewModel: AcademicsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddSubject by remember { mutableStateOf(false) }
    var showAddAssignment by remember { mutableStateOf(false) }
    var showAddAssessmentFor by remember { mutableStateOf<String?>(null) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent),
    ) {
        val isWide = maxWidth >= 600.dp

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                SubjectListPane(
                    state = state,
                    onSelectSubject = viewModel::selectSubject,
                    onAddSubject = { showAddSubject = true },
                    onAddAssignment = { showAddAssignment = true },
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight(),
                )
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(DaybookTheme.colors.borderHairline),
                )
                Box(
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                ) {
                    val selected = state.selectedSummary ?: state.summaries.firstOrNull()
                    if (selected == null) {
                        Box(modifier = Modifier.padding(24.dp)) {
                            DaybookEmptyState(
                                message = "Select a subject to inspect details.",
                                subtitle = "Syllabus, Assessments, and Assignments remain deliberately separate.",
                            )
                        }
                    } else {
                        SubjectDetailPane(
                            summary = selected,
                            showBackButton = false,
                            onBack = {},
                            onDeleteSubject = { viewModel.deleteSubject(selected.subject.id) },
                            onAddTopic = { unit, title ->
                                viewModel.saveTopic(
                                    SyllabusTopicItem(
                                        id = UUID.randomUUID().toString(),
                                        subjectId = selected.subject.id,
                                        unitTitle = unit.ifBlank { "General" },
                                        topicTitle = title,
                                        sortOrder = selected.topics.size,
                                    )
                                )
                            },
                            onToggleTopic = viewModel::toggleTopic,
                            onDeleteTopic = viewModel::deleteTopic,
                            onAddAssessment = { showAddAssessmentFor = selected.subject.id },
                            onDeleteAssessment = viewModel::deleteAssessment,
                            onAddAssignment = { showAddAssignment = true },
                            onToggleAssignment = viewModel::toggleAssignment,
                            onDeleteAssignment = viewModel::deleteAssignment,
                        )
                    }
                }
            }
        } else {
            val selected = state.selectedSummary
            if (selected != null) {
                SubjectDetailPane(
                    summary = selected,
                    showBackButton = true,
                    onBack = { viewModel.selectSubject(null) },
                    onDeleteSubject = { viewModel.deleteSubject(selected.subject.id) },
                    onAddTopic = { unit, title ->
                        viewModel.saveTopic(
                            SyllabusTopicItem(
                                id = UUID.randomUUID().toString(),
                                subjectId = selected.subject.id,
                                unitTitle = unit.ifBlank { "General" },
                                topicTitle = title,
                                sortOrder = selected.topics.size,
                            )
                        )
                    },
                    onToggleTopic = viewModel::toggleTopic,
                    onDeleteTopic = viewModel::deleteTopic,
                    onAddAssessment = { showAddAssessmentFor = selected.subject.id },
                    onDeleteAssessment = viewModel::deleteAssessment,
                    onAddAssignment = { showAddAssignment = true },
                    onToggleAssignment = viewModel::toggleAssignment,
                    onDeleteAssignment = viewModel::deleteAssignment,
                )
            } else {
                SubjectListPane(
                    state = state,
                    onSelectSubject = viewModel::selectSubject,
                    onAddSubject = { showAddSubject = true },
                    onAddAssignment = { showAddAssignment = true },
                )
            }
        }
    }

    if (showAddSubject) {
        SubjectEditorSheet(
            onDismiss = { showAddSubject = false },
            onSave = viewModel::saveSubject,
        )
    }
    if (showAddAssignment) {
        AssignmentEditorSheet(
            subjects = state.summaries.map { it.subject },
            preselectedSubjectId = state.selectedSubjectId,
            onDismiss = { showAddAssignment = false },
            onSave = viewModel::saveAssignment,
        )
    }
    showAddAssessmentFor?.let { subjectId ->
        AssessmentEditorSheet(
            subjectId = subjectId,
            onDismiss = { showAddAssessmentFor = null },
            onSave = viewModel::saveAssessment,
        )
    }
}

@Composable
private fun SubjectListPane(
    state: AcademicsUiState,
    onSelectSubject: (String) -> Unit,
    onAddSubject: () -> Unit,
    onAddAssignment: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Track subjects with clarity.",
                    style = DaybookTheme.typography.editorialHeadline,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Text(
                    text = "Syllabus, assessments, and assignments remain separate metrics.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DaybookPrimaryButton(text = "+ Subject", onClick = onAddSubject)
                    DaybookSecondaryButton(text = "+ Assignment", onClick = onAddAssignment)
                }
            }
        }

        if (state.summaries.isEmpty()) {
            item {
                DaybookEmptyState(
                    message = "Add a subject to begin.",
                    subtitle = "Organize syllabus topics, exam marks, and due assignments independently.",
                )
            }
        } else {
            items(state.summaries, key = { it.subject.id }) { summary ->
                val accentColor = when (summary.subject.accent) {
                    SubjectAccent.SLATE -> DaybookTheme.colors.accentSlate
                    SubjectAccent.OCHRE -> DaybookTheme.colors.accentOchre
                    SubjectAccent.SAGE -> DaybookTheme.colors.accentSage
                    SubjectAccent.SIGNAL -> DaybookTheme.colors.accentSignal
                }
                val isSelected = state.selectedSubjectId == summary.subject.id
                HairlineCard(
                    onClick = { onSelectSubject(summary.subject.id) },
                    borderColor = if (isSelected) DaybookTheme.colors.accentSignal else DaybookTheme.colors.borderHairline,
                    borderWidth = if (isSelected) 1.5.dp else 1.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(1.dp))
                                .background(accentColor),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = summary.subject.name,
                                style = DaybookTheme.typography.cardTitle,
                                color = DaybookTheme.colors.inkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val meta = listOf(summary.subject.code, summary.subject.instructor)
                                .filter { it.isNotBlank() }
                                .joinToString(" · ")
                            if (meta.isNotEmpty()) {
                                Text(
                                    text = meta,
                                    style = DaybookTheme.typography.monoSmall,
                                    color = DaybookTheme.colors.inkSecondary,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    // 3 strictly separate micro-progress rows
                    SeparateMetricBar(
                        label = "Syllabus",
                        pct = summary.metrics.syllabusCompletionPct,
                        color = DaybookTheme.colors.accentOchre,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SeparateMetricBar(
                        label = "Assessments",
                        pct = summary.metrics.assessmentPerformancePct,
                        color = DaybookTheme.colors.accentSlate,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SeparateMetricBar(
                        label = "Assignments",
                        pct = summary.metrics.assignmentCompletionPct,
                        color = DaybookTheme.colors.accentSage,
                    )
                }
            }
        }
    }
}

@Composable
private fun SeparateMetricBar(
    label: String,
    pct: Double?,
    color: androidx.compose.ui.graphics.Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MicroLabel(text = label, color = DaybookTheme.colors.inkSecondary)
            Text(
                text = pct?.let { "${it.roundToInt()}%" } ?: "—",
                style = DaybookTheme.typography.monoSmall,
                color = DaybookTheme.colors.inkPrimary,
            )
        }
        DaybookHairlineProgressBar(
            progress = ((pct ?: 0.0) / 100.0).toFloat(),
            fillColor = color,
            height = 3.dp,
        )
    }
}

@Composable
private fun SubjectDetailPane(
    summary: SubjectSummary,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onDeleteSubject: () -> Unit,
    onAddTopic: (unit: String, title: String) -> Unit,
    onToggleTopic: (SyllabusTopicItem) -> Unit,
    onDeleteTopic: (String) -> Unit,
    onAddAssessment: () -> Unit,
    onDeleteAssessment: (String) -> Unit,
    onAddAssignment: () -> Unit,
    onToggleAssignment: (com.momentum.core.model.AssignmentItem) -> Unit,
    onDeleteAssignment: (String) -> Unit,
) {
    var activeTab by remember(summary.subject.id) { mutableStateOf(DetailTab.SYLLABUS) }
    var unitInput by remember { mutableStateOf("") }
    var topicInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        // Detail Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (showBackButton) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Back to subjects",
                            tint = DaybookTheme.colors.inkPrimary,
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    if (summary.subject.code.isNotBlank()) MicroLabel(summary.subject.code)
                    Text(
                        text = summary.subject.name,
                        style = DaybookTheme.typography.editorialHeadline,
                        color = DaybookTheme.colors.inkPrimary,
                    )
                }
                IconButton(onClick = onDeleteSubject) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Delete subject",
                        tint = DaybookTheme.colors.accentSignal,
                    )
                }
            }

            // Tab switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(4.dp)),
            ) {
                DetailTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (selected) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.bgSurface1)
                            .clickable { activeTab = tab }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = tab.label.uppercase(),
                            style = DaybookTheme.typography.microLabel,
                            color = if (selected) DaybookTheme.colors.bgCanvas else DaybookTheme.colors.inkSecondary,
                        )
                    }
                }
            }
        }
        HairlineDivider()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (activeTab) {
                DetailTab.SYLLABUS -> {
                    item {
                        HairlineCard {
                            SeparateMetricBar(
                                label = "Syllabus completion",
                                pct = summary.metrics.syllabusCompletionPct,
                                color = DaybookTheme.colors.accentOchre,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "${summary.metrics.syllabusCompleted} of ${summary.metrics.syllabusTotal} topics completed",
                                style = DaybookTheme.typography.monoSmall,
                                color = DaybookTheme.colors.inkSecondary,
                            )
                        }
                    }
                    item {
                        HairlineCard {
                            MicroLabel("Add syllabus topic")
                            Spacer(modifier = Modifier.height(8.dp))
                            DaybookTextField(value = unitInput, onValueChange = { unitInput = it }, placeholder = "Unit / module (e.g., Unit 1)")
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                DaybookTextField(
                                    value = topicInput,
                                    onValueChange = { topicInput = it },
                                    placeholder = "Topic title",
                                    modifier = Modifier.weight(1f),
                                )
                                DaybookPrimaryButton(
                                    text = "Add",
                                    enabled = topicInput.trim().isNotEmpty(),
                                    onClick = {
                                        onAddTopic(unitInput.trim(), topicInput.trim())
                                        topicInput = ""
                                    },
                                )
                            }
                        }
                    }
                    if (summary.topics.isEmpty()) {
                        item { DaybookEmptyState(message = "No syllabus topics yet.") }
                    } else {
                        items(summary.topics, key = { it.id }) { topic ->
                            HairlineCard(contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    DaybookCheckBox(
                                        checked = topic.isCompleted,
                                        onCheckedChange = { onToggleTopic(topic) },
                                        contentDescription = "Mark ${topic.topicTitle} complete",
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        MicroLabel(topic.unitTitle)
                                        Text(
                                            text = topic.topicTitle,
                                            style = DaybookTheme.typography.bodyMedium,
                                            color = if (topic.isCompleted) DaybookTheme.colors.inkMuted else DaybookTheme.colors.inkPrimary,
                                            textDecoration = if (topic.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteTopic(topic.id) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = "Delete topic", tint = DaybookTheme.colors.inkMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                DetailTab.ASSESSMENTS -> {
                    item {
                        HairlineCard {
                            SeparateMetricBar(
                                label = "Assessment performance",
                                pct = summary.metrics.assessmentPerformancePct,
                                color = DaybookTheme.colors.accentSlate,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            DaybookPrimaryButton(text = "+ Record assessment", onClick = onAddAssessment)
                        }
                    }
                    if (summary.assessments.isEmpty()) {
                        item { DaybookEmptyState(message = "No assessments recorded yet.") }
                    } else {
                        items(summary.assessments, key = { it.id }) { a ->
                            val pct = if (a.maxMarks > 0) (a.earnedMarks / a.maxMarks) * 100.0 else 0.0
                            HairlineCard {
                                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        MicroLabel("${a.kind.label} · ${a.date}")
                                        Text(text = a.title, style = DaybookTheme.typography.cardTitle, color = DaybookTheme.colors.inkPrimary)
                                        Text(
                                            text = "${a.earnedMarks} / ${a.maxMarks}${a.weightPercent?.let { " · wt ${it}%" } ?: ""}",
                                            style = DaybookTheme.typography.monoSmall,
                                            color = DaybookTheme.colors.inkSecondary,
                                        )
                                    }
                                    Text(
                                        text = "${pct.roundToInt()}%",
                                        style = DaybookTheme.typography.kpiValue,
                                        color = DaybookTheme.colors.accentSlate,
                                    )
                                    IconButton(onClick = { onDeleteAssessment(a.id) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = "Delete assessment", tint = DaybookTheme.colors.inkMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                DetailTab.ASSIGNMENTS -> {
                    item {
                        HairlineCard {
                            SeparateMetricBar(
                                label = "Assignment completion",
                                pct = summary.metrics.assignmentCompletionPct,
                                color = DaybookTheme.colors.accentSage,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            DaybookPrimaryButton(text = "+ Add assignment", onClick = onAddAssignment)
                        }
                    }
                    if (summary.assignments.isEmpty()) {
                        item { DaybookEmptyState(message = "No assignments added yet.") }
                    } else {
                        items(summary.assignments, key = { it.id }) { g ->
                            HairlineCard(contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    DaybookCheckBox(
                                        checked = g.isCompleted,
                                        onCheckedChange = { onToggleAssignment(g) },
                                        contentDescription = "Mark ${g.title} complete",
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = g.title,
                                            style = DaybookTheme.typography.bodyMedium,
                                            color = if (g.isCompleted) DaybookTheme.colors.inkMuted else DaybookTheme.colors.inkPrimary,
                                            textDecoration = if (g.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        )
                                        Text(
                                            text = "Due ${DateUtils.formatShortMonthDay(DateUtils.parseDate(g.dueDate))}",
                                            style = DaybookTheme.typography.monoSmall,
                                            color = DaybookTheme.colors.inkSecondary,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteAssignment(g.id) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = "Delete assignment", tint = DaybookTheme.colors.inkMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
