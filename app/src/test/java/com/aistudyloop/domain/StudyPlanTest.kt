package com.aistudyloop.domain

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.StudyAttachment
import com.aistudyloop.domain.model.StudyPlan
import com.aistudyloop.domain.model.StudyPlanRequest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class StudyPlanTest {
    private val quiz = StudyPlan.PlannedQuiz(1, "Q", listOf("A. GET", "B. POST", "C. PUT", "D. PATCH"), AnswerLabel.A, "why")
    private val plan = StudyPlan(listOf(StudyPlan.PlannedDay(1, "HTTP", listOf("Read"))), listOf(quiz))

    @Test fun validPlanPasses() {
        plan.validate(1)
        plan.validate(null)
    }

    @Test fun rejectsIncompleteOrMalformedPlans() {
        val invalid = listOf(
            plan to 2, // missing day 2
            plan.copy(days = listOf(StudyPlan.PlannedDay(1, "HTTP", emptyList()))) to 1,
            plan.copy(quizzes = emptyList()) to 1,
            plan.copy(quizzes = listOf(quiz.copy(options = listOf("A. GET", "B. GET", "C. PUT", "D. PATCH")))) to 1,
            plan.copy(quizzes = listOf(quiz.copy(options = listOf("A. GET", "B. POST", "C. PUT", "X. PATCH")))) to 1,
            plan.copy(quizzes = listOf(quiz.copy(explanation = " "))) to 1,
        )
        for ((candidate, days) in invalid) {
            assertThrows(IllegalArgumentException::class.java) { candidate.validate(days) }
        }
    }

    @Test fun requestMergesTypedAndFileMaterialWithinLimits() {
        val request = StudyPlanRequest("HTTP", "Mới", 3, 25, "typed", StudyAttachment.Text("file"))
        assertEquals("typed\nfile", request.combinedMaterial)
        assertEquals(null, request.pdfBase64)
        assertThrows(IllegalArgumentException::class.java) { StudyPlanRequest("HTTP", "Mới", 91, 25) }
        assertThrows(IllegalArgumentException::class.java) {
            StudyPlanRequest("HTTP", "Mới", 3, 25, "x".repeat(60_000), StudyAttachment.Text("y".repeat(60_000)))
        }
    }
}
