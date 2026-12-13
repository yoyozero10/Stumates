package com.aistudyloop.domain.model

import com.aistudyloop.domain.isDayUnlocked
import com.aistudyloop.domain.nextStreak
import com.aistudyloop.domain.unlockDate
import java.time.LocalDate

/** The single learning goal being studied, with its streak bookkeeping. */
data class Goal(
    val aim: String,
    val durationDays: Int,
    val startDate: LocalDate,
    val streak: Int = 0,
    val lastActiveDate: LocalDate? = null,
) {
    fun isDayUnlocked(dayNumber: Int, today: LocalDate): Boolean = isDayUnlocked(startDate, today, dayNumber)

    /** Calendar date on which day [dayNumber] opens. */
    fun unlockDate(dayNumber: Int): LocalDate = unlockDate(startDate, dayNumber)

    fun hasStudiedOn(day: LocalDate): Boolean = lastActiveDate == day

    /** Streak to display: it lapses once a whole calendar day passes without studying. */
    fun currentStreak(today: LocalDate): Int =
        if (lastActiveDate != null && lastActiveDate >= today.minusDays(1)) streak else 0

    /** Goal after finishing a study day on [today]. A last date in the future (clock change) is kept. */
    fun afterStudying(today: LocalDate): Goal =
        if (lastActiveDate != null && lastActiveDate > today) this
        else copy(streak = nextStreak(streak, lastActiveDate, today), lastActiveDate = today)
}
