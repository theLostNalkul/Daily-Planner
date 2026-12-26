package com.momentum.core.domain

import com.momentum.core.model.AssessmentItem
import com.momentum.core.model.AssessmentKind
import com.momentum.core.model.AssignmentItem
import com.momentum.core.model.DailyHealthLog
import com.momentum.core.model.FreezeEventType
import com.momentum.core.model.RecurrenceType
import com.momentum.core.model.StreakFreezeEvent
import com.momentum.core.model.SyllabusTopicItem
import com.momentum.core.model.TaskCategory
import com.momentum.core.model.TaskItem
import com.momentum.core.model.TaskOccurrence
import com.momentum.core.model.TaskStatus
import com.momentum.core.model.WaterEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MomentumDomainTest {

    @Test
    fun completingSingleRecurringOccurrenceDoesNotMutateFutureInstances() {
        val baseTask = TaskItem(
            id = "t-daily",
            title = "Morning algorithm drill",
            category = TaskCategory.CODING,
            scheduledDate = "2026-12-20",
            recurrenceType = RecurrenceType.DAILY,
        )
        val occurrences = listOf(
            TaskOccurrence(
                taskId = "t-daily",
                occurrenceDate = "2026-12-26",
                status = TaskStatus.COMPLETED,
            ),
            TaskOccurrence(
                taskId = "t-daily",
                occurrenceDate = "2026-12-27",
                isSkipped = true,
            ),
        )

        val dec26 = RecurrenceEngine.expandForDate(listOf(baseTask), occurrences, LocalDate.of(2026, 12, 26))
        val dec27 = RecurrenceEngine.expandForDate(listOf(baseTask), occurrences, LocalDate.of(2026, 12, 27))
        val dec28 = RecurrenceEngine.expandForDate(listOf(baseTask), occurrences, LocalDate.of(2026, 12, 28))

        assertEquals(1, dec26.size)
        assertTrue(dec26.first().isCompleted)
        assertEquals(0, dec27.size) // skipped
        assertEquals(1, dec28.size)
        assertFalse(dec28.first().isCompleted)
        assertEquals(TaskStatus.TODO, dec28.first().status)
    }

    @Test
    fun streakFreezeBridgesMissedDayWithoutInflatingCompletedCount() {
        val today = LocalDate.of(2026, 12, 26)
        val logs = listOf(
            DailyHealthLog(date = "2026-12-22", wakeCompleted = true, exerciseCompleted = true, brushingCompleted = true),
            DailyHealthLog(date = "2026-12-23", wakeCompleted = true, exerciseCompleted = true, brushingCompleted = true),
            DailyHealthLog(date = "2026-12-24", wakeCompleted = false, exerciseCompleted = false, brushingCompleted = false, freezeUsed = true),
            DailyHealthLog(date = "2026-12-25", wakeCompleted = true, exerciseCompleted = false, brushingCompleted = true),
            DailyHealthLog(date = "2026-12-26", wakeCompleted = false, exerciseCompleted = false, brushingCompleted = false), // open today
        )
        val freezes = listOf(
            StreakFreezeEvent(id = "f1", type = FreezeEventType.INITIAL, date = "2026-12-01", delta = 2),
            StreakFreezeEvent(id = "f2", type = FreezeEventType.USED, date = "2026-12-24", delta = -1),
        )

        val streaks = AnalyticsCalculator.computeStreaks(today, logs, freezes)
        // Dec 25 (done) + Dec 24 (frozen bridge, +0) + Dec 23 (done) + Dec 22 (done) = 3 days
        assertEquals(3, streaks.wakeDays)
        // Exercise stopped at Dec 25 (missed, not frozen)
        assertEquals(0, streaks.exerciseDays)
        assertEquals(3, streaks.brushingDays)
        assertEquals(1, streaks.availableFreezes)
    }

    @Test
    fun partialCurrentWeekReportMatchesElapsedSpanAndKeepsAcademicsSeparate() {
        // Saturday, Dec 26, 2026 -> ISO Monday is Dec 21, elapsed days = 6 (Mon..Sat)
        val today = LocalDate.of(2026, 12, 26)
        val weekStart = DateUtils.weekStart(today)
        assertEquals(LocalDate.of(2026, 12, 21), weekStart)

        val tasks = listOf(
            TaskItem(id = "cur1", title = "T1", category = TaskCategory.CODING, scheduledDate = "2026-12-22", status = TaskStatus.COMPLETED),
            TaskItem(id = "cur2", title = "T2", category = TaskCategory.CODING, scheduledDate = "2026-12-25", status = TaskStatus.TODO),
            // Sunday Dec 27 is outside elapsed span of partial week
            TaskItem(id = "curSun", title = "Sun", category = TaskCategory.GENERAL, scheduledDate = "2026-12-27", status = TaskStatus.TODO),
            // Prior week Mon..Sat = Dec 14..Dec 19
            TaskItem(id = "prev1", title = "P1", category = TaskCategory.CODING, scheduledDate = "2026-12-15", status = TaskStatus.COMPLETED),
            // Prior week Sunday Dec 20 MUST NOT be included in 6-day comparison!
            TaskItem(id = "prevSun", title = "PSun", category = TaskCategory.CODING, scheduledDate = "2026-12-20", status = TaskStatus.TODO),
        )
        val logs = listOf(
            DailyHealthLog(date = "2026-12-21", wakeCompleted = true, exerciseCompleted = true, brushingCompleted = true, studyMinutes = 120),
            DailyHealthLog(date = "2026-12-14", wakeCompleted = true, exerciseCompleted = false, brushingCompleted = false, studyMinutes = 60),
        )
        val water = listOf(
            WaterEntry(id = "w1", date = "2026-12-21", amountMl = 3000, timestampEpochMillis = 1L),
            WaterEntry(id = "w2", date = "2026-12-22", amountMl = 1500, timestampEpochMillis = 2L),
        )
        val topics = listOf(
            SyllabusTopicItem(id = "s1", subjectId = "sub1", unitTitle = "U1", topicTitle = "A", isCompleted = true),
            SyllabusTopicItem(id = "s2", subjectId = "sub1", unitTitle = "U1", topicTitle = "B", isCompleted = false),
        )
        val assessments = listOf(
            AssessmentItem(id = "a1", subjectId = "sub1", title = "Midterm", kind = AssessmentKind.EXAM, earnedMarks = 40.0, maxMarks = 50.0, date = "2026-12-10"),
        )
        val assignments = listOf(
            AssignmentItem(id = "as1", subjectId = "sub1", title = "HW1", dueDate = "2026-12-28", isCompleted = true),
            AssignmentItem(id = "as2", subjectId = "sub1", title = "HW2", dueDate = "2026-12-30", isCompleted = true),
            AssignmentItem(id = "as3", subjectId = "sub1", title = "HW3", dueDate = "2027-01-02", isCompleted = false),
            AssignmentItem(id = "as4", subjectId = "sub1", title = "HW4", dueDate = "2027-01-05", isCompleted = false),
        )

        val report = AnalyticsCalculator.computeWeeklyReport(
            selectedWeekStart = weekStart,
            today = today,
            tasks = tasks,
            occurrences = emptyList(),
            logs = logs,
            waterEntries = water,
            waterTargetMl = 3000,
            topics = topics,
            assessments = assessments,
            assignments = assignments,
            snapshots = emptyList(),
        )

        assertTrue(report.isPartialCurrentWeek)
        assertEquals(6, report.elapsedDays)
        assertEquals(50.0, report.taskCompletionPct!!, 0.001)
        assertEquals(100.0, report.previousTaskCompletionPct!!, 0.001) // prevSun excluded!
        assertEquals(2.0, report.studyHours, 0.001)
        assertEquals(1.0, report.previousStudyHours, 0.001)
        assertEquals(3.0 / 18.0 * 100.0, report.habitConsistencyPct, 0.001)
        assertEquals(1.0 / 6.0 * 100.0, report.waterGoalConsistencyPct, 0.001)
        // Academic metrics strictly separate
        assertEquals(50.0, report.currentAcademicMetrics.syllabusCompletionPct!!, 0.001)
        assertEquals(80.0, report.currentAcademicMetrics.assessmentPerformancePct!!, 0.001)
        assertEquals(50.0, report.currentAcademicMetrics.assignmentCompletionPct!!, 0.001)
        assertNull(report.previousSnapshot)
        assertTrue(report.observations.any { it.contains("No historical academic snapshot", ignoreCase = true) })
    }

    @Test
    fun csvEscapesCommasQuotesAndNewlinesPerRfc4180() {
        assertEquals("plain", CsvCodec.escapeField("plain"))
        assertEquals("\"a, b\"", CsvCodec.escapeField("a, b"))
        assertEquals("\"say \"\"hi\"\"\"", CsvCodec.escapeField("say \"hi\""))
        assertEquals("\"line1\nline2\"", CsvCodec.escapeField("line1\nline2"))

        val csv = CsvCodec.exportTasksCsv(
            listOf(
                TaskItem(
                    id = "1",
                    title = "Read \"CLRS\", Ch. 4",
                    notes = "Line 1\nLine 2",
                    category = TaskCategory.ACADEMICS,
                )
            )
        )
        assertTrue(csv.contains("\"Read \"\"CLRS\"\", Ch. 4\""))
        assertTrue(csv.contains("\"Line 1\nLine 2\""))
        assertTrue(csv.endsWith("\r\n"))
    }
}
