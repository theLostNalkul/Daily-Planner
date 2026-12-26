package com.momentum.core.domain

import com.momentum.core.model.AcademicMetrics
import com.momentum.core.model.AcademicSnapshot
import com.momentum.core.model.AssessmentItem
import com.momentum.core.model.AssignmentItem
import com.momentum.core.model.CategoryComparison
import com.momentum.core.model.DailyHealthLog
import com.momentum.core.model.DailyProductivityBreakdown
import com.momentum.core.model.DeadlineFeedItem
import com.momentum.core.model.FormulaDefinition
import com.momentum.core.model.HabitDayCell
import com.momentum.core.model.HabitStreaks
import com.momentum.core.model.StreakFreezeEvent
import com.momentum.core.model.SyllabusTopicItem
import com.momentum.core.model.TaskCategory
import com.momentum.core.model.TaskCountBreakdown
import com.momentum.core.model.TaskInstance
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskOccurrence
import com.momentum.core.model.WaterDayPoint
import com.momentum.core.model.WaterEntry
import com.momentum.core.model.WeekPoint
import com.momentum.core.model.WeeklyReportData
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Pure Kotlin deterministic calculation engine.
 * Every formula exposed in the Weekly Reports accordion maps verbatim to these functions.
 */
object AnalyticsCalculator {

    val formulaDefinitions: List<FormulaDefinition> = listOf(
        FormulaDefinition(
            metric = "Daily productivity %",
            formula = "0.5 × Task completion % + 0.5 × min(100, Water progress %)",
            denominatorNote = "If 0 tasks are scheduled today, equals min(100, Water progress %)."
        ),
        FormulaDefinition(
            metric = "Task completion %",
            formula = "(Completed task instances ÷ Total active task instances) × 100",
            denominatorNote = "Excludes archived tasks and skipped recurring occurrences. Null (—) when total = 0."
        ),
        FormulaDefinition(
            metric = "Water progress %",
            formula = "(Sum of today's water entries in ml ÷ Water target in ml) × 100",
            denominatorNote = "Exact unclipped % is shown in Daily Consumption; charts and Daily Productivity cap at 100%."
        ),
        FormulaDefinition(
            metric = "Water goal consistency %",
            formula = "(Days meeting ml target or marked complete ÷ Elapsed days E) × 100",
            denominatorNote = "For the current incomplete ISO week, E = days from Monday through today."
        ),
        FormulaDefinition(
            metric = "Habit consistency %",
            formula = "(Completed wake + exercise + brushing check-offs ÷ (3 × Elapsed days E)) × 100",
            denominatorNote = "Streak freezes protect streaks without inflating completed habit counts."
        ),
        FormulaDefinition(
            metric = "Habit streaks",
            formula = "Consecutive completed days walking backward from today (or yesterday if today is still open)",
            denominatorNote = "A recorded freeze day bridges a missed day without breaking or adding to completed days."
        ),
        FormulaDefinition(
            metric = "Study hours",
            formula = "Sum of logged study minutes ÷ 60",
            denominatorNote = "Summed across elapsed days E and compared against the matching elapsed weekday span of the prior week."
        ),
        FormulaDefinition(
            metric = "Syllabus completion %",
            formula = "(Checked syllabus topics ÷ Total syllabus topics) × 100",
            denominatorNote = "Strictly separate from assessments and assignments. Null when 0 topics exist."
        ),
        FormulaDefinition(
            metric = "Assessment performance %",
            formula = "Weighted Σ((earned ÷ max) × weight) ÷ Σ(weight) × 100, else Σ(earned) ÷ Σ(max) × 100",
            denominatorNote = "Strictly separate from syllabus and assignments. Null when no graded max marks > 0 exist."
        ),
        FormulaDefinition(
            metric = "Assignment completion %",
            formula = "(Completed assignments ÷ Total assignments) × 100",
            denominatorNote = "Strictly separate from syllabus and assessments. Delta requires a prior weekly snapshot."
        ),
        FormulaDefinition(
            metric = "8-Week productivity trend",
            formula = "Mean of available weekly percentages among {Task completion, Habit consistency, Water goal consistency}",
            denominatorNote = "Partial current week evaluates elapsed days E against Monday–Sunday ISO week bounds."
        ),
    )

