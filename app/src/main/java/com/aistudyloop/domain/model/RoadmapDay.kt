package com.aistudyloop.domain.model

/** One day of the roadmap; [summary] holds the day's tasks, one per line. */
data class RoadmapDay(
    val dayNumber: Int,
    val topic: String,
    val summary: String,
    val isCompleted: Boolean = false,
)
