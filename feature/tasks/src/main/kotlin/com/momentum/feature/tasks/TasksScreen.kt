package com.momentum.feature.tasks

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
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
import com.momentum.core.designsystem.components.DaybookChip
import com.momentum.core.designsystem.components.DaybookEmptyState
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.TaskCategory
import com.momentum.core.model.TaskInstance
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskStatus
import java.time.LocalDate
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    modifier: Modifier = Modifier,
    viewModel: TasksViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent),
    ) {
        // Editorial header + Quick Add
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Design your day with intention.",
                style = DaybookTheme.typography.editorialHeadline,
                color = DaybookTheme.colors.inkPrimary,
            )
            Text(
                text = "Complete an occurrence without changing future instances.",
                style = DaybookTheme.typography.bodySmall,
                color = DaybookTheme.colors.inkSecondary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DaybookPrimaryButton(
                    text = "+ Quick add task",
                    onClick = {
                        editingTask = null
                        showEditor = true
                    },
                )
                Spacer(modifier = Modifier.weight(1f))
                Box {
                    DaybookSecondaryButton(
                        text = "Sort: ${state.sortOption.label}",
                        onClick = { showSortMenu = true },
                    )
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false },
                        containerColor = DaybookTheme.colors.bgSurface1,
                    ) {
                        TaskSortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option.label,
                                        style = DaybookTheme.typography.bodySmall,
                                        color = if (state.sortOption == option) DaybookTheme.colors.accentSignal else DaybookTheme.colors.inkPrimary,
                                    )
                                },
                                onClick = {
                                    viewModel.setSort(option)
                                    showSortMenu = false
                                },
                            )
                        }
                    }
                }
            }

            // Search bar
            DaybookTextField(
                value = state.searchQuery,
                onValueChange = viewModel::setSearchQuery,
                placeholder = "Search tasks",
                leading = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = DaybookTheme.colors.inkMuted,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )

            // Category filter row
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DaybookChip(
                    label = "All",
                    selected = state.selectedCategory == null,
                    onClick = { viewModel.setCategory(null) },
                )
                TaskCategory.entries.forEach { cat ->
                    DaybookChip(
                        label = cat.label,
                        selected = state.selectedCategory == cat,
                        onClick = { viewModel.setCategory(cat) },
                    )
                }
            }

            // Scope filter + 3-way view switcher
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TaskScopeFilter.entries.forEach { scope ->
                    DaybookChip(
                        label = scope.label,
                        selected = state.scopeFilter == scope,
                        onClick = { viewModel.setScope(scope) },
                        selectedAccent = DaybookTheme.colors.accentSlate,
                    )
                }
            }

            // 3-Way View Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(4.dp))
                    .background(DaybookTheme.colors.bgSurface1),
            ) {
                TaskViewMode.entries.forEach { mode ->
                    val selected = state.viewMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (selected) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.bgSurface1)
                            .clickable { viewModel.setViewMode(mode) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = mode.label.uppercase(),
                            style = DaybookTheme.typography.microLabel,
                            color = if (selected) DaybookTheme.colors.bgCanvas else DaybookTheme.colors.inkSecondary,
                        )
                    }
                }
            }
        }

        HairlineDivider()

        if (state.instances.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.TopCenter,
            ) {
                DaybookEmptyState(
                    message = "No tasks match this view.",
                    subtitle = "Try adjusting filters or add a new task above.",
                )
            }
        } else {
            when (state.viewMode) {
                TaskViewMode.LIST -> TaskListView(
                    instances = state.instances,
                    todayCompletionPct = state.todayCompletionPct,
                    onToggle = viewModel::toggleComplete,
                    onRescheduleTomorrow = viewModel::rescheduleTomorrow,
                    onEdit = {
                        editingTask = it.task
                        showEditor = true
                    },
                )
                TaskViewMode.KANBAN -> TaskKanbanView(
                    instances = state.instances,
                    onMoveStatus = viewModel::setInstanceStatus,
                    onEdit = {
                        editingTask = it.task
                        showEditor = true
                    },
                )
                TaskViewMode.SCHEDULE -> TaskScheduleView(
                    instances = state.instances,
                    onToggle = viewModel::toggleComplete,
                    onEdit = {
                        editingTask = it.task
                        showEditor = true
                    },
                )
            }
        }
    }

    if (showEditor) {
        TaskEditorSheet(
            initialTask = editingTask,
            onDismiss = { showEditor = false },
            onSave = viewModel::saveTask,
            onDelete = viewModel::deleteTask,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskListView(
    instances: List<TaskInstance>,
    todayCompletionPct: Double?,
    onToggle: (TaskInstance) -> Unit,
    onRescheduleTomorrow: (TaskInstance) -> Unit,
    onEdit: (TaskInstance) -> Unit,
) {
    val today = LocalDate.now()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${instances.size} tasks",
                    style = DaybookTheme.typography.monoSmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
                Text(
                    text = "${todayCompletionPct?.roundToInt() ?: 0}% complete today",
                    style = DaybookTheme.typography.monoSmall,
                    color = DaybookTheme.colors.accentSage,
                )
            }
        }

        items(items = instances, key = { it.key }) { inst ->
            val dismissState = rememberSwipeToDismissBoxState(
                confirmValueChange = { value ->
                    when (value) {
                        SwipeToDismissBoxValue.StartToEnd -> {
                            onToggle(inst)
                            false
                        }
                        SwipeToDismissBoxValue.EndToStart -> {
                            onRescheduleTomorrow(inst)
                            false
                        }
                        SwipeToDismissBoxValue.Settled -> false
                    }
                },
            )
            SwipeToDismissBox(
                state = dismissState,
                backgroundContent = {
                    val isStart = dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd
                    val bg by animateColorAsState(
                        targetValue = when (dismissState.targetValue) {
                            SwipeToDismissBoxValue.StartToEnd -> DaybookTheme.colors.accentSage.copy(alpha = 0.25f)
                            SwipeToDismissBoxValue.EndToStart -> DaybookTheme.colors.accentOchre.copy(alpha = 0.25f)
                            SwipeToDismissBoxValue.Settled -> DaybookTheme.colors.bgSurface2
                        },
                        label = "swipeBg",
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(4.dp))
                            .background(bg)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = if (isStart) Arrangement.Start else Arrangement.End,
                    ) {
                        MicroLabel(
                            text = if (isStart) {
                                if (inst.isCompleted) "Mark pending" else "Complete"
                            } else "Move +1 day",
                            color = DaybookTheme.colors.inkPrimary,
                        )
                    }
                },
                content = {
                    val isOverdue = !inst.isCompleted && DateUtils.parseDate(inst.effectiveDate).isBefore(today)
                    HairlineCard(
                        onClick = { onEdit(inst) },
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            DaybookCheckBox(
                                checked = inst.isCompleted,
                                onCheckedChange = { onToggle(inst) },
                                contentDescription = "Toggle ${inst.task.title}",
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = inst.task.title,
                                    style = DaybookTheme.typography.bodyMedium,
                                    color = if (inst.isCompleted) DaybookTheme.colors.inkMuted else DaybookTheme.colors.inkPrimary,
                                    textDecoration = if (inst.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = inst.task.category.label.uppercase(),
                                        style = DaybookTheme.typography.microLabel,
                                        color = DaybookTheme.colors.inkMuted,
                                    )
                                    Text(
                                        text = buildString {
                                            append(DateUtils.formatShortMonthDay(DateUtils.parseDate(inst.effectiveDate)))
                                            inst.effectiveTime?.let { append(" $it") }
                                            if (inst.isRecurringInstance) append(" · ↻")
                                        },
                                        style = DaybookTheme.typography.monoSmall,
                                        color = if (isOverdue) DaybookTheme.colors.accentSignal else DaybookTheme.colors.inkSecondary,
                                    )
                                }
                            }
                            if (inst.status == TaskStatus.IN_PROGRESS) {
                                DaybookStatusBadge(
                                    text = "In prog",
                                    accentColor = DaybookTheme.colors.accentOchre,
                                    modifier = Modifier.padding(end = 8.dp),
                                )
                            }
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun TaskKanbanView(
    instances: List<TaskInstance>,
    onMoveStatus: (TaskInstance, TaskStatus) -> Unit,
    onEdit: (TaskInstance) -> Unit,
) {
    val grouped = TaskStatus.entries.associateWith { st -> instances.filter { it.status == st } }
    Row(
        modifier = Modifier
            .fillMaxSize()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TaskStatus.entries.forEach { columnStatus ->
            val columnItems = grouped[columnStatus].orEmpty()
            val colTitle = if (columnStatus == TaskStatus.COMPLETED) "Done" else columnStatus.label
            Column(
                modifier = Modifier
                    .width(268.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(4.dp))
                    .background(DaybookTheme.colors.bgSurface1),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MicroLabel(text = colTitle, color = DaybookTheme.colors.inkPrimary)
                    Text(
                        text = "${columnItems.size}",
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.inkSecondary,
                    )
                }
                HairlineDivider()
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(columnItems, key = { it.key }) { inst ->
                        HairlineCard(
                            backgroundColor = DaybookTheme.colors.bgCanvas,
                            onClick = { onEdit(inst) },
                            contentPadding = PaddingValues(12.dp),
                        ) {
                            Text(
                                text = inst.task.title,
                                style = DaybookTheme.typography.bodyMedium,
                                color = DaybookTheme.colors.inkPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                MicroLabel(inst.task.category.label)
                                val nextStatus = when (inst.status) {
                                    TaskStatus.TODO -> TaskStatus.IN_PROGRESS
                                    TaskStatus.IN_PROGRESS -> TaskStatus.COMPLETED
                                    TaskStatus.COMPLETED -> TaskStatus.TODO
                                }
                                val nextLabel = when (nextStatus) {
                                    TaskStatus.IN_PROGRESS -> "Start →"
                                    TaskStatus.COMPLETED -> "Done →"
                                    TaskStatus.TODO -> "Reopen"
                                }
                                Text(
                                    text = nextLabel,
                                    style = DaybookTheme.typography.monoSmall,
                                    color = DaybookTheme.colors.accentSignal,
                                    modifier = Modifier
                                        .clickable { onMoveStatus(inst, nextStatus) }
                                        .padding(vertical = 2.dp, horizontal = 4.dp),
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
private fun TaskScheduleView(
    instances: List<TaskInstance>,
    onToggle: (TaskInstance) -> Unit,
    onEdit: (TaskInstance) -> Unit,
) {
    val grouped = instances.groupBy { it.effectiveDate }.toSortedMap()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        grouped.forEach { (dateStr, dayItems) ->
            item(key = "hdr_$dateStr") {
                val date = DateUtils.parseDate(dateStr)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = DateUtils.formatFullHeader(date),
                            style = DaybookTheme.typography.cardTitle,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                        MicroLabel("${dayItems.size} items")
                    }
                    HairlineCard(contentPadding = PaddingValues(0.dp)) {
                        dayItems.forEachIndexed { idx, inst ->
                            if (idx > 0) HairlineDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onEdit(inst) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = inst.effectiveTime ?: "All day",
                                    style = DaybookTheme.typography.monoSmall,
                                    color = DaybookTheme.colors.inkSecondary,
                                    modifier = Modifier.width(62.dp),
                                )
                                DaybookCheckBox(
                                    checked = inst.isCompleted,
                                    onCheckedChange = { onToggle(inst) },
                                    contentDescription = "Toggle ${inst.task.title}",
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = inst.task.title,
                                        style = DaybookTheme.typography.bodyMedium,
                                        color = if (inst.isCompleted) DaybookTheme.colors.inkMuted else DaybookTheme.colors.inkPrimary,
                                        textDecoration = if (inst.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                    )
                                    MicroLabel(inst.task.category.label)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
