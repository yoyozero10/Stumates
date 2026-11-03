package com.aistudyloop.data

import androidx.room.*

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey val id: Int = 1,
    val aim: String,
    val durationDays: Int,
    val startDate: Long,
    val streak: Int = 0,
    val lastActiveDate: Long? = null
)

@Entity(tableName = "roadmap_days")
data class RoadmapDay(
    @PrimaryKey val dayNumber: Int,
    val topic: String,
    val summary: String,
    val isCompleted: Boolean = false
)

@Entity(tableName = "daily_quizzes", foreignKeys = [ForeignKey(
    entity = RoadmapDay::class, parentColumns = ["dayNumber"], childColumns = ["dayNumber"],
    onDelete = ForeignKey.CASCADE
)], indices = [Index("dayNumber")])
data class DailyQuiz(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val question: String,
    val options: String, // Store as JSON string
    val answer: String,
    val explanation: String,
    val userAnswer: String? = null,
    val isCorrect: Boolean? = null
)
