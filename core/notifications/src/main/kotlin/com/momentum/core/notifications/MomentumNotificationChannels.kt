package com.momentum.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

object MomentumNotificationChannels {
    const val WAKE_UP = "momentum_wake_up"
    const val BEDTIME = "momentum_bedtime"
    const val HYDRATION = "momentum_hydration"
    const val DEADLINES = "momentum_deadlines"
    const val EVENTS = "momentum_events"

    fun ensureChannels(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channels = listOf(
            NotificationChannel(WAKE_UP, "Wake-up Target", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Daily wake-up target reminders"
            },
            NotificationChannel(BEDTIME, "Bedtime / Night Brushing", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Evening wind-down and night brushing reminders"
            },
            NotificationChannel(HYDRATION, "Hydration Nudges", NotificationManager.IMPORTANCE_LOW).apply {
                description = "Periodic local hydration reminders"
            },
            NotificationChannel(DEADLINES, "Task & Assignment Deadlines", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Reminders for upcoming tasks and academic assignments"
            },
            NotificationChannel(EVENTS, "Personal Events", NotificationManager.IMPORTANCE_HIGH).apply {
                description = "Reminders for calendar events"
            },
        )
        manager.createNotificationChannels(channels)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun postNotification(
        context: Context,
        notificationId: Int,
        channelId: String,
        title: String,
        body: String,
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
