package com.aistudyloop.ui.common

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** "13/12": short dates on cards and the roadmap. */
internal val DayMonth: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM")

/** "11/01/2027": full dates such as the expected finish. */
internal val FullDate: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun LocalDate.vietnameseWeekday(): String = when (dayOfWeek) {
    DayOfWeek.MONDAY -> "Thứ Hai"
    DayOfWeek.TUESDAY -> "Thứ Ba"
    DayOfWeek.WEDNESDAY -> "Thứ Tư"
    DayOfWeek.THURSDAY -> "Thứ Năm"
    DayOfWeek.FRIDAY -> "Thứ Sáu"
    DayOfWeek.SATURDAY -> "Thứ Bảy"
    DayOfWeek.SUNDAY -> "Chủ Nhật"
}
