package com.aistudyloop.data.remote

import com.aistudyloop.domain.StudyTutor
import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.GenerationStage
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.StudyPlan
import com.aistudyloop.domain.model.StudyPlanRequest
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader

/** [StudyTutor] backed by the StudyLoop backend, which talks to the AI provider. */
class RemoteStudyTutor(
    private val api: StudyApi,
    private val gson: Gson = Gson(),
) : StudyTutor {
    override suspend fun createPlan(request: StudyPlanRequest): StudyPlan = createPlan(request) {}

    override suspend fun createPlan(
        request: StudyPlanRequest,
        onProgress: (GenerationProgress) -> Unit,
    ): StudyPlan = withContext(Dispatchers.IO) {
        val body = api.generateStream(
            GenerateRequest(
                goal = request.goal,
                material = request.combinedMaterial,
                timeframe = "${request.durationDays} days",
                pdfBase64 = request.pdfBase64,
                level = request.level,
                minutesPerDay = request.minutesPerDay,
            )
        )
        body.use { readPlanStream(it.charStream().buffered(), request.durationDays, onProgress) }
    }

    internal fun readPlanStream(
        reader: BufferedReader,
        totalDays: Int,
        onProgress: (GenerationProgress) -> Unit,
    ): StudyPlan {
        var progress = GenerationProgress(GenerationStage.Connecting, totalDays = totalDays)
        onProgress(progress)
        var finalPlan: StudyPlan? = null
        reader.forEachLine { raw ->
            val line = raw.trim()
            if (line.isEmpty()) return@forEachLine
            val obj = JsonParser.parseString(line).asJsonObject
            when (obj.get("type")?.asString) {
                "stage" -> {
                    val stage = when (obj.get("stage")?.asString) {
                        "outline" -> GenerationStage.Outline
                        "finalizing" -> GenerationStage.Finalizing
                        else -> GenerationStage.WritingDays
                    }
                    progress = progress.copy(
                        stage = stage,
                        completedDays = obj.get("completedDays")?.asInt ?: progress.completedDays,
                    )
                    onProgress(progress)
                }
                "outline" -> {
                    val topics = obj.getAsJsonArray("topics")?.map { it.asString }.orEmpty()
                    progress = progress.copy(stage = GenerationStage.WritingDays, topics = topics)
                    onProgress(progress)
                }
                "chunk" -> {
                    val fromDay = obj.get("fromDay")?.asInt ?: 0
                    val toDay = obj.get("toDay")?.asInt ?: -1
                    val newlyDone = if (fromDay in 1..toDay) (fromDay..toDay).toSet() else emptySet()
                    val doneSet = progress.doneDayNumbers + newlyDone
                    progress = progress.copy(
                        stage = GenerationStage.WritingDays,
                        completedDays = obj.get("completedDays")?.asInt ?: doneSet.size,
                        doneDayNumbers = doneSet,
                    )
                    onProgress(progress)
                }
                "result" -> {
                    val response = gson.fromJson(obj, GenerateResponse::class.java)
                    finalPlan = StudyPlan(
                        days = response.plan.map { StudyPlan.PlannedDay(it.day, it.topic, it.tasks) },
                        quizzes = response.quizzes.map { it.toPlannedQuiz() },
                    )
                }
                "error" -> throw IllegalStateException(obj.get("error")?.asString ?: "Generation failed")
            }
        }
        return requireNotNull(finalPlan) { "Stream ended without a study plan" }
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
