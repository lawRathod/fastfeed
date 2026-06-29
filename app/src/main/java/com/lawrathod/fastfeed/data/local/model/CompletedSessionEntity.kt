package com.lawrathod.fastfeed.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.Instant

@Entity(tableName = "completed_sessions")
data class CompletedSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val startedAt: Instant,
    val endedAt: Instant,
    val appUsageJson: String,
    val appBudgetsJson: String
)
