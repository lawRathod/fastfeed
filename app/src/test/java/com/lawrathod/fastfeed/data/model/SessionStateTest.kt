package com.lawrathod.fastfeed.data.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionStateTest {

    private val feedApp = FeedApp(
        packageName = "com.example.app",
        label = "Example",
        budgetSeconds = 60,
        order = 0
    )

    private val config = FeedConfig(
        id = "test",
        name = "Test",
        timeRanges = emptyList(),
        apps = listOf(feedApp)
    )

    @Test
    fun `remainingSeconds returns budget minus elapsed`() {
        val state = SessionState(
            config = config,
            appElapsedSeconds = mapOf("com.example.app" to 25)
        )
        assertEquals(35, state.remainingSeconds("com.example.app"))
    }

    @Test
    fun `isOvertime is true when elapsed exceeds budget`() {
        val state = SessionState(
            config = config,
            appElapsedSeconds = mapOf("com.example.app" to 61)
        )
        assertTrue(state.isOvertime)
        assertEquals(-1, state.remainingSeconds("com.example.app"))
    }

    @Test
    fun `isOvertime is false when within budget`() {
        val state = SessionState(config = config)
        assertFalse(state.isOvertime)
    }
}
