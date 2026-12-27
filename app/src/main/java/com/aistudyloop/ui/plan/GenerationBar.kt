package com.aistudyloop.ui.plan

import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.GenerationStage

/** How full the progress bar is drawn: weights per stage chosen to feel steady, not a measured duration. */
val GenerationProgress.barFraction: Float
    get() = when (stage) {
        GenerationStage.Connecting -> 0.04f
        GenerationStage.Outline -> 0.14f
        GenerationStage.WritingDays ->
            if (totalDays <= 0) 0.30f
            else 0.18f + 0.77f * (completedDays.toFloat() / totalDays).coerceIn(0f, 1f)
        GenerationStage.Finalizing -> 0.98f
    }