    fun computeDailyProductivity(
        date: LocalDate,
        tasks: List<TaskItem>,
        occurrences: List<TaskOccurrence>,
        waterEntries: List<WaterEntry>,
        waterTargetMl: Int,
        dailyLog: DailyHealthLog? = null,
    ): DailyProductivityBreakdown {
        val dateStr = DateUtils.formatIso(date)
        val instances = RecurrenceEngine.expandForDate(tasks, occurrences, date)
        val taskTotal = instances.size
        val taskCompleted = instances.count { it.isCompleted }
        val taskPct = if (taskTotal > 0) (taskCompleted.toDouble() / taskTotal) * 100.0 else null

        val safeTarget = waterTargetMl.coerceAtLeast(1)
        val waterMl = waterEntries.asSequence().filter { it.date == dateStr }.sumOf { it.amountMl }
        val waterExactPct = (waterMl.toDouble() / safeTarget) * 100.0
        val waterCappedPct = waterExactPct.coerceIn(0.0, 100.0)
        val isWaterGoalMet = waterMl >= safeTarget || (dailyLog?.waterCompletedManual == true)

        val productivityPct = if (taskPct != null) {
            (0.5 * taskPct) + (0.5 * waterCappedPct)
        } else {
            waterCappedPct
        }

        return DailyProductivityBreakdown(
            date = dateStr,
            taskCompleted = taskCompleted,
            taskTotal = taskTotal,
            taskPct = taskPct,
            waterMl = waterMl,
            waterTargetMl = safeTarget,
            waterExactPct = waterExactPct,
            waterCappedPct = waterCappedPct,
            isWaterGoalMet = isWaterGoalMet,
            productivityPct = productivityPct,
        )
    }

    fun computeAcademicMetrics(
        topics: List<SyllabusTopicItem>,
        assessments: List<AssessmentItem>,
        assignments: List<AssignmentItem>,
    ): AcademicMetrics {
        val syllabusTotal = topics.size
        val syllabusCompleted = topics.count { it.isCompleted }
        val syllabusPct = if (syllabusTotal > 0) {
            (syllabusCompleted.toDouble() / syllabusTotal) * 100.0
        } else null

        val validAssessments = assessments.filter { it.maxMarks > 0.0 }
        val weighted = validAssessments.filter { (it.weightPercent ?: 0.0) > 0.0 }
        val assessmentPct = when {
            weighted.isNotEmpty() -> {
                val totalWeight = weighted.sumOf { it.weightPercent ?: 0.0 }
                if (totalWeight > 0.0) {
                    weighted.sumOf { (it.earnedMarks / it.maxMarks) * (it.weightPercent ?: 0.0) } / totalWeight * 100.0
                } else null
            }
            validAssessments.isNotEmpty() -> {
                val totalEarned = validAssessments.sumOf { it.earnedMarks }
                val totalMax = validAssessments.sumOf { it.maxMarks }
                if (totalMax > 0.0) (totalEarned / totalMax) * 100.0 else null
            }
            else -> null
        }

        val assignmentTotal = assignments.size
        val assignmentCompleted = assignments.count { it.isCompleted }
        val assignmentPct = if (assignmentTotal > 0) {
            (assignmentCompleted.toDouble() / assignmentTotal) * 100.0
        } else null

        return AcademicMetrics(
            syllabusCompleted = syllabusCompleted,
            syllabusTotal = syllabusTotal,
            syllabusCompletionPct = syllabusPct,
            assessmentCount = validAssessments.size,
            assessmentPerformancePct = assessmentPct,
            assignmentCompleted = assignmentCompleted,
            assignmentTotal = assignmentTotal,
            assignmentCompletionPct = assignmentPct,
        )
    }

    fun computeStreaks(
        today: LocalDate,
        logs: List<DailyHealthLog>,
        freezeEvents: List<StreakFreezeEvent>,
    ): HabitStreaks {
        val logMap = logs.associateBy { it.date }
        val available = freezeEvents.sumOf { it.delta }.coerceAtLeast(0)

        fun streakFor(predicate: (DailyHealthLog) -> Boolean): Int {
            var count = 0
            var cursor = today
            val todayLog = logMap[DateUtils.formatIso(today)]
            // If today is still open (neither completed nor frozen), start checking from yesterday
            if (todayLog == null || (!predicate(todayLog) && !todayLog.freezeUsed)) {
                cursor = today.minusDays(1)
            }
            var safetyCounter = 0
            while (safetyCounter < 3650) {
                val log = logMap[DateUtils.formatIso(cursor)] ?: break
                when {
                    predicate(log) -> count++
                    log.freezeUsed -> {
                        // Bridge missed day cleanly without incrementing completed day count
                    }
                    else -> break
                }
                cursor = cursor.minusDays(1)
                safetyCounter++
            }
            return count
        }

        return HabitStreaks(
            wakeDays = streakFor { it.wakeCompleted },
            exerciseDays = streakFor { it.exerciseCompleted },
            brushingDays = streakFor { it.brushingCompleted },
            availableFreezes = available,
        )
    }

