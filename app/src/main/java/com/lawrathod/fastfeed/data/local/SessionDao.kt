package com.lawrathod.fastfeed.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.lawrathod.fastfeed.data.local.model.CompletedSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Query("SELECT * FROM completed_sessions ORDER BY startedAt DESC")
    fun getAll(): Flow<List<CompletedSessionEntity>>

    @Insert
    suspend fun insert(session: CompletedSessionEntity): Long
}
