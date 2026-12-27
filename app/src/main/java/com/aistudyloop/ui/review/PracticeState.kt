package com.aistudyloop.ui.review

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.setValue
import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.ui.quiz.Feedback

/** One practice run. Local to this visit and never scored: only the daily quiz writes to storage. */
class PracticeState(index: Int = 0, correct: Int = 0, choice: AnswerLabel? = null) {
    var index by mutableIntStateOf(index)
        private set
    var correct by mutableIntStateOf(correct)
        private set

    /** The answer picked for the current question; null until answered. */
    var choice by mutableStateOf(choice)
        private set

    fun choose(label: AnswerLabel) { choice = label }

    /** Moves past [quiz], the question at [from]. Repeated taps for the same question count once. */
    fun next(from: Int, quiz: Quiz) {
        if (index != from) return
        if (choice == quiz.answer) correct++
        choice = null
        index++
    }

    fun restart() {
        index = 0
        correct = 0
        choice = null
    }

    fun feedback(quiz: Quiz): Feedback? = choice?.let { label ->
        val answered = quiz.copy(userAnswer = label)
        Feedback(answered, if (answered.isCorrect == true) "Chính xác! ${quiz.explanation}" else quiz.explanation)
    }

    companion object {
        val Saver = listSaver<PracticeState, Any?>(
            save = { listOf(it.index, it.correct, it.choice?.name) },
            restore = { PracticeState(it[0] as Int, it[1] as Int, (it[2] as String?)?.let(AnswerLabel::valueOf)) },
        )
    }
}
