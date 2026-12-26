package com.momentum.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE isArchived = 0 ORDER BY createdAtEpochMillis DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasks(): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun getTaskById(id: String): TaskEntity?

    @Upsert
    suspend fun upsertTask(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTasks(tasks: List<TaskEntity>)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: String)

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    @Query("SELECT * FROM task_occurrences")
    fun observeOccurrences(): Flow<List<TaskOccurrenceEntity>>

    @Query("SELECT * FROM task_occurrences")
    suspend fun getAllOccurrences(): List<TaskOccurrenceEntity>

    @Query("SELECT * FROM task_occurrences WHERE taskId = :taskId AND occurrenceDate = :date LIMIT 1")
    suspend fun getOccurrence(taskId: String, date: String): TaskOccurrenceEntity?

    @Upsert
    suspend fun upsertOccurrence(occurrence: TaskOccurrenceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllOccurrences(occurrences: List<TaskOccurrenceEntity>)

    @Query("DELETE FROM task_occurrences")
    suspend fun clearOccurrences()
}

@Dao
interface AcademicDao {
    @Query("SELECT * FROM subjects ORDER BY createdAtEpochMillis ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects")
    suspend fun getAllSubjects(): List<SubjectEntity>

    @Upsert
    suspend fun upsertSubject(subject: SubjectEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSubjects(subjects: List<SubjectEntity>)

    @Query("DELETE FROM subjects WHERE id = :id")
    suspend fun deleteSubject(id: String)

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    @Query("SELECT * FROM syllabus_topics ORDER BY sortOrder ASC")
    fun observeSyllabusTopics(): Flow<List<SyllabusTopicEntity>>

    @Query("SELECT * FROM syllabus_topics")
    suspend fun getAllSyllabusTopics(): List<SyllabusTopicEntity>

    @Upsert
    suspend fun upsertSyllabusTopic(topic: SyllabusTopicEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSyllabusTopics(topics: List<SyllabusTopicEntity>)

    @Query("DELETE FROM syllabus_topics WHERE id = :id")
    suspend fun deleteSyllabusTopic(id: String)

    @Query("DELETE FROM syllabus_topics")
    suspend fun clearSyllabusTopics()

    @Query("SELECT * FROM assessments ORDER BY date DESC")
    fun observeAssessments(): Flow<List<AssessmentEntity>>

    @Query("SELECT * FROM assessments")
    suspend fun getAllAssessments(): List<AssessmentEntity>

    @Upsert
    suspend fun upsertAssessment(assessment: AssessmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAssessments(assessments: List<AssessmentEntity>)

    @Query("DELETE FROM assessments WHERE id = :id")
    suspend fun deleteAssessment(id: String)

    @Query("DELETE FROM assessments")
    suspend fun clearAssessments()

    @Query("SELECT * FROM assignments ORDER BY dueDate ASC")
    fun observeAssignments(): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments")
    suspend fun getAllAssignments(): List<AssignmentEntity>

    @Upsert
    suspend fun upsertAssignment(assignment: AssignmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAssignments(assignments: List<AssignmentEntity>)

    @Query("DELETE FROM assignments WHERE id = :id")
    suspend fun deleteAssignment(id: String)

    @Query("DELETE FROM assignments")
    suspend fun clearAssignments()

    @Query("SELECT * FROM academic_snapshots ORDER BY weekStartDate ASC")
    fun observeSnapshots(): Flow<List<AcademicSnapshotEntity>>

    @Query("SELECT * FROM academic_snapshots")
    suspend fun getAllSnapshots(): List<AcademicSnapshotEntity>

    @Upsert
    suspend fun upsertSnapshot(snapshot: AcademicSnapshotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSnapshots(snapshots: List<AcademicSnapshotEntity>)

    @Query("DELETE FROM academic_snapshots")
    suspend fun clearSnapshots()
}

@Dao
interface HealthDao {
    @Query("SELECT * FROM daily_health_logs ORDER BY date DESC")
    fun observeDailyLogs(): Flow<List<DailyHealthLogEntity>>

    @Query("SELECT * FROM daily_health_logs")
    suspend fun getAllDailyLogs(): List<DailyHealthLogEntity>

    @Query("SELECT * FROM daily_health_logs WHERE date = :date LIMIT 1")
    suspend fun getDailyLog(date: String): DailyHealthLogEntity?

    @Upsert
    suspend fun upsertDailyLog(log: DailyHealthLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDailyLogs(logs: List<DailyHealthLogEntity>)

    @Query("DELETE FROM daily_health_logs")
    suspend fun clearDailyLogs()

    @Query("SELECT * FROM water_entries ORDER BY timestampEpochMillis DESC")
    fun observeWaterEntries(): Flow<List<WaterEntryEntity>>

    @Query("SELECT * FROM water_entries")
    suspend fun getAllWaterEntries(): List<WaterEntryEntity>

    @Upsert
    suspend fun upsertWaterEntry(entry: WaterEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllWaterEntries(entries: List<WaterEntryEntity>)

    @Query("DELETE FROM water_entries WHERE id = :id")
    suspend fun deleteWaterEntry(id: String)

    @Query("DELETE FROM water_entries")
    suspend fun clearWaterEntries()

    @Query("SELECT * FROM streak_freezes ORDER BY createdAtEpochMillis DESC")
    fun observeStreakFreezes(): Flow<List<StreakFreezeEntity>>

    @Query("SELECT * FROM streak_freezes")
    suspend fun getAllStreakFreezes(): List<StreakFreezeEntity>

    @Upsert
    suspend fun upsertStreakFreeze(event: StreakFreezeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllStreakFreezes(events: List<StreakFreezeEntity>)

    @Query("DELETE FROM streak_freezes")
    suspend fun clearStreakFreezes()
}

@Dao
interface CalendarDao {
    @Query("SELECT * FROM calendar_events ORDER BY date ASC, startTime ASC")
    fun observeEvents(): Flow<List<CalendarEventEntity>>

    @Query("SELECT * FROM calendar_events")
    suspend fun getAllEvents(): List<CalendarEventEntity>

    @Upsert
    suspend fun upsertEvent(event: CalendarEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllEvents(events: List<CalendarEventEntity>)

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteEvent(id: String)

    @Query("DELETE FROM calendar_events")
    suspend fun clearEvents()
}
