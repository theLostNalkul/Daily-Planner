package com.momentum.planner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.domain.DateUtils
import com.momentum.core.domain.RecurrenceEngine
import com.momentum.core.model.CalendarEventItem
import com.momentum.core.model.FocusModule
import com.momentum.core.model.GlobalSearchResult
import com.momentum.core.model.MomentumPreferences
import com.momentum.core.model.SubjectItem
import com.momentum.core.model.TaskItem
import com.momentum.core.model.ThemeMode
import com.momentum.core.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class ActiveReminderItem(
    val title: String,
    val subtitle: String,
    val isOverdue: Boolean,
)

data class AppShellState(
    val isLoaded: Boolean = false,
    val preferences: MomentumPreferences = MomentumPreferences(),
    val todayLabel: String = DateUtils.formatFullHeader(LocalDate.now()),
    val todayCompletionFraction: Float = 0f,
    val searchResults: List<GlobalSearchResult> = emptyList(),
    val activeReminders: List<ActiveReminderItem> = emptyList(),
    val hasActiveIndicator: Boolean = false,
)

@HiltViewModel
class AppShellViewModel @Inject constructor(
    private val repository: MomentumRepository,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    private val searchResults = MutableStateFlow<List<GlobalSearchResult>>(emptyList())

    val uiState: StateFlow<AppShellState> = combine(
        repository.preferences,
        repository.tasks,
        repository.taskOccurrences,
        repository.assignments,
        repository.calendarEvents,
        repository.waterEntries,
        searchResults,
    ) { values ->
        val prefs = values[0] as MomentumPreferences
        @Suppress("UNCHECKED_CAST")
        val tasks = values[1] as List<TaskItem>
        @Suppress("UNCHECKED_CAST")
        val occurrences = values[2] as List<com.momentum.core.model.TaskOccurrence>
        @Suppress("UNCHECKED_CAST")
        val assignments = values[3] as List<com.momentum.core.model.AssignmentItem>
        @Suppress("UNCHECKED_CAST")
        val events = values[4] as List<CalendarEventItem>
        @Suppress("UNCHECKED_CAST")
        val waterEntries = values[5] as List<com.momentum.core.model.WaterEntry>
        @Suppress("UNCHECKED_CAST")
        val results = values[6] as List<GlobalSearchResult>

        val today = LocalDate.now()
        val todayStr = DateUtils.formatIso(today)
        val reminders = mutableListOf<ActiveReminderItem>()

        if (prefs.remindersEnabled) {
            if (prefs.channelWakeEnabled) {
                reminders += ActiveReminderItem("Wake-up target", "Daily at ${prefs.wakeTarget}", false)
            }
            if (prefs.channelBedtimeEnabled) {
                reminders += ActiveReminderItem("Bedtime & night brushing", "Daily at ${prefs.bedtimeTarget}", false)
            }
            if (prefs.channelHydrationEnabled) {
                reminders += ActiveReminderItem("Hydration nudges", "Every ${prefs.hydrationIntervalMinutes} min · target ${prefs.waterTargetMl} ml", false)
            }
        }

        val overdueTasks = RecurrenceEngine.expandInstancesInRange(tasks, occurrences, today.minusDays(14), today.minusDays(1))
            .filter { !it.isCompleted }
        overdueTasks.take(5).forEach {
            reminders += ActiveReminderItem(it.task.title, "Overdue task · ${it.effectiveDate}", true)
        }
        assignments.filter { !it.isCompleted && it.dueDate <= DateUtils.formatIso(today.plusDays(3)) }.take(5).forEach {
            reminders += ActiveReminderItem(it.title, "Assignment due ${it.dueDate}", it.dueDate < todayStr)
        }
        events.filter { it.date == todayStr }.take(5).forEach {
            reminders += ActiveReminderItem(it.title, "Today's event${it.startTime?.let { t -> " at $t" } ?: ""}", false)
        }

        val todayProd = com.momentum.core.domain.AnalyticsCalculator.computeDailyProductivity(
            date = today,
            tasks = tasks,
            occurrences = occurrences,
            waterEntries = waterEntries,
            waterTargetMl = prefs.waterTargetMl,
        )

        AppShellState(
            isLoaded = true,
            preferences = prefs,
            todayLabel = DateUtils.formatFullHeader(today),
            todayCompletionFraction = (todayProd.productivityPct / 100.0).coerceIn(0.0, 1.0).toFloat(),
            searchResults = results,
            activeReminders = reminders,
            hasActiveIndicator = overdueTasks.isNotEmpty() || reminders.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppShellState(),
    )

    init {
        viewModelScope.launch {
            repository.recordCurrentWeekAcademicSnapshot()
            repository.evaluateStreakFreezeAutomation()
        }
    }

    fun toggleTheme(currentlyDark: Boolean) {
        viewModelScope.launch {
            val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
            repository.updatePreferences { it.copy(themeMode = next) }
        }
    }

    fun completeOnboarding(modules: Set<FocusModule>) {
        viewModelScope.launch {
            repository.updatePreferences {
                it.copy(
                    enabledModules = modules.ifEmpty { FocusModule.entries.toSet() },
                    hasCompletedOnboarding = true,
                    hasCompletedWalkthrough = false,
                )
            }
        }
    }

    fun replayOnboarding() {
        viewModelScope.launch {
            repository.updatePreferences {
                it.copy(
                    hasCompletedOnboarding = false,
                    hasCompletedWalkthrough = false,
                )
            }
        }
    }

    fun completeWalkthrough() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(hasCompletedWalkthrough = true) }
        }
    }

    fun replayWalkthrough() {
        viewModelScope.launch {
            repository.updatePreferences { it.copy(hasCompletedWalkthrough = false) }
        }
    }

    fun search(query: String) {
        viewModelScope.launch {
            searchResults.value = repository.searchAll(query)
        }
    }

    fun clearSearch() {
        searchResults.value = emptyList()
    }

    fun saveQuickTask(task: TaskItem) {
        viewModelScope.launch {
            repository.saveTask(task)
            reschedule()
        }
    }

    fun saveQuickSubject(subject: SubjectItem) {
        viewModelScope.launch { repository.saveSubject(subject) }
    }

    fun saveQuickEvent(event: CalendarEventItem) {
        viewModelScope.launch {
            repository.saveEvent(event)
            reschedule()
        }
    }

    private suspend fun reschedule() {
        scheduler.rescheduleAll(
            preferences = repository.preferences.first(),
            tasks = repository.tasks.first(),
            assignments = repository.assignments.first(),
            events = repository.calendarEvents.first(),
        )
    }
}
