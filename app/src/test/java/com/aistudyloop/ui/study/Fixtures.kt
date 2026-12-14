package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import java.time.LocalDate

internal val START: LocalDate = LocalDate.of(2026, 12, 1)

internal fun quiz(id: Int, day: Int, userAnswer: AnswerLabel? = null) =
    Quiz(id, day, "Q$id", listOf("A. a", "B. b", "C. c", "D. d"), AnswerLabel.A, "because", userAnswer)

/** A plan of [days] days with two quizzes per day, the first [done] days completed. */
internal fun plan(days: Int, done: Int = 0, lastActive: LocalDate? = null) = StudyProgress(
    goal = Goal("Kotlin", days, START, streak = if (lastActive != null) 1 else 0, lastActiveDate = lastActive),
    days = (1..days).map { RoadmapDay(it, "Topic $it", "Task", isCompleted = it <= done) },
    quizzes = (1..days).flatMap { d ->
        val answer = if (d <= done) AnswerLabel.A else null
        listOf(quiz(d * 10 + 1, d, answer), quiz(d * 10 + 2, d, answer))
    },
)

internal fun StudyProgress.answer(vararg ids: Int, label: AnswerLabel = AnswerLabel.A) =
    copy(quizzes = quizzes.map { if (it.id in ids) it.copy(userAnswer = label) else it })
