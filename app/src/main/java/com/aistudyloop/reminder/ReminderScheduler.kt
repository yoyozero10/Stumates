package com.aistudyloop.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/** Schedules the daily study reminder at about 20:00. Safe to call repeatedly. */
class ReminderScheduler(private val context: Context) {
    fun schedule() {
        val now = ZonedDateTime.now()
        var next = now.toLocalDate().atTime(REMINDER_HOUR, 0).atZone(now.zone)
        if (!next.isAfter(now)) next = next.plusDays(1)
        // Approximate: a 24 h periodic job drifts with Doze and DST. Use a self-rescheduling worker for exact wall-clock time.
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(Duration.between(now, next).toMillis(), TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    private companion object {
        const val WORK_NAME = "daily-study"
        const val REMINDER_HOUR = 20
    }
}
