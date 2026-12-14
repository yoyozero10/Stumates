package com.aistudyloop.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyDao {
    @Query("SELECT * FROM goals WHERE id = 1") fun observeGoal(): Flow<GoalEntity?>
    @Query("SELECT * FROM roadmap_days ORDER BY dayNumber") fun observeDays(): Flow<List<RoadmapDayEntity>>
    @Query("SELECT * FROM daily_quizzes ORDER BY dayNumber, id") fun observeQuizzes(): Flow<List<QuizEntity>>

    @Query("SELECT * FROM goals WHERE id = 1") suspend fun goal(): GoalEntity?
    @Query("SELECT * FROM roadmap_days ORDER BY dayNumber") suspend fun days(): List<RoadmapDayEntity>
    @Query("SELECT * FROM daily_quizzes ORDER BY dayNumber, id") suspend fun quizzes(): List<QuizEntity>
    @Query("SELECT * FROM daily_quizzes WHERE id = :id") suspend fun quiz(id: Int): QuizEntity?

    @Insert suspend fun insertGoal(goal: GoalEntity)
    @Insert suspend fun insertDays(days: List<RoadmapDayEntity>)
    @Insert suspend fun insertQuizzes(quizzes: List<QuizEntity>)

    @Query("DELETE FROM daily_quizzes") suspend fun clearQuizzes()
    @Query("DELETE FROM roadmap_days") suspend fun clearDays()
    @Query("DELETE FROM goals") suspend fun clearGoals()

    /** Saves an answer only if the quiz has none yet; returns the number of rows changed. */
    @Query("UPDATE daily_quizzes SET userAnswer = :answer, isCorrect = :correct WHERE id = :id AND userAnswer IS NULL")
    suspend fun answer(id: Int, answer: String, correct: Boolean): Int

    /** Marks a day completed once; returns the number of rows changed. */
    @Query("UPDATE roadmap_days SET isCompleted = 1 WHERE dayNumber = :day AND isCompleted = 0")
    suspend fun complete(day: Int): Int

    @Query("UPDATE goals SET streak = :streak, lastActiveDate = :date WHERE id = 1")
    suspend fun updateStreak(streak: Int, date: Long)
}
