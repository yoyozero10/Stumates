package com.aistudyloop.data.remote

// JSON bodies of the backend API. Field names are the wire format: keep them in sync with the backend.

data class GenerateRequest(
    val goal: String,
    val material: String,
    val timeframe: String?,
    val pdfBase64: String?,
    val level: String,
    val minutesPerDay: Int,
)

data class GenerateResponse(val plan: List<PlanDto>, val quizzes: List<QuizDto>)
data class PlanDto(val day: Int, val topic: String, val tasks: List<String>)
data class QuizDto(val day: Int, val question: String, val options: List<String>, val answer: String, val explanation: String)

data class ExplainRequest(val question: String, val userAnswer: String, val correctAnswer: String, val context: String)
data class ExplainResponse(val explanation: String)
