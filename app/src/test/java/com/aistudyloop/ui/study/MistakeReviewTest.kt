package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.DayMistakes
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MistakeReviewTest {
    private fun sampleQuiz(id: Int, day: Int, answer: AnswerLabel, userAnswer: AnswerLabel? = null) = Quiz(
        id = id,
        dayNumber = day,
        question = "Question $id",
        options = listOf("A. Alpha", "B. Beta", "C. Gamma", "D. Delta"),
        answer = answer,
        explanation = "Explain $id",
        userAnswer = userAnswer,
    )

    @Test fun filterDayQuizzesReturnsAllOrOnlyWrong() {
        val list = listOf(
            sampleQuiz(1, 1, AnswerLabel.A, AnswerLabel.A),
            sampleQuiz(2, 1, AnswerLabel.B, AnswerLabel.C),
            sampleQuiz(3, 1, AnswerLabel.D, null),
        )
        assertEquals(listOf(1, 2, 3), filterDayQuizzes(list, DayQuizFilter.All).map { it.id })
        assertEquals(listOf(2), filterDayQuizzes(list, DayQuizFilter.MistakesOnly).map { it.id })
    }

    @Test fun filterMistakeGroupsSupportsAllAndSingleDay() {
        val g1 = DayMistakes(RoadmapDay(1, "T1", "S1", true), listOf(sampleQuiz(1, 1, AnswerLabel.A, AnswerLabel.B)))
        val g3 = DayMistakes(RoadmapDay(3, "T3", "S3", false), listOf(sampleQuiz(2, 3, AnswerLabel.C, AnswerLabel.D)))
        val groups = listOf(g1, g3)

        assertEquals(listOf(1, 3), filterMistakeGroups(groups, null).map { it.day.dayNumber })
        assertEquals(listOf(3), filterMistakeGroups(groups, 3).map { it.day.dayNumber })
        assertEquals(emptyList<Int>(), filterMistakeGroups(groups, 2).map { it.day.dayNumber })
    }

    @Test fun optionTextForResolvesOptionOrNull() {
        val q = sampleQuiz(1, 1, AnswerLabel.C, AnswerLabel.B)
        assertEquals("B. Beta", optionTextFor(q, q.userAnswer))
        assertEquals("C. Gamma", optionTextFor(q, q.answer))
        assertNull(optionTextFor(q, null))
    }
}
