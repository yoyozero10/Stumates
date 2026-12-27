package com.aistudyloop.application

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyPlan
import com.aistudyloop.domain.model.StudyPlanRequest
import com.aistudyloop.domain.model.StudyProgress
import com.aistudyloop.domain.model.StudyAttachment
import com.aistudyloop.domain.StudyRepository
import com.aistudyloop.domain.StudyTutor
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class StudyLoopServiceTest {
    private val dayOne = LocalDate.of(2026, 12, 10)
    private fun clockOn(date: LocalDate): Clock =
        Clock.fixed(date.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC)

    private val reminders = FakeReminderScheduler()
    private fun service(repository: StudyRepository, tutor: StudyTutor, clock: Clock) =
        StudyLoopService(repository, tutor, FakeAttachmentReader(), reminders, clock)

    private fun request(goal: String = "Kotlin", days: Int? = 2) =
        StudyPlanRequest(goal = goal, level = "Mới bắt đầu", durationDays = days, minutesPerDay = 25)

    @Test fun createPlanValidatesAndReplacesStoredProgress() = runBlocking {
        val repo = FakeStudyRepository()
        val service = service(repo, FakeStudyTutor(), clockOn(dayOne))

        service.createPlan(request("Compose", days = 3))

        val saved = repo.progress()
        assertEquals(1, repo.replaceCount)
        assertEquals("Compose", saved.goal?.aim)
        assertEquals(dayOne, saved.goal?.startDate)
        assertEquals(3, saved.days.size)
        assertEquals(3, saved.quizzes.size)
        assertEquals(1, reminders.scheduleCount)
    }

    @Test fun createPlanSupportsAutoDaysAndSavesAiChosenDuration() = runBlocking {
        val repo = FakeStudyRepository()
        val tutor = FakeStudyTutor(planProvider = { validPlan(7) })
        val service = service(repo, tutor, clockOn(dayOne))

        service.createPlan(request("Python", days = null))

        val saved = repo.progress()
        assertEquals(7, saved.goal?.durationDays)
        assertEquals(7, saved.days.size)
    }

    @Test fun createPlanKeepsExistingProgressWhenTutorReturnsInvalidPlan() = runBlocking {
        val existing = StudyProgress(
            goal = Goal("Old goal", 1, dayOne),
            days = listOf(RoadmapDay(1, "Old topic", "Old task")),
            quizzes = listOf(Quiz(1, 1, "Q?", listOf("A. a", "B. b", "C. c", "D. d"), AnswerLabel.A, "exp")),
        )
        val repo = FakeStudyRepository(existing)
        val brokenTutor = FakeStudyTutor(planProvider = { StudyPlan(emptyList(), emptyList()) })
        val service = service(repo, brokenTutor, clockOn(dayOne))

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { service.createPlan(request("New goal", days = 2)) }
        }
        assertEquals(0, repo.replaceCount)
        assertEquals("Old goal", repo.progress().goal?.aim)
        assertEquals(0, reminders.scheduleCount)
    }

    @Test fun attachmentsAndRemindersGoThroughTheirPorts() = runBlocking {
        val service = service(FakeStudyRepository(), FakeStudyTutor(), clockOn(dayOne))
        assertEquals(StudyAttachment.Text("content of content://notes"), service.readAttachment("content://notes"))
        service.enableReminders()
        assertEquals(1, reminders.scheduleCount)
    }

    @Test fun answerAndCompleteDayAdvanceProgressAndUpdateStreak() = runBlocking {
        val repo = FakeStudyRepository()
        val service = service(repo, FakeStudyTutor(), clockOn(dayOne))
        service.createPlan(request("Kotlin", days = 2))

        val firstAnswer = service.answer(quizId = 1, label = AnswerLabel.A)
        assertEquals(AnswerLabel.A, firstAnswer.userAnswer)
        // One-shot answer: second submission does not overwrite.
        val repeated = service.answer(quizId = 1, label = AnswerLabel.B)
        assertEquals(AnswerLabel.A, repeated.userAnswer)

        service.completeDay(1)
        val after = repo.progress()
        assertEquals(1, after.completedDays)
        assertEquals(1, after.goal?.streak)
        assertEquals(dayOne, after.goal?.lastActiveDate)
    }

    @Test fun explainMistakeRejectsBlankResponseAndReturnsValidText() = runBlocking {
        val quiz = Quiz(1, 1, "Q?", listOf("A. a", "B. b", "C. c", "D. d"), AnswerLabel.A, "stored", AnswerLabel.B)
        val blankTutor = FakeStudyTutor(explanationProvider = { _, _ -> "   " })
        val blankService = service(FakeStudyRepository(), blankTutor, clockOn(dayOne))
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { blankService.explainMistake(quiz, "Summary") }
        }

        val okTutor = FakeStudyTutor(explanationProvider = { _, _ -> "Detailed AI explanation." })
        val okService = service(FakeStudyRepository(), okTutor, clockOn(dayOne))
        assertEquals("Detailed AI explanation.", okService.explainMistake(quiz, "Summary"))
    }

    @Test fun dayToRemindMatchesScheduleAndCompletionRules() = runBlocking {
        val repo = FakeStudyRepository()
        val day1Service = service(repo, FakeStudyTutor(), clockOn(dayOne))
        assertNull(day1Service.dayToRemind())

        day1Service.createPlan(request("Kotlin", days = 2))
        assertEquals(1, day1Service.dayToRemind()?.dayNumber)

        day1Service.answer(1, AnswerLabel.A)
        day1Service.completeDay(1)
        // Already studied today -> no reminder today.
        assertNull(day1Service.dayToRemind())

        // Next calendar day -> Day 2 is unlocked and not studied yet.
        val day2Service = service(repo, FakeStudyTutor(), clockOn(dayOne.plusDays(1)))
        assertEquals(2, day2Service.dayToRemind()?.dayNumber)

        // Finish Day 2 -> plan finished, no more reminders.
        day2Service.answer(2, AnswerLabel.A)
        day2Service.completeDay(2)
        assertNull(day2Service.dayToRemind())
        val day3Service = service(repo, FakeStudyTutor(), Clock.fixed(Instant.parse("2026-12-12T10:00:00Z"), ZoneOffset.UTC))
        assertNull(day3Service.dayToRemind())
    }
}
