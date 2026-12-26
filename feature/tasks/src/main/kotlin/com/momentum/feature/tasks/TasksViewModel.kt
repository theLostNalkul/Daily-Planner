package com.momentum.feature.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.domain.DateUtils
import com.momentum.core.domain.RecurrenceEngine
import com.momentum.core.model.TaskCategory
import com.momentum.core.model.TaskInstance
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskOccurrence
import com.momentum.core.model.TaskStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class TaskViewMode(val label: String) {
    LIST("List"),
    KANBAN("Kanban"),
    SCHEDULE("Schedule"),
}

enum class TaskScopeFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    OVERDUE("Overdue"),
    TODAY("Today"),
}

enum class TaskSortOption(val label: String) {
    DEADLINE("Deadline"),
    PRIORITY("Priority"),
    CREATED_DATE("Created Date"),
    CATEGORY("Category"),
}

data class TasksUiState(
    val searchQuery: String = "",
    val selectedCategory: TaskCategory? = null, // null = All
    val scopeFilter: TaskScopeFilter = TaskScopeFilter.ALL,
    val sortOption: TaskSortOption = TaskSortOption.DEADLINE,
    val viewMode: TaskViewMode = TaskViewMode.LIST,
    val instances: List<TaskInstance> = emptyList(),
    val todayCompletionPct: Double? = null,
    val todayCompletedCount: Int = 0,
    val todayTotalCount: Int = 0,
)

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val repository: MomentumRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<TaskCategory?>(null)
    private val scopeFilter = MutableStateFlow(TaskScopeFilter.ALL)
    private val sortOption = MutableStateFlow(TaskSortOption.DEADLINE)
    private val viewMode = MutableStateFlow(TaskViewMode.LIST)

    val uiState: StateFlow<TasksUiState> = combine(
        repository.tasks,
        repository.taskOccurrences,
        searchQuery,
        selectedCategory,
        scopeFilter,
        sortOption,
        viewMode,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tasks = values[0] as List<TaskItem>
        @Suppress("UNCHECKED_CAST")
        val occurrences = values[1] as List<TaskOccurrence>
        val query = values[2] as String
        val cat = values[3] as TaskCategory?
        val scope = values[4] as TaskScopeFilter
        val sort = values[5] as TaskSortOption
        val mode = values[6] as TaskViewMode

        val today = LocalDate.now()
        val todayStr = DateUtils.formatIso(today)
        val rangeStart = today.minusDays(30)
        val rangeEnd = today.plusDays(60)
        val expanded = RecurrenceEngine.expandInstancesInRange(tasks, occurrences, rangeStart, rangeEnd)

        val todayAll = expanded.filter { it.effectiveDate == todayStr }
        val todayDone = todayAll.count { it.isCompleted }
        val todayPct = if (todayAll.isNotEmpty()) (todayDone.toDouble() / todayAll.size) * 100.0 else null

        val filtered = expanded
            .filter { inst ->
                val matchesQuery = query.isBlank() ||
                    inst.task.title.contains(query, ignoreCase = true) ||
                    inst.task.notes.contains(query, ignoreCase = true) ||
                    inst.task.category.label.contains(query, ignoreCase = true)
                val matchesCategory = cat == null || inst.task.category == cat
                val isOverdue = !inst.isCompleted && DateUtils.parseDate(inst.effectiveDate).isBefore(today)
                val matchesScope = when (scope) {
                    TaskScopeFilter.ALL -> true
                    TaskScopeFilter.PENDING -> !inst.isCompleted
                    TaskScopeFilter.COMPLETED -> inst.isCompleted
                    TaskScopeFilter.OVERDUE -> isOverdue
                    TaskScopeFilter.TODAY -> inst.effectiveDate == todayStr
                }
                matchesQuery && matchesCategory && matchesScope
            }
            .let { list ->
                when (sort) {
                    TaskSortOption.DEADLINE -> list.sortedWith(
                        compareBy<TaskInstance> { it.isCompleted }
                            .thenBy { it.task.deadlineDate ?: it.effectiveDate }
                            .thenBy { it.effectiveTime ?: "99:99" }
                    )
                    TaskSortOption.PRIORITY -> list.sortedWith(
                        compareByDescending<TaskInstance> { it.task.priority.sortWeight }
                            .thenBy { it.effectiveDate }
                    )
                    TaskSortOption.CREATED_DATE -> list.sortedByDescending { it.task.createdAtEpochMillis }
                    TaskSortOption.CATEGORY -> list.sortedWith(
                        compareBy<TaskInstance> { it.task.category.label }
                            .thenBy { it.effectiveDate }
                    )
                }
            }

        TasksUiState(
            searchQuery = query,
            selectedCategory = cat,
            scopeFilter = scope,
            sortOption = sort,
            viewMode = mode,
            instances = filtered,
            todayCompletionPct = todayPct,
            todayCompletedCount = todayDone,
            todayTotalCount = todayAll.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TasksUiState(),
    )

    fun setSearchQuery(q: String) { searchQuery.value = q }
    fun setCategory(c: TaskCategory?) { selectedCategory.value = c }
    fun setScope(s: TaskScopeFilter) { scopeFilter.value = s }
    fun setSort(s: TaskSortOption) { sortOption.value = s }
    fun setViewMode(m: TaskViewMode) { viewMode.value = m }

    fun saveTask(task: TaskItem) {
        viewModelScope.launch { repository.saveTask(task) }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch { repository.deleteTask(taskId) }
    }

    fun setInstanceStatus(instance: TaskInstance, status: TaskStatus) {
        viewModelScope.launch {
            repository.setTaskOccurrenceStatus(instance.task.id, instance.occurrenceDate, status)
        }
    }

    fun toggleComplete(instance: TaskInstance) {
        val next = if (instance.isCompleted) TaskStatus.TODO else TaskStatus.COMPLETED
        setInstanceStatus(instance, next)
    }

    fun rescheduleTomorrow(instance: TaskInstance) {
        viewModelScope.launch {
            val nextDate = DateUtils.formatIso(DateUtils.parseDate(instance.effectiveDate).plusDays(1))
            repository.rescheduleOccurrence(instance.task.id, instance.occurrenceDate, nextDate)
        }
    }

    fun skipOccurrence(instance: TaskInstance) {
        viewModelScope.launch {
            repository.skipOccurrence(instance.task.id, instance.occurrenceDate)
        }
    }
}
