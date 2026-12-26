package com.momentum.core.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.momentum.core.data.repository.MomentumRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReminderAlarmReceiver : BroadcastReceiver() {
    @Inject lateinit var repository: MomentumRepository
    @Inject lateinit var scheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(ReminderScheduler.EXTRA_ID, 0)
        val channel = intent.getStringExtra(ReminderScheduler.EXTRA_CHANNEL)
            ?: MomentumNotificationChannels.DEADLINES
        val title = intent.getStringExtra(ReminderScheduler.EXTRA_TITLE) ?: "Momentum reminder"
        val body = intent.getStringExtra(ReminderScheduler.EXTRA_BODY) ?: ""
        val repeatDaily = intent.getBooleanExtra(ReminderScheduler.EXTRA_REPEAT_DAILY, false)

        MomentumNotificationChannels.postNotification(
            context = context,
            notificationId = id,
            channelId = channel,
            title = title,
            body = body,
        )

        if (repeatDaily) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val prefs = repository.preferences.first()
                    scheduler.rescheduleAll(
                        preferences = prefs,
                        tasks = repository.tasks.first(),
                        assignments = repository.assignments.first(),
                        events = repository.calendarEvents.first(),
                    )
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

@AndroidEntryPoint
class BootRescheduleReceiver : BroadcastReceiver() {
    @Inject lateinit var repository: MomentumRepository
    @Inject lateinit var scheduler: ReminderScheduler

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    scheduler.rescheduleAll(
                        preferences = repository.preferences.first(),
                        tasks = repository.tasks.first(),
                        assignments = repository.assignments.first(),
                        events = repository.calendarEvents.first(),
                    )
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
