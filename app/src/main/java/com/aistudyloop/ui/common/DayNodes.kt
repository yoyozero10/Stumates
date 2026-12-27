package com.aistudyloop.ui.common

import com.aistudyloop.domain.model.QuizStats
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import java.time.LocalDate

/** One stop on the roadmap path. */
sealed interface DayNode {
    val day: RoadmapDay

    data class Done(override val day: RoadmapDay, val stats: QuizStats) : DayNode

    /** The active lesson; [opensOn] is set only before the plan starts. */
    data class Current(override val day: RoadmapDay, val stats: QuizStats, val opensOn: LocalDate?) : DayNode

    /** Opens after the previous lesson is completed. */
    data class Upcoming(override val day: RoadmapDay) : DayNode
}

fun dayNodes(progress: StudyProgress, today: LocalDate): List<DayNode> {
    val goal = progress.goal ?: return emptyList()
    val active = progress.activeDay?.dayNumber
    return progress.days.map { day ->
        when {
            day.isCompleted -> DayNode.Done(day, progress.dayStats(day.dayNumber))
            day.dayNumber == active -> DayNode.Current(day, progress.dayStats(day.dayNumber), goal.startDate.takeIf { !goal.hasStarted(today) })
            else -> DayNode.Upcoming(day)
        }
    }
}
