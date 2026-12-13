package com.aistudyloop.domain.model

/** One day of the roadmap; [summary] holds the day's tasks, one per line. */
data class RoadmapDay(
    val dayNumber: Int,
    val topic: String,
    val summary: String,
    val isCompleted: Boolean = false,
) {
    /** The day's tasks: one per non-blank summary line, without list markers such as "- " or "1. ". */
    val tasks: List<String>
        get() = summary.lines().map { it.trim().replace(LIST_MARKER, "") }.filter { it.isNotBlank() }

    private companion object {
        val LIST_MARKER = Regex("""^(?:[-•*]|\d+[.)])\s*""")
    }
}
