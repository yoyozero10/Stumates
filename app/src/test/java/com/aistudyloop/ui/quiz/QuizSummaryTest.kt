package com.aistudyloop.ui.quiz

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.POINTS_PER_CORRECT_ANSWER
import com.aistudyloop.domain.model.Quiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizSummaryTest {
    private fun sampleQuiz(id: Int, answer: AnswerLabel = AnswerLabel.B, userAnswer: AnswerLabel? = null) = Quiz(
        id = id,
        dayNumber = 1,
        question = "Câu hỏi $id",
        options = listOf("A. Một", "B. Hai", "C. Ba", "D. Bốn"),
        answer = answer,
        explanation = "Giải thích $id",
        userAnswer = userAnswer,
    )

    @Test fun emptyQuizListReturnsZeroes() {
        val summary = quizSummary(emptyList())
        assertEquals(0, summary.total)
        assertEquals(0, summary.answered)
        assertEquals(0, summary.correct)
        assertEquals(0, summary.pointsEarned)
        assertEquals(0, summary.accuracyPercent)
        assertEquals(0f, summary.progress, 0.0001f)
        assertTrue(summary.mistakes.isEmpty())
    }

    @Test fun partiallyAnsweredTracksProgressAndMistakes() {
        val quizzes = listOf(
            sampleQuiz(1, AnswerLabel.A, AnswerLabel.A),
            sampleQuiz(2, AnswerLabel.B, AnswerLabel.C),
            sampleQuiz(3, AnswerLabel.D, null),
            sampleQuiz(4, AnswerLabel.A, null),
        )
        val summary = quizSummary(quizzes)
        assertEquals(4, summary.total)
        assertEquals(2, summary.answered)
        assertEquals(1, summary.correct)
        assertEquals(POINTS_PER_CORRECT_ANSWER, summary.pointsEarned)
        assertEquals(25, summary.accuracyPercent)
        assertEquals(0.5f, summary.progress, 0.0001f)
        assertEquals(listOf(2), summary.mistakes.map { it.id })
    }

    @Test fun allCorrectHasFullScoreAndNoMistakes() {
        val quizzes = listOf(
            sampleQuiz(1, AnswerLabel.A, AnswerLabel.A),
            sampleQuiz(2, AnswerLabel.C, AnswerLabel.C),
            sampleQuiz(3, AnswerLabel.D, AnswerLabel.D),
        )
        val summary = quizSummary(quizzes)
        assertEquals(3, summary.total)
        assertEquals(3, summary.answered)
        assertEquals(3, summary.correct)
        assertEquals(3 * POINTS_PER_CORRECT_ANSWER, summary.pointsEarned)
        assertEquals(100, summary.accuracyPercent)
        assertEquals(1f, summary.progress, 0.0001f)
        assertTrue(summary.mistakes.isEmpty())
    }

    @Test fun roundsAccuracyAndPreservesMistakeOrder() {
        val quizzes = listOf(
            sampleQuiz(10, AnswerLabel.A, AnswerLabel.B),
            sampleQuiz(11, AnswerLabel.B, AnswerLabel.B),
            sampleQuiz(12, AnswerLabel.C, AnswerLabel.A),
        )
        val summary = quizSummary(quizzes)
        assertEquals(1, summary.correct)
        assertEquals(33, summary.accuracyPercent)
        assertEquals(listOf(10, 12), summary.mistakes.map { it.id })
    }

    @Test fun comboCountsLatestCorrectAnswersOnly() {
        val right = AnswerLabel.B
        fun combo(vararg answers: AnswerLabel?) = quizSummary(answers.mapIndexed { i, a -> sampleQuiz(i, right, a) }).combo
        assertEquals(2, combo(AnswerLabel.A, right, right, null))
        assertEquals(0, combo(right, AnswerLabel.A, null))
        assertEquals(0, combo())
    }

    @Test fun activeQuizAndHeaderPositionMatchByIdEvenBeforeListUpdates() {
        val q1 = sampleQuiz(1, AnswerLabel.A, AnswerLabel.A)
        val q2Unanswered = sampleQuiz(2, AnswerLabel.B, null)
        val q2Answered = q2Unanswered.copy(userAnswer = AnswerLabel.C)
        val quizzes = listOf(q1, q2Unanswered)

        val pendingFeedback = Feedback(q2Answered, "Giải thích", loading = true)
        val active = activeQuiz(quizzes, pendingFeedback)
        assertEquals(q2Answered, active)
        assertEquals("Câu 2 / 2", quizHeaderPosition(3, quizzes, active))

        assertEquals(q2Unanswered, activeQuiz(quizzes, feedback = null))
        assertNull(activeQuiz(listOf(q1, q2Answered), feedback = null))
        assertEquals("Ngày 3 · Quiz", quizHeaderPosition(3, listOf(q1, q2Answered), current = null))
    }
}
