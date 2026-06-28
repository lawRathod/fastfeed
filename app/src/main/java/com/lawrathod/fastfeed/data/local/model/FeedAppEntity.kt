package com.lawrathod.fastfeed.data.local.model

import androidx.room.Entity

/**
 * Reserved Room entity for future local caching of feed apps.
 * Currently app configs are persisted via DataStore (see AppConfigDataSource).
 */
@Entity(tableName = "feed_apps", primaryKeys = ["packageName", "configId"])
data class FeedAppEntity(
    val packageName: String,
    val configId: String,
    val label: String,
    val budgetSeconds: Int,
    val orderIndex: Int
)
