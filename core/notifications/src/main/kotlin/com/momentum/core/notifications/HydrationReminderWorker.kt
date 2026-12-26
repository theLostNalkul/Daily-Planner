package com.momentum.core.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.momentum.core.data.repository.MomentumRepository
import com.momentum.core.domain.DateUtils
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.time.LocalTime

@HiltWorker
class HydrationReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repository: MomentumRepository,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = repository.preferences.first()
        if (!prefs.remindersEnabled || !prefs.channelHydrationEnabled) return Result.success()

        // Avoid nudging during sleep window between bedtime and wake-up
        val now = LocalTime.now()
        val wake = runCatching { LocalTime.parse(prefs.wakeTarget) }.getOrNull() ?: LocalTime.of(7, 0)
        val bed = runCatching { LocalTime.parse(prefs.bedtimeTarget) }.getOrNull() ?: LocalTime.of(22, 30)
        if (now.isBefore(wake) || now.isAfter(bed)) return Result.success()

        val today = DateUtils.todayIso()
        val totalMl = repository.waterEntries.first()
            .asSequence()
            .filter { it.date == today }
            .sumOf { it.amountMl }

        if (totalMl < prefs.waterTargetMl) {
            val remaining = prefs.waterTargetMl - totalMl
            MomentumNotificationChannels.postNotification(
                context = applicationContext,
                notificationId = 2001,
                channelId = MomentumNotificationChannels.HYDRATION,
                title = "Hydration check",
                body = "$totalMl / ${prefs.waterTargetMl} ml logged today ($remaining ml remaining).",
            )
        }
        return Result.success()
    }
}
