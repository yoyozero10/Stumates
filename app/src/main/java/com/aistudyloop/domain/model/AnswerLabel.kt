package com.aistudyloop.domain.model

/** One of the four quiz choices. Options are always listed in this order. */
enum class AnswerLabel {
    A, B, C, D;

    companion object {
        fun fromLetter(letter: String): AnswerLabel? = entries.firstOrNull { it.name == letter }
    }
}
