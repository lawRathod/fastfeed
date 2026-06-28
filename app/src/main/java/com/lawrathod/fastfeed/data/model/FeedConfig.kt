package com.lawrathod.fastfeed.data.model

data class FeedConfig(
    val id: String,
    val name: String,
    val timeRanges: List<TimeRange>,
    val apps: List<FeedApp>
)
