package com.aistudyloop.data.remote

import com.aistudyloop.domain.StudyTutor
import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.StudyPlan
import com.aistudyloop.domain.model.StudyPlanRequest

/** [StudyTutor] backed by the StudyLoop backend, which talks to the AI provider. */
class RemoteStudyTutor(private val api: StudyApi) : StudyTutor {
    override suspend fun createPlan(request: StudyPlanRequest): StudyPlan {
        val response = api.generate(
            GenerateRequest(
                goal = request.goal,
                material = request.combinedMaterial,
                timeframe = "${request.durationDays} days",
                pdfBase64 = request.pdfBase64,
                level = request.level,
                minutesPerDay = request.minutesPerDay,
            )
        )
        return StudyPlan(
            days = response.plan.map { StudyPlan.PlannedDay(it.day, it.topic, it.tasks) },
            quizzes = response.quizzes.map { it.toPlannedQuiz() },
        )
    }

    override suspend fun explainMistake(quiz: Quiz, lessonSummary: String): String = api.explain(
        ExplainRequest(
            question = (listOf(quiz.question) + quiz.options).joinToString("\n"),
            userAnswer = requireNotNull(quiz.userAnswer) { "Quiz is not answered" }.name,
            correctAnswer = quiz.answer.name,
            context = lessonSummary.take(MAX_CONTEXT_LENGTH),
        )
    ).explanation

    private fun QuizDto.toPlannedQuiz() = StudyPlan.PlannedQuiz(
        dayNumber = day,
        question = question,
        options = options,
        answer = requireNotNull(AnswerLabel.fromLetter(answer)) { "Answer must be A–D" },
        explanation = explanation,
    )

    private companion object {
        /** Backend limit for each explain field. */
        const val MAX_CONTEXT_LENGTH = 20_000
    }
}
