package com.aistudyloop.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.Duration
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderSchedulerTest {
    private val hcm = ZoneId.of("Asia/Ho_Chi_Minh")

    @Test fun schedulesSameDayWhenBeforeTargetHour() {
        val now = ZonedDateTime.of(2026, 12, 23, 14, 30, 0, 0, hcm)
        assertEquals(Duration.ofHours(5).plusMinutes(30), nextReminderDelay(now))
    }

    @Test fun rollsToNextDayAtOrAfterTargetHour() {
        val exact = ZonedDateTime.of(2026, 12, 23, 20, 0, 0, 0, hcm)
        assertEquals(Duration.ofHours(24), nextReminderDelay(exact))

        val later = ZonedDateTime.of(2026, 12, 23, 21, 15, 0, 0, hcm)
        assertEquals(Duration.ofHours(22).plusMinutes(45), nextReminderDelay(later))
    }

    @Test fun handlesDstTransitionInLocalTimezone() {
        // US spring-forward day (2026-03-08) has 23 hours between 20:00 on Mar 7 and 20:00 on Mar 8.
        val ny = ZoneId.of("America/New_York")
        val beforeDst = ZonedDateTime.of(2026, 3, 7, 20, 0, 0, 0, ny)
        assertEquals(Duration.ofHours(23), nextReminderDelay(beforeDst))
    }

    @Test fun rejectsInvalidReminderHour() {
        val now = ZonedDateTime.of(2026, 12, 23, 10, 0, 0, 0, hcm)
        assertThrows(IllegalArgumentException::class.java) { nextReminderDelay(now, hour = 24) }
        assertThrows(IllegalArgumentException::class.java) { nextReminderDelay(now, hour = -1) }
    }
}
