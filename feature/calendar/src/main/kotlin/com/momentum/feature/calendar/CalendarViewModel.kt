package com.momentum.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.domain.AnalyticsCalculator
import com.momentum.core.domain.DateUtils
import com.momentum.core.domain.RecurrenceEngine
import com.momentum.core.model.AssignmentItem
import com.momentum.core.model.CalendarEventItem
import com.momentum.core.model.DailyHealthLog
import com.momentum.core.model.MomentumPreferences
import com.momentum.core.model.TaskInstance
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskOccurrence
import com.momentum.core.model.WaterEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

enum class CalendarViewMode(val label: String) {
    MONTH("month"),
    WEEK("week"),
    DAY("day"),
}

data class DayMarkers(
    val hasTasks: Boolean = false,
    val hasAssignments: Boolean = false,
    val hasEvents: Boolean = false,
    val hasHabits: Boolean = false,
)

data class CalendarUiState(
    val visibleMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val viewMode: CalendarViewMode = CalendarViewMode.MONTH,
    val markersByDate: Map<String, DayMarkers> = emptyMap(),
    val selectedDayTasks: List<TaskInstance> = emptyList(),
    val selectedDayAssignments: List<AssignmentItem> = emptyList(),
    val selectedDayEvents: List<CalendarEventItem> = emptyList(),
    val selectedDayLog: DailyHealthLog? = null,
    val selectedDayWaterMl: Int = 0,
    val waterTargetMl: Int = 3000,
    val selectedDayCompletionPct: Double = 0.0,
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val repository: MomentumRepository,
) : ViewModel() {

    private val visibleMonth = MutableStateFlow(YearMonth.now())
    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val viewMode = MutableStateFlow(CalendarViewMode.MONTH)

    val uiState: StateFlow<CalendarUiState> = combine(
        repository.tasks,
        repository.taskOccurrences,
        repository.assignments,
        repository.calendarEvents,
        repository.dailyHealthLogs,
        repository.waterEntries,
        repository.preferences,
        visibleMonth,
        selectedDate,
        viewMode,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tasks = values[0] as List<TaskItem>
        @Suppress("UNCHECKED_CAST")
        val occurrences = values[1] as List<TaskOccurrence>
        @Suppress("UNCHECKED_CAST")
        val assignments = values[2] as List<AssignmentItem>
        @Suppress("UNCHECKED_CAST")
        val events = values[3] as List<CalendarEventItem>
        @Suppress("UNCHECKED_CAST")
        val logs = values[4] as List<DailyHealthLog>
        @Suppress("UNCHECKED_CAST")
        val water = values[5] as List<WaterEntry>
        val prefs = values[6] as MomentumPreferences
        val month = values[7] as YearMonth
        val selDate = values[8] as LocalDate
        val mode = values[9] as CalendarViewMode

        val selIso = DateUtils.formatIso(selDate)
        val monthStart = month.atDay(1).minusDays(7)
        val monthEnd = month.atEndOfMonth().plusDays(7)

        val rangeInstances = RecurrenceEngine.expandInstancesInRange(tasks, occurrences, monthStart, monthEnd)
        val taskDates = rangeInstances.map { it.effectiveDate }.toSet()
        val assignmentDates = assignments.map { it.dueDate }.toSet()
        val eventDates = events.map { it.date }.toSet()
        val habitDates = logs.filter { it.wakeCompleted || it.exerciseCompleted || it.brushingCompleted }.map { it.date }.toSet()

        val allDates = taskDates + assignmentDates + eventDates + habitDates
        val markers = allDates.associateWith { d ->
            DayMarkers(
                hasTasks = d in taskDates,
                hasAssignments = d in assignmentDates,
                hasEvents = d in eventDates,
                hasHabits = d in habitDates,
            )
        }

        val dayTasks = RecurrenceEngine.expandForDate(tasks, occurrences, selDate)
        val dayAssignments = assignments.filter { it.dueDate == selIso }
        val dayEvents = events.filter { it.date == selIso }
        val dayLog = logs.firstOrNull { it.date == selIso }
        val prod = AnalyticsCalculator.computeDailyProductivity(
            date = selDate,
            tasks = tasks,
            occurrences = occurrences,
            waterEntries = water,
            waterTargetMl = prefs.waterTargetMl,
            dailyLog = dayLog,
        )

        CalendarUiState(
            visibleMonth = month,
            selectedDate = selDate,
            viewMode = mode,
            markersByDate = markers,
            selectedDayTasks = dayTasks,
            selectedDayAssignments = dayAssignments,
            selectedDayEvents = dayEvents,
            selectedDayLog = dayLog,
            selectedDayWaterMl = prod.waterMl,
            waterTargetMl = prefs.waterTargetMl,
            selectedDayCompletionPct = prod.productivityPct,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(),
    )

    fun setViewMode(mode: CalendarViewMode) { viewMode.value = mode }
    fun selectDate(date: LocalDate) {
        selectedDate.value = date
        visibleMonth.value = YearMonth.from(date)
    }

    fun previousPeriod() {
        when (viewMode.value) {
            CalendarViewMode.MONTH -> visibleMonth.value = visibleMonth.value.minusMonths(1)
            CalendarViewMode.WEEK -> selectDate(selectedDate.value.minusWeeks(1))
            CalendarViewMode.DAY -> selectDate(selectedDate.value.minusDays(1))
        }
    }

    fun nextPeriod() {
        when (viewMode.value) {
            CalendarViewMode.MONTH -> visibleMonth.value = visibleMonth.value.plusMonths(1)
            CalendarViewMode.WEEK -> selectDate(selectedDate.value.plusWeeks(1))
            CalendarViewMode.DAY -> selectDate(selectedDate.value.plusDays(1))
        }
    }

    fun saveEvent(event: CalendarEventItem) {
        viewModelScope.launch { repository.saveEvent(event) }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch { repository.deleteEvent(eventId) }
    }
}
