package com.aistudyloop.domain

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.DayStats
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StudyProgressStatsTest {
    private val start = LocalDate.of(2026, 12, 1)
    private fun quiz(id: Int, day: Int, userAnswer: AnswerLabel? = null) =
        Quiz(id, day, "Q$id", listOf("A. a", "B. b", "C. c", "D. d"), AnswerLabel.A, "because", userAnswer)

    private val progress = StudyProgress(
        goal = Goal("Kotlin", 2, start),
        days = listOf(RoadmapDay(1, "Basics", "Read"), RoadmapDay(2, "Types", "Write")),
        quizzes = listOf(quiz(1, 1), quiz(2, 1), quiz(3, 2)),
    )
    private val halfAnswered = progress.copy(quizzes = listOf(quiz(1, 1, AnswerLabel.A), quiz(2, 1, AnswerLabel.B), quiz(3, 2)))

    @Test fun tasksDropBlankLinesAndListMarkers() =
        assertEquals(listOf("Đọc", "Viết", "Quiz", "x"), RoadmapDay(1, "t", "- Đọc\n\n• Viết\n1. Quiz\n  2) x").tasks)

    @Test fun unlockDateIsStartPlusDayMinusOne() =
        assertEquals(LocalDate.of(2026, 12, 3), Goal("k", 5, start).unlockDate(3))

    @Test fun dayStatsCountsAnsweredAndCorrect() {
        assertEquals(DayStats(answered = 2, correct = 1, total = 2), halfAnswered.dayStats(1))
        assertEquals(DayStats(0, 0, 1), halfAnswered.dayStats(2))
    }

    @Test fun accuracyIsNullUntilSomethingIsAnswered() {
        assertNull(progress.accuracy)
        assertEquals(0.5, halfAnswered.accuracy!!, 1e-9)
    }

    @Test fun lastCompletedDayIsTheHighestCompleted() =
        assertEquals(1, progress.copy(days = listOf(RoadmapDay(1, "a", "", true), RoadmapDay(2, "b", ""))).lastCompletedDay?.dayNumber)

    @Test fun expectedFinishOnSchedule() =
        assertEquals(LocalDate.of(2026, 12, 2), progress.expectedFinishDate(start))

    @Test fun expectedFinishWhenBehind() =
        assertEquals(LocalDate.of(2026, 12, 6), progress.expectedFinishDate(LocalDate.of(2026, 12, 5)))

    @Test fun expectedFinishAfterStudyingToday() {
        val p = progress.copy(goal = Goal("k", 2, start, 1, start), days = listOf(RoadmapDay(1, "a", "", true), RoadmapDay(2, "b", "")))
        assertEquals(LocalDate.of(2026, 12, 2), p.expectedFinishDate(start))
    }

    @Test fun expectedFinishIsNullWhenFinishedOrNoGoal() {
        assertNull(StudyProgress().expectedFinishDate(start))
        assertNull(progress.copy(days = progress.days.map { it.copy(isCompleted = true) }).expectedFinishDate(start))
    }
}
