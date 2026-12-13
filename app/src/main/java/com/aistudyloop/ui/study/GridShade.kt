package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.DayStats

/** Shade of a completed day in the progress grid: 0 = 0%, 1 = 1–49%, 2 = 50–99%, 3 = 100% correct of all questions. */
fun shadeLevel(stats: DayStats): Int {
    if (stats.total == 0 || stats.correct == 0) return 0
    return when {
        stats.correct == stats.total -> 3
        stats.correct * 2 >= stats.total -> 2
        else -> 1
    }
}
