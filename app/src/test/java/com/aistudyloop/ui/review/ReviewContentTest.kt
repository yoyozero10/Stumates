package com.aistudyloop.ui.review

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.ui.answer
import com.aistudyloop.ui.plan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReviewContentTest {
    private val content = reviewContent(plan(3, done = 1).answer(21, label = AnswerLabel.B))

    @Test fun questionsDependOnTheMode() {
        assertEquals(listOf(11, 12, 21), content.questionsFor(ReviewMode.Cards).map { it.id })
        assertEquals(listOf(11, 12, 21), content.questionsFor(ReviewMode.Practice).map { it.id })
        assertEquals(listOf(21), content.questionsFor(ReviewMode.Mistakes).map { it.id })
    }

    @Test fun lessonsAreCompletedOrActive() {
        assertEquals(listOf(1, 2), content.lessons.map { it.dayNumber })
        assertEquals(1, content.recentLesson?.dayNumber)
        assertNull(reviewContent(plan(3)).recentLesson)
    }

    @Test fun searchIgnoresCaseAndOuterSpaces() {
        assertEquals(listOf(2), content.searchLessons("  topic 2 ").map { it.dayNumber })
        assertEquals(listOf(1, 2), content.searchLessons("TASK").map { it.dayNumber })
        assertEquals(listOf(1, 2), content.searchLessons(" ").map { it.dayNumber })
        assertEquals(emptyList<Int>(), content.searchLessons("Topic 3").map { it.dayNumber })
    }
}
