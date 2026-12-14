package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.DayStats
import org.junit.Assert.assertEquals
import org.junit.Test

class GridShadeTest {
    @Test fun levelsFollowCorrectShareOfAllQuestions() {
        assertEquals(0, shadeLevel(DayStats(3, 0, 3)))
        assertEquals(1, shadeLevel(DayStats(3, 1, 3)))
        assertEquals(2, shadeLevel(DayStats(3, 2, 3)))
        assertEquals(3, shadeLevel(DayStats(3, 3, 3)))
        assertEquals(0, shadeLevel(DayStats(0, 0, 0)))
    }
}
