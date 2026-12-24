package com.aistudyloop.domain

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StudyProgressTest {
    private val start = LocalDate.of(2026, 12, 1)
    private fun quiz(id: Int, day: Int, userAnswer: AnswerLabel? = null) =
        Quiz(id, day, "Q$id", listOf("A. a", "B. b", "C. c", "D. d"), AnswerLabel.A, "because", userAnswer)

    private val progress = StudyProgress(
        goal = Goal("Kotlin", 2, start),
        days = listOf(RoadmapDay(1, "Basics", "Read"), RoadmapDay(2, "Types", "Write")),
        quizzes = listOf(quiz(1, 1), quiz(2, 1), quiz(3, 2)),
    )

    @Test fun answerIsRecordedOnceAndOnlyForTheOpenDay() {
        val answered = progress.answer(1, AnswerLabel.B, start)
        assertEquals(AnswerLabel.B, answered.userAnswer)
        assertEquals(false, answered.isCorrect)

        val already = progress.copy(quizzes = listOf(quiz(1, 1, AnswerLabel.A)) + progress.quizzes.drop(1))
        assertEquals(AnswerLabel.A, already.answer(1, AnswerLabel.C, start).userAnswer)

        assertThrows(IllegalArgumentException::class.java) { progress.answer(3, AnswerLabel.A, start.plusDays(5)) }
        assertThrows(IllegalArgumentException::class.java) { progress.answer(1, AnswerLabel.A, start.minusDays(1)) }
    }

    @Test fun completingADayNeedsEveryQuizAnsweredAndUpdatesStreak() {
        assertThrows(IllegalArgumentException::class.java) { progress.completeDay(1, start) }

        val done = progress.copy(quizzes = listOf(quiz(1, 1, AnswerLabel.A), quiz(2, 1, AnswerLabel.B), quiz(3, 2)))
        val goal = requireNotNull(done.completeDay(1, start))
        assertEquals(1, goal.streak)
        assertEquals(start, goal.lastActiveDate)
        assertNull("Not the active day: nothing to do", done.completeDay(2, start))
    }

    @Test fun completingOneLessonOpensTheNextOnTheSameDateWithoutIncreasingStreak() {
        val firstLessonAnswered = progress.copy(quizzes = listOf(quiz(1, 1, AnswerLabel.A), quiz(2, 1, AnswerLabel.B), quiz(3, 2)))
        val afterFirst = firstLessonAnswered.copy(
            goal = firstLessonAnswered.completeDay(1, start),
            days = listOf(progress.days[0].copy(isCompleted = true), progress.days[1]),
        )

        assertTrue(afterFirst.isActiveDayUnlocked(start))
        assertFalse(afterFirst.needsReminder(start))
        val secondAnswer = afterFirst.answer(3, AnswerLabel.A, start)
        val afterSecond = afterFirst.copy(quizzes = afterFirst.quizzes.dropLast(1) + secondAnswer)
        assertEquals(afterFirst.goal, afterSecond.completeDay(2, start))
    }

    @Test fun scoreActiveDayAndReminder() {
        val done = progress.copy(quizzes = listOf(quiz(1, 1, AnswerLabel.A), quiz(2, 1, AnswerLabel.B), quiz(3, 2)))
        assertEquals(10, done.score)
        assertEquals(1, done.activeDay?.dayNumber)
        assertTrue(done.needsReminder(start))
        assertFalse(done.copy(goal = done.goal?.copy(lastActiveDate = start)).needsReminder(start))

        val finished = done.copy(days = done.days.map { it.copy(isCompleted = true) })
        assertTrue(finished.isFinished)
        assertFalse(finished.needsReminder(start))
    }

    @Test fun displayedStreakLapsesAfterAMissedDay() {
        val goal = Goal("Kotlin", 2, start, streak = 3, lastActiveDate = start)
        assertEquals(3, goal.currentStreak(start.plusDays(1)))
        assertEquals(0, goal.currentStreak(start.plusDays(2)))
        val future = goal.copy(lastActiveDate = start.plusDays(3))
        assertSame(future, future.afterStudying(start))
    }
}
