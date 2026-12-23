package com.aistudyloop.domain.model

import java.time.LocalDate

const val POINTS_PER_CORRECT_ANSWER = 10

/** Wrongly answered quizzes belonging to one roadmap day, used for mistake review. */
data class DayMistakes(val day: RoadmapDay, val quizzes: List<Quiz>)

/**
 * Aggregate of everything the learner has: the goal, its roadmap and quizzes.
 * All rules about which day is open, scoring and completion live here.
 */
data class StudyProgress(
    val goal: Goal? = null,
    val days: List<RoadmapDay> = emptyList(),
    val quizzes: List<Quiz> = emptyList(),
) {
    /** The first unfinished day; null when there is no plan or the plan is finished. */
    val activeDay: RoadmapDay? get() = days.firstOrNull { !it.isCompleted }
    val completedDays: Int get() = days.count { it.isCompleted }
    val isFinished: Boolean get() = goal != null && activeDay == null
    val score: Int get() = quizzes.count { it.isCorrect == true } * POINTS_PER_CORRECT_ANSWER

    /** Share of answered quizzes that are correct; null until something has been answered. */
    val accuracy: Double?
        get() = quizzes.count { it.isAnswered }.takeIf { it > 0 }?.let { answered ->
            quizzes.count { it.isCorrect == true }.toDouble() / answered
        }

    /** The highest completed day, i.e. the one studied most recently. */
    val lastCompletedDay: RoadmapDay? get() = days.lastOrNull { it.isCompleted }

    /** Total number of quizzes answered incorrectly across the entire plan. */
    val mistakeCount: Int get() = quizzes.count { it.isCorrect == false }

    /** Groups wrongly answered quizzes by roadmap day order, omitting days with zero mistakes. */
    fun mistakesByDay(): List<DayMistakes> = days.mapNotNull { day ->
        val wrong = quizzesFor(day.dayNumber).filter { it.isCorrect == false }
        if (wrong.isEmpty()) null else DayMistakes(day, wrong)
    }

    fun quizzesFor(dayNumber: Int): List<Quiz> = quizzes.filter { it.dayNumber == dayNumber }

    fun dayStats(dayNumber: Int): DayStats {
        val dayQuizzes = quizzesFor(dayNumber)
        return DayStats(dayQuizzes.count { it.isAnswered }, dayQuizzes.count { it.isCorrect == true }, dayQuizzes.size)
    }

    /**
     * Date the last day can be finished if one day is studied per calendar day from now on.
     * Accounts for falling behind; null when there is no plan or it is already finished.
     */
    fun expectedFinishDate(today: LocalDate): LocalDate? {
        val goal = goal ?: return null
        val active = activeDay ?: return null
        val firstFreeDay = if (goal.hasStudiedOn(today)) today.plusDays(1) else today
        val base = maxOf(firstFreeDay, goal.unlockDate(active.dayNumber))
        return base.plusDays(days.count { !it.isCompleted } - 1L)
    }

    fun isActiveDayUnlocked(today: LocalDate): Boolean {
        val day = activeDay ?: return false
        return goal?.isDayUnlocked(day.dayNumber, today) == true
    }

    /** Remind only when today's lesson is open and nothing has been studied yet today. */
    fun needsReminder(today: LocalDate): Boolean =
        goal != null && !goal.hasStudiedOn(today) && isActiveDayUnlocked(today)

    /** Records an answer. Each quiz is answered once: an answered quiz is returned unchanged. */
    fun answer(quizId: Int, label: AnswerLabel, today: LocalDate): Quiz {
        val quiz = requireNotNull(quizzes.firstOrNull { it.id == quizId }) { "Unknown quiz $quizId" }
        require(quiz.dayNumber == activeDay?.dayNumber && isActiveDayUnlocked(today)) { "Quiz day is not open" }
        return if (quiz.isAnswered) quiz else quiz.copy(userAnswer = label)
    }

    /**
     * Completes the active day and returns the goal with its updated streak, or null when
     * [dayNumber] is not the active day (already completed, nothing to do).
     */
    fun completeDay(dayNumber: Int, today: LocalDate): Goal? {
        val goal = requireNotNull(goal) { "No goal" }
        if (activeDay?.dayNumber != dayNumber) return null
        require(isActiveDayUnlocked(today)) { "Day $dayNumber is not open yet" }
        require(quizzesFor(dayNumber).all { it.isAnswered }) { "Day $dayNumber has unanswered quizzes" }
        return goal.afterStudying(today)
    }
}
