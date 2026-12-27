package com.aistudyloop.ui.today

import com.aistudyloop.ui.START
import com.aistudyloop.ui.plan
import com.aistudyloop.ui.answer
import com.aistudyloop.domain.model.StudyProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayStatusTest {
    private fun study(status: TodayStatus?) = status as TodayStatus.Study

    @Test fun noGoalIsNull() = assertNull(todayStatus(StudyProgress(), START, false))

    @Test fun freshDayStartsQuiz() =
        assertEquals(TodayAction.StartQuiz, study(todayStatus(plan(3), START, false)).action)

    @Test fun partlyAnsweredContinues() =
        assertEquals(TodayAction.ContinueQuiz, study(todayStatus(plan(3).answer(11), START, false)).action)

    @Test fun pendingFeedbackKeepsContinue() =
        assertEquals(TodayAction.ContinueQuiz, study(todayStatus(plan(3).answer(11, 12), START, true)).action)

    @Test fun allAnsweredCompletes() {
        val status = study(todayStatus(plan(3).answer(11, 12), START, false))
        assertEquals(TodayAction.CompleteDay, status.action)
        assertEquals(2, status.stats.answered)
        assertEquals(2, status.next?.dayNumber)
    }

    @Test fun afterCompletingTodayTheNextLessonCanStart() {
        val status = study(todayStatus(plan(3, done = 1, lastActive = START), START, false))
        assertEquals(2, status.day.dayNumber)
        assertEquals(TodayAction.StartQuiz, status.action)
        assertTrue(status.studiedToday)
    }

    @Test fun everythingCompletedIsFinished() =
        assertEquals(TodayStatus.Finished, todayStatus(plan(2, done = 2), START, false))

    @Test fun beforePlanStartShowsTheStartDate() =
        assertEquals(START, (todayStatus(plan(3), START.minusDays(1), false) as TodayStatus.BeforeStart).opensOn)
}
