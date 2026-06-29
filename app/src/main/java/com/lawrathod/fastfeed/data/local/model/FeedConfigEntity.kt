package com.lawrathod.fastfeed.data.local.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Reserved Room entity for future local caching of feed configs.
 * Currently configs are persisted via DataStore (see AppConfigDataSource).
 */
@Entity(tableName = "feed_configs")
data class FeedConfigEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val timeRangesJson: String,
    val appsJson: String
)
