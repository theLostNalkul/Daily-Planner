package com.momentum.feature.health

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.domain.AnalyticsCalculator
import com.momentum.core.domain.DateUtils
import com.momentum.core.model.DailyHealthLog
import com.momentum.core.model.HabitDayCell
import com.momentum.core.model.HabitStreaks
import com.momentum.core.model.MomentumPreferences
import com.momentum.core.model.WaterDayPoint
import com.momentum.core.model.WaterEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HealthUiState(
    val selectedDate: String = DateUtils.todayIso(),
    val preferences: MomentumPreferences = MomentumPreferences(),
    val selectedLog: DailyHealthLog = DailyHealthLog(date = DateUtils.todayIso()),
    val selectedDayWaterEntries: List<WaterEntry> = emptyList(),
    val selectedDayWaterMl: Int = 0,
    val selectedDayWaterExactPct: Double = 0.0,
    val waterHistory14: List<WaterDayPoint> = emptyList(),
    val heatmap35: List<HabitDayCell> = emptyList(),
    val streaks: HabitStreaks = HabitStreaks(0, 0, 0, 0),
    val allLogs: List<DailyHealthLog> = emptyList(),
    val statusMessage: String? = null,
)

@HiltViewModel
class HealthViewModel @Inject constructor(
    private val repository: MomentumRepository,
) : ViewModel() {

    private val selectedDate = MutableStateFlow(DateUtils.todayIso())
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HealthUiState> = combine(
        repository.dailyHealthLogs,
        repository.waterEntries,
        repository.streakFreezes,
        repository.preferences,
        selectedDate,
        statusMessage,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val logs = values[0] as List<DailyHealthLog>
        @Suppress("UNCHECKED_CAST")
        val waterEntries = values[1] as List<WaterEntry>
        @Suppress("UNCHECKED_CAST")
        val freezes = values[2] as List<com.momentum.core.model.StreakFreezeEvent>
        val prefs = values[3] as MomentumPreferences
        val dateStr = values[4] as String
        val msg = values[5] as String?

        val today = LocalDate.now()
        val selectedLog = logs.firstOrNull { it.date == dateStr } ?: DailyHealthLog(date = dateStr)
        val dayWaterEntries = waterEntries.filter { it.date == dateStr }
        val dayWaterMl = dayWaterEntries.sumOf { it.amountMl }
        val target = prefs.waterTargetMl.coerceAtLeast(1)
        val exactPct = (dayWaterMl.toDouble() / target) * 100.0

        HealthUiState(
            selectedDate = dateStr,
            preferences = prefs,
            selectedLog = selectedLog,
            selectedDayWaterEntries = dayWaterEntries,
            selectedDayWaterMl = dayWaterMl,
            selectedDayWaterExactPct = exactPct,
            waterHistory14 = AnalyticsCalculator.computeWaterHistory(today, 14, waterEntries, logs, target),
            heatmap35 = AnalyticsCalculator.computeHabitHeatmap(today, 35, logs),
            streaks = AnalyticsCalculator.computeStreaks(today, logs, freezes),
            allLogs = logs.sortedByDescending { it.date },
            statusMessage = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HealthUiState(),
    )

    fun selectDate(dateIso: String) {
        selectedDate.value = dateIso
        statusMessage.value = null
    }

    fun shiftDate(days: Long) {
        val current = DateUtils.parseDate(selectedDate.value)
        val next = current.plusDays(days)
        if (!next.isAfter(LocalDate.now())) {
            selectedDate.value = DateUtils.formatIso(next)
            statusMessage.value = null
        }
    }

    fun clearMessage() { statusMessage.value = null }

    fun toggleWake() {
        val d = selectedDate.value
        viewModelScope.launch { repository.updateDailyLog(d) { it.copy(wakeCompleted = !it.wakeCompleted) } }
    }

    fun toggleExercise() {
        val d = selectedDate.value
        viewModelScope.launch { repository.updateDailyLog(d) { it.copy(exerciseCompleted = !it.exerciseCompleted) } }
    }

    fun toggleBrushing() {
        val d = selectedDate.value
        viewModelScope.launch { repository.updateDailyLog(d) { it.copy(brushingCompleted = !it.brushingCompleted) } }
    }

    fun toggleWaterManual() {
        val d = selectedDate.value
        viewModelScope.launch { repository.updateDailyLog(d) { it.copy(waterCompletedManual = !it.waterCompletedManual) } }
    }

    fun addWater(amountMl: Int) {
        if (amountMl <= 0) return
        val d = selectedDate.value
        viewModelScope.launch { repository.addWaterEntry(d, amountMl) }
    }

    fun deleteWaterEntry(entryId: String) {
        val d = selectedDate.value
        viewModelScope.launch { repository.deleteWaterEntry(entryId, d) }
    }

    fun setStudyMinutes(minutes: Int) {
        val d = selectedDate.value
        viewModelScope.launch {
            repository.updateDailyLog(d) { it.copy(studyMinutes = minutes.coerceAtLeast(0)) }
        }
    }

    fun addStudyMinutes(delta: Int) {
        val d = selectedDate.value
        viewModelScope.launch {
            repository.updateDailyLog(d) { it.copy(studyMinutes = (it.studyMinutes + delta).coerceAtLeast(0)) }
        }
    }

    fun setWorkoutMinutes(minutes: Int) {
        val d = selectedDate.value
        viewModelScope.launch {
            repository.updateDailyLog(d) { it.copy(workoutMinutes = minutes.coerceAtLeast(0)) }
        }
    }

    fun addWorkoutMinutes(delta: Int) {
        val d = selectedDate.value
        viewModelScope.launch {
            repository.updateDailyLog(d) {
                val next = (it.workoutMinutes + delta).coerceAtLeast(0)
                it.copy(workoutMinutes = next, exerciseCompleted = it.exerciseCompleted || next > 0)
            }
        }
    }

    fun useFreezeForSelectedDate() {
        val d = selectedDate.value
        viewModelScope.launch {
            val applied = repository.useStreakFreeze(d, "Manual freeze applied on $d")
            statusMessage.value = if (applied) {
                "Streak freeze applied to $d."
            } else {
                "No freeze available or already applied for $d."
            }
        }
    }
}
