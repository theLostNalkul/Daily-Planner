package com.momentum.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.domain.AnalyticsCalculator
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.WeeklyReportData
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

data class ReportsUiState(
    val selectedWeekStart: LocalDate = DateUtils.weekStart(LocalDate.now()),
    val report: WeeklyReportData? = null,
)

@HiltViewModel
class ReportsViewModel @Inject constructor(
    private val repository: MomentumRepository,
) : ViewModel() {

    private val selectedWeekStart = MutableStateFlow(DateUtils.weekStart(LocalDate.now()))

    val uiState: StateFlow<ReportsUiState> = combine(
        repository.tasks,
        repository.taskOccurrences,
        repository.dailyHealthLogs,
        repository.waterEntries,
        repository.preferences,
        repository.syllabusTopics,
        repository.assessments,
        repository.assignments,
        repository.academicSnapshots,
        selectedWeekStart,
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
        val topics = values[5] as List<com.momentum.core.model.SyllabusTopicItem>
        @Suppress("UNCHECKED_CAST")
        val assessments = values[6] as List<com.momentum.core.model.AssessmentItem>
        @Suppress("UNCHECKED_CAST")
        val assignments = values[7] as List<com.momentum.core.model.AssignmentItem>
        @Suppress("UNCHECKED_CAST")
        val snapshots = values[8] as List<com.momentum.core.model.AcademicSnapshot>
        val weekStart = values[9] as LocalDate

        val report = AnalyticsCalculator.computeWeeklyReport(
            selectedWeekStart = weekStart,
            today = LocalDate.now(),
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
        ReportsUiState(selectedWeekStart = weekStart, report = report)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ReportsUiState(),
    )

    fun previousWeek() { selectedWeekStart.value = selectedWeekStart.value.minusWeeks(1) }
    fun nextWeek() {
        val current = DateUtils.weekStart(LocalDate.now())
        val candidate = selectedWeekStart.value.plusWeeks(1)
        if (!candidate.isAfter(current)) selectedWeekStart.value = candidate
    }
}
