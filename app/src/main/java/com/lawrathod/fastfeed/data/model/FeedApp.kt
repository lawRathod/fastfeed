package com.lawrathod.fastfeed.data.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Parcelize
@Serializable
data class FeedApp(
    val packageName: String,
    val label: String,
    val budgetSeconds: Int,
    val order: Int
) : Parcelable
