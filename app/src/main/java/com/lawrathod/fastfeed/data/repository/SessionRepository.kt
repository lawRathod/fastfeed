package com.lawrathod.fastfeed.data.repository

import com.lawrathod.fastfeed.data.local.SessionDao
import com.lawrathod.fastfeed.data.local.model.CompletedSessionEntity
import com.lawrathod.fastfeed.data.model.CompletedSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

interface SessionRepository {
    fun getAllSessions(): Flow<List<CompletedSession>>
    suspend fun saveSession(
        startedAt: Instant,
        endedAt: Instant,
        appUsage: Map<String, Long>,
        appBudgets: Map<String, Int>
    )
}

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao
) : SessionRepository {
    private val json = Json

    override fun getAllSessions(): Flow<List<CompletedSession>> = sessionDao.getAll().map { entities ->
        entities.mapNotNull { entity ->
            try {
                CompletedSession(
                    id = entity.id,
                    startedAt = entity.startedAt,
                    endedAt = entity.endedAt,
                    appUsage = json.decodeFromString(entity.appUsageJson),
                    appBudgets = json.decodeFromString(entity.appBudgetsJson)
                )
            } catch (_: Exception) {
                null
            }
        }
    }

    override suspend fun saveSession(
        startedAt: Instant,
        endedAt: Instant,
        appUsage: Map<String, Long>,
        appBudgets: Map<String, Int>
    ) {
        sessionDao.insert(
            CompletedSessionEntity(
                startedAt = startedAt,
                endedAt = endedAt,
                appUsageJson = json.encodeToString(appUsage),
                appBudgetsJson = json.encodeToString(appBudgets)
            )
        )
    }
}
