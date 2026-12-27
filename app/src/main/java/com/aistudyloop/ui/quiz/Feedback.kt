package com.aistudyloop.ui.quiz

import com.aistudyloop.domain.model.Quiz

/** Result of answering [quiz]: points or explanation [text]; [loading] while the AI explanation is fetched. */
data class Feedback(val quiz: Quiz, val text: String, val loading: Boolean = false)
