package com.aistudyloop.domain.model

/** A stored multiple-choice question; [options] are prefixed "A. " to "D. ". */
data class Quiz(
    val id: Int,
    val dayNumber: Int,
    val question: String,
    val options: List<String>,
    val answer: AnswerLabel,
    val explanation: String,
    val userAnswer: AnswerLabel? = null,
) {
    val isAnswered: Boolean get() = userAnswer != null
    val isCorrect: Boolean? get() = userAnswer?.let { it == answer }
}
