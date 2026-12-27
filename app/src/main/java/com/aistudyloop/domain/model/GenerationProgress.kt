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
)
