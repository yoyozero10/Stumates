package com.aistudyloop.domain.model

/** A freshly generated roadmap, not yet saved. [validate] guards it before it replaces the old one. */
data class StudyPlan(val days: List<PlannedDay>, val quizzes: List<PlannedQuiz>) {
    data class PlannedDay(val dayNumber: Int, val topic: String, val tasks: List<String>)

    data class PlannedQuiz(
        val dayNumber: Int,
        val question: String,
        val options: List<String>,
        val answer: AnswerLabel,
        val explanation: String,
    )

    /** Requires [durationDays] (or 1..90 when null) numbered days, each with tasks and at least one well-formed quiz. */
    fun validate(durationDays: Int? = null) {
        val expected = durationDays ?: days.size
        require(expected in StudyPlanRequest.DURATION_DAYS) { "Plan days must be in ${StudyPlanRequest.DURATION_DAYS}" }
        require(days.map { it.dayNumber } == (1..expected).toList()) { "Plan days must be numbered 1..$expected" }
        require(days.all { it.topic.isNotBlank() && it.tasks.isNotEmpty() && it.tasks.all(String::isNotBlank) }) { "Empty day" }
        require(quizzes.size in expected..expected * MAX_QUIZZES_PER_DAY) { "Unexpected quiz count" }
        require((1..expected).all { day -> quizzes.any { it.dayNumber == day } }) { "Every day needs a quiz" }
        require(quizzes.all { it.isWellFormed(expected) }) { "Malformed quiz" }
    }

    private fun PlannedQuiz.isWellFormed(durationDays: Int): Boolean {
        val labels = AnswerLabel.entries
        return dayNumber in 1..durationDays && question.isNotBlank() && explanation.isNotBlank() &&
            options.size == labels.size &&
            options.withIndex().all { (i, text) -> text.startsWith("${labels[i]}. ") && text.drop(3).isNotBlank() } &&
            options.map { it.drop(3).trim().lowercase() }.distinct().size == labels.size
    }

    companion object {
        const val MAX_QUIZZES_PER_DAY = 10
    }
}