    fun computeHabitHeatmap(
        today: LocalDate,
        days: Int = 35,
        logs: List<DailyHealthLog>,
    ): List<HabitDayCell> {
        val logMap = logs.associateBy { it.date }
        val start = today.minusDays((days - 1).toLong())
        return (0 until days).map { offset ->
            val date = start.plusDays(offset.toLong())
            val key = DateUtils.formatIso(date)
            val log = logMap[key]
            HabitDayCell(
                date = key,
                wakeCompleted = log?.wakeCompleted == true,
                exerciseCompleted = log?.exerciseCompleted == true,
                brushingCompleted = log?.brushingCompleted == true,
                freezeUsed = log?.freezeUsed == true,
                studyMinutes = log?.studyMinutes ?: 0,
                workoutMinutes = log?.workoutMinutes ?: 0,
            )
        }
    }

    fun computeWaterHistory(
        today: LocalDate,
        days: Int = 14,
        entries: List<WaterEntry>,
        logs: List<DailyHealthLog>,
        waterTargetMl: Int,
    ): List<WaterDayPoint> {
        val safeTarget = waterTargetMl.coerceAtLeast(1)
        val totals = entries.groupBy { it.date }.mapValues { (_, list) -> list.sumOf { it.amountMl } }
        val logMap = logs.associateBy { it.date }
        val start = today.minusDays((days - 1).toLong())
        return (0 until days).map { offset ->
            val date = start.plusDays(offset.toLong())
            val key = DateUtils.formatIso(date)
            val totalMl = totals[key] ?: 0
            val goalMet = totalMl >= safeTarget || logMap[key]?.waterCompletedManual == true
            WaterDayPoint(date = key, totalMl = totalMl, targetMl = safeTarget, goalMet = goalMet)
        }
    }

    fun computeUpcomingDeadlines(
        today: LocalDate,
        daysAhead: Int = 45,
        tasks: List<TaskItem>,
        occurrences: List<TaskOccurrence>,
        assignments: List<AssignmentItem>,
        subjectNames: Map<String, String>,
        includeCompleted: Boolean,
    ): List<DeadlineFeedItem> {
        val horizon = today.plusDays(daysAhead.toLong())
        val items = mutableListOf<DeadlineFeedItem>()

        // Tasks with deadline or scheduled date in [today-30, horizon] (show overdue too)
        val startLookback = today.minusDays(30)
        val instances = RecurrenceEngine.expandInstancesInRange(tasks, occurrences, startLookback, horizon)
        for (inst in instances) {
            if (!includeCompleted && inst.isCompleted) continue
            val deadlineStr = inst.task.deadlineDate ?: if (!inst.isRecurringInstance) inst.effectiveDate else null
            // Include recurring tasks scheduled today or upcoming if they carry a deadline or are today/overdue
            val dueStr = deadlineStr ?: inst.effectiveDate
            val dueDate = DateUtils.parseDate(dueStr)
            if (dueDate.isAfter(horizon)) continue
            if (dueDate.isBefore(today) && inst.isCompleted) continue
            if (inst.isRecurringInstance && dueDate.isBefore(today) && inst.task.deadlineDate == null) continue

            items += DeadlineFeedItem(
                id = "task::${inst.key}",
                title = inst.task.title,
                subtitle = inst.task.category.label + if (inst.isRecurringInstance) " · Recurring" else "",
                dueDate = dueStr,
                dueTime = inst.task.deadlineTime ?: inst.effectiveTime,
                isCompleted = inst.isCompleted,
                isAssignment = false,
                sourceId = inst.task.id,
                category = inst.task.category,
                isOverdue = !inst.isCompleted && dueDate.isBefore(today),
            )
        }

        for (a in assignments) {
            if (!includeCompleted && a.isCompleted) continue
            val dueDate = DateUtils.parseDate(a.dueDate)
            if (dueDate.isAfter(horizon)) continue
            if (dueDate.isBefore(today) && a.isCompleted) continue
            val subjName = subjectNames[a.subjectId] ?: "Academics"
            items += DeadlineFeedItem(
                id = "assignment::${a.id}",
                title = a.title,
                subtitle = "$subjName · Assignment",
                dueDate = a.dueDate,
                dueTime = a.dueTime,
                isCompleted = a.isCompleted,
                isAssignment = true,
                sourceId = a.id,
                category = TaskCategory.ACADEMICS,
                isOverdue = !a.isCompleted && dueDate.isBefore(today),
            )
        }

        return items.sortedWith(
            compareBy<DeadlineFeedItem> { it.isCompleted }
                .thenBy { it.dueDate }
                .thenBy { it.dueTime ?: "99:99" }
                .thenBy { it.title.lowercase() }
        )
    }

