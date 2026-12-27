package com.aistudyloop.domain

import com.aistudyloop.domain.model.GenerationProgress
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.StudyPlan
import com.aistudyloop.domain.model.StudyPlanRequest

/** The AI tutor behind the backend: writes roadmaps and explains mistakes. */
interface StudyTutor {
    /** Writes a roadmap, reporting each milestone to [onProgress]. */
    suspend fun createPlan(request: StudyPlanRequest, onProgress: (GenerationProgress) -> Unit): StudyPlan
    suspend fun explainMistake(quiz: Quiz, lessonSummary: String): String
}
