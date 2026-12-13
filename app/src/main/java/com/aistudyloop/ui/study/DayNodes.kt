package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.DayStats
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import java.time.LocalDate

/** One stop on the roadmap path. */
sealed interface DayNode {
    val day: RoadmapDay

    data class Done(override val day: RoadmapDay, val stats: DayStats) : DayNode

    /** The day being studied; [opensOn] is set while it is still locked by date. */
    data class Current(override val day: RoadmapDay, val stats: DayStats, val opensOn: LocalDate?) : DayNode

    /** A later day; [opensOn] is null when its date has passed and it only waits for the previous day. */
    data class Upcoming(override val day: RoadmapDay, val opensOn: LocalDate?) : DayNode
}

fun dayNodes(progress: StudyProgress, today: LocalDate): List<DayNode> {
    val goal = progress.goal ?: return emptyList()
    val active = progress.activeDay?.dayNumber
    return progress.days.map { day ->
        val opensOn = goal.unlockDate(day.dayNumber).takeIf { it.isAfter(today) }
        when {
            day.isCompleted -> DayNode.Done(day, progress.dayStats(day.dayNumber))
            day.dayNumber == active -> DayNode.Current(day, progress.dayStats(day.dayNumber), opensOn)
            else -> DayNode.Upcoming(day, opensOn)
        }
    }
}
