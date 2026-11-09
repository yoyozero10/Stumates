package com.aistudyloop.workers

import android.content.Context
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.*
import com.aistudyloop.MainActivity
import com.aistudyloop.data.AppDatabase
import com.aistudyloop.data.availableDay
import java.time.*
import java.util.concurrent.TimeUnit

class DailyWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val dao = AppDatabase.get(applicationContext).studyDao()
        val goal = dao.goal() ?: return Result.success()
        val day = dao.days().firstOrNull { !it.isCompleted } ?: return Result.success()
        val today = LocalDate.now()
        fun date(timestamp: Long) = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault()).toLocalDate()
        if (goal.lastActiveDate?.let { date(it) == today } == true || !availableDay(date(goal.startDate), today, day.dayNumber)) return Result.success()
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(applicationContext, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return Result.success()
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("daily-study", "Nhắc học hằng ngày", NotificationManager.IMPORTANCE_DEFAULT))
        val intent = PendingIntent.getActivity(applicationContext, 0, Intent(applicationContext, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(applicationContext, "daily-study")
            .setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Đến giờ học rồi!")
            .setContentText("Ngày ${day.dayNumber}: ${day.topic}").setContentIntent(intent).setAutoCancel(true).build()
        try { NotificationManagerCompat.from(applicationContext).notify(1, notification) }
        catch (_: SecurityException) { /* Permission can be revoked between check and notify. */ }
        return Result.success()
    }

    companion object {
        fun schedule(context: Context) {
            val now = ZonedDateTime.now()
            var next = now.toLocalDate().atTime(20, 0).atZone(now.zone)
            if (!next.isAfter(now)) next = next.plusDays(1)
            // ponytail: approximate daily reminder; use a self-rescheduling worker for timezone-aware wall-clock delivery.
            val request = PeriodicWorkRequestBuilder<DailyWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(Duration.between(now, next).toMillis(), TimeUnit.MILLISECONDS).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("daily-study", ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
