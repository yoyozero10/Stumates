package com.aistudyloop.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Database(entities = [StudySession::class, Goal::class, RoadmapDay::class, DailyQuiz::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): StudySessionDao
    abstract fun studyDao(): StudyDao

    companion object {
        @Volatile private var instance: AppDatabase? = null
        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "studyloop.db")
                .addMigrations(object : Migration(1, 2) {
                    override fun migrate(db: SupportSQLiteDatabase) {
                        db.execSQL("CREATE TABLE IF NOT EXISTS goals (id INTEGER NOT NULL PRIMARY KEY, aim TEXT NOT NULL, durationDays INTEGER NOT NULL, startDate INTEGER NOT NULL, streak INTEGER NOT NULL, lastActiveDate INTEGER)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS roadmap_days (dayNumber INTEGER NOT NULL PRIMARY KEY, topic TEXT NOT NULL, summary TEXT NOT NULL, isCompleted INTEGER NOT NULL)")
                        db.execSQL("CREATE TABLE IF NOT EXISTS daily_quizzes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, dayNumber INTEGER NOT NULL, question TEXT NOT NULL, options TEXT NOT NULL, answer TEXT NOT NULL, explanation TEXT NOT NULL, userAnswer TEXT, isCorrect INTEGER, FOREIGN KEY(dayNumber) REFERENCES roadmap_days(dayNumber) ON UPDATE NO ACTION ON DELETE CASCADE)")
                        db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_quizzes_dayNumber ON daily_quizzes(dayNumber)")
                    }
                }).build().also { instance = it }
        }
    }
}

@Dao
interface StudySessionDao {
    @androidx.room.Query("SELECT * FROM study_sessions")
    suspend fun getAll(): List<StudySession>
}

@Dao
interface StudyDao {
    @Query("SELECT * FROM goals WHERE id = 1") fun observeGoal(): Flow<Goal?>
    @Query("SELECT * FROM roadmap_days ORDER BY dayNumber") fun observeDays(): Flow<List<RoadmapDay>>
    @Query("SELECT * FROM daily_quizzes ORDER BY dayNumber, id") fun observeQuizzes(): Flow<List<DailyQuiz>>
    @Query("SELECT * FROM goals WHERE id = 1") suspend fun goal(): Goal?
    @Query("SELECT * FROM roadmap_days ORDER BY dayNumber") suspend fun days(): List<RoadmapDay>
    @Query("SELECT * FROM daily_quizzes WHERE id = :id") suspend fun quiz(id: Int): DailyQuiz?
    @Query("SELECT COUNT(*) FROM daily_quizzes WHERE dayNumber = :day AND userAnswer IS NULL") suspend fun remaining(day: Int): Int
    @Insert suspend fun insertGoal(goal: Goal)
    @Insert suspend fun insertDays(days: List<RoadmapDay>)
    @Insert suspend fun insertQuizzes(quizzes: List<DailyQuiz>)
    @Query("DELETE FROM daily_quizzes") suspend fun clearQuizzes()
    @Query("DELETE FROM roadmap_days") suspend fun clearDays()
    @Query("DELETE FROM goals") suspend fun clearGoals()
    @Query("UPDATE daily_quizzes SET userAnswer = :answer, isCorrect = :correct WHERE id = :id AND userAnswer IS NULL")
    suspend fun answer(id: Int, answer: String, correct: Boolean): Int
    @Query("UPDATE roadmap_days SET isCompleted = 1 WHERE dayNumber = :day AND isCompleted = 0") suspend fun complete(day: Int): Int
    @Query("UPDATE goals SET streak = :streak, lastActiveDate = :date WHERE id = 1") suspend fun updateStreak(streak: Int, date: Long)
}
