package com.aistudyloop.data.remote

import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.GenerationStage
import okhttp3.ResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.StringReader

class GenerationStreamTest {
    private val unusedApi = object : StudyApi {
        override suspend fun generate(request: GenerateRequest): GenerateResponse = error("unused")
        override suspend fun generateStream(request: GenerateRequest): ResponseBody = error("unused")
        override suspend fun explain(request: ExplainRequest): ExplainResponse = error("unused")
    }

    @Test
    fun parsesStreamEventsAndReturnsFinalPlan() {
        val ndjson = listOf(
            """{"type":"stage","stage":"outline","totalDays":2,"completedDays":0}""",
            """{"type":"outline","totalDays":2,"topics":["Biến","Vòng lặp"]}""",
            """{"type":"chunk","fromDay":1,"toDay":2,"completedDays":2,"totalDays":2}""",
            """{"type":"stage","stage":"finalizing","totalDays":2,"completedDays":2}""",
            """{"type":"result","plan":[{"day":1,"topic":"Biến","tasks":["T1"]},{"day":2,"topic":"Vòng lặp","tasks":["T2"]}],"quizzes":[{"day":1,"question":"Q1","options":["A. 1","B. 2","C. 3","D. 4"],"answer":"A","explanation":"E1"},{"day":2,"question":"Q2","options":["A. 1","B. 2","C. 3","D. 4"],"answer":"B","explanation":"E2"}]}""",
        ).joinToString("\n")

        val events = mutableListOf<GenerationProgress>()
        val plan = RemoteStudyTutor(unusedApi).readPlanStream(StringReader(ndjson).buffered(), 2) { events += it }

        assertEquals(2, plan.days.size)
        assertEquals(2, plan.quizzes.size)
        assertEquals(GenerationStage.Connecting, events.first().stage)
        assertEquals(GenerationStage.Finalizing, events.last().stage)
        assertEquals(listOf("Biến", "Vòng lặp"), events.last().topics)
        assertEquals(setOf(1, 2), events.last().doneDayNumbers)
    }

    @Test
    fun updatesTotalDaysWhenAutoDurationOutlineArrives() {
        val ndjson = listOf(
            """{"type":"stage","stage":"outline","totalDays":0,"completedDays":0}""",
            """{"type":"outline","totalDays":2,"topics":["Biến","Vòng lặp"]}""",
            """{"type":"chunk","fromDay":1,"toDay":2,"completedDays":2,"totalDays":2}""",
            """{"type":"result","plan":[{"day":1,"topic":"Biến","tasks":["T1"]},{"day":2,"topic":"Vòng lặp","tasks":["T2"]}],"quizzes":[{"day":1,"question":"Q1","options":["A. 1","B. 2","C. 3","D. 4"],"answer":"A","explanation":"E1"},{"day":2,"question":"Q2","options":["A. 1","B. 2","C. 3","D. 4"],"answer":"B","explanation":"E2"}]}""",
        ).joinToString("\n")

        val events = mutableListOf<GenerationProgress>()
        val plan = RemoteStudyTutor(unusedApi).readPlanStream(StringReader(ndjson).buffered(), null) { events += it }

        assertEquals(2, plan.days.size)
        assertEquals(0, events[0].totalDays)
        assertEquals(0, events[1].totalDays)
        assertEquals(2, events[2].totalDays)
        assertEquals(2, events.last().totalDays)
    }

    @Test(expected = IllegalStateException::class)
    fun throwsOnStreamErrorEvent() {
        val ndjson = """{"type":"error","error":"AI unavailable"}"""
        RemoteStudyTutor(unusedApi).readPlanStream(StringReader(ndjson).buffered(), 2) {}
    }
}
