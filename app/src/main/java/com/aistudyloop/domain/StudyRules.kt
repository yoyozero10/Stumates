package com.aistudyloop.domain

import java.time.LocalDate

// Dates are local calendar days, never elapsed 24-hour intervals (DST safe).

/** Streak after studying on [today], given the previous streak and the last study date. */
fun nextStreak(streak: Int, lastDate: LocalDate?, today: LocalDate): Int = when {
    lastDate == today || (lastDate != null && lastDate > today) -> streak
    lastDate == today.minusDays(1) -> streak + 1
    else -> 1
}

/** Day N of a plan opens N - 1 calendar days after the start date. */
fun unlockDate(start: LocalDate, dayNumber: Int): LocalDate = start.plusDays(dayNumber - 1L)

/** Whether day [dayNumber] has opened by [today]; missed days stay open. */
fun isDayUnlocked(start: LocalDate, today: LocalDate, dayNumber: Int): Boolean =
    !today.isBefore(unlockDate(start, dayNumber))
