package com.lawrathod.fastfeed.util

import com.lawrathod.fastfeed.data.model.FeedApp
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.model.TimeRange

/**
 * Pure helper functions for editing a [FeedConfig] without mutating the original.
 * Keeps config editing logic testable and independent of the UI layer.
 */
object ConfigEditHelper {

    fun updateName(config: FeedConfig, name: String): FeedConfig =
        config.copy(name = name)

    fun addTimeRange(config: FeedConfig, timeRange: TimeRange): FeedConfig =
        config.copy(timeRanges = config.timeRanges + timeRange)

    fun removeTimeRange(config: FeedConfig, index: Int): FeedConfig {
        if (index < 0 || index >= config.timeRanges.size) return config
        return config.copy(timeRanges = config.timeRanges.filterIndexed { i, _ -> i != index })
    }

    fun updateTimeRange(config: FeedConfig, index: Int, timeRange: TimeRange): FeedConfig {
        if (index < 0 || index >= config.timeRanges.size) return config
        return config.copy(
            timeRanges = config.timeRanges.mapIndexed { i, existing ->
                if (i == index) timeRange else existing
            }
        )
    }

    fun addApp(config: FeedConfig, app: FeedApp): FeedConfig {
        if (config.apps.any { it.packageName == app.packageName }) return config
        val ordered = app.copy(order = config.apps.size)
        return config.copy(apps = config.apps + ordered)
    }

    fun removeApp(config: FeedConfig, packageName: String): FeedConfig {
        val remaining = config.apps.filterNot { it.packageName == packageName }
        return config.copy(apps = remaining.withReorderedIndexes())
    }

    fun moveApp(config: FeedConfig, fromIndex: Int, toIndex: Int): FeedConfig {
        if (fromIndex == toIndex) return config
        if (fromIndex < 0 || fromIndex >= config.apps.size) return config
        if (toIndex < 0 || toIndex >= config.apps.size) return config
        val mutable = config.apps.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        return config.copy(apps = mutable.withReorderedIndexes())
    }

    fun updateBudget(config: FeedConfig, packageName: String, budgetSeconds: Int): FeedConfig {
        return config.copy(
            apps = config.apps.map { app ->
                if (app.packageName == packageName) app.copy(budgetSeconds = budgetSeconds.coerceAtLeast(0)) else app
            }
        )
    }

    private fun List<FeedApp>.withReorderedIndexes(): List<FeedApp> {
        return mapIndexed { index, app -> app.copy(order = index) }
    }
}
