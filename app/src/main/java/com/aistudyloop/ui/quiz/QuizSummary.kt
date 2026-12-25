package com.aistudyloop.ui.quiz

import com.aistudyloop.domain.model.POINTS_PER_CORRECT_ANSWER
import com.aistudyloop.domain.model.Quiz
import kotlin.math.roundToInt

/** Pure summary of a single day's quiz session for the progress bar and end-of-day review card. */
data class QuizSummary(
    val total: Int,
    val answered: Int,
    val correct: Int,
    val pointsEarned: Int,
    val accuracyPercent: Int,
    val mistakes: List<Quiz>,
) {
    /** Fraction of questions answered in [0f, 1f], safe when [total] is zero. */
    val progress: Float get() = if (total == 0) 0f else answered.toFloat() / total
}

/** Summarizes [quizzes] without mutating state or touching storage. */
fun quizSummary(quizzes: List<Quiz>): QuizSummary {
    val total = quizzes.size
    val answered = quizzes.count { it.isAnswered }
    val correct = quizzes.count { it.isCorrect == true }
    val accuracy = if (total == 0) 0 else ((correct * 100.0) / total).roundToInt()
    return QuizSummary(
        total = total,
        answered = answered,
        correct = correct,
        pointsEarned = correct * POINTS_PER_CORRECT_ANSWER,
        accuracyPercent = accuracy,
        mistakes = quizzes.filter { it.isCorrect == false },
    )
}

/** Keeps pending [feedback] on screen until dismissed; otherwise picks the first unanswered quiz. */
fun activeQuiz(quizzes: List<Quiz>, feedback: Feedback?): Quiz? =
    feedback?.quiz ?: quizzes.firstOrNull { !it.isAnswered }

/** Formats the header position by quiz id so pending feedback never flickers to "Câu 0 / N". */
fun quizHeaderPosition(dayNumber: Int, quizzes: List<Quiz>, current: Quiz?): String {
    if (current == null) return "Ngày $dayNumber · Quiz"
    val index = quizzes.indexOfFirst { it.id == current.id }
    return if (index >= 0) "Câu ${index + 1} / ${quizzes.size}" else "Ngày $dayNumber · Quiz"
}
