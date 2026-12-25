package com.aistudyloop.domain.model

/** Milestones emitted while the backend generates a study roadmap. */
enum class GenerationStage { Connecting, Outline, WritingDays, Finalizing }

/** Live state of an in-flight roadmap generation request, rendered while the learner waits. */
data class GenerationProgress(
    val stage: GenerationStage = GenerationStage.Connecting,
    val totalDays: Int = 0,
    val completedDays: Int = 0,
    val topics: List<String> = emptyList(),
    val doneDayNumbers: Set<Int> = emptySet(),
) {
    val fraction: Float
        get() = when (stage) {
            GenerationStage.Connecting -> 0.04f
            GenerationStage.Outline -> 0.14f
            GenerationStage.WritingDays ->
                if (totalDays <= 0) 0.30f
                else 0.18f + 0.77f * (completedDays.toFloat() / totalDays).coerceIn(0f, 1f)
            GenerationStage.Finalizing -> 0.98f
        }
}
