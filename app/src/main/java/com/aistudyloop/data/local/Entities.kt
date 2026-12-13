package com.aistudyloop.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Room rows. Table and column names are the stored schema: do not rename them without a migration.

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: Int = SINGLE_GOAL_ID,
    val aim: String,
    val durationDays: Int,
    val startDate: Long,
    val streak: Int = 0,
    val lastActiveDate: Long? = null,
) {
    companion object {
        /** Only one goal is studied at a time. */
        const val SINGLE_GOAL_ID = 1
    }
}

@Entity(tableName = "roadmap_days")
data class RoadmapDayEntity(
    @PrimaryKey val dayNumber: Int,
    val topic: String,
    val summary: String,
    val isCompleted: Boolean = false,
)

@Entity(
    tableName = "daily_quizzes",
    foreignKeys = [ForeignKey(
        entity = RoadmapDayEntity::class,
        parentColumns = ["dayNumber"],
        childColumns = ["dayNumber"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("dayNumber")],
)
data class QuizEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dayNumber: Int,
    val question: String,
    /** JSON array of the four options. */
    val options: String,
    val answer: String,
    val explanation: String,
    val userAnswer: String? = null,
    val isCorrect: Boolean? = null,
)
