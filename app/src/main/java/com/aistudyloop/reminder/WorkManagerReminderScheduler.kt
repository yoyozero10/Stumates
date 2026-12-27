package com.aistudyloop.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.aistudyloop.application.port.ReminderScheduler
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/** [ReminderScheduler] over WorkManager: reminds at about 20:00. */
class WorkManagerReminderScheduler(private val context: Context) : ReminderScheduler {
    override fun schedule() {
        val delay = nextReminderDelay(ZonedDateTime.now(), REMINDER_HOUR)
        // Approximate: a 24 h periodic job drifts with Doze and DST. Use a self-rescheduling worker for exact wall-clock time.
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    private companion object {
        const val WORK_NAME = "daily-study"
        const val REMINDER_HOUR = 20
    }
}

/** Computes the positive delay until the next [hour]:00 in [now]'s timezone (strictly after [now]). */
internal fun nextReminderDelay(now: ZonedDateTime, hour: Int = 20): Duration {
    require(hour in 0..23) { "Reminder hour must be in 0..23" }
    var next = now.toLocalDate().atTime(hour, 0).atZone(now.zone)
    if (!next.isAfter(now)) next = next.plusDays(1)
    return Duration.between(now, next)
}