    fun computeWeeklyReport(
        selectedWeekStart: LocalDate,
        today: LocalDate,
        tasks: List<TaskItem>,
        occurrences: List<TaskOccurrence>,
        logs: List<DailyHealthLog>,
        waterEntries: List<WaterEntry>,
        waterTargetMl: Int,
        topics: List<SyllabusTopicItem>,
        assessments: List<AssessmentItem>,
        assignments: List<AssignmentItem>,
        snapshots: List<AcademicSnapshot>,
    ): WeeklyReportData {
        val currentWeekStart = DateUtils.weekStart(today)
        val isPartialCurrentWeek = selectedWeekStart == currentWeekStart
        val weekEnd = DateUtils.weekEnd(selectedWeekStart)
        val elapsedEnd = if (isPartialCurrentWeek && today.isBefore(weekEnd)) today else weekEnd
        val elapsedDays = (ChronoUnit.DAYS.between(selectedWeekStart, elapsedEnd).toInt() + 1).coerceIn(1, 7)

        val previousWeekStart = selectedWeekStart.minusWeeks(1)
        val previousElapsedEnd = previousWeekStart.plusDays((elapsedDays - 1).toLong())

        val safeTarget = waterTargetMl.coerceAtLeast(1)
        val logMap = logs.associateBy { it.date }
        val waterByDate = waterEntries.groupBy { it.date }.mapValues { (_, list) -> list.sumOf { it.amountMl } }

        fun periodTaskInstances(start: LocalDate, end: LocalDate): List<TaskInstance> =
            RecurrenceEngine.expandInstancesInRange(tasks, occurrences, start, end)

        fun habitPctFor(start: LocalDate, daysCount: Int): Double {
            var done = 0
            repeat(daysCount) { offset ->
                val log = logMap[DateUtils.formatIso(start.plusDays(offset.toLong()))]
                if (log != null) {
                    if (log.wakeCompleted) done++
                    if (log.exerciseCompleted) done++
                    if (log.brushingCompleted) done++
                }
            }
            return (done.toDouble() / (3 * daysCount)) * 100.0
        }

        fun waterConsistencyFor(start: LocalDate, daysCount: Int): Double {
            var met = 0
            repeat(daysCount) { offset ->
                val key = DateUtils.formatIso(start.plusDays(offset.toLong()))
                val totalMl = waterByDate[key] ?: 0
                if (totalMl >= safeTarget || logMap[key]?.waterCompletedManual == true) {
                    met++
                }
            }
            return (met.toDouble() / daysCount) * 100.0
        }

        fun studyHoursFor(start: LocalDate, daysCount: Int): Double {
            var minutes = 0
            repeat(daysCount) { offset ->
                val key = DateUtils.formatIso(start.plusDays(offset.toLong()))
                minutes += logMap[key]?.studyMinutes ?: 0
            }
            return minutes / 60.0
        }

        val currentInstances = periodTaskInstances(selectedWeekStart, elapsedEnd)
        val prevInstances = periodTaskInstances(previousWeekStart, previousElapsedEnd)

        val currentTaskPct = if (currentInstances.isNotEmpty()) {
            currentInstances.count { it.isCompleted }.toDouble() / currentInstances.size * 100.0
        } else null
        val prevTaskPct = if (prevInstances.isNotEmpty()) {
            prevInstances.count { it.isCompleted }.toDouble() / prevInstances.size * 100.0
        } else null

        val studyHours = studyHoursFor(selectedWeekStart, elapsedDays)
        val prevStudyHours = studyHoursFor(previousWeekStart, elapsedDays)
        val habitPct = habitPctFor(selectedWeekStart, elapsedDays)
        val prevHabitPct = habitPctFor(previousWeekStart, elapsedDays)
        val waterPct = waterConsistencyFor(selectedWeekStart, elapsedDays)
        val prevWaterPct = waterConsistencyFor(previousWeekStart, elapsedDays)

        val currentCompleted = currentInstances.count { it.isCompleted }
        val currentOverdue = currentInstances.count {
            !it.isCompleted && DateUtils.parseDate(it.effectiveDate).isBefore(today)
        }
        val currentPending = (currentInstances.size - currentCompleted - currentOverdue).coerceAtLeast(0)

        val prevCompleted = prevInstances.count { it.isCompleted }
        val prevOverdue = prevInstances.count {
            !it.isCompleted && DateUtils.parseDate(it.effectiveDate).isBefore(previousElapsedEnd)
        }
        val prevPending = (prevInstances.size - prevCompleted - prevOverdue).coerceAtLeast(0)

        val categoryBreakdown = TaskCategory.entries.map { cat ->
            val curCat = currentInstances.filter { it.task.category == cat }
            val preCat = prevInstances.filter { it.task.category == cat }
            CategoryComparison(
                category = cat,
                currentPct = if (curCat.isNotEmpty()) curCat.count { it.isCompleted }.toDouble() / curCat.size * 100.0 else null,
                previousPct = if (preCat.isNotEmpty()) preCat.count { it.isCompleted }.toDouble() / preCat.size * 100.0 else null,
                currentCompleted = curCat.count { it.isCompleted },
                currentTotal = curCat.size,
                previousCompleted = preCat.count { it.isCompleted },
                previousTotal = preCat.size,
            )
        }

        // 8-week trend ending with selectedWeekStart
        val trend8Weeks = (7 downTo 0).map { weeksAgo ->
            val ws = selectedWeekStart.minusWeeks(weeksAgo.toLong())
            val we = DateUtils.weekEnd(ws)
            val isPartial = ws == currentWeekStart && today.isBefore(we)
            val effEnd = if (isPartial) today else we
            val eDays = (ChronoUnit.DAYS.between(ws, effEnd).toInt() + 1).coerceIn(1, 7)

            val wInstances = periodTaskInstances(ws, effEnd)
            val hasAnyLogOrWater = (0 until eDays).any { offset ->
                val key = DateUtils.formatIso(ws.plusDays(offset.toLong()))
                logMap.containsKey(key) || (waterByDate[key] ?: 0) > 0
            }

            val completion = if (wInstances.isEmpty() && !hasAnyLogOrWater) {
                null
            } else {
                val components = mutableListOf<Double>()
                if (wInstances.isNotEmpty()) {
                    components += wInstances.count { it.isCompleted }.toDouble() / wInstances.size * 100.0
                }
                if (hasAnyLogOrWater) {
                    components += habitPctFor(ws, eDays)
                    components += waterConsistencyFor(ws, eDays)
                }
                if (components.isNotEmpty()) components.average() else null
            }

            WeekPoint(
                weekStart = DateUtils.formatIso(ws),
                label = DateUtils.formatShortMonthDay(ws),
                completionPct = completion,
            )
        }

        val currentAcademic = computeAcademicMetrics(topics, assessments, assignments)
        val selectedWeekStartStr = DateUtils.formatIso(selectedWeekStart)
        val previousSnapshot = snapshots
            .filter { it.weekStartDate < selectedWeekStartStr }
            .maxByOrNull { it.weekStartDate }

        val observations = buildFactualObservations(
            isPartialCurrentWeek = isPartialCurrentWeek,
            elapsedDays = elapsedDays,
            currentInstancesCount = currentInstances.size,
            prevInstancesCount = prevInstances.size,
            currentTaskPct = currentTaskPct,
            prevTaskPct = prevTaskPct,
            studyHours = studyHours,
            prevStudyHours = prevStudyHours,
            habitPct = habitPct,
            prevHabitPct = prevHabitPct,
            waterPct = waterPct,
            prevWaterPct = prevWaterPct,
            hasLogsThisWeek = (0 until elapsedDays).any {
                val key = DateUtils.formatIso(selectedWeekStart.plusDays(it.toLong()))
                logMap.containsKey(key)
            },
            hasWaterThisWeek = (0 until elapsedDays).any {
                val key = DateUtils.formatIso(selectedWeekStart.plusDays(it.toLong()))
                (waterByDate[key] ?: 0) > 0
            },
            currentAcademic = currentAcademic,
            previousSnapshot = previousSnapshot,
        )

        return WeeklyReportData(
            weekStart = selectedWeekStartStr,
            weekEnd = DateUtils.formatIso(weekEnd),
            elapsedDays = elapsedDays,
            isPartialCurrentWeek = isPartialCurrentWeek,
            previousWeekStart = DateUtils.formatIso(previousWeekStart),
            previousElapsedEnd = DateUtils.formatIso(previousElapsedEnd),
            taskCompletionPct = currentTaskPct,
            previousTaskCompletionPct = prevTaskPct,
            studyHours = studyHours,
            previousStudyHours = prevStudyHours,
            habitConsistencyPct = habitPct,
            previousHabitConsistencyPct = prevHabitPct,
            waterGoalConsistencyPct = waterPct,
            previousWaterGoalConsistencyPct = prevWaterPct,
            trend8Weeks = trend8Weeks,
            categoryBreakdown = categoryBreakdown,
            taskCounts = TaskCountBreakdown(
                completed = currentCompleted,
                pending = currentPending,
                overdue = currentOverdue,
                previousCompleted = prevCompleted,
                previousPending = prevPending,
                previousOverdue = prevOverdue,
            ),
            currentAcademicMetrics = currentAcademic,
            previousSnapshot = previousSnapshot,
            observations = observations,
            formulas = formulaDefinitions,
        )
    }

