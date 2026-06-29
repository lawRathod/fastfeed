package com.lawrathod.fastfeed.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lawrathod.fastfeed.data.model.SessionState
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionStateDataStore: DataStore<Preferences> by preferencesDataStore(name = "session_state")

@Singleton
class SessionStateDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val stateKey = stringPreferencesKey("active_session_state")

    val activeSession: Flow<SessionState?> = context.sessionStateDataStore.data
        .map { prefs ->
            prefs[stateKey]?.let { encoded ->
                try {
                    json.decodeFromString<SessionState>(encoded)
                } catch (_: Exception) {
                    null
                }
            }
        }

    suspend fun saveSessionState(state: SessionState?) {
        context.sessionStateDataStore.edit { prefs ->
            if (state != null) {
                prefs[stateKey] = json.encodeToString(state)
            } else {
                prefs.remove(stateKey)
            }
        }
    }

    suspend fun clearSessionState() {
        context.sessionStateDataStore.edit { prefs ->
            prefs.remove(stateKey)
        }
    }
}
