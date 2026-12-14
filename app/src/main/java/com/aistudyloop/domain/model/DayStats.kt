package com.aistudyloop.domain.model

/** Quiz results of one roadmap day: [answered] and [correct] out of [total] questions. */
data class DayStats(val answered: Int, val correct: Int, val total: Int)
