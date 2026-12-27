package com.aistudyloop.ui.common

import com.aistudyloop.ui.START
import com.aistudyloop.ui.plan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DayNodesTest {
    @Test fun nodesFollowProgress() {
        val nodes = dayNodes(plan(3, done = 1), START.plusDays(1))
        assertEquals(listOf(DayNode.Done::class, DayNode.Current::class, DayNode.Upcoming::class), nodes.map { it::class })
        assertEquals(2, (nodes[0] as DayNode.Done).stats.correct)
        assertNull((nodes[1] as DayNode.Current).opensOn)
    }

    @Test fun nextLessonIsCurrentTheSameDate() =
        assertNull((dayNodes(plan(3, done = 1, lastActive = START), START)[1] as DayNode.Current).opensOn)

    @Test fun currentLessonWaitsIfTheClockIsBeforePlanStart() =
        assertEquals(START, (dayNodes(plan(3), START.minusDays(1))[0] as DayNode.Current).opensOn)

    @Test fun noGoalHasNoNodes() = assertEquals(emptyList<DayNode>(), dayNodes(com.aistudyloop.domain.model.StudyProgress(), START))
}
