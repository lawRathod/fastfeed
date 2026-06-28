package com.lawrathod.fastfeed.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TimeRangeTest {
    @Test
    fun `contains returns true when time is inside range`() {
        val range = TimeRange(9, 0, 17, 0)
        assertTrue(range.contains(12, 30))
    }

    @Test
    fun `contains returns false when time is outside range`() {
        val range = TimeRange(9, 0, 17, 0)
        assertFalse(range.contains(18, 0))
    }

    @Test
    fun `contains handles overnight range`() {
        val range = TimeRange(22, 0, 6, 0)
        assertTrue(range.contains(23, 30))
        assertTrue(range.contains(2, 0))
        assertFalse(range.contains(12, 0))
    }

    @Test
    fun `contains includes boundaries`() {
        val range = TimeRange(9, 0, 17, 0)
        assertTrue(range.contains(9, 0))
        assertTrue(range.contains(17, 0))
    }
}
