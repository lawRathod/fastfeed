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
    suspend fun saveSession(startedAt: Instant, endedAt: Instant, appUsage: Map<String, Long>)
}

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao
) : SessionRepository {
    private val json = Json

    override fun getAllSessions(): Flow<List<CompletedSession>> = sessionDao.getAll().map { entities ->
        entities.map { entity ->
            CompletedSession(
                id = entity.id,
                startedAt = entity.startedAt,
                endedAt = entity.endedAt,
                appUsage = json.decodeFromString(entity.appUsageJson)
            )
        }
    }

    override suspend fun saveSession(startedAt: Instant, endedAt: Instant, appUsage: Map<String, Long>) {
        sessionDao.insert(
            CompletedSessionEntity(
                startedAt = startedAt,
                endedAt = endedAt,
                appUsageJson = json.encodeToString(appUsage)
            )
        )
    }
}
