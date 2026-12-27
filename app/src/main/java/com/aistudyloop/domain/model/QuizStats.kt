package com.aistudyloop.domain.model

const val POINTS_PER_CORRECT_ANSWER = 10

/** Results of a group of quizzes: [answered] and [correct] out of [total] questions. */
data class QuizStats(val answered: Int, val correct: Int, val total: Int) {
    val mistakes: Int get() = answered - correct
    val score: Int get() = correct * POINTS_PER_CORRECT_ANSWER

    /** Share of answered quizzes that are correct; null until something has been answered. */
    val accuracy: Double? get() = if (answered == 0) null else correct.toDouble() / answered
}

/** The one place quiz results are counted, for a day or for the whole plan. */
fun List<Quiz>.stats(): QuizStats = QuizStats(count { it.isAnswered }, count { it.isCorrect == true }, size)

/** Wrongly answered quizzes, in their original order. */
fun List<Quiz>.mistakes(): List<Quiz> = filter { it.isCorrect == false }
