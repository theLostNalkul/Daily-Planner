package com.momentum.core.model

data class DailyProductivityBreakdown(
    val date: String,
    val taskCompleted: Int,
    val taskTotal: Int,
    val taskPct: Double?,
    val waterMl: Int,
    val waterTargetMl: Int,
    val waterExactPct: Double,
    val waterCappedPct: Double,
    val isWaterGoalMet: Boolean,
    val productivityPct: Double,
)

data class HabitDayCell(
    val date: String,
    val wakeCompleted: Boolean,
    val exerciseCompleted: Boolean,
    val brushingCompleted: Boolean,
    val freezeUsed: Boolean,
    val studyMinutes: Int,
    val workoutMinutes: Int,
) {
    val completedCount: Int
        get() = listOf(wakeCompleted, exerciseCompleted, brushingCompleted).count { it }
}

data class HabitStreaks(
    val wakeDays: Int,
    val exerciseDays: Int,
    val brushingDays: Int,
    val availableFreezes: Int,
)

data class WaterDayPoint(
    val date: String,
    val totalMl: Int,
    val targetMl: Int,
    val goalMet: Boolean,
)

data class DeadlineFeedItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val dueDate: String,
    val dueTime: String?,
    val isCompleted: Boolean,
    val isAssignment: Boolean,
    val sourceId: String,
    val category: TaskCategory?,
    val isOverdue: Boolean,
)

data class WeekPoint(
    val weekStart: String,
    val label: String,
    val completionPct: Double?,
)

data class CategoryComparison(
    val category: TaskCategory,
    val currentPct: Double?,
    val previousPct: Double?,
    val currentCompleted: Int,
    val currentTotal: Int,
    val previousCompleted: Int,
    val previousTotal: Int,
)

data class TaskCountBreakdown(
    val completed: Int,
    val pending: Int,
    val overdue: Int,
    val previousCompleted: Int,
    val previousPending: Int,
    val previousOverdue: Int,
)

data class WeeklyReportData(
    val weekStart: String,
    val weekEnd: String,
    val elapsedDays: Int,
    val isPartialCurrentWeek: Boolean,
    val previousWeekStart: String,
    val previousElapsedEnd: String,
    val taskCompletionPct: Double?,
    val previousTaskCompletionPct: Double?,
    val studyHours: Double,
    val previousStudyHours: Double,
    val habitConsistencyPct: Double,
    val previousHabitConsistencyPct: Double,
    val waterGoalConsistencyPct: Double,
    val previousWaterGoalConsistencyPct: Double,
    val trend8Weeks: List<WeekPoint>,
    val categoryBreakdown: List<CategoryComparison>,
    val taskCounts: TaskCountBreakdown,
    val currentAcademicMetrics: AcademicMetrics,
    val previousSnapshot: AcademicSnapshot?,
    val observations: List<String>,
    val formulas: List<FormulaDefinition>,
)

data class FormulaDefinition(
    val metric: String,
    val formula: String,
    val denominatorNote: String,
)

data class GlobalSearchResult(
    val id: String,
    val title: String,
    val subtitle: String,
    val type: SearchResultType,
    val date: String? = null,
    val targetId: String,
)

enum class SearchResultType(val label: String) {
    TASK("Task"),
    SUBJECT("Subject"),
    ASSIGNMENT("Assignment"),
    EVENT("Event"),
    DAILY_LOG("Daily log"),
}
