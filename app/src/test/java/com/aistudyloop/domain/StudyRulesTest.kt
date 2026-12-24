package com.aistudyloop.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class StudyRulesTest {
    @Test fun streakUsesCalendarDays() {
        val today = LocalDate.of(2026, 11, 8)
        assertEquals(1, nextStreak(0, null, today))
        assertEquals(4, nextStreak(4, today, today))
        assertEquals(5, nextStreak(4, today.minusDays(1), today))
        assertEquals(1, nextStreak(4, today.minusDays(2), today))
        assertEquals(4, nextStreak(4, today.plusDays(1), today))
    }
}
