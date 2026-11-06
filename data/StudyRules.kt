package com.aistudyloop.data

import java.time.LocalDate

// Dates are local calendar days, never elapsed 24-hour intervals (DST safe).
fun nextStreak(streak: Int, lastDate: LocalDate?, today: LocalDate): Int = when {
    lastDate == today || (lastDate != null && lastDate > today) -> streak
    lastDate == today.minusDays(1) -> streak + 1
    else -> 1
}

fun availableDay(start: LocalDate, today: LocalDate, dayNumber: Int): Boolean =
    !today.isBefore(start.plusDays((dayNumber - 1).toLong()))
