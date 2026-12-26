package com.momentum.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentum.core.designsystem.components.ChartSeriesPoint
import com.momentum.core.designsystem.components.CompletionRingChart
import com.momentum.core.designsystem.components.DaybookCheckBox
import com.momentum.core.designsystem.components.DaybookEmptyState
import com.momentum.core.designsystem.components.DaybookLinkText
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.EditorialSectionHeader
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.components.MomentumLineChart
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    onOpenTasks: () -> Unit,
    onOpenAcademics: () -> Unit,
    onOpenHealth: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenReports: () -> Unit,
    onQuickAddTask: () -> Unit,
    onQuickAddSubject: () -> Unit,
    onQuickAddEvent: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prod = state.productivity

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DaybookTheme.colors.bgCanvas),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Header Masthead
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "${state.greeting} Make today count.",
                    style = DaybookTheme.typography.editorialHeadline,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        MicroLabel(text = "Daily productivity")
                        Text(
                            text = "${prod?.productivityPct?.roundToInt() ?: 0}%",
                            style = DaybookTheme.typography.kpiHero,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                        val taskBreakdown = prod?.taskPct?.let { "${it.roundToInt()}% tasks" } ?: "0% tasks"
                        val waterBreakdown = "${prod?.waterCappedPct?.roundToInt() ?: 0}% water"
                        Text(
                            text = "$taskBreakdown · $waterBreakdown",
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${state.todayTasks.size} scheduled",
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                        DaybookLinkText(text = "Weekly report ↗", onClick = onOpenReports)
                    }
                }
                HairlineDivider()
            }
        }

        // 7. Quick Actions Strip (compact, accessible at top right below masthead)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DaybookSecondaryButton(
                    text = "+ Add task",
                    onClick = onQuickAddTask,
                    modifier = Modifier.weight(1f),
                )
                DaybookSecondaryButton(
                    text = "Add subject",
                    onClick = onQuickAddSubject,
                    modifier = Modifier.weight(1f),
                )
                DaybookSecondaryButton(
                    text = "Add event",
                    onClick = onQuickAddEvent,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // 2. Task Completion Card
        item {
            HairlineCard(onClick = onOpenTasks) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    CompletionRingChart(
                        progressPercent = prod?.taskPct,
                        size = 92.dp,
                        fillColor = DaybookTheme.colors.accentSage,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        MicroLabel(text = "Task completion")
                        Text(
                            text = if (prod == null || prod.taskTotal == 0) {
                                "No tasks scheduled today"
                            } else {
                                "${prod.taskCompleted} of ${prod.taskTotal} completed"
                            },
                            style = DaybookTheme.typography.cardTitle,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                        val remaining = (prod?.taskTotal ?: 0) - (prod?.taskCompleted ?: 0)
                        Text(
                            text = "$remaining remaining today",
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                        DaybookLinkText(
                            text = "Open task workspace ↗",
                            onClick = onOpenTasks,
                        )
                    }
                }
            }
        }

        // 3. Momentum Trend Card
        item {
            HairlineCard(onClick = onOpenReports) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        MicroLabel(text = "Momentum trend")
                        Text(
                            text = "Current week progress",
                            style = DaybookTheme.typography.cardTitle,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                    }
                    DaybookStatusBadge(
                        text = state.currentWeekCompletionPct?.let { "${it.roundToInt()}% complete" } ?: "No data",
                        accentColor = DaybookTheme.colors.accentSignal,
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                MomentumLineChart(
                    points = state.weeklyTrendPoints.map {
                        ChartSeriesPoint(label = it.label, fullDate = "Week of ${it.weekStart}", value = it.completionPct)
                    },
                    height = 128.dp,
                    lineColor = DaybookTheme.colors.accentSignal,
                    interactive = true,
                )
            }
        }

        // 4. 2x2 Summary Metrics Grid
        item {
            val studyHoursText = String.format(Locale.US, "%.1fh", state.studyMinutesToday / 60.0)
            val waterPctText = "${prod?.waterCappedPct?.roundToInt() ?: 0}%"
            val waterSub = "${prod?.waterMl ?: 0} / ${prod?.waterTargetMl ?: 3000} ml"
            val syllabusPctText = state.academicMetrics?.syllabusCompletionPct?.let { "${it.roundToInt()}%" } ?: "—"
            val syllabusSub = state.academicMetrics?.let {
                if (it.syllabusTotal > 0) "${it.syllabusCompleted}/${it.syllabusTotal} topics" else "No subjects yet"
            } ?: "All subjects"

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        label = "Study today",
                        value = studyHoursText,
                        subtitle = "${state.studyMinutesToday} min recorded",
                        accent = DaybookTheme.colors.accentOchre,
                        onClick = onOpenHealth,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "Habit consistency",
                        value = "${state.habitConsistencyPct.roundToInt()}%",
                        subtitle = "This week actions",
                        accent = DaybookTheme.colors.accentSage,
                        onClick = onOpenHealth,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricTile(
                        label = "Water progress",
                        value = waterPctText,
                        subtitle = waterSub,
                        accent = DaybookTheme.colors.accentSlate,
                        onClick = onOpenHealth,
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "Syllabus",
                        value = syllabusPctText,
                        subtitle = syllabusSub,
                        accent = DaybookTheme.colors.accentOchre,
                        onClick = onOpenAcademics,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 5. Today's Schedule (What needs attention)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(
                    microLabel = "Today's schedule",
                    title = "What needs attention",
                    trailing = { DaybookLinkText(text = "View workspace ↗", onClick = onOpenTasks) },
                )
                if (state.todayTasks.isEmpty()) {
                    DaybookEmptyState(
                        message = "Nothing scheduled for today.",
                        subtitle = "Add a task or review upcoming dates in Calendar.",
                    )
                } else {
                    HairlineCard(contentPadding = PaddingValues(0.dp)) {
                        state.todayTasks.take(5).forEachIndexed { idx, inst ->
                            if (idx > 0) HairlineDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleTaskCompletion(inst) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                DaybookCheckBox(
                                    checked = inst.isCompleted,
                                    onCheckedChange = { viewModel.toggleTaskCompletion(inst) },
                                    contentDescription = "Mark ${inst.task.title} complete",
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = inst.task.title,
                                        style = DaybookTheme.typography.bodyMedium,
                                        color = if (inst.isCompleted) DaybookTheme.colors.inkMuted else DaybookTheme.colors.inkPrimary,
                                        textDecoration = if (inst.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = buildString {
                                            append(inst.task.category.label)
                                            inst.effectiveTime?.let { append(" · $it") }
                                            if (inst.isRecurringInstance) append(" · Recurring")
                                        },
                                        style = DaybookTheme.typography.monoSmall,
                                        color = DaybookTheme.colors.inkSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Upcoming Deadlines (Next 45 days)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(
                    microLabel = "Upcoming deadlines",
                    title = "Next 45 days",
                    trailing = { DaybookLinkText(text = "View all ↗", onClick = onOpenCalendar) },
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.toggleShowCompletedDeadlines(!state.showCompletedDeadlines) },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DaybookCheckBox(
                        checked = state.showCompletedDeadlines,
                        onCheckedChange = { viewModel.toggleShowCompletedDeadlines(it) },
                        contentDescription = "Show completed deadlines",
                        checkedColor = DaybookTheme.colors.inkPrimary,
                    )
                    Text(
                        text = "Show completed",
                        style = DaybookTheme.typography.bodySmall,
                        color = DaybookTheme.colors.inkSecondary,
                    )
                }

                if (state.upcomingDeadlines.isEmpty()) {
                    DaybookEmptyState(
                        message = "No upcoming deadlines in the next 45 days.",
                        subtitle = "Tasks and academic assignments surface here automatically.",
                    )
                } else {
                    HairlineCard(contentPadding = PaddingValues(0.dp)) {
                        state.upcomingDeadlines.take(8).forEachIndexed { idx, item ->
                            if (idx > 0) HairlineDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (item.isAssignment) onOpenAcademics() else onOpenTasks()
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(1.dp))
                                        .background(
                                            when {
                                                item.isCompleted -> DaybookTheme.colors.accentSage
                                                item.isOverdue -> DaybookTheme.colors.accentSignal
                                                item.isAssignment -> DaybookTheme.colors.accentOchre
                                                else -> DaybookTheme.colors.accentSlate
                                            }
                                        ),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = DaybookTheme.typography.bodyMedium,
                                        color = if (item.isCompleted) DaybookTheme.colors.inkMuted else DaybookTheme.colors.inkPrimary,
                                        textDecoration = if (item.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = item.subtitle,
                                        style = DaybookTheme.typography.monoSmall,
                                        color = DaybookTheme.colors.inkSecondary,
                                    )
                                }
                                Text(
                                    text = DateUtils.formatShortMonthDay(DateUtils.parseDate(item.dueDate)),
                                    style = DaybookTheme.typography.monoSmall,
                                    color = if (item.isOverdue) DaybookTheme.colors.accentSignal else DaybookTheme.colors.inkSecondary,
                                )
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
private fun MetricTile(
    label: String,
    value: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HairlineCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MicroLabel(text = label, modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(RoundedCornerShape(1.dp))
                    .background(accent),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = DaybookTheme.typography.kpiValue,
            color = DaybookTheme.colors.inkPrimary,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            style = DaybookTheme.typography.monoSmall,
            color = DaybookTheme.colors.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
