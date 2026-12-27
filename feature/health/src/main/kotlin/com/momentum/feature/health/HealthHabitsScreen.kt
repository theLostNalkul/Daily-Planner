package com.momentum.feature.health

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Bedtime
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentum.core.designsystem.audio.LocalMomentumSounds
import com.momentum.core.designsystem.audio.MomentumSfx
import com.momentum.core.designsystem.components.BarChartPoint
import com.momentum.core.designsystem.components.CompletionPulseAuraBox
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
import com.momentum.core.designsystem.components.WaterCompletionAuraBox
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.designsystem.theme.contrastInkFor
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.FocusModule
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HealthHabitsScreen(
    modifier: Modifier = Modifier,
    viewModel: HealthViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val log = state.selectedLog
    val sounds = LocalMomentumSounds.current
    val enabled = state.preferences.enabledModules
    val showHabits = FocusModule.HABITS in enabled
    val showHydration = FocusModule.HYDRATION in enabled
    val showWorkouts = FocusModule.WORKOUTS in enabled

    val isWaterDone = state.selectedDayWaterMl >= state.preferences.waterTargetMl || log.waterCompletedManual
    val isToday = state.selectedDate == DateUtils.todayIso()
    val dateLabel = if (isToday) "Today" else DateUtils.formatShortMonthDay(DateUtils.parseDate(state.selectedDate))

    var customWater by remember { mutableStateOf("") }
    var showCustomWater by remember { mutableStateOf(false) }
    var showFreezeConfirm by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var waterAuraTrigger by remember { mutableIntStateOf(0) }
    var consumedWaterAura by remember { mutableIntStateOf(0) }
    var logAuraTrigger by remember { mutableIntStateOf(0) }
    var consumedLogAura by remember { mutableIntStateOf(0) }
    var studyInput by remember(state.selectedDate, log.studyMinutes) {
        mutableStateOf(if (log.studyMinutes > 0) log.studyMinutes.toString() else "")
    }
    var workoutInput by remember(state.selectedDate, log.workoutMinutes) {
        mutableStateOf(if (log.workoutMinutes > 0) log.workoutMinutes.toString() else "")
    }

    if (showFreezeConfirm) {
        AlertDialog(
            onDismissRequest = { showFreezeConfirm = false },
            containerColor = DaybookTheme.colors.bgSurface1,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Use a streak freeze?",
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                )
            },
            text = {
                Text(
                    text = "Spend 1 freeze (${state.streaks.availableFreezes} left) to protect your streaks for $dateLabel without breaking your run.",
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
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Compact date switcher + sleek freeze pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(DaybookTheme.colors.bgSurface1)
                        .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(999.dp)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = { viewModel.shiftDate(-1) },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Outlined.ChevronLeft,
                            contentDescription = "Previous day",
                            tint = DaybookTheme.colors.inkPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = dateLabel,
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.inkPrimary,
                        modifier = Modifier
                            .clickable { viewModel.selectDate(DateUtils.todayIso()) }
                            .padding(horizontal = 6.dp),
                    )
                    IconButton(
                        onClick = { viewModel.shiftDate(1) },
                        enabled = !isToday,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Outlined.ChevronRight,
                            contentDescription = "Next day",
                            tint = if (isToday) DaybookTheme.colors.inkMuted.copy(alpha = 0.4f) else DaybookTheme.colors.inkPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                if (showHabits) {
                    val canUse = state.streaks.availableFreezes > 0 && !log.freezeUsed
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(DaybookTheme.colors.accentSlate.copy(alpha = if (canUse) 0.14f else 0.08f))
                            .border(
                                1.dp,
                                DaybookTheme.colors.accentSlate.copy(alpha = if (canUse) 0.45f else 0.2f),
                                RoundedCornerShape(999.dp),
                            )
                            .clickable(enabled = canUse) { showFreezeConfirm = true }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Outlined.AcUnit,
                            contentDescription = null,
                            tint = DaybookTheme.colors.accentSlate,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (log.freezeUsed) "Frozen" else "${state.streaks.availableFreezes} freeze",
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.accentSlate,
                        )
                    }
                }
            }
            state.statusMessage?.let { msg ->
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = msg,
                    style = DaybookTheme.typography.monoSmall,
                    color = DaybookTheme.colors.accentSlate,
                )
            }
        }

        // Daily Habits (2x2 clean tactile cards — zero repetitive "Mark complete" text!)
        if (showHabits) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HabitTile(
                            icon = Icons.Outlined.WbSunny,
                            title = "Wake-up",
                            subtitle = "By ${state.preferences.wakeTarget}",
                            streak = state.streaks.wakeDays,
                            completed = log.wakeCompleted,
                            accent = DaybookTheme.colors.accentOchre,
                            onToggle = {
                                if (!log.wakeCompleted) sounds?.play(MomentumSfx.TASK_COMPLETE) else sounds?.play(MomentumSfx.UI_CLICK, 0.45f)
                                viewModel.toggleWake()
                            },
                            modifier = Modifier.weight(1f),
                        )
                        HabitTile(
                            icon = Icons.Outlined.DirectionsRun,
                            title = "Exercise",
                            subtitle = if (log.workoutMinutes > 0) "${log.workoutMinutes} min" else "Daily move",
                            streak = state.streaks.exerciseDays,
                            completed = log.exerciseCompleted,
                            accent = DaybookTheme.colors.accentSage,
                            onToggle = {
                                if (!log.exerciseCompleted) sounds?.play(MomentumSfx.TASK_COMPLETE) else sounds?.play(MomentumSfx.UI_CLICK, 0.45f)
                                viewModel.toggleExercise()
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        HabitTile(
                            icon = Icons.Outlined.Bedtime,
                            title = "Brushing",
                            subtitle = "By ${state.preferences.bedtimeTarget}",
                            streak = state.streaks.brushingDays,
                            completed = log.brushingCompleted,
                            accent = DaybookTheme.colors.accentSignal,
                            onToggle = {
                                if (!log.brushingCompleted) sounds?.play(MomentumSfx.TASK_COMPLETE) else sounds?.play(MomentumSfx.UI_CLICK, 0.45f)
                                viewModel.toggleBrushing()
                            },
                            modifier = Modifier.weight(1f),
                        )
                        HabitTile(
                            icon = Icons.Outlined.WaterDrop,
                            title = "Water",
                            subtitle = "${state.selectedDayWaterMl} / ${state.preferences.waterTargetMl} ml",
                            streak = null,
                            completed = isWaterDone,
                            accent = DaybookTheme.colors.accentSlate,
                            onToggle = {
                                if (!isWaterDone) {
                                    waterAuraTrigger++
                                    sounds?.play(MomentumSfx.PROCESS_DONE)
                                } else {
                                    sounds?.play(MomentumSfx.UI_CLICK, 0.45f)
                                }
                                viewModel.toggleWaterManual()
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Hydration Card (clean rounded %, pill progress bar, collapsible custom input & entries)
        if (showHydration) {
            item {
                val pctInt = state.selectedDayWaterExactPct.roundToInt()
                val waterAccent = if (isWaterDone) DaybookTheme.colors.accentSage else DaybookTheme.colors.accentSlate

                WaterCompletionAuraBox(
                    triggerCount = waterAuraTrigger,
                    consumedCount = consumedWaterAura,
                    onAuraStarted = { consumedWaterAura = it },
                ) {
                HairlineCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            MicroLabel("Water today")
                            Text(
                                text = "${state.selectedDayWaterMl} ml",
                                style = DaybookTheme.typography.kpiHero,
                                color = DaybookTheme.colors.inkPrimary,
                            )
                            Text(
                                text = "Goal ${state.preferences.waterTargetMl} ml",
                                style = DaybookTheme.typography.bodySmall,
                                color = DaybookTheme.colors.inkSecondary,
                            )
                        }
                        DaybookStatusBadge(text = "$pctInt%", accentColor = waterAccent)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    DaybookHairlineProgressBar(
                        progress = (state.selectedDayWaterExactPct / 100.0).toFloat(),
                        fillColor = waterAccent,
                        height = 8.dp,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(250, 500, 750).forEach { ml ->
                            DaybookSecondaryButton(
                                text = "+$ml ml",
                                playClickSound = (state.selectedDayWaterMl >= state.preferences.waterTargetMl || state.selectedDayWaterMl + ml < state.preferences.waterTargetMl),
                                onClick = {
                                    val before = state.selectedDayWaterMl
                                    val target = state.preferences.waterTargetMl
                                    viewModel.addWater(ml)
                                    if (before < target && before + ml >= target) {
                                        waterAuraTrigger++
                                        sounds?.play(MomentumSfx.PROCESS_DONE)
                                    }
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCustomWater = !showCustomWater }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (state.selectedDayWaterEntries.isNotEmpty()) {
                                "Custom amount & log (${state.selectedDayWaterEntries.size})"
                            } else {
                                "Custom amount"
                            },
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                        Icon(
                            imageVector = if (showCustomWater) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                            contentDescription = null,
                            tint = DaybookTheme.colors.inkMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    AnimatedVisibility(visible = showCustomWater) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                DaybookTextField(
                                    value = customWater,
                                    onValueChange = { v -> customWater = v.filter { it.isDigit() } },
                                    placeholder = "Amount in ml",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    textStyle = DaybookTheme.typography.monoBody,
                                    modifier = Modifier.weight(1f),
                                )
                                DaybookPrimaryButton(
                                    text = "Add",
                                    enabled = (customWater.toIntOrNull() ?: 0) > 0,
                                    playClickSound = (state.selectedDayWaterMl >= state.preferences.waterTargetMl || state.selectedDayWaterMl + (customWater.toIntOrNull() ?: 0) < state.preferences.waterTargetMl),
                                    onClick = {
                                        val addMl = customWater.toIntOrNull() ?: return@DaybookPrimaryButton
                                        val before = state.selectedDayWaterMl
                                        val target = state.preferences.waterTargetMl
                                        viewModel.addWater(addMl)
                                        if (before < target && before + addMl >= target) {
                                            waterAuraTrigger++
                                            sounds?.play(MomentumSfx.PROCESS_DONE)
                                        }
                                        customWater = ""
                                    },
                                )
                            }
                            if (state.selectedDayWaterEntries.isNotEmpty()) {
                                HairlineDivider()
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
                                        IconButton(
                                            onClick = { viewModel.deleteWaterEntry(entry.id) },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Delete,
                                                contentDescription = "Remove ${entry.amountMl} ml",
                                                tint = DaybookTheme.colors.inkMuted,
                                                modifier = Modifier.size(16.dp),
                                            )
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

        // Session Logger (Workouts & Study)
        if (showWorkouts) {
            item {
                CompletionPulseAuraBox(
                    triggerCount = logAuraTrigger,
                    consumedCount = consumedLogAura,
                    onAuraStarted = { consumedLogAura = it },
                    durationMillis = 720,
                ) {
                    HairlineCard {
                        EditorialSectionHeader(title = "Log time")
                        Spacer(modifier = Modifier.height(12.dp))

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
                                playClickSound = (studyInput.toIntOrNull() ?: 0) <= 0,
                                onClick = {
                                    val mins = studyInput.toIntOrNull() ?: 0
                                    viewModel.setStudyMinutes(mins)
                                    if (mins > 0) {
                                        logAuraTrigger++
                                        sounds?.play(MomentumSfx.TASK_COMPLETE)
                                    }
                                },
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 60).forEach { m ->
                                DaybookChip(
                                    label = "+${m}m",
                                    selected = false,
                                    playClickSound = false,
                                    onClick = {
                                        viewModel.addStudyMinutes(m)
                                        logAuraTrigger++
                                        sounds?.play(MomentumSfx.TASK_COMPLETE)
                                    },
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HairlineDivider()
                        Spacer(modifier = Modifier.height(14.dp))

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
                                playClickSound = (workoutInput.toIntOrNull() ?: 0) <= 0,
                                onClick = {
                                    val mins = workoutInput.toIntOrNull() ?: 0
                                    viewModel.setWorkoutMinutes(mins)
                                    if (mins > 0) {
                                        logAuraTrigger++
                                        sounds?.play(MomentumSfx.TASK_COMPLETE)
                                    }
                                },
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15, 30, 60).forEach { m ->
                                DaybookChip(
                                    label = "+${m}m",
                                    selected = false,
                                    playClickSound = false,
                                    onClick = {
                                        viewModel.addWorkoutMinutes(m)
                                        logAuraTrigger++
                                        sounds?.play(MomentumSfx.TASK_COMPLETE)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Trends: 14-day hydration chart (only if data exists or Hydration enabled)
        if (showHydration && state.waterHistory14.any { it.totalMl > 0 }) {
            item {
                HairlineCard {
                    EditorialSectionHeader(microLabel = "Last 14 days", title = "Hydration trend")
                    Spacer(modifier = Modifier.height(12.dp))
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

        // 35-day habit consistency heatmap
        if (showHabits) {
            item {
                HairlineCard {
                    EditorialSectionHeader(microLabel = "Last 35 days", title = "Consistency")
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
                                append("${DateUtils.formatShortMonthDay(DateUtils.parseDate(inspected.date))}: ")
                                append("Wake ${if (inspected.wakeCompleted) "✓" else "·"}  ")
                                append("Exercise ${if (inspected.exerciseCompleted) "✓" else "·"}  ")
                                append("Brushing ${if (inspected.brushingCompleted) "✓" else "·"}")
                                if (inspected.freezeUsed) append("  · Frozen")
                            },
                            style = DaybookTheme.typography.monoSmall,
                            color = DaybookTheme.colors.inkSecondary,
                        )
                    }
                }
            }
        }

        // Collapsible History Log
        if (state.allLogs.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showHistory = !showHistory }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Past days (${state.allLogs.size})",
                        style = DaybookTheme.typography.sectionTitle,
                        color = DaybookTheme.colors.inkPrimary,
                    )
                    Icon(
                        imageVector = if (showHistory) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = DaybookTheme.colors.inkSecondary,
                    )
                }
            }
            if (showHistory) {
                items(state.allLogs.take(30), key = { it.date }) { record ->
                    HairlineCard(
                        onClick = { viewModel.selectDate(record.date) },
                        borderColor = if (record.date == state.selectedDate) DaybookTheme.colors.accentSignal else DaybookTheme.colors.borderHairline,
                        contentPadding = PaddingValues(14.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(text = record.date, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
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
                                if (record.freezeUsed) append("Freeze")
                            }.ifBlank { "—" }
                            MicroLabel(text = bits.trim(), color = DaybookTheme.colors.accentSage)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HabitTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    streak: Int?,
    completed: Boolean,
    accent: Color,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val popScale = remember { Animatable(1f) }
    val pulse = remember { Animatable(0f) }

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            }
            .clip(RoundedCornerShape(20.dp))
            .background(if (completed) accent.copy(alpha = 0.12f) else DaybookTheme.colors.bgSurface1)
            .drawWithContent {
                drawContent()
                val t = pulse.value
                if (t > 0.01f && t < 0.99f) {
                    val env = sin(t * Math.PI).toFloat().coerceIn(0f, 1f)
                    val corner = 20.dp.toPx()
                    val headX = size.width * (1.25f - 1.5f * t)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF34D399).copy(alpha = 0.85f * env),
                                Color(0xFFA7F3D0).copy(alpha = env),
                                Color.Transparent,
                            ),
                            startX = headX - size.width * 0.45f,
                            endX = headX + size.width * 0.45f,
                        ),
                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                        size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                        cornerRadius = CornerRadius(corner, corner),
                        style = Stroke(width = 2.8.dp.toPx()),
                    )
                }
            }
            .border(
                width = if (completed) 1.5.dp else 1.dp,
                color = if (completed) accent.copy(alpha = 0.65f) else DaybookTheme.colors.borderHairline,
                shape = RoundedCornerShape(20.dp),
            )
            .clickable {
                if (!completed) {
                    scope.launch {
                        popScale.snapTo(0.95f)
                        popScale.animateTo(
                            1f,
                            spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                        )
                    }
                    scope.launch {
                        pulse.snapTo(0f)
                        pulse.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
                        pulse.snapTo(0f)
                    }
                }
                onToggle()
            }
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = if (completed) 0.22f else 0.13f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }

            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (completed) accent else Color.Transparent)
                    .border(
                        width = 1.5.dp,
                        color = if (completed) accent else DaybookTheme.colors.inkMuted.copy(alpha = 0.55f),
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (completed) {
                    Icon(
                        Icons.Outlined.Check,
                        contentDescription = "Done",
                        tint = contrastInkFor(accent),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = DaybookTheme.typography.cardTitle,
                color = DaybookTheme.colors.inkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = subtitle,
                    style = DaybookTheme.typography.bodySmall,
                    color = DaybookTheme.colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (streak != null && streak > 0) {
                    AnimatedContent(
                        targetState = streak,
                        transitionSpec = {
                            (slideInVertically { it } + fadeIn()) togetherWith
                                (slideOutVertically { -it } + fadeOut())
                        },
                        label = "streakRoll",
                    ) { count ->
                        Text(
                            text = "${count}d",
                            style = DaybookTheme.typography.monoSmall,
                            color = accent,
                        )
                    }
                }
            }
        }
    }
}
