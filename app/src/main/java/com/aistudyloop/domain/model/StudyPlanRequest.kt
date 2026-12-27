package com.aistudyloop.domain.model

/** What the learner asks for when creating a roadmap. Null [durationDays] lets the AI choose within 1..90. */
data class StudyPlanRequest(
    val goal: String,
    val level: String,
    val durationDays: Int? = null,
    val minutesPerDay: Int,
    val material: String = "",
    val attachment: StudyAttachment? = null,
) {
    init {
        require(goal.isNotBlank() && goal.length <= MAX_GOAL_LENGTH) { "Invalid goal" }
        require(level.isNotBlank() && level.length <= MAX_LEVEL_LENGTH) { "Invalid level" }
        require(durationDays == null || durationDays in DURATION_DAYS) { "Invalid duration" }
        require(minutesPerDay in MINUTES_PER_DAY) { "Invalid minutes per day" }
        require(combinedMaterial.length <= MAX_MATERIAL_LENGTH) { "Material too long" }
    }

    /** Typed material and an imported text file, merged into one source text. */
    val combinedMaterial: String
        get() = listOf(material, (attachment as? StudyAttachment.Text)?.content.orEmpty())
            .filter { it.isNotBlank() }
            .joinToString("\n")

    val pdfBase64: String? get() = (attachment as? StudyAttachment.Pdf)?.base64

    companion object {
        const val MAX_GOAL_LENGTH = 500
        const val MAX_LEVEL_LENGTH = 100
        const val MAX_MATERIAL_LENGTH = 100_000
        const val DEFAULT_LEVEL = "Mới bắt đầu"
        val DURATION_DAYS = 1..90
        val MINUTES_PER_DAY = 1..240
    }
}
