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
import com.aistudyloop.domain.model.StudyPlanRequest
import com.aistudyloop.domain.model.StudyProgress
import kotlinx.coroutines.flow.Flow
import java.time.Clock
import java.time.LocalDate

/** Use cases of the daily study loop. UI calls these; rules stay in the domain model. */
class StudyLoopService(
    private val repository: StudyRepository,
    private val tutor: StudyTutor,
    private val attachments: AttachmentReader,
    private val reminders: ReminderScheduler,
    private val clock: Clock = Clock.systemDefaultZone(),
) {
    fun observeProgress(): Flow<StudyProgress> = repository.observeProgress()

    fun today(): LocalDate = LocalDate.now(clock)

    suspend fun readAttachment(location: String): StudyAttachment = attachments.read(location)

    /**
     * Generates a roadmap and replaces the current one only after the new plan is validated,
     * then makes sure the daily reminder is scheduled.
     */
    suspend fun createPlan(request: StudyPlanRequest, onProgress: (GenerationProgress) -> Unit = {}) {
        val plan = tutor.createPlan(request, onProgress)
        plan.validate(request.durationDays)
        repository.replacePlan(Goal(aim = request.goal, durationDays = request.durationDays, startDate = today()), plan)
        reminders.schedule()
    }

    suspend fun answer(quizId: Int, label: AnswerLabel): Quiz = repository.answerQuiz(quizId, label, today())

    suspend fun completeDay(dayNumber: Int) = repository.completeDay(dayNumber, today())

    suspend fun explainMistake(quiz: Quiz, lessonSummary: String): String =
        tutor.explainMistake(quiz, lessonSummary).also { require(it.isNotBlank()) { "Empty explanation" } }

    fun enableReminders() = reminders.schedule()

    /** The day to remind about, or null when no reminder is due today. */
    suspend fun dayToRemind(): RoadmapDay? =
        repository.progress().takeIf { it.needsReminder(today()) }?.activeDay
}
