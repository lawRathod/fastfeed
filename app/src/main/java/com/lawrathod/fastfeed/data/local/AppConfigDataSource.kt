package com.lawrathod.fastfeed.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lawrathod.fastfeed.data.model.FeedConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.configDataStore: DataStore<Preferences> by preferencesDataStore(name = "feed_configs")

@Singleton
class AppConfigDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val configsKey = stringPreferencesKey("configs")

    val configs: Flow<List<FeedConfig>> = context.configDataStore.data
        .map { prefs ->
            prefs[configsKey]?.let { encoded ->
                try {
                    json.decodeFromString<List<FeedConfig>>(encoded)
                } catch (_: Exception) {
                    null
                }
            } ?: listOf(DefaultConfig.value)
        }

    suspend fun saveConfig(config: FeedConfig) {
        context.configDataStore.edit { prefs ->
            val current = prefs[configsKey]?.let { json.decodeFromString<List<FeedConfig>>(it) } ?: emptyList()
            val updated = current.filterNot { it.id == config.id } + config
            prefs[configsKey] = json.encodeToString(updated)
        }
    }

    suspend fun deleteConfig(configId: String) {
        context.configDataStore.edit { prefs ->
            val current = prefs[configsKey]?.let { json.decodeFromString<List<FeedConfig>>(it) } ?: emptyList()
            prefs[configsKey] = json.encodeToString(current.filterNot { it.id == configId })
        }
    }
}
