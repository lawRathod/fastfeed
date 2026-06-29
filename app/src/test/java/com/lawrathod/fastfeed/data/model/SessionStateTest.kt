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

    @Test
    fun `currentApp returns null when index is out of range`() {
        val state = SessionState(config = config, currentIndex = 5)
        assertEquals(null, state.currentApp)
    }

    @Test
    fun `currentApp returns null when app list is empty`() {
        val emptyConfig = config.copy(apps = emptyList())
        val state = SessionState(config = emptyConfig)
        assertEquals(null, state.currentApp)
    }

    @Test
    fun `multi-app config tracks elapsed independently per app`() {
        val appOne = FeedApp(
            packageName = "com.example.one",
            label = "One",
            budgetSeconds = 60,
            order = 0
        )
        val appTwo = FeedApp(
            packageName = "com.example.two",
            label = "Two",
            budgetSeconds = 120,
            order = 1
        )
        val multiConfig = config.copy(apps = listOf(appOne, appTwo))

        val state = SessionState(
            config = multiConfig,
            currentIndex = 1,
            appElapsedSeconds = mapOf(
                "com.example.one" to 30,
                "com.example.two" to 45
            )
        )

        assertEquals("Two", state.currentApp?.label)
        assertEquals(75, state.remainingSeconds("com.example.two"))
        assertEquals(30, state.remainingSeconds("com.example.one"))
        assertFalse(state.isOvertime)
    }

    @Test
    fun `isOvertime reflects current app only`() {
        val appOne = FeedApp(
            packageName = "com.example.one",
            label = "One",
            budgetSeconds = 60,
            order = 0
        )
        val appTwo = FeedApp(
            packageName = "com.example.two",
            label = "Two",
            budgetSeconds = 120,
            order = 1
        )
        val multiConfig = config.copy(apps = listOf(appOne, appTwo))

        val state = SessionState(
            config = multiConfig,
            currentIndex = 1,
            appElapsedSeconds = mapOf(
                "com.example.one" to 90, // overtime for app one
                "com.example.two" to 50  // within budget for app two
            )
        )

        assertFalse(state.isOvertime)
        assertEquals(70, state.remainingSeconds("com.example.two"))
    }
}
