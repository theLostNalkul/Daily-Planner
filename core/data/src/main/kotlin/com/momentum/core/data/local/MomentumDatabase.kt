package com.momentum.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        TaskEntity::class,
        TaskOccurrenceEntity::class,
        SubjectEntity::class,
        SyllabusTopicEntity::class,
        AssessmentEntity::class,
        AssignmentEntity::class,
        AcademicSnapshotEntity::class,
        DailyHealthLogEntity::class,
        WaterEntryEntity::class,
        StreakFreezeEntity::class,
        CalendarEventEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
@TypeConverters(MomentumTypeConverters::class)
abstract class MomentumDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun academicDao(): AcademicDao
    abstract fun healthDao(): HealthDao
    abstract fun calendarDao(): CalendarDao
}
