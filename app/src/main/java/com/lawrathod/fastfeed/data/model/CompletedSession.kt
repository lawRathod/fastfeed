package com.lawrathod.fastfeed.data.model

import java.time.Instant

data class CompletedSession(
    val id: Long = 0,
    val startedAt: Instant,
    val endedAt: Instant,
    val appUsage: Map<String, Long>, // packageName -> seconds
    val appBudgets: Map<String, Int> // packageName -> budget seconds at session start
)
