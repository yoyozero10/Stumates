package com.aistudyloop.ui.quiz

import com.aistudyloop.ui.components.AnswerMark

/** Pure render model for one quiz option row. */
data class QuizOptionUi(
    val letter: Char,
    val text: String,
    val mark: AnswerMark,
    val chosen: Boolean,
)

/** Pure render model for the post-answer feedback card. */
data class QuizFeedbackUi(
    val isCorrect: Boolean,
    val userChoice: String,
    val correctAnswer: String,
    val bodyText: String,
    val showLoading: Boolean,
)

/**
 * Maps up to four A–D [options] into [QuizOptionUi]. When [feedback] is null every option stays
 * unmarked so the correct answer is never revealed before the learner answers.
 */
fun quizOptionsUi(options: List<String>, feedback: Feedback?): List<QuizOptionUi> {
    val quiz = feedback?.quiz
    return options.take(4).mapIndexed { index, option ->
        val letter = 'A' + index
        val isAnswer = quiz?.answer?.name == letter.toString()
        val isUser = quiz?.userAnswer?.name == letter.toString()
        val mark = when {
            isAnswer -> AnswerMark.Correct
            isUser -> AnswerMark.WrongChoice
            else -> AnswerMark.None
        }
        QuizOptionUi(letter = letter, text = option, mark = mark, chosen = isUser)
    }
}

/** Maps [result] into defensive display strings without reading network or storage. */
fun quizFeedbackUi(result: Feedback): QuizFeedbackUi = QuizFeedbackUi(
    isCorrect = result.quiz.isCorrect == true,
    userChoice = result.quiz.userAnswer?.name ?: "—",
    correctAnswer = result.quiz.answer.name,
    bodyText = result.text.ifBlank { result.quiz.explanation },
    showLoading = result.loading,
)
