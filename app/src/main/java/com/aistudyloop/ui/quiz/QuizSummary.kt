package com.aistudyloop.ui.quiz

import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.mistakes
import com.aistudyloop.domain.model.stats
import kotlin.math.roundToInt

/** Pure summary of a single day's quiz session for the progress bar and end-of-day review card. */
data class QuizSummary(
    val total: Int,
    val answered: Int,
    val correct: Int,
    val pointsEarned: Int,
    val accuracyPercent: Int,
    val mistakes: List<Quiz>,
    /** Correct answers in a row, ending with the latest answered quiz. */
    val combo: Int,
) {
    /** Fraction of questions answered in [0f, 1f], safe when [total] is zero. */
    val progress: Float get() = if (total == 0) 0f else answered.toFloat() / total
}

/** Summarizes [quizzes] without mutating state or touching storage. */
fun quizSummary(quizzes: List<Quiz>): QuizSummary {
    val stats = quizzes.stats()
    return QuizSummary(
        total = stats.total,
        answered = stats.answered,
        correct = stats.correct,
        pointsEarned = stats.score,
        accuracyPercent = if (stats.total == 0) 0 else (stats.correct * 100.0 / stats.total).roundToInt(),
        mistakes = quizzes.mistakes(),
        combo = quizzes.filter { it.isAnswered }.takeLastWhile { it.isCorrect == true }.size,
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
