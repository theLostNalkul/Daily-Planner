package com.momentum.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.momentum.core.designsystem.components.DaybookPrimaryButton
import com.momentum.core.designsystem.components.DaybookStatusBadge
import com.momentum.core.designsystem.components.HairlineCard
import com.momentum.core.designsystem.components.HairlineDivider
import com.momentum.core.designsystem.components.MicroLabel
import com.momentum.core.designsystem.theme.DaybookTheme
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.CalendarEventItem
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showEventSheet by remember { mutableStateOf(false) }
    var editingEvent by remember { mutableStateOf<CalendarEventItem?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color.Transparent),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Controls header
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = viewModel::previousPeriod) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Previous", tint = DaybookTheme.colors.inkPrimary)
                        }
                        Text(
                            text = DateUtils.formatMonthYear(state.visibleMonth.atDay(1)),
                            style = DaybookTheme.typography.sectionTitle,
                            color = DaybookTheme.colors.inkPrimary,
                        )
                        IconButton(onClick = viewModel::nextPeriod) {
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Next", tint = DaybookTheme.colors.inkPrimary)
                        }
                    }
                    DaybookPrimaryButton(
                        text = "+ Event",
                        onClick = {
                            editingEvent = null
                            showEventSheet = true
                        },
                    )
                }

                // month / week / day switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, DaybookTheme.colors.borderHairline, RoundedCornerShape(4.dp)),
                ) {
                    CalendarViewMode.entries.forEach { mode ->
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
        }

        // Calendar grid / week / day view
        item {
            when (state.viewMode) {
                CalendarViewMode.MONTH -> MonthGridCard(
                    state = state,
                    onSelectDate = viewModel::selectDate,
                )
                CalendarViewMode.WEEK -> WeekStripCard(
                    state = state,
                    onSelectDate = viewModel::selectDate,
                )
                CalendarViewMode.DAY -> DayTimelineCard(state = state)
            }
        }

        // Selected Day Summary Header
        item {
            HairlineDivider()
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = DateUtils.formatOrdinalDaySummary(state.selectedDate),
                    style = DaybookTheme.typography.sectionTitle,
                    color = DaybookTheme.colors.inkPrimary,
                    modifier = Modifier.weight(1f),
                )
                DaybookStatusBadge(
                    text = "${state.selectedDayCompletionPct.roundToInt()}%",
                    accentColor = DaybookTheme.colors.accentSage,
                )
            }
        }

        // 6 Crisp Hairline Summary Tiles
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // 1. Tasks
                HairlineCard {
                    MicroLabel("Tasks")
                    Spacer(modifier = Modifier.height(6.dp))
                    if (state.selectedDayTasks.isEmpty()) {
                        Text("No scheduled tasks.", style = DaybookTheme.typography.bodySmall, color = DaybookTheme.colors.inkMuted)
                    } else {
                        state.selectedDayTasks.forEach { t ->
                            Text(
                                text = "• ${t.task.title}${if (t.isCompleted) " (done)" else ""}",
                                style = DaybookTheme.typography.bodySmall,
                                color = DaybookTheme.colors.inkPrimary,
                            )
                        }
                    }
                }

                // 2. Assignments and deadlines
                HairlineCard {
                    MicroLabel("Assignments and deadlines")
                    Spacer(modifier = Modifier.height(6.dp))
                    if (state.selectedDayAssignments.isEmpty()) {
                        Text("No assignment deadlines.", style = DaybookTheme.typography.bodySmall, color = DaybookTheme.colors.inkMuted)
                    } else {
                        state.selectedDayAssignments.forEach { a ->
                            Text(
                                text = "• ${a.title}${if (a.isCompleted) " (done)" else ""}",
                                style = DaybookTheme.typography.bodySmall,
                                color = DaybookTheme.colors.accentOchre,
                            )
                        }
                    }
                }

                // 3. Habits
                val log = state.selectedDayLog
                HairlineCard {
                    MicroLabel("Habits")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Wake: ${if (log?.wakeCompleted == true) "done" else "pending"}  ·  " +
                            "Exercise: ${if (log?.exerciseCompleted == true) "done" else "pending"}  ·  " +
                            "Brushing: ${if (log?.brushingCompleted == true) "done" else "pending"}",
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.inkPrimary,
                    )
                }

                // 4. Water
                val waterExact = (state.selectedDayWaterMl.toDouble() / state.waterTargetMl.coerceAtLeast(1)) * 100.0
                HairlineCard {
                    MicroLabel("Water")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${state.selectedDayWaterMl} ml / ${state.waterTargetMl} ml  (${String.format(Locale.US, "%.2f%%", waterExact)})",
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.accentSlate,
                    )
                }

                // 5. Study and workouts
                HairlineCard {
                    MicroLabel("Study and workouts")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${log?.studyMinutes ?: 0} study minutes  ·  ${log?.workoutMinutes ?: 0} workout minutes",
                        style = DaybookTheme.typography.monoSmall,
                        color = DaybookTheme.colors.inkPrimary,
                    )
                }

                // 6. Personal events
                HairlineCard {
                    MicroLabel("Personal events")
                    Spacer(modifier = Modifier.height(6.dp))
                    if (state.selectedDayEvents.isEmpty()) {
                        Text("No events.", style = DaybookTheme.typography.bodySmall, color = DaybookTheme.colors.inkMuted)
                    } else {
                        state.selectedDayEvents.forEach { e ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        editingEvent = e
                                        showEventSheet = true
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(text = e.title, style = DaybookTheme.typography.bodyMedium, color = DaybookTheme.colors.inkPrimary)
                                Text(
                                    text = listOfNotNull(e.startTime, e.endTime).joinToString("–").ifBlank { "All day" },
                                    style = DaybookTheme.typography.monoSmall,
                                    color = DaybookTheme.colors.inkSecondary,
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    if (showEventSheet) {
        EventEditorSheet(
            initialEvent = editingEvent,
            defaultDate = DateUtils.formatIso(state.selectedDate),
            onDismiss = { showEventSheet = false },
            onSave = viewModel::saveEvent,
            onDelete = viewModel::deleteEvent,
        )
    }
}

@Composable
private fun MonthGridCard(
    state: CalendarUiState,
    onSelectDate: (LocalDate) -> Unit,
) {
    val firstDay = state.visibleMonth.atDay(1)
    val startOffset = firstDay.dayOfWeek.value - 1 // Mon=0..Sun=6
    val gridStart = firstDay.minusDays(startOffset.toLong())
    val today = LocalDate.now()
    val weekdayHeaders = listOf("M", "T", "W", "T", "F", "S", "S")

    HairlineCard(contentPadding = PaddingValues(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            weekdayHeaders.forEach { lbl ->
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    MicroLabel(lbl)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        for (week in 0 until 6) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (dow in 0 until 7) {
                    val date = gridStart.plusDays((week * 7 + dow).toLong())
                    val inMonth = date.month == state.visibleMonth.month
                    val isSelected = date == state.selectedDate
                    val isToday = date == today
                    val marker = state.markersByDate[DateUtils.formatIso(date)]

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(3.dp))
                            .border(
                                width = if (isSelected) 1.5.dp else if (isToday) 1.dp else 0.5.dp,
                                color = when {
                                    isSelected -> DaybookTheme.colors.accentSignal
                                    isToday -> DaybookTheme.colors.inkPrimary
                                    else -> DaybookTheme.colors.borderHairline.copy(alpha = if (inMonth) 0.7f else 0.2f)
                                },
                                shape = RoundedCornerShape(3.dp),
                            )
                            .background(if (isSelected) DaybookTheme.colors.accentSignal.copy(alpha = 0.08f) else DaybookTheme.colors.bgCanvas.copy(alpha = if (inMonth) 1f else 0.4f))
                            .clickable { onSelectDate(date) }
                            .padding(3.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${date.dayOfMonth}",
                                style = DaybookTheme.typography.monoSmall,
                                color = if (inMonth) DaybookTheme.colors.inkPrimary else DaybookTheme.colors.inkMuted.copy(alpha = 0.5f),
                            )
                            if (marker != null) {
                                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                    if (marker.hasTasks) Box(Modifier.size(4.dp).background(DaybookTheme.colors.accentSlate))
                                    if (marker.hasAssignments) Box(Modifier.size(4.dp).background(DaybookTheme.colors.accentOchre))
                                    if (marker.hasEvents) Box(Modifier.size(4.dp).background(DaybookTheme.colors.accentSignal))
                                    if (marker.hasHabits) Box(Modifier.size(4.dp).background(DaybookTheme.colors.accentSage))
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
        }
    }
}

@Composable
private fun WeekStripCard(
    state: CalendarUiState,
    onSelectDate: (LocalDate) -> Unit,
) {
    val weekStart = DateUtils.weekStart(state.selectedDate)
    HairlineCard(contentPadding = PaddingValues(10.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (i in 0 until 7) {
                val date = weekStart.plusDays(i.toLong())
                val selected = date == state.selectedDate
                val marker = state.markersByDate[DateUtils.formatIso(date)]
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(3.dp))
                        .border(if (selected) 1.5.dp else 1.dp, if (selected) DaybookTheme.colors.accentSignal else DaybookTheme.colors.borderHairline, RoundedCornerShape(3.dp))
                        .background(DaybookTheme.colors.bgCanvas)
                        .clickable { onSelectDate(date) }
                        .padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MicroLabel(date.dayOfWeek.name.take(3))
                    Text("${date.dayOfMonth}", style = DaybookTheme.typography.monoBody, color = DaybookTheme.colors.inkPrimary)
                    if (marker != null && (marker.hasTasks || marker.hasEvents || marker.hasAssignments)) {
                        Box(Modifier.size(5.dp).background(DaybookTheme.colors.accentSignal))
                    }
                }
            }
        }
    }
}

@Composable
private fun DayTimelineCard(state: CalendarUiState) {
    val nowHour = LocalTime.now().hour
    val hours = 6..22
    HairlineCard(contentPadding = PaddingValues(12.dp)) {
        hours.forEach { hour ->
            val hourPrefix = String.format(Locale.US, "%02d:", hour)
            val matchingTasks = state.selectedDayTasks.filter { it.effectiveTime?.startsWith(hourPrefix) == true }
            val matchingEvents = state.selectedDayEvents.filter { it.startTime?.startsWith(hourPrefix) == true }
            val isCurrentHour = state.selectedDate == LocalDate.now() && hour == nowHour
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = String.format(Locale.US, "%02d:00", hour),
                    style = DaybookTheme.typography.monoSmall,
                    color = if (isCurrentHour) DaybookTheme.colors.accentSignal else DaybookTheme.colors.inkMuted,
                    modifier = Modifier.padding(end = 10.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isCurrentHour) 1.5.dp else 1.dp)
                            .background(if (isCurrentHour) DaybookTheme.colors.accentSignal else DaybookTheme.colors.borderHairline),
                    )
                    matchingTasks.forEach {
                        Text(text = "■ ${it.task.title}", style = DaybookTheme.typography.bodySmall, color = DaybookTheme.colors.accentSlate)
                    }
                    matchingEvents.forEach {
                        Text(text = "◆ ${it.title}", style = DaybookTheme.typography.bodySmall, color = DaybookTheme.colors.accentSignal)
                    }
                }
            }
        }
    }
}
