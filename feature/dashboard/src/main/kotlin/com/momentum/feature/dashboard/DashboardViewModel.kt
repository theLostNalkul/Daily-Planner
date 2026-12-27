package com.momentum.feature.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.domain.AnalyticsCalculator
import com.momentum.core.domain.DateUtils
import com.momentum.core.domain.RecurrenceEngine
import com.momentum.core.model.AcademicMetrics
import com.momentum.core.model.DailyProductivityBreakdown
import com.momentum.core.model.DeadlineFeedItem
import com.momentum.core.model.FocusModule
import com.momentum.core.model.TaskInstance
import com.momentum.core.model.TaskStatus
import com.momentum.core.model.WeekPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

data class DashboardUiState(
    val todayLabel: String = "",
    val greeting: String = "",
    val enabledModules: Set<FocusModule> = FocusModule.entries.toSet(),
    val productivity: DailyProductivityBreakdown? = null,
    val wakeDoneToday: Boolean = false,
    val exerciseDoneToday: Boolean = false,
    val brushingDoneToday: Boolean = false,
    val studyMinutesToday: Int = 0,
    val workoutMinutesToday: Int = 0,
    val habitConsistencyPct: Double = 0.0,
    val academicMetrics: AcademicMetrics? = null,
    val weeklyTrendPoints: List<WeekPoint> = emptyList(),
    val currentWeekCompletionPct: Double? = null,
    val todayTasks: List<TaskInstance> = emptyList(),
    val upcomingDeadlines: List<DeadlineFeedItem> = emptyList(),
    val showCompletedDeadlines: Boolean = false,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: MomentumRepository,
) : ViewModel() {

    private val showCompletedDeadlines = MutableStateFlow(false)

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.tasks,
        repository.taskOccurrences,
        repository.dailyHealthLogs,
        repository.waterEntries,
        repository.preferences,
        repository.subjects,
        repository.syllabusTopics,
        repository.assessments,
        repository.assignments,
        repository.academicSnapshots,
        showCompletedDeadlines,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tasks = values[0] as List<com.momentum.core.model.TaskItem>
        @Suppress("UNCHECKED_CAST")
        val occurrences = values[1] as List<com.momentum.core.model.TaskOccurrence>
        @Suppress("UNCHECKED_CAST")
        val logs = values[2] as List<com.momentum.core.model.DailyHealthLog>
        @Suppress("UNCHECKED_CAST")
        val water = values[3] as List<com.momentum.core.model.WaterEntry>
        val prefs = values[4] as com.momentum.core.model.MomentumPreferences
        @Suppress("UNCHECKED_CAST")
        val subjects = values[5] as List<com.momentum.core.model.SubjectItem>
        @Suppress("UNCHECKED_CAST")
        val topics = values[6] as List<com.momentum.core.model.SyllabusTopicItem>
        @Suppress("UNCHECKED_CAST")
        val assessments = values[7] as List<com.momentum.core.model.AssessmentItem>
        @Suppress("UNCHECKED_CAST")
        val assignments = values[8] as List<com.momentum.core.model.AssignmentItem>
        @Suppress("UNCHECKED_CAST")
        val snapshots = values[9] as List<com.momentum.core.model.AcademicSnapshot>
        val showCompleted = values[10] as Boolean

        val today = LocalDate.now()
        val todayStr = DateUtils.formatIso(today)
        val todayLog = logs.firstOrNull { it.date == todayStr }

        val productivity = AnalyticsCalculator.computeDailyProductivity(
            date = today,
            tasks = tasks,
            occurrences = occurrences,
            waterEntries = water,
            waterTargetMl = prefs.waterTargetMl,
            dailyLog = todayLog,
        )

        val todayInstances = RecurrenceEngine.expandForDate(tasks, occurrences, today)
        val report = AnalyticsCalculator.computeWeeklyReport(
            selectedWeekStart = DateUtils.weekStart(today),
            today = today,
            tasks = tasks,
            occurrences = occurrences,
            logs = logs,
            waterEntries = water,
            waterTargetMl = prefs.waterTargetMl,
            topics = topics,
            assessments = assessments,
            assignments = assignments,
            snapshots = snapshots,
        )

        val subjectMap = subjects.associate { it.id to it.name }
        val deadlines = AnalyticsCalculator.computeUpcomingDeadlines(
            today = today,
            daysAhead = 45,
            tasks = tasks,
            occurrences = occurrences,
            assignments = assignments,
            subjectNames = subjectMap,
            includeCompleted = showCompleted,
        )

        DashboardUiState(
            todayLabel = DateUtils.formatFullHeader(today),
            greeting = DateUtils.greetingForHour(LocalTime.now().hour),
            enabledModules = prefs.enabledModules,
            productivity = productivity,
            wakeDoneToday = todayLog?.wakeCompleted == true,
            exerciseDoneToday = todayLog?.exerciseCompleted == true,
            brushingDoneToday = todayLog?.brushingCompleted == true,
            studyMinutesToday = todayLog?.studyMinutes ?: 0,
            workoutMinutesToday = todayLog?.workoutMinutes ?: 0,
            habitConsistencyPct = report.habitConsistencyPct,
            academicMetrics = report.currentAcademicMetrics,
            weeklyTrendPoints = report.trend8Weeks,
            currentWeekCompletionPct = report.trend8Weeks.lastOrNull()?.completionPct,
            todayTasks = todayInstances,
            upcomingDeadlines = deadlines,
            showCompletedDeadlines = showCompleted,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(
            todayLabel = DateUtils.formatFullHeader(LocalDate.now()),
            greeting = DateUtils.greetingForHour(LocalTime.now().hour),
        ),
    )

    fun toggleShowCompletedDeadlines(show: Boolean) {
        showCompletedDeadlines.value = show
    }

    fun toggleTaskCompletion(instance: TaskInstance) {
        viewModelScope.launch {
            val next = if (instance.isCompleted) TaskStatus.TODO else TaskStatus.COMPLETED
            repository.setTaskOccurrenceStatus(instance.task.id, instance.occurrenceDate, next)
        }
    }

    fun quickAddWater(amountMl: Int = 250) {
        viewModelScope.launch {
            repository.addWaterEntry(DateUtils.todayIso(), amountMl)
        }
    }

    fun toggleWakeToday() {
        viewModelScope.launch {
            repository.updateDailyLog(DateUtils.todayIso()) { it.copy(wakeCompleted = !it.wakeCompleted) }
        }
    }

    fun toggleExerciseToday() {
        viewModelScope.launch {
            repository.updateDailyLog(DateUtils.todayIso()) { it.copy(exerciseCompleted = !it.exerciseCompleted) }
        }
    }

    fun toggleBrushingToday() {
        viewModelScope.launch {
            repository.updateDailyLog(DateUtils.todayIso()) { it.copy(brushingCompleted = !it.brushingCompleted) }
        }
    }
}
