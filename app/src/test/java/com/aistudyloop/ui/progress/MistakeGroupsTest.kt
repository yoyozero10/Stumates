package com.aistudyloop.ui.progress

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.DayMistakes
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.RoadmapDay
import org.junit.Assert.assertEquals
import org.junit.Test

class MistakeGroupsTest {
    private fun sampleQuiz(id: Int, day: Int, answer: AnswerLabel, userAnswer: AnswerLabel? = null) = Quiz(
        id = id,
        dayNumber = day,
        question = "Question $id",
        options = listOf("A. Alpha", "B. Beta", "C. Gamma", "D. Delta"),
        answer = answer,
        explanation = "Explain $id",
        userAnswer = userAnswer,
    )

    @Test fun filterMistakeGroupsSupportsAllAndSingleDay() {
        val g1 = DayMistakes(RoadmapDay(1, "T1", "S1", true), listOf(sampleQuiz(1, 1, AnswerLabel.A, AnswerLabel.B)))
        val g3 = DayMistakes(RoadmapDay(3, "T3", "S3", false), listOf(sampleQuiz(2, 3, AnswerLabel.C, AnswerLabel.D)))
        val groups = listOf(g1, g3)

        assertEquals(listOf(1, 3), filterMistakeGroups(groups, null).map { it.day.dayNumber })
        assertEquals(listOf(3), filterMistakeGroups(groups, 3).map { it.day.dayNumber })
        assertEquals(emptyList<Int>(), filterMistakeGroups(groups, 2).map { it.day.dayNumber })
    }
}
