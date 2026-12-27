package com.aistudyloop.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DatesTest {
    @Test fun weekdaysAreVietnamese() {
        val monday = LocalDate.of(2026, 12, 7)
        assertEquals(
            listOf("Thứ Hai", "Thứ Ba", "Thứ Tư", "Thứ Năm", "Thứ Sáu", "Thứ Bảy", "Chủ Nhật"),
            (0L..6L).map { monday.plusDays(it).vietnameseWeekday() },
        )
    }

    @Test fun shortDateIsDayMonth() = assertEquals("05/01", LocalDate.of(2027, 1, 5).format(DayMonth))
}
