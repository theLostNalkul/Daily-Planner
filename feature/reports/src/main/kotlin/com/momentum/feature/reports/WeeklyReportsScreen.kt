package com.momentum.feature.reports

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentum.core.designsystem.components.CategoryGroupedBarChart
import com.momentum.core.designsystem.components.ChartSeriesPoint
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.EditorialSectionHeader
import com.momentum.core.designsystem.components.GroupedBarItem
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.components.MomentumLineChart
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import java.time.LocalDate
import java.util.Locale

@Composable
fun WeeklyReportsScreen(
    modifier: Modifier = Modifier,
    viewModel: ReportsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val report = state.report
    var formulasExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (report == null) return@LazyColumn

        // 1. Header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Understand the pattern behind progress.",
                    style = DaybookTheme.typography.editorialHeadline,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = viewModel::previousWeek) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Previous week", tint = DaybookTheme.colors.inkPrimary)
                        }
                        Text(
                            text = "${report.weekStart} – ${report.weekEnd}",
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                        val canGoNext = state.selectedWeekStart.isBefore(DateUtils.weekStart(LocalDate.now()))
                        IconButton(onClick = viewModel::nextWeek, enabled = canGoNext) {
                            Icon(
                                Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                contentDescription = "Next week",
                                tint = if (canGoNext) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.inkMuted.copy(alpha = 0.4f),
                            )
                        }
                    }
                }
                if (report.isPartialCurrentWeek) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DaybookStatusBadge(text = "Live partial period", accentColor = DaybookTheme.colors.accentSignal)
                        Text(
                            text = "partial current week (${report.elapsedDays}d elapsed)",
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                    }
                }
            }
        }

        // 2. 4 KPI Comparison Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiDeltaCard(
                        label = "Task completion",
                        value = DateUtils.formatPct(report.taskCompletionPct, 0),
                        detail = "Previous ${DateUtils.formatPct(report.previousTaskCompletionPct, 0)} · ${DateUtils.formatSignedPp(report.taskCompletionPct, report.previousTaskCompletionPct) ?: "—"}",
                        positive = (report.taskCompletionPct ?: 0.0) >= (report.previousTaskCompletionPct ?: 0.0),
                        modifier = Modifier.weight(1f),
                    )
                    KpiDeltaCard(
                        label = "Study hours",
                        value = String.format(Locale.US, "%.1f", report.studyHours),
                        detail = "Previous ${String.format(Locale.US, "%.1f", report.previousStudyHours)} · ${DateUtils.formatSignedHours(report.studyHours, report.previousStudyHours)}",
                        positive = report.studyHours >= report.previousStudyHours,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiDeltaCard(
                        label = "Habit consistency",
                        value = DateUtils.formatPct(report.habitConsistencyPct, 0),
                        detail = "Previous ${DateUtils.formatPct(report.previousHabitConsistencyPct, 0)} · ${DateUtils.formatSignedPp(report.habitConsistencyPct, report.previousHabitConsistencyPct) ?: "—"}",
                        positive = report.habitConsistencyPct >= report.previousHabitConsistencyPct,
                        modifier = Modifier.weight(1f),
                    )
                    KpiDeltaCard(
                        label = "Water goal consistency",
                        value = DateUtils.formatPct(report.waterGoalConsistencyPct, 0),
                        detail = "Previous ${DateUtils.formatPct(report.previousWaterGoalConsistencyPct, 0)} · ${DateUtils.formatSignedPp(report.waterGoalConsistencyPct, report.previousWaterGoalConsistencyPct) ?: "—"}",
                        positive = report.waterGoalConsistencyPct >= report.previousWaterGoalConsistencyPct,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 3. Productivity Trend (8-WEEK HISTORY)
        item {
            HairlineCard {
                MicroLabel("8-week history")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Productivity trend",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Text(
                    text = "Drag or tap along the line to inspect a week.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                MomentumLineChart(
                    points = report.trend8Weeks.map {
                        ChartSeriesPoint(label = it.label, fullDate = "Week of ${it.weekStart}", value = it.completionPct)
                    },
                    height = 160.dp,
                    lineColor = DaybookTheme.colors.accentSignal,
                    interactive = true,
                )
            }
        }

        // 4. Category Breakdown (CURRENT VS PREVIOUS)
        item {
            HairlineCard {
                MicroLabel("Current vs previous")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Category breakdown",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Spacer(modifier = Modifier.height(14.dp))
                CategoryGroupedBarChart(
                    items = report.categoryBreakdown.map {
                        GroupedBarItem(
                            label = it.category.label,
                            currentPct = it.currentPct,
                            previousPct = it.previousPct,
                        )
                    }
                )
            }
        }

        // 5. Task Counts (COMPLETION BREAKDOWN)
        item {
            HairlineCard(contentPadding = PaddingValues(16.dp)) {
                MicroLabel("Completion breakdown")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Task counts",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                CountLedgerRow("Completed", report.taskCounts.completed, report.taskCounts.previousCompleted, DaybookTheme.colors.accentSage)
                HairlineDivider(modifier = Modifier.padding(vertical = 8.dp))
                CountLedgerRow("Pending", report.taskCounts.pending, report.taskCounts.previousPending, DaybookTheme.colors.accentOchre)
                HairlineDivider(modifier = Modifier.padding(vertical = 8.dp))
                CountLedgerRow("Overdue", report.taskCounts.overdue, report.taskCounts.previousOverdue, DaybookTheme.colors.accentSignal)
            }
        }

        // 6. Academics (CURRENT STORED STATE)
        item {
            val ac = report.currentAcademicMetrics
            val prev = report.previousSnapshot
            HairlineCard {
                MicroLabel("Current stored state")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Academics",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                AcademicSnapshotRow(
                    label = "Syllabus completion",
                    current = ac.syllabusCompletionPct,
                    previous = prev?.syllabusCompletionPct,
                )
                HairlineDivider(modifier = Modifier.padding(vertical = 8.dp))
                AcademicSnapshotRow(
                    label = "Assessment performance",
                    current = ac.assessmentPerformancePct,
                    previous = prev?.assessmentPerformancePct,
                )
                HairlineDivider(modifier = Modifier.padding(vertical = 8.dp))
                AcademicSnapshotRow(
                    label = "Assignment completion",
                    current = ac.assignmentCompletionPct,
                    previous = prev?.assignmentCompletionPct,
                )
                if (prev == null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No historical snapshot is available",
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.inkMuted,
                    )
                }
            }
        }

        // 7. Factual Observations (WHAT THE STORED DATA SAYS)
        item {
            HairlineCard {
                MicroLabel("What the stored data says")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Factual observations",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    report.observations.forEach { bullet ->
                        Text(
                            text = "• $bullet",
                            style = DaybookTheme.typography.bodySmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                    }
                }
            }
        }

        // 8. Expandable Formula Accordion
        item {
            HairlineCard(contentPadding = PaddingValues(0.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { formulasExpanded = !formulasExpanded }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        MicroLabel("Methodology")
                        Text(
                            text = "Calculation formulas and denominators",
                            style = DaybookTheme.typography.cardTitle,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                    }
                    Icon(
                        imageVector = if (formulasExpanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (formulasExpanded) "Collapse formulas" else "Expand formulas",
                        tint = DaybookTheme.colors.inkPrimary,
                    )
                }
                AnimatedVisibility(visible = formulasExpanded) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        HairlineDivider()
                        report.formulas.forEach { f ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(text = f.metric, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                                Text(text = f.formula, style = DaybookTheme.typography.monoSmall, color = DaybookTheme.colors.accentSlate)
                                Text(text = f.denominatorNote, style = DaybookTheme.typography.bodySmall, color = DaybookTheme.colors.inkSecondary)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun KpiDeltaCard(
    label: String,
    value: String,
    detail: String,
    positive: Boolean,
    modifier: Modifier = Modifier,
) {
    HairlineCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        MicroLabel(label)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = DaybookTheme.typography.kpiValue,
            color = DaybookTheme.colors.inkPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = detail,
            style = DaybookTheme.typography.monoSmall,
            color = if (positive) DaybookTheme.colors.accentSage else DaybookTheme.colors.inkSecondary,
        )
    }
}

@Composable
private fun CountLedgerRow(
    label: String,
    current: Int,
    previous: Int,
    accent: androidx.compose.ui.graphics.Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(text = "$current", style = DaybookTheme.typography.monoBody, color = accent)
            Text(
                text = "(Δ ${DateUtils.formatSignedInt(current, previous)})",
                style = DaybookTheme.typography.monoSmall,
                color = DaybookTheme.colors.inkSecondary,
            )
        }
    }
}

@Composable
private fun AcademicSnapshotRow(
    label: String,
    current: Double?,
    previous: Double?,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
            val delta = DateUtils.formatSignedPp(current, previous)
            Text(
                text = if (delta != null) "$delta from previous" else "No historical snapshot is available",
                style = DaybookTheme.typography.monoSmall,
                color = DaybookTheme.colors.inkMuted,
            )
        }
        Text(
            text = DateUtils.formatPct(current, 1),
            style = DaybookTheme.typography.monoBody,
            color = DaybookTheme.colors.accentOchre,
        )
    }
}
