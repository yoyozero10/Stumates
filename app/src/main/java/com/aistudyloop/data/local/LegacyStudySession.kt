package com.aistudyloop.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query

/** Table from database version 1, kept so migration 1 → 2 never drops user data. Not used by the app. */
@Entity(tableName = "study_sessions")
data class LegacyStudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val progress: Int,
)

@Dao
interface LegacyStudySessionDao {
    @Query("SELECT * FROM study_sessions")
    suspend fun getAll(): List<LegacyStudySessionEntity>
}
