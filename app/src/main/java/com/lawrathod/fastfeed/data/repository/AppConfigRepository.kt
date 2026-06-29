package com.lawrathod.fastfeed.data.repository

import com.lawrathod.fastfeed.data.local.AppConfigDataSource
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.util.TimeOfDayResolver
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalTime
import javax.inject.Inject
import javax.inject.Singleton

interface AppConfigRepository {
    val configs: Flow<List<FeedConfig>>
    val activeConfig: Flow<FeedConfig?>
    suspend fun saveConfig(config: FeedConfig)
    suspend fun deleteConfig(configId: String)
    suspend fun getConfig(configId: String): FeedConfig?
}

@Singleton
class AppConfigRepositoryImpl @Inject constructor(
    private val dataSource: AppConfigDataSource
) : AppConfigRepository {
    override val configs: Flow<List<FeedConfig>> = dataSource.configs

    override val activeConfig: Flow<FeedConfig?> = dataSource.configs.map { configs ->
        TimeOfDayResolver.resolve(LocalTime.now(), configs)
    }

    override suspend fun saveConfig(config: FeedConfig) = dataSource.saveConfig(config)
    override suspend fun deleteConfig(configId: String) = dataSource.deleteConfig(configId)
    override suspend fun getConfig(configId: String): FeedConfig? {
        return dataSource.configs.first().find { it.id == configId }
    }
}
