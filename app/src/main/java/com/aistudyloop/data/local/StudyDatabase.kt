package com.aistudyloop.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [LegacyStudySessionEntity::class, GoalEntity::class, RoadmapDayEntity::class, QuizEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class StudyDatabase : RoomDatabase() {
    abstract fun legacySessionDao(): LegacyStudySessionDao
    abstract fun studyDao(): StudyDao

    companion object {
        fun create(context: Context): StudyDatabase =
            Room.databaseBuilder(context.applicationContext, StudyDatabase::class.java, "studyloop.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}

/** Adds the study loop tables and keeps the version 1 `study_sessions` table. */
private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS goals (id INTEGER NOT NULL PRIMARY KEY, aim TEXT NOT NULL, durationDays INTEGER NOT NULL, startDate INTEGER NOT NULL, streak INTEGER NOT NULL, lastActiveDate INTEGER)")
        db.execSQL("CREATE TABLE IF NOT EXISTS roadmap_days (dayNumber INTEGER NOT NULL PRIMARY KEY, topic TEXT NOT NULL, summary TEXT NOT NULL, isCompleted INTEGER NOT NULL)")
        db.execSQL("CREATE TABLE IF NOT EXISTS daily_quizzes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, dayNumber INTEGER NOT NULL, question TEXT NOT NULL, options TEXT NOT NULL, answer TEXT NOT NULL, explanation TEXT NOT NULL, userAnswer TEXT, isCorrect INTEGER, FOREIGN KEY(dayNumber) REFERENCES roadmap_days(dayNumber) ON UPDATE NO ACTION ON DELETE CASCADE)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_daily_quizzes_dayNumber ON daily_quizzes(dayNumber)")
    }
}
