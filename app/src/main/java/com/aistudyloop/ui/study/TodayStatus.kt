package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.DayStats
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import java.time.LocalDate

/** The single main action offered on the Today tab. */
enum class TodayAction { StartQuiz, ContinueQuiz, CompleteDay }

/** What the Today tab shows. Pure mapping from the domain, so it is unit tested without Compose. */
sealed interface TodayStatus {
    /** [day] can be studied now; [nextOpensOn] is set only while the following day is still locked by date. */
    data class Study(
        val day: RoadmapDay,
        val stats: DayStats,
        val action: TodayAction,
        val next: RoadmapDay?,
        val nextOpensOn: LocalDate?,
    ) : TodayStatus

    /** Today's work is done and [next] opens on [opensOn]; [doneDay] is the day just finished. */
    data class DoneForToday(val doneDay: RoadmapDay?, val next: RoadmapDay, val opensOn: LocalDate) : TodayStatus

    data object Finished : TodayStatus
}

/** Null when there is no goal yet. [hasPendingFeedback]: a quiz answer whose feedback card is still open. */
fun todayStatus(progress: StudyProgress, today: LocalDate, hasPendingFeedback: Boolean): TodayStatus? {
    val goal = progress.goal ?: return null
    val active = progress.activeDay ?: return TodayStatus.Finished
    if (!progress.isActiveDayUnlocked(today)) {
        return TodayStatus.DoneForToday(progress.lastCompletedDay, active, goal.unlockDate(active.dayNumber))
    }
    val stats = progress.dayStats(active.dayNumber)
    val action = when {
        stats.answered == 0 -> TodayAction.StartQuiz
        stats.answered < stats.total || hasPendingFeedback -> TodayAction.ContinueQuiz
        else -> TodayAction.CompleteDay
    }
    val next = progress.days.firstOrNull { it.dayNumber == active.dayNumber + 1 }
    val nextOpensOn = next?.let { goal.unlockDate(it.dayNumber) }?.takeIf { it.isAfter(today) }
    return TodayStatus.Study(active, stats, action, next, nextOpensOn)
}
