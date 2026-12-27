package com.momentum.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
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
import com.momentum.core.designsystem.components.CompletionRingChart
import com.momentum.core.designsystem.components.DaybookCheckBox
import com.momentum.core.designsystem.components.DaybookChip
import com.momentum.core.designsystem.components.DaybookEmptyState
import com.momentum.core.designsystem.components.DaybookHairlineProgressBar
import com.momentum.core.designsystem.components.DaybookLinkText
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.EditorialSectionHeader
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.FocusModule
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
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
    val enabled = state.enabledModules

    val showTasks = FocusModule.TASKS in enabled
    val showHabits = FocusModule.HABITS in enabled
    val showHydration = FocusModule.HYDRATION in enabled
    val showWorkouts = FocusModule.WORKOUTS in enabled
    val showAcademics = FocusModule.ACADEMICS in enabled
    val showCalendar = FocusModule.CALENDAR in enabled

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DaybookTheme.colors.bgCanvas),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Calm Hero Summary — instantly communicates today's progress & action
        item {
            HairlineCard(
                contentPadding = PaddingValues(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CompletionRingChart(
                        progressPercent = prod?.productivityPct,
                        size = 84.dp,
                        strokeWidth = 8.dp,
                        fillColor = DaybookTheme.colors.accentSignal,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = state.greeting.trimEnd('.'),
                            style = DaybookTheme.typography.sectionTitle,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                        val taskCount = prod?.taskTotal ?: 0
                        val taskDone = prod?.taskCompleted ?: 0
                        val summaryLine = when {
                            showTasks && taskCount > 0 -> "$taskDone of $taskCount tasks done today"
                            showHydration -> "${prod?.waterMl ?: 0} / ${prod?.waterTargetMl ?: 3000} ml logged today"
                            else -> "Everything you need for today in one place."
                        }
                        Text(
                            text = summaryLine,
                            style = DaybookTheme.typography.bodySmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                        DaybookLinkText(
                            text = "Weekly report →",
                            onClick = onOpenReports,
                        )
                    }
                }
            }
        }

        // 2. Quick Add Strip (only enabled modules)
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (showTasks) {
                    DaybookChip(
                        label = "+ Task",
                        selected = true,
                        onClick = onQuickAddTask,
                        selectedAccent = DaybookTheme.colors.accentSignal,
                    )
                }
                if (showHydration) {
                    DaybookChip(
                        label = "+ 250 ml",
                        selected = false,
                        onClick = { viewModel.quickAddWater(250) },
                        selectedAccent = DaybookTheme.colors.accentSlate,
                    )
                }
                if (showCalendar) {
                    DaybookChip(
                        label = "+ Event",
                        selected = false,
                        onClick = onQuickAddEvent,
                    )
                }
                if (showAcademics) {
                    DaybookChip(
                        label = "+ Subject",
                        selected = false,
                        onClick = onQuickAddSubject,
                    )
                }
            }
        }

        // 3. Today's Tasks (primary focus for planners)
        if (showTasks) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialSectionHeader(
                        title = "Today’s tasks",
                        trailing = { DaybookLinkText(text = "See all →", onClick = onOpenTasks) },
                    )
                    if (state.todayTasks.isEmpty()) {
                        DaybookEmptyState(
                            message = "Your day is clear.",
                            subtitle = "Add your top task to give today a clear focus.",
                            action = {
                                DaybookPrimaryButton(
                                    text = "+ Add task",
                                    onClick = onQuickAddTask,
                                )
                            },
                        )
                    } else {
                        HairlineCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                            state.todayTasks.take(5).forEachIndexed { idx, inst ->
                                if (idx > 0) HairlineDivider(modifier = Modifier.padding(horizontal = 14.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.toggleTaskCompletion(inst) }
                                        .padding(start = 6.dp, end = 14.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    DaybookCheckBox(
                                        checked = inst.isCompleted,
                                        onCheckedChange = { viewModel.toggleTaskCompletion(inst) },
                                        contentDescription = "Mark ${inst.task.title} complete",
                                        checkedColor = DaybookTheme.colors.accentSage,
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
                                            },
                                            style = DaybookTheme.typography.microLabel,
                                            color = DaybookTheme.colors.inkMuted,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Quick Habits Strip (one-tap check-offs right on Today)
        if (showHabits) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialSectionHeader(
                        title = "Daily habits",
                        trailing = { DaybookLinkText(text = "Health →", onClick = onOpenHealth) },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickHabitPill(
                            label = "Wake-up",
                            done = state.wakeDoneToday,
                            onClick = viewModel::toggleWakeToday,
                            modifier = Modifier.weight(1f),
                        )
                        QuickHabitPill(
                            label = "Exercise",
                            done = state.exerciseDoneToday,
                            onClick = viewModel::toggleExerciseToday,
                            modifier = Modifier.weight(1f),
                        )
                        QuickHabitPill(
                            label = "Brushing",
                            done = state.brushingDoneToday,
                            onClick = viewModel::toggleBrushingToday,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 5. Hydration Compact Card (one-tap +250 / +500 ml)
        if (showHydration) {
            item {
                val waterMl = prod?.waterMl ?: 0
                val targetMl = prod?.waterTargetMl ?: 3000
                val waterPct = prod?.waterCappedPct?.roundToInt() ?: 0
                val done = waterMl >= targetMl

                HairlineCard(onClick = onOpenHealth) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(DaybookTheme.colors.accentSlate.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.WaterDrop,
                                    contentDescription = null,
                                    tint = DaybookTheme.colors.accentSlate,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            Column {
                                Text("Hydration", style = DaybookTheme.typography.cardTitle, color = DaybookTheme.colors.inkPrimary)
                                Text(
                                    text = "$waterMl / $targetMl ml",
                                    style = DaybookTheme.typography.monoSmall,
                                    color = DaybookTheme.colors.inkSecondary,
                                )
                            }
                        }
                        DaybookStatusBadge(
                            text = "$waterPct%",
                            accentColor = if (done) DaybookTheme.colors.accentSage else DaybookTheme.colors.accentSlate,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    DaybookHairlineProgressBar(
                        progress = (waterPct / 100f),
                        fillColor = if (done) DaybookTheme.colors.accentSage else DaybookTheme.colors.accentSlate,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(250, 500).forEach { ml ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(DaybookTheme.colors.bgSurface2)
                                    .clickable { viewModel.quickAddWater(ml) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Outlined.Add,
                                        contentDescription = null,
                                        tint = DaybookTheme.colors.accentSlate,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "$ml ml",
                                        style = DaybookTheme.typography.monoSmall,
                                        color = DaybookTheme.colors.inkPrimary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Focused Snapshot Tiles (only enabled secondary modules)
        if (showWorkouts || showAcademics) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (showWorkouts) {
                        val studyText = String.format(Locale.US, "%.1fh", state.studyMinutesToday / 60.0)
                        CompactStatCard(
                            icon = Icons.Outlined.LocalFireDepartment,
                            tint = DaybookTheme.colors.accentSage,
                            label = "Study & workout",
                            value = studyText,
                            subtitle = "${state.workoutMinutesToday}m workout",
                            onClick = onOpenHealth,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (showAcademics) {
                        val syllabusText = state.academicMetrics?.syllabusCompletionPct?.let { "${it.roundToInt()}%" } ?: "—"
                        val syllabusSub = state.academicMetrics?.let {
                            if (it.syllabusTotal > 0) "${it.syllabusCompleted}/${it.syllabusTotal} topics" else "No subjects yet"
                        } ?: "Academics"
                        CompactStatCard(
                            icon = Icons.Outlined.MenuBook,
                            tint = DaybookTheme.colors.accentOchre,
                            label = "Syllabus",
                            value = syllabusText,
                            subtitle = syllabusSub,
                            onClick = onOpenAcademics,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // 7. Upcoming Deadlines (compact, scannable)
        if ((showTasks || showAcademics) && state.upcomingDeadlines.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    EditorialSectionHeader(
                        title = "Coming up",
                        trailing = { DaybookLinkText(text = "Calendar →", onClick = onOpenCalendar) },
                    )
                    HairlineCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                        state.upcomingDeadlines.take(5).forEachIndexed { idx, item ->
                            if (idx > 0) HairlineDivider(modifier = Modifier.padding(horizontal = 14.dp))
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
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                item.isCompleted -> DaybookTheme.colors.accentSage
                                                item.isOverdue -> DaybookTheme.colors.accentDanger
                                                item.isAssignment -> DaybookTheme.colors.accentOchre
                                                else -> DaybookTheme.colors.accentSignal
                                            },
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
                                        style = DaybookTheme.typography.microLabel,
                                        color = DaybookTheme.colors.inkMuted,
                                    )
                                }
                                Text(
                                    text = DateUtils.formatShortMonthDay(DateUtils.parseDate(item.dueDate)),
                                    style = DaybookTheme.typography.monoSmall,
                                    color = if (item.isOverdue) DaybookTheme.colors.accentDanger else DaybookTheme.colors.inkSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickHabitPill(
    label: String,
    done: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = DaybookTheme.colors.accentSage
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (done) accent.copy(alpha = 0.14f) else DaybookTheme.colors.bgSurface1)
            .border(
                width = 1.dp,
                color = if (done) accent.copy(alpha = 0.65f) else DaybookTheme.colors.borderHairline,
                shape = RoundedCornerShape(16.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (done) accent else DaybookTheme.colors.bgSurface2),
            contentAlignment = Alignment.Center,
        ) {
            if (done) {
                Icon(
                    Icons.Outlined.Check,
                    contentDescription = null,
                    tint = DaybookTheme.colors.inkOnAccent,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Text(
            text = label,
            style = DaybookTheme.typography.monoSmall,
            color = if (done) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.inkSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CompactStatCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    label: String,
    value: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HairlineCard(
        modifier = modifier,
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(tint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        MicroLabel(text = label)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = DaybookTheme.typography.kpiValue,
            color = DaybookTheme.colors.inkPrimary,
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = subtitle,
            style = DaybookTheme.typography.bodySmall,
            color = DaybookTheme.colors.inkMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
