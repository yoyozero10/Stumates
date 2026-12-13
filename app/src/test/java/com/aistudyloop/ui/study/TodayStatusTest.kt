package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.StudyProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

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
        assertEquals(LocalDate.of(2026, 12, 2), status.nextOpensOn)
    }

    @Test fun afterCompletingTodayIsDoneForToday() {
        val status = todayStatus(plan(3, done = 1, lastActive = START), START, false) as TodayStatus.DoneForToday
        assertEquals(1, status.doneDay?.dayNumber)
        assertEquals(2, status.next.dayNumber)
        assertEquals(LocalDate.of(2026, 12, 2), status.opensOn)
    }

    @Test fun everythingCompletedIsFinished() =
        assertEquals(TodayStatus.Finished, todayStatus(plan(2, done = 2), START, false))

    @Test fun studyNextOpensOnIsNullWhenNextDateAlreadyPassed() =
        assertNull(study(todayStatus(plan(3), START.plusDays(5), false)).nextOpensOn)
}
