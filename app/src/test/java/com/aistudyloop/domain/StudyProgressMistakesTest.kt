package com.aistudyloop.domain

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StudyProgressMistakesTest {
    private val start = LocalDate.of(2026, 12, 1)

    private fun quiz(id: Int, day: Int, answer: AnswerLabel, userAnswer: AnswerLabel? = null) = Quiz(
        id = id,
        dayNumber = day,
        question = "Question $id",
        options = listOf("A. One", "B. Two", "C. Three", "D. Four"),
        answer = answer,
        explanation = "Explanation $id",
        userAnswer = userAnswer,
    )

    @Test fun emptyOrAllCorrectReturnsNoMistakes() {
        val progress = StudyProgress(
            goal = Goal("Kotlin", 2, start),
            days = listOf(RoadmapDay(1, "Basics", "Read", isCompleted = true), RoadmapDay(2, "State", "Practice")),
            quizzes = listOf(
                quiz(1, 1, AnswerLabel.A, AnswerLabel.A),
                quiz(2, 2, AnswerLabel.B, null),
            ),
        )
        assertEquals(0, progress.mistakeCount)
        assertTrue(progress.mistakesByDay().isEmpty())
    }

    @Test fun groupsMistakesInDayOrderAndSkipsCleanDays() {
        val d1 = RoadmapDay(1, "Day 1", "Summary 1", isCompleted = true)
        val d2 = RoadmapDay(2, "Day 2", "Summary 2", isCompleted = true)
        val d3 = RoadmapDay(3, "Day 3", "Summary 3", isCompleted = false)
        val progress = StudyProgress(
            goal = Goal("Kotlin", 3, start),
            days = listOf(d1, d2, d3),
            quizzes = listOf(
                quiz(1, 1, AnswerLabel.A, AnswerLabel.B),
                quiz(2, 1, AnswerLabel.C, AnswerLabel.C),
                quiz(3, 2, AnswerLabel.D, AnswerLabel.D),
                quiz(4, 3, AnswerLabel.B, AnswerLabel.A),
                quiz(5, 3, AnswerLabel.C, AnswerLabel.D),
                quiz(6, 3, AnswerLabel.A, null),
            ),
        )
        assertEquals(3, progress.mistakeCount)
        val grouped = progress.mistakesByDay()
        assertEquals(listOf(1, 3), grouped.map { it.day.dayNumber })
        assertEquals(listOf(1), grouped[0].quizzes.map { it.id })
        assertEquals(listOf(4, 5), grouped[1].quizzes.map { it.id })
    }
}
