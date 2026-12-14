package com.aistudyloop.ui.study

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GoalFormStateTest {
    @Test fun daysErrorOnlyWhenOutOfRange() {
        assertNull(GoalFormState(days = "").daysError)
        assertEquals("Từ 1 đến 90 ngày", GoalFormState(days = "0").daysError)
        assertEquals("Từ 1 đến 90 ngày", GoalFormState(days = "91").daysError)
        assertNull(GoalFormState(days = "30").daysError)
    }

    @Test fun minutesErrorOnlyWhenOutOfRange() {
        assertNull(GoalFormState(minutes = "").minutesError)
        assertEquals("Từ 1 đến 240 phút", GoalFormState(minutes = "0").minutesError)
        assertEquals("Từ 1 đến 240 phút", GoalFormState(minutes = "241").minutesError)
        assertNull(GoalFormState(minutes = "25").minutesError)
    }
}
