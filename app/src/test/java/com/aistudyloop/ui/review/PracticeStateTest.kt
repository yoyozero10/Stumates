package com.aistudyloop.ui.review

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.ui.quiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PracticeStateTest {
    private val state = PracticeState()

    @Test fun countsCorrectAnswersAndIgnoresRepeatedNext() {
        state.choose(AnswerLabel.A)
        state.next(0, quiz(1, 1))
        state.next(0, quiz(1, 1))
        assertEquals(1, state.index)
        assertEquals(1, state.correct)
        assertNull(state.choice)
        state.choose(AnswerLabel.B)
        state.next(1, quiz(2, 1))
        assertEquals(2, state.index)
        assertEquals(1, state.correct)
        state.restart()
        assertEquals(0, state.index + state.correct)
    }

    @Test fun feedbackAppearsOnlyAfterChoosing() {
        assertNull(state.feedback(quiz(1, 1)))
        state.choose(AnswerLabel.A)
        assertEquals("Chính xác! because", state.feedback(quiz(1, 1))?.text)
        state.choose(AnswerLabel.B)
        assertEquals("because", state.feedback(quiz(1, 1))?.text)
        assertEquals(false, state.feedback(quiz(1, 1))?.quiz?.isCorrect)
    }
}
