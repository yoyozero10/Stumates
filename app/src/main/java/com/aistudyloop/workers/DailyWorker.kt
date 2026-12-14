package com.aistudyloop.workers

import android.content.Context
import androidx.work.WorkerParameters
import com.aistudyloop.reminder.DailyReminderWorker

/** WorkManager uses this class name for reminders scheduled before the worker moved. */
class DailyWorker(context: Context, params: WorkerParameters) : DailyReminderWorker(context, params)
