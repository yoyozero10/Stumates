package com.aistudyloop.data.local

import androidx.room.withTransaction
import com.aistudyloop.domain.StudyRepository
import com.aistudyloop.domain.model.AnswerLabel
import com.aistudyloop.domain.model.Goal
import com.aistudyloop.domain.model.Quiz
import com.aistudyloop.domain.model.StudyPlan
import com.aistudyloop.domain.model.StudyProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.ZoneId

/** Room-backed [StudyRepository]: loads the aggregate, lets the domain decide, then saves in one transaction. */
class RoomStudyRepository(
    private val db: StudyDatabase,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) : StudyRepository {
    private val dao = db.studyDao()

    override fun observeProgress(): Flow<StudyProgress> =
        combine(dao.observeGoal(), dao.observeDays(), dao.observeQuizzes(), ::toProgress)

    override suspend fun progress(): StudyProgress = toProgress(dao.goal(), dao.days(), dao.quizzes())

    override suspend fun replacePlan(goal: Goal, plan: StudyPlan) = db.withTransaction {
        dao.clearQuizzes()
        dao.clearDays()
        dao.clearGoals()
        dao.insertGoal(goal.toEntity(zone()))
        dao.insertDays(plan.days.map { it.toEntity() })
        dao.insertQuizzes(plan.quizzes.map { it.toEntity() })
    }

    override suspend fun answerQuiz(quizId: Int, label: AnswerLabel, today: LocalDate): Quiz = db.withTransaction {
        val answered = progress().answer(quizId, label, today)
        val saved = requireNotNull(answered.userAnswer)
        dao.answer(quizId, saved.name, answered.isCorrect == true)
        requireNotNull(dao.quiz(quizId)).toDomain()
    }

    override suspend fun completeDay(dayNumber: Int, today: LocalDate) = db.withTransaction {
        val goal = progress().completeDay(dayNumber, today) ?: return@withTransaction
        if (dao.complete(dayNumber) == 1) {
            dao.updateStreak(goal.streak, requireNotNull(goal.lastActiveDate).toEpochMillis(zone()))
        }
    }

    private fun toProgress(goal: GoalEntity?, days: List<RoadmapDayEntity>, quizzes: List<QuizEntity>) = StudyProgress(
        goal = goal?.toDomain(zone()),
        days = days.map { it.toDomain() },
        quizzes = quizzes.map { it.toDomain() },
    )
}
