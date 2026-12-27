package com.aistudyloop.application.port

/** Schedules the daily study reminder. */
interface ReminderScheduler {
    /** Safe to call repeatedly. */
    fun schedule()
}
