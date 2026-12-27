package com.aistudyloop.ui.common

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Quiz
import org.junit.Assert.assertEquals
import org.junit.Test

class DayQuizFilterTest {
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
}
