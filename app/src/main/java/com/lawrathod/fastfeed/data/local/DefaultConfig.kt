package com.lawrathod.fastfeed.data.local

import com.lawrathod.fastfeed.data.model.FeedApp
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.model.TimeRange

object DefaultConfig {
    val value = FeedConfig(
        id = "default",
        name = "Default",
        timeRanges = listOf(TimeRange(0, 0, 23, 59)),
        apps = listOf(
            FeedApp("com.twitter.android", "X", 600, 0),
            FeedApp("com.reddit.frontpage", "Reddit", 600, 1),
            FeedApp("com.instagram.android", "Instagram", 600, 2),
            FeedApp("com.deepstash", "Deepstash", 600, 3)
        )
    )
}
