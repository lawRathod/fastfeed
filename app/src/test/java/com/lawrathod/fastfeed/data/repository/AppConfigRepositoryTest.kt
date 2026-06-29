package com.lawrathod.fastfeed.data.repository

import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.model.TimeRange
import com.lawrathod.fastfeed.util.TimeOfDayResolver
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class TimeOfDayResolverTest {
    @Test
    fun `returns config matching current time`() {
        val morning = FeedConfig("1", "Morning", listOf(TimeRange(6, 0, 10, 0)), emptyList())
        val evening = FeedConfig("2", "Evening", listOf(TimeRange(18, 0, 23, 0)), emptyList())
        val result = TimeOfDayResolver.resolve(LocalTime.of(8, 0), listOf(morning, evening))
        assertEquals("Morning", result?.name)
    }

    @Test
    fun `returns null when no config matches`() {
        val result = TimeOfDayResolver.resolve(LocalTime.of(3, 0), emptyList())
        assertEquals(null, result)
    }
}
