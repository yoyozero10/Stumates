package com.aistudyloop.ui.plan

import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.GenerationStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GenerationBarTest {
    @Test fun barOnlyMovesForward() {
        val steps = listOf(
            GenerationProgress(GenerationStage.Connecting, 4),
            GenerationProgress(GenerationStage.Outline, 4),
            GenerationProgress(GenerationStage.WritingDays, 4, completedDays = 0),
            GenerationProgress(GenerationStage.WritingDays, 4, completedDays = 4),
            GenerationProgress(GenerationStage.Finalizing, 4),
        ).map { it.barFraction }
        assertEquals(steps.sorted(), steps)
        assertTrue(steps.all { it in 0f..1f })
    }

    @Test fun unknownTotalStillShowsProgress() =
        assertEquals(0.30f, GenerationProgress(GenerationStage.WritingDays).barFraction, 1e-6f)
}
