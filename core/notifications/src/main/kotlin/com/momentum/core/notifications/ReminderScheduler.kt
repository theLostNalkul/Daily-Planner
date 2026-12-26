package com.momentum.core.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.momentum.core.model.AssignmentItem
import com.momentum.core.model.CalendarEventItem
import com.momentum.core.model.MomentumPreferences
import com.momentum.core.model.TaskItem
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reliable native local reminder scheduler using AlarmManager (with exact-alarm permission check
 * and graceful inexact fallback) plus WorkManager periodic fallback.
 */
@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val alarmManager: AlarmManager
        get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun rescheduleAll(
        preferences: MomentumPreferences,
        tasks: List<TaskItem>,
        assignments: List<AssignmentItem>,
        events: List<CalendarEventItem>,
    ) {
        MomentumNotificationChannels.ensureChannels(context)

        // Cancel base daily alarms first
        cancelAlarm(REQ_WAKE)
        cancelAlarm(REQ_BEDTIME)

        val workManager = WorkManager.getInstance(context)
        if (!preferences.remindersEnabled) {
            workManager.cancelUniqueWork(WORK_HYDRATION)
            return
        }

        if (preferences.channelWakeEnabled) {
            scheduleDailyTime(
                requestCode = REQ_WAKE,
                timeStr = preferences.wakeTarget,
                channelId = MomentumNotificationChannels.WAKE_UP,
                title = "Wake-up target (${preferences.wakeTarget})",
                body = "Start your day intentionally and mark Wake-up complete in Momentum.",
            )
        }

        if (preferences.channelBedtimeEnabled) {
            scheduleDailyTime(
                requestCode = REQ_BEDTIME,
                timeStr = preferences.bedtimeTarget,
                channelId = MomentumNotificationChannels.BEDTIME,
                title = "Bedtime & night brushing (${preferences.bedtimeTarget})",
                body = "Wind down and complete your evening brushing habit to protect your streak.",
            )
        }

        if (preferences.channelHydrationEnabled) {
            val interval = preferences.hydrationIntervalMinutes.toLong().coerceAtLeast(30L)
            val req = PeriodicWorkRequestBuilder<HydrationReminderWorker>(interval, TimeUnit.MINUTES)
                .build()
            workManager.enqueueUniquePeriodicWork(
                WORK_HYDRATION,
                ExistingPeriodicWorkPolicy.UPDATE,
                req,
            )
        } else {
            workManager.cancelUniqueWork(WORK_HYDRATION)
        }

        val now = System.currentTimeMillis()
        if (preferences.channelDeadlinesEnabled) {
            tasks.filter { !it.isArchived && it.reminderAtEpochMillis != null && it.reminderAtEpochMillis!! > now }
                .take(30)
                .forEach { t ->
                    scheduleOneShot(
                        requestCode = ("task_${t.id}").hashCode(),
                        triggerAtMillis = t.reminderAtEpochMillis!!,
                        channelId = MomentumNotificationChannels.DEADLINES,
                        title = t.title,
                        body = "Task reminder · ${t.category.label}",
                    )
                }
            assignments.filter { !it.isCompleted && it.reminderAtEpochMillis != null && it.reminderAtEpochMillis!! > now }
                .take(30)
                .forEach { a ->
                    scheduleOneShot(
                        requestCode = ("assignment_${a.id}").hashCode(),
                        triggerAtMillis = a.reminderAtEpochMillis!!,
                        channelId = MomentumNotificationChannels.DEADLINES,
                        title = a.title,
                        body = "Assignment due ${a.dueDate}",
                    )
                }
        }

        if (preferences.channelEventsEnabled) {
            events.filter { it.reminderAtEpochMillis != null && it.reminderAtEpochMillis!! > now }
                .take(30)
                .forEach { e ->
                    scheduleOneShot(
                        requestCode = ("event_${e.id}").hashCode(),
                        triggerAtMillis = e.reminderAtEpochMillis!!,
                        channelId = MomentumNotificationChannels.EVENTS,
                        title = e.title,
                        body = "Personal event · ${e.date}${e.startTime?.let { " at $it" } ?: ""}",
                    )
                }
        }
    }

    private fun scheduleDailyTime(
        requestCode: Int,
        timeStr: String,
        channelId: String,
        title: String,
        body: String,
    ) {
        val parsedTime = runCatching { LocalTime.parse(timeStr) }.getOrNull() ?: return
        var triggerDateTime = LocalDateTime.of(LocalDate.now(), parsedTime)
        if (!triggerDateTime.isAfter(LocalDateTime.now())) {
            triggerDateTime = triggerDateTime.plusDays(1)
        }
        val millis = triggerDateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        scheduleOneShot(requestCode, millis, channelId, title, body, repeatDaily = true, timeStr = timeStr)
    }

    private fun scheduleOneShot(
        requestCode: Int,
        triggerAtMillis: Long,
        channelId: String,
        title: String,
        body: String,
        repeatDaily: Boolean = false,
        timeStr: String? = null,
    ) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_ID, requestCode)
            putExtra(EXTRA_CHANNEL, channelId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_BODY, body)
            putExtra(EXTRA_REPEAT_DAILY, repeatDaily)
            putExtra(EXTRA_TIME_STR, timeStr)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true

        if (canExact) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pending)
        }
    }

    private fun cancelAlarm(requestCode: Int) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        ) ?: return
        alarmManager.cancel(pending)
        pending.cancel()
    }

    companion object {
        const val EXTRA_ID = "extra_id"
        const val EXTRA_CHANNEL = "extra_channel"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_REPEAT_DAILY = "extra_repeat_daily"
        const val EXTRA_TIME_STR = "extra_time_str"

        private const val REQ_WAKE = 1001
        private const val REQ_BEDTIME = 1002
        private const val WORK_HYDRATION = "momentum_hydration_periodic"
    }
}
