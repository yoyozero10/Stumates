package com.aistudyloop.domain

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.QuizStats
import com.aistudyloop.domain.model.mistakes
import com.aistudyloop.domain.model.stats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuizTest {
    private fun quiz(id: Int, userAnswer: AnswerLabel?, options: List<String> = listOf("A. Alpha", "B. Beta", "C. Gamma", "D. Delta")) =
        Quiz(id, 1, "Q$id", options, AnswerLabel.C, "because", userAnswer)

    @Test fun optionTextIsNullWhenTheOptionIsMissing() {
        assertEquals("B. Beta", quiz(1, null).optionText(AnswerLabel.B))
        assertNull(quiz(1, null, options = listOf("A. Alpha")).optionText(AnswerLabel.B))
    }

    @Test fun statsCountEveryKindOfAnswer() {
        val quizzes = listOf(quiz(1, AnswerLabel.C), quiz(2, AnswerLabel.A), quiz(3, null))
        val stats = quizzes.stats()
        assertEquals(QuizStats(answered = 2, correct = 1, total = 3), stats)
        assertEquals(1, stats.mistakes)
        assertEquals(10, stats.score)
        assertEquals(0.5, stats.accuracy!!, 1e-9)
        assertNull(emptyList<Quiz>().stats().accuracy)
        assertEquals(listOf(2), quizzes.mistakes().map { it.id })
    }
}
