package com.aistudyloop.ui.quiz

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.ui.components.AnswerMark
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizUiStateTest {
    private val options = listOf("A. Một", "B. Hai", "C. Ba", "D. Bốn")

    private fun sampleQuiz(answer: AnswerLabel = AnswerLabel.C, userAnswer: AnswerLabel? = null) = Quiz(
        id = 1,
        dayNumber = 1,
        question = "Câu hỏi mẫu?",
        options = options,
        answer = answer,
        explanation = "Giải thích đã lưu trong Room.",
        userAnswer = userAnswer,
    )

    @Test fun optionsBeforeAnsweringNeverRevealCorrectAnswer() {
        val items = quizOptionsUi(options, feedback = null)
        assertEquals(listOf('A', 'B', 'C', 'D'), items.map { it.letter })
        assertTrue(items.all { it.mark == AnswerMark.None })
        assertTrue(items.none { it.chosen })
    }

    @Test fun optionsAreCappedToFourLetters() {
        val items = quizOptionsUi(options + "E. Thừa", feedback = null)
        assertEquals(4, items.size)
        assertEquals(listOf('A', 'B', 'C', 'D'), items.map { it.letter })
    }

    @Test fun optionsAfterCorrectAnswerMarkChosenAsCorrectOnly() {
        val quiz = sampleQuiz(answer = AnswerLabel.C, userAnswer = AnswerLabel.C)
        val items = quizOptionsUi(options, Feedback(quiz, "Chính xác! +10 điểm"))
        assertEquals(AnswerMark.Correct, items[2].mark)
        assertTrue(items[2].chosen)
        assertTrue(items.filterIndexed { i, _ -> i != 2 }.all { it.mark == AnswerMark.None && !it.chosen })
    }

    @Test fun optionsAfterWrongAnswerDistinguishChosenAndCorrect() {
        val quiz = sampleQuiz(answer = AnswerLabel.C, userAnswer = AnswerLabel.A)
        val items = quizOptionsUi(options, Feedback(quiz, quiz.explanation, loading = true))
        assertEquals(AnswerMark.WrongChoice, items[0].mark)
        assertTrue(items[0].chosen)
        assertEquals(AnswerMark.Correct, items[2].mark)
        assertFalse(items[2].chosen)
        assertEquals(AnswerMark.None, items[1].mark)
        assertEquals(AnswerMark.None, items[3].mark)
    }

    @Test fun feedbackUiHandlesCorrectLoadingOfflineAndFallbacks() {
        val correctQuiz = sampleQuiz(answer = AnswerLabel.B, userAnswer = AnswerLabel.B)
        val correctUi = quizFeedbackUi(Feedback(correctQuiz, "Chính xác! +10 điểm", loading = false))
        assertTrue(correctUi.isCorrect)
        assertEquals("B", correctUi.userChoice)
        assertEquals("B", correctUi.correctAnswer)
        assertEquals("Chính xác! +10 điểm", correctUi.bodyText)
        assertFalse(correctUi.showLoading)

        val wrongLoading = sampleQuiz(answer = AnswerLabel.C, userAnswer = AnswerLabel.A)
        val loadingUi = quizFeedbackUi(Feedback(wrongLoading, "   ", loading = true))
        assertFalse(loadingUi.isCorrect)
        assertEquals("A", loadingUi.userChoice)
        assertEquals("C", loadingUi.correctAnswer)
        assertEquals("Giải thích đã lưu trong Room.", loadingUi.bodyText)
        assertTrue(loadingUi.showLoading)

        val missingUser = sampleQuiz(answer = AnswerLabel.D, userAnswer = null)
        val missingUserUi = quizFeedbackUi(Feedback(missingUser, "Offline fallback", loading = false))
        assertEquals("—", missingUserUi.userChoice)
        assertEquals("D", missingUserUi.correctAnswer)
        assertEquals("Offline fallback", missingUserUi.bodyText)
        assertFalse(missingUserUi.showLoading)
    }
}
