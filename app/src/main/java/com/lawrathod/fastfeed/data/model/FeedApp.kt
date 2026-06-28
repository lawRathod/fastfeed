package com.lawrathod.fastfeed.data.model

import kotlinx.serialization.Serializable

@Serializable
data class FeedApp(
    val packageName: String,
    val label: String,
    val budgetSeconds: Int,
    val order: Int
)
