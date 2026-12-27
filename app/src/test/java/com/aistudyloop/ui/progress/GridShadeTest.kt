package com.aistudyloop.ui.progress

import com.aistudyloop.domain.model.QuizStats
import org.junit.Assert.assertEquals
import org.junit.Test

class GridShadeTest {
    @Test fun levelsFollowCorrectShareOfAllQuestions() {
        assertEquals(0, shadeLevel(QuizStats(3, 0, 3)))
        assertEquals(1, shadeLevel(QuizStats(3, 1, 3)))
        assertEquals(2, shadeLevel(QuizStats(3, 2, 3)))
        assertEquals(3, shadeLevel(QuizStats(3, 3, 3)))
        assertEquals(0, shadeLevel(QuizStats(0, 0, 0)))
    }
}
