package com.momentum.core.data.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.momentum.core.data.local.AcademicDao
import com.momentum.core.data.local.CalendarDao
import com.momentum.core.data.local.HealthDao
import com.momentum.core.data.local.MomentumDatabase
import com.momentum.core.data.local.TaskDao
import com.momentum.core.domain.DateUtils
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MomentumDatabase =
        Room.databaseBuilder(
            context,
            MomentumDatabase::class.java,
            "momentum_local.db",
        )
            .addCallback(
                object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        val today = DateUtils.todayIso()
                        val now = System.currentTimeMillis()
                        db.execSQL(
                            """
                            INSERT OR IGNORE INTO streak_freezes
                            (id, type, date, delta, note, createdAtEpochMillis)
                            VALUES ('initial-freeze-grant', 'INITIAL', '$today', 2, 'Initial local streak freeze allowance', $now)
                            """.trimIndent()
                        )
                    }
                }
            )
            .build()

    @Provides fun provideTaskDao(db: MomentumDatabase): TaskDao = db.taskDao()
    @Provides fun provideAcademicDao(db: MomentumDatabase): AcademicDao = db.academicDao()
    @Provides fun provideHealthDao(db: MomentumDatabase): HealthDao = db.healthDao()
    @Provides fun provideCalendarDao(db: MomentumDatabase): CalendarDao = db.calendarDao()
}
