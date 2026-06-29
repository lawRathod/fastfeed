package com.lawrathod.fastfeed.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class FeedConfig(
    val id: String,
    val name: String,
    val timeRanges: List<TimeRange>,
    val apps: List<FeedApp>
) : Parcelable
