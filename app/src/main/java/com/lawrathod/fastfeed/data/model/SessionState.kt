package com.lawrathod.fastfeed.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class SessionState(
    val config: FeedConfig,
    val currentIndex: Int = 0,
    val appElapsedSeconds: Map<String, Int> = emptyMap(), // packageName -> seconds
    val isPaused: Boolean = false
) : Parcelable {
    val currentApp: FeedApp?
        get() = config.apps.getOrNull(currentIndex)

    val isOvertime: Boolean
        get() = currentApp?.let { remainingSeconds(it.packageName) < 0 } ?: false

    fun remainingSeconds(packageName: String): Int {
        val budget = config.apps.find { it.packageName == packageName }?.budgetSeconds ?: 0
        val elapsed = appElapsedSeconds[packageName] ?: 0
        return budget - elapsed
    }
}
