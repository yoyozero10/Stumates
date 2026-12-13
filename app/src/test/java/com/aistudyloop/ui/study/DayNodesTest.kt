package com.aistudyloop.ui.study

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class DayNodesTest {
    @Test fun nodesFollowProgress() {
        val nodes = dayNodes(plan(3, done = 1), START.plusDays(1))
        assertEquals(listOf(DayNode.Done::class, DayNode.Current::class, DayNode.Upcoming::class), nodes.map { it::class })
        assertEquals(2, (nodes[0] as DayNode.Done).stats.correct)
        assertNull((nodes[1] as DayNode.Current).opensOn)
    }

    @Test fun currentDayLockedByDateShowsOpenDate() =
        assertEquals(LocalDate.of(2026, 12, 2), (dayNodes(plan(3, done = 1, lastActive = START), START)[1] as DayNode.Current).opensOn)

    @Test fun behindScheduleShowsAfterPreviousDay() =
        assertNull((dayNodes(plan(3), START.plusDays(10))[2] as DayNode.Upcoming).opensOn)

    @Test fun futureDayShowsOpenDate() =
        assertEquals(LocalDate.of(2026, 12, 2), (dayNodes(plan(3), START)[1] as DayNode.Upcoming).opensOn)

    @Test fun noGoalHasNoNodes() = assertEquals(emptyList<DayNode>(), dayNodes(com.aistudyloop.domain.model.StudyProgress(), START))
}
