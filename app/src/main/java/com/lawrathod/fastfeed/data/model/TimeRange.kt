package com.lawrathod.fastfeed.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TimeRange(
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int
) {
    fun contains(hour: Int, minute: Int): Boolean {
        val now = hour * 60 + minute
        val start = startHour * 60 + startMinute
        val end = endHour * 60 + endMinute
        return if (start <= end) now in start..end else now >= start || now <= end
    }
}