    private fun buildFactualObservations(
        isPartialCurrentWeek: Boolean,
        elapsedDays: Int,
        currentInstancesCount: Int,
        prevInstancesCount: Int,
        currentTaskPct: Double?,
        prevTaskPct: Double?,
        studyHours: Double,
        prevStudyHours: Double,
        habitPct: Double,
        prevHabitPct: Double,
        waterPct: Double,
        prevWaterPct: Double,
        hasLogsThisWeek: Boolean,
        hasWaterThisWeek: Boolean,
        currentAcademic: AcademicMetrics,
        previousSnapshot: AcademicSnapshot?,
    ): List<String> {
        val notes = mutableListOf<String>()

        if (isPartialCurrentWeek) {
            val dayWord = if (elapsedDays == 1) "day" else "days"
            notes += "This is a live partial week covering $elapsedDays elapsed $dayWord; comparisons use the matching $elapsedDays-$dayWord span from last week."
        }

        if (currentInstancesCount == 0 && prevInstancesCount == 0) {
            notes += "No task records are stored for this or the previous comparison window."
        } else if (currentInstancesCount == 0) {
            notes += "No task records are scheduled inside the current elapsed period ($prevInstancesCount in the prior window)."
        } else if (currentTaskPct != null && prevTaskPct != null) {
            val delta = currentTaskPct - prevTaskPct
            notes += "Task completion moved from ${DateUtils.formatPct(prevTaskPct, 1)} to ${DateUtils.formatPct(currentTaskPct, 1)} (${DateUtils.formatSignedPp(currentTaskPct, prevTaskPct)})."
            if (delta == 0.0) {
                notes[notes.lastIndex] = "Task completion held steady at ${DateUtils.formatPct(currentTaskPct, 1)}."
            }
        }

        if (!hasLogsThisWeek) {
            notes += "No daily habit or study logs are recorded in this period yet."
        } else {
            notes += "Habit consistency is ${DateUtils.formatPct(habitPct, 1)} (previous ${DateUtils.formatPct(prevHabitPct, 1)}) with ${String.format(java.util.Locale.US, "%.1f", studyHours)} study hours (previous ${String.format(java.util.Locale.US, "%.1f", prevStudyHours)})."
        }

        if (!hasWaterThisWeek) {
            notes += "No water intake entries are stored in this period yet."
        } else {
            notes += "Water goal consistency is ${DateUtils.formatPct(waterPct, 1)} (previous ${DateUtils.formatPct(prevWaterPct, 1)})."
        }

        if (currentAcademic.syllabusTotal == 0 && currentAcademic.assessmentCount == 0 && currentAcademic.assignmentTotal == 0) {
            notes += "No academic subjects, assessments, or assignments are stored yet."
        } else if (previousSnapshot == null) {
            notes += "No historical academic snapshot is available yet; academic percentages reflect current stored state only."
        }

        return notes
    }
}
