package com.momentum.feature.health

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentum.core.designsystem.components.BarChartPoint
import com.momentum.core.designsystem.components.DaybookCheckBox
import com.momentum.core.designsystem.components.DaybookChip
import com.momentum.core.designsystem.components.DaybookEmptyState
import com.momentum.core.designsystem.components.DaybookHairlineProgressBar
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookSecondaryButton
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.DaybookTextField
import com.momentum.core.designsystem.components.EditorialSectionHeader
import com.momentum.core.designsystem.components.HabitHeatmapGrid
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.HeatmapCellUi
import com.momentum.core.designsystem.components.HydrationBarChart
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import java.util.Locale

@Composable
fun HealthHabitsScreen(
    modifier: Modifier = Modifier,
    viewModel: HealthViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val log = state.selectedLog
    val isWaterDone = state.selectedDayWaterMl >= state.preferences.waterTargetMl || log.waterCompletedManual
    var customWater by remember { mutableStateOf("") }
    var showFreezeConfirm by remember { mutableStateOf(false) }
    var studyInput by remember(state.selectedDate, log.studyMinutes) {
        mutableStateOf(if (log.studyMinutes > 0) log.studyMinutes.toString() else "")
    }
    var workoutInput by remember(state.selectedDate, log.workoutMinutes) {
        mutableStateOf(if (log.workoutMinutes > 0) log.workoutMinutes.toString() else "")
    }

    if (showFreezeConfirm) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showFreezeConfirm = false },
            containerColor = DaybookTheme.colors.bgSurface1,
            shape = androidx.compose.foundation.shape.RoundedCornerShape(6.dp),
            title = {
                Text(
                    text = "Use streak freeze?",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
            },
            text = {
                Text(
                    text = "This will consume 1 freeze (${state.streaks.availableFreezes} available) to protect your Wake, Exercise, and Brushing streaks for ${state.selectedDate}.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
            },
            dismissButton = {
                DaybookSecondaryButton(
                    text = "Cancel",
                    onClick = { showFreezeConfirm = false },
                )
            },
            confirmButton = {
                DaybookPrimaryButton(
                    text = "Use freeze",
                    accentColor = DaybookTheme.colors.accentSlate,
                    onClick = {
                        showFreezeConfirm = false
                        viewModel.useFreezeForSelectedDate()
                    },
                )
            },
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DaybookTheme.colors.bgCanvas),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Header + Use freeze (N)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Build a rhythm you can keep.",
                    style = DaybookTheme.typography.editorialHeadline,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Text(
                    text = "All historical records remain available in this workspace.",
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        DaybookStatusBadge(
                            text = state.selectedDate,
                            accentColor = DaybookTheme.colors.accentSlate,
                        )
                        if (state.selectedDate != DateUtils.todayIso()) {
                            Text(
                                text = "Jump to today",
                                style = DaybookTheme.typography.monoSmall,
                                color = DaybookTheme.colors.accentSignal,
                                modifier = Modifier.clickable { viewModel.selectDate(DateUtils.todayIso()) },
                            )
                        }
                    }
                    DaybookSecondaryButton(
                        text = "Use freeze (${state.streaks.availableFreezes})",
                        enabled = state.streaks.availableFreezes > 0 && !log.freezeUsed,
                        onClick = { showFreezeConfirm = true },
                        borderColor = DaybookTheme.colors.accentSlate,
                        contentColor = DaybookTheme.colors.accentSlate,
                    )
                }
                state.statusMessage?.let { msg ->
                    Text(
                        text = msg,
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.accentSlate,
                    )
                }
            }
        }

        // 2x2 Core Daily Habit Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HabitCard(
                        title = "Wake-up",
                        subtitle = "Target ${state.preferences.wakeTarget}",
                        completed = log.wakeCompleted,
                        onToggle = viewModel::toggleWake,
                        modifier = Modifier.weight(1f),
                    )
                    HabitCard(
                        title = "Exercise",
                        subtitle = if (log.workoutMinutes > 0) "${log.workoutMinutes} min logged" else "Log activity",
                        completed = log.exerciseCompleted,
                        onToggle = viewModel::toggleExercise,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HabitCard(
                        title = "Night brushing",
                        subtitle = "Bedtime ${state.preferences.bedtimeTarget}",
                        completed = log.brushingCompleted,
                        onToggle = viewModel::toggleBrushing,
                        modifier = Modifier.weight(1f),
                    )
                    HabitCard(
                        title = "Water",
                        subtitle = "${state.selectedDayWaterMl} / ${state.preferences.waterTargetMl} ml",
                        completed = isWaterDone,
                        onToggle = viewModel::toggleWaterManual,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Hydration Section
        item {
            HairlineCard {
                MicroLabel("Daily consumption")
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    Column {
                        Text(
                            text = "${state.selectedDayWaterMl} ml",
                            style = DaybookTheme.typography.kpiHero,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                        Text(
                            text = "ml today · target ${state.preferences.waterTargetMl} ml",
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                    }
                    Text(
                        text = String.format(Locale.US, "%.2f%%", state.selectedDayWaterExactPct),
                        style = DaybookTheme.typography.kpiValue,
                        color = if (isWaterDone) DaybookTheme.colors.accentSage else DaybookTheme.colors.accentSlate,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                DaybookHairlineProgressBar(
                    progress = (state.selectedDayWaterExactPct / 100.0).toFloat(),
                    fillColor = if (isWaterDone) DaybookTheme.colors.accentSage else DaybookTheme.colors.accentSlate,
                    height = 6.dp,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(250, 500, 750).forEach { ml ->
                        DaybookSecondaryButton(
                            text = "+$ml ml",
                            onClick = { viewModel.addWater(ml) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    DaybookTextField(
                        value = customWater,
                        onValueChange = { v -> customWater = v.filter { it.isDigit() } },
                        placeholder = "Custom amount in ml",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = DaybookTheme.typography.monoBody,
                        modifier = Modifier.weight(1f),
                    )
                    DaybookPrimaryButton(
                        text = "Add",
                        enabled = (customWater.toIntOrNull() ?: 0) > 0,
                        onClick = {
                            customWater.toIntOrNull()?.let { viewModel.addWater(it) }
                            customWater = ""
                        },
                    )
                }
                if (state.selectedDayWaterEntries.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    HairlineDivider()
                    Spacer(modifier = Modifier.height(8.dp))
                    MicroLabel("Logged entries (${state.selectedDayWaterEntries.size})")
                    state.selectedDayWaterEntries.take(6).forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "+${entry.amountMl} ml",
                                style = DaybookTheme.typography.monoSmall,
                                color = DaybookTheme.colors.inkPrimary,
                            )
                            IconButton(onClick = { viewModel.deleteWaterEntry(entry.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Undo ${entry.amountMl} ml entry",
                                    tint = DaybookTheme.colors.inkMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Hydration Trend (14-DAY HISTORY)
        item {
            HairlineCard {
                MicroLabel("14-day history")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Hydration trend",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                val hasWaterHistory = state.waterHistory14.any { it.totalMl > 0 }
                if (!hasWaterHistory) {
                    DaybookEmptyState(message = "Add water entries to build your history.")
                } else {
                    HydrationBarChart(
                        points = state.waterHistory14.map {
                            BarChartPoint(
                                label = DateUtils.formatShortMonthDay(DateUtils.parseDate(it.date)),
                                value = it.totalMl.toFloat(),
                                goalMet = it.goalMet,
                            )
                        },
                        targetValue = state.preferences.waterTargetMl.toFloat(),
                    )
                }
            }
        }

        // Habit Heatmap (35-DAY CONSISTENCY)
        item {
            HairlineCard {
                MicroLabel("35-day consistency")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Wake · exercise · brushing",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Spacer(modifier = Modifier.height(12.dp))
                HabitHeatmapGrid(
                    cells = state.heatmap35.map {
                        HeatmapCellUi(it.date, it.completedCount, it.freezeUsed)
                    },
                    selectedDate = state.selectedDate,
                    onSelectDate = viewModel::selectDate,
                )
                Spacer(modifier = Modifier.height(10.dp))
                val inspected = state.heatmap35.firstOrNull { it.date == state.selectedDate }
                if (inspected != null) {
                    Text(
                        text = buildString {
                            append("${inspected.date}: ")
                            append("Wake ${if (inspected.wakeCompleted) "✓" else "·"}  ")
                            append("Exercise ${if (inspected.exerciseCompleted) "✓" else "·"}  ")
                            append("Brushing ${if (inspected.brushingCompleted) "✓" else "·"}")
                            if (inspected.freezeUsed) append("  [Freeze]")
                        },
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.inkSecondary,
                    )
                }
            }
        }

        // Activity Logger (STUDY & WORKOUT)
        item {
            HairlineCard {
                MicroLabel("Study & workout")
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Activity logger",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
                Spacer(modifier = Modifier.height(14.dp))

                MicroLabel("Study minutes")
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    DaybookTextField(
                        value = studyInput,
                        onValueChange = { v -> studyInput = v.filter { it.isDigit() } },
                        placeholder = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = DaybookTheme.typography.monoBody,
                        modifier = Modifier.weight(1f),
                    )
                    DaybookPrimaryButton(
                        text = "Save",
                        onClick = { viewModel.setStudyMinutes(studyInput.toIntOrNull() ?: 0) },
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 60).forEach { m ->
                        DaybookChip(label = "+${m}m", selected = false, onClick = { viewModel.addStudyMinutes(m) })
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HairlineDivider()
                Spacer(modifier = Modifier.height(16.dp))

                MicroLabel("Workout minutes")
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    DaybookTextField(
                        value = workoutInput,
                        onValueChange = { v -> workoutInput = v.filter { it.isDigit() } },
                        placeholder = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = DaybookTheme.typography.monoBody,
                        modifier = Modifier.weight(1f),
                    )
                    DaybookPrimaryButton(
                        text = "Save",
                        onClick = { viewModel.setWorkoutMinutes(workoutInput.toIntOrNull() ?: 0) },
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(15, 30, 60).forEach { m ->
                        DaybookChip(label = "+${m}m", selected = false, onClick = { viewModel.addWorkoutMinutes(m) })
                    }
                }
            }
        }

        // Streaks (CONSISTENCY)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                EditorialSectionHeader(microLabel = "Consistency", title = "Streaks")
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StreakTile(label = "Wake streak", days = state.streaks.wakeDays, modifier = Modifier.weight(1f))
                    StreakTile(label = "Exercise streak", days = state.streaks.exerciseDays, modifier = Modifier.weight(1f))
                    StreakTile(label = "Brushing streak", days = state.streaks.brushingDays, modifier = Modifier.weight(1f))
                }
            }
        }

        // History (RECORDED DAYS)
        item {
            EditorialSectionHeader(microLabel = "Recorded days", title = "History")
        }
        if (state.allLogs.isEmpty()) {
            item {
                DaybookEmptyState(message = "No historical records yet.")
            }
        } else {
            items(state.allLogs, key = { it.date }) { record ->
                HairlineCard(
                    onClick = { viewModel.selectDate(record.date) },
                    borderColor = if (record.date == state.selectedDate) DaybookTheme.colors.accentSignal else DaybookTheme.colors.borderHairline,
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(text = record.date, style = DaybookTheme.typography.monoSmall, color = DaybookTheme.colors.inkPrimary)
                            Text(
                                text = "Study ${record.studyMinutes}m · Workout ${record.workoutMinutes}m",
                                style = DaybookTheme.typography.bodySmall,
                                color = DaybookTheme.colors.inkSecondary,
                            )
                        }
                        val bits = buildString {
                            if (record.wakeCompleted) append("W ")
                            if (record.exerciseCompleted) append("E ")
                            if (record.brushingCompleted) append("B ")
                            if (record.freezeUsed) append("FREEZE")
                        }.ifBlank { "—" }
                        MicroLabel(text = bits.trim(), color = DaybookTheme.colors.accentSage)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
private fun HabitCard(
    title: String,
    subtitle: String,
    completed: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HairlineCard(
        modifier = modifier,
        onClick = onToggle,
        borderColor = if (completed) DaybookTheme.colors.accentSage else DaybookTheme.colors.borderHairline,
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = DaybookTheme.typography.cardTitle, color = DaybookTheme.colors.inkPrimary)
                Text(text = subtitle, style = DaybookTheme.typography.monoSmall, color = DaybookTheme.colors.inkSecondary)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            DaybookCheckBox(
                checked = completed,
                onCheckedChange = { onToggle() },
                contentDescription = "Mark $title complete",
            )
            Text(
                text = if (completed) "Completed" else "Mark complete",
                style = DaybookTheme.typography.monoSmall,
                color = if (completed) DaybookTheme.colors.accentSage else DaybookTheme.colors.inkMuted,
            )
        }
    }
}

@Composable
private fun StreakTile(
    label: String,
    days: Int,
    modifier: Modifier = Modifier,
) {
    HairlineCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        MicroLabel(label)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "$days",
            style = DaybookTheme.typography.kpiValue,
            color = DaybookTheme.colors.accentSage,
        )
        Text(
            text = if (days == 1) "day" else "days",
            style = DaybookTheme.typography.monoSmall,
            color = DaybookTheme.colors.inkSecondary,
        )
    }
}
