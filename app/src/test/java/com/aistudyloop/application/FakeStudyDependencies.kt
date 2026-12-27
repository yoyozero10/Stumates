package com.aistudyloop.application

import com.aistudyloop.application.port.AttachmentReader
import com.aistudyloop.application.port.ReminderScheduler
import com.aistudyloop.domain.StudyRepository
import com.aistudyloop.domain.StudyTutor
import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyAttachment
import com.aistudyloop.domain.model.StudyPlan
import com.aistudyloop.domain.model.StudyPlanRequest
import com.aistudyloop.domain.model.StudyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.LocalDate

/** In-memory [StudyRepository] applying the exact domain rules of [StudyProgress] for JVM unit tests. */
internal class FakeStudyRepository(initial: StudyProgress = StudyProgress()) : StudyRepository {
    private val state = MutableStateFlow(initial)
    var replaceCount: Int = 0
        private set

    override fun observeProgress(): Flow<StudyProgress> = state

    override suspend fun progress(): StudyProgress = state.value

    override suspend fun replacePlan(goal: Goal, plan: StudyPlan) {
        replaceCount++
        val days = plan.days.map { RoadmapDay(it.dayNumber, it.topic, it.tasks.joinToString("\n")) }
        val quizzes = plan.quizzes.mapIndexed { index, q ->
            Quiz(index + 1, q.dayNumber, q.question, q.options, q.answer, q.explanation)
        }
        state.value = StudyProgress(goal = goal, days = days, quizzes = quizzes)
    }

    override suspend fun answerQuiz(quizId: Int, label: AnswerLabel, today: LocalDate): Quiz {
        val updated = state.value.answer(quizId, label, today)
        state.value = state.value.copy(
            quizzes = state.value.quizzes.map { if (it.id == quizId) updated else it },
        )
        return updated
    }

    override suspend fun completeDay(dayNumber: Int, today: LocalDate) {
        val nextGoal = state.value.completeDay(dayNumber, today) ?: return
        state.value = state.value.copy(
            goal = nextGoal,
            days = state.value.days.map { if (it.dayNumber == dayNumber) it.copy(isCompleted = true) else it },
        )
    }
}

/** Programmable [StudyTutor] double for testing [StudyLoopService] without HTTP calls. */
internal class FakeStudyTutor(
    var planProvider: (StudyPlanRequest) -> StudyPlan = { validPlan(it.durationDays ?: 5) },
    var explanationProvider: (Quiz, String) -> String = { _, _ -> "AI explanation" },
) : StudyTutor {
    override suspend fun createPlan(request: StudyPlanRequest, onProgress: (GenerationProgress) -> Unit): StudyPlan = planProvider(request)

    override suspend fun explainMistake(quiz: Quiz, lessonSummary: String): String =
        explanationProvider(quiz, lessonSummary)
}

internal class FakeAttachmentReader : AttachmentReader {
    override suspend fun read(location: String): StudyAttachment = StudyAttachment.Text("content of $location")
}

internal class FakeReminderScheduler : ReminderScheduler {
    var scheduleCount: Int = 0
        private set

    override fun schedule() { scheduleCount++ }
}

internal fun validPlan(days: Int): StudyPlan = StudyPlan(
    days = (1..days).map { StudyPlan.PlannedDay(it, "Topic $it", listOf("Task $it")) },
    quizzes = (1..days).map {
        StudyPlan.PlannedQuiz(
            dayNumber = it,
            question = "Question $it?",
            options = listOf("A. One", "B. Two", "C. Three", "D. Four"),
            answer = AnswerLabel.A,
            explanation = "Because A is right for day $it.",
        )
    },
)
