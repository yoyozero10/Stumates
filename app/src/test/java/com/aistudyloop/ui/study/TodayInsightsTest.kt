package com.aistudyloop.ui.study

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.RoadmapDay
import com.aistudyloop.domain.model.StudyProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayInsightsTest {
    @Test fun returnsNullWhenNoGoalOrFinished() {
        assertNull(todayInsight(StudyProgress(), START))
        assertNull(todayInsight(plan(days = 2, done = 2, lastActive = START.plusDays(1)), START.plusDays(1)))
    }

    @Test fun prioritizesCatchUpInsightWhenBehindSchedule() {
        val progress = plan(days = 5, done = 0)
        val insight = todayInsight(progress, START.plusDays(2))
        assertEquals("HỌC BÙ LINH HOẠT", insight?.label)
        assertEquals(InsightTone.Attention, insight?.tone)
        assertTrue(insight!!.detail.contains("Ngày 1"))
    }

    @Test fun celebratesStreakMilestonesWhenOnTrack() {
        val progress = StudyProgress(
            goal = Goal("Kotlin", 10, START, streak = 7, lastActiveDate = START.plusDays(6)),
            days = (1..10).map { RoadmapDay(it, "Day $it", "Task", isCompleted = it <= 7) },
            quizzes = emptyList(),
        )
        val insight = todayInsight(progress, START.plusDays(7))
        assertEquals("CỘT MỐC 7 NGÀY", insight?.label)
        assertEquals(InsightTone.Positive, insight?.tone)
    }

    @Test fun suggestsMistakeNotebookWhenWrongAnswersExist() {
        val progress = plan(days = 3, done = 0).answer(11, label = AnswerLabel.B)
        val insight = todayInsight(progress, START)
        assertEquals("GỢI Ý ÔN TẬP", insight?.label)
        assertEquals(InsightTone.Neutral, insight?.tone)
        assertTrue(insight!!.detail.contains("1 câu"))
    }

    @Test fun showsRemainingDaysPaceByDefault() {
        val progress = plan(days = 5, done = 0)
        val insight = todayInsight(progress, START)
        assertEquals("NHỊP ĐỘ HỌC", insight?.label)
        assertTrue(insight!!.detail.contains("5/5 ngày"))
    }
}
