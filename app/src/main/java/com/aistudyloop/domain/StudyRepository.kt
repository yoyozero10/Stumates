package com.aistudyloop.domain

import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.StudyPlan
import com.aistudyloop.domain.model.StudyProgress
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/** Local, offline-first storage of the learner's progress. Every write is atomic. */
interface StudyRepository {
    fun observeProgress(): Flow<StudyProgress>
    suspend fun progress(): StudyProgress

    /** Replaces the current goal, roadmap and quizzes in one transaction. */
    suspend fun replacePlan(goal: Goal, plan: StudyPlan)

    /** Applies [StudyProgress.answer] and saves the result; returns the stored quiz. */
    suspend fun answerQuiz(quizId: Int, label: AnswerLabel, today: LocalDate): Quiz

    /** Applies [StudyProgress.completeDay] and saves the day and streak. */
    suspend fun completeDay(dayNumber: Int, today: LocalDate)
}
