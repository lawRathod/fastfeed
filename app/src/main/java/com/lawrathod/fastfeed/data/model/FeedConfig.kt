package com.lawrathod.fastfeed.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FeedConfig(
    val id: String,
    val name: String,
    val timeRanges: List<TimeRange>,
    val apps: List<FeedApp>
)
