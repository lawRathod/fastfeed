package com.lawrathod.fastfeed.util

import com.lawrathod.fastfeed.data.model.FeedApp
import com.lawrathod.fastfeed.data.model.FeedConfig
import com.lawrathod.fastfeed.data.model.TimeRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfigEditHelperTest {

    private val emptyConfig = FeedConfig(
        id = "1",
        name = "Test",
        timeRanges = emptyList(),
        apps = emptyList()
    )

    private val appA = FeedApp("a", "A", 60, 0)
    private val appB = FeedApp("b", "B", 120, 1)
    private val appC = FeedApp("c", "C", 180, 2)

    @Test
    fun `addApp assigns next order and appends`() {
        val config = emptyConfig.copy(apps = listOf(appA))
        val result = ConfigEditHelper.addApp(config, appB)
        assertEquals(2, result.apps.size)
        assertEquals(1, result.apps[1].order)
    }

    @Test
    fun `addApp ignores duplicate package names`() {
        val config = emptyConfig.copy(apps = listOf(appA))
        val result = ConfigEditHelper.addApp(config, appA.copy(budgetSeconds = 999))
        assertEquals(1, result.apps.size)
        assertEquals(60, result.apps[0].budgetSeconds)
    }

    @Test
    fun `removeApp reorders remaining apps`() {
        val config = emptyConfig.copy(apps = listOf(appA, appB, appC))
        val result = ConfigEditHelper.removeApp(config, "b")
        assertEquals(2, result.apps.size)
        assertEquals("a", result.apps[0].packageName)
        assertEquals(0, result.apps[0].order)
        assertEquals("c", result.apps[1].packageName)
        assertEquals(1, result.apps[1].order)
    }

    @Test
    fun `moveApp moves app and reorders`() {
        val config = emptyConfig.copy(apps = listOf(appA, appB, appC))
        val result = ConfigEditHelper.moveApp(config, 2, 0)
        assertEquals("c", result.apps[0].packageName)
        assertEquals("a", result.apps[1].packageName)
        assertEquals("b", result.apps[2].packageName)
        assertEquals(0, result.apps[0].order)
        assertEquals(1, result.apps[1].order)
        assertEquals(2, result.apps[2].order)
    }

    @Test
    fun `moveApp returns original when indices are equal`() {
        val config = emptyConfig.copy(apps = listOf(appA, appB))
        val result = ConfigEditHelper.moveApp(config, 0, 0)
        assertEquals(config, result)
    }

    @Test
    fun `moveApp returns original when index out of bounds`() {
        val config = emptyConfig.copy(apps = listOf(appA))
        assertEquals(config, ConfigEditHelper.moveApp(config, -1, 0))
        assertEquals(config, ConfigEditHelper.moveApp(config, 0, 5))
    }

    @Test
    fun `updateBudget updates matching app and coerces negative values`() {
        val config = emptyConfig.copy(apps = listOf(appA, appB))
        val result = ConfigEditHelper.updateBudget(config, "b", -10)
        assertEquals(60, result.apps[0].budgetSeconds)
        assertEquals(0, result.apps[1].budgetSeconds)
    }

    @Test
    fun `addTimeRange appends range`() {
        val range = TimeRange(6, 0, 10, 0)
        val result = ConfigEditHelper.addTimeRange(emptyConfig, range)
        assertEquals(1, result.timeRanges.size)
        assertEquals(range, result.timeRanges[0])
    }

    @Test
    fun `removeTimeRange removes by index`() {
        val ranges = listOf(TimeRange(6, 0, 10, 0), TimeRange(18, 0, 23, 0))
        val config = emptyConfig.copy(timeRanges = ranges)
        val result = ConfigEditHelper.removeTimeRange(config, 0)
        assertEquals(1, result.timeRanges.size)
        assertEquals(18, result.timeRanges[0].startHour)
    }

    @Test
    fun `removeTimeRange ignores invalid index`() {
        val config = emptyConfig.copy(timeRanges = listOf(TimeRange(6, 0, 10, 0)))
        assertEquals(config, ConfigEditHelper.removeTimeRange(config, -1))
        assertEquals(config, ConfigEditHelper.removeTimeRange(config, 5))
    }

    @Test
    fun `updateTimeRange updates by index`() {
        val config = emptyConfig.copy(timeRanges = listOf(TimeRange(6, 0, 10, 0)))
        val newRange = TimeRange(12, 0, 14, 0)
        val result = ConfigEditHelper.updateTimeRange(config, 0, newRange)
        assertEquals(newRange, result.timeRanges[0])
    }

    @Test
    fun `updateName changes config name`() {
        val result = ConfigEditHelper.updateName(emptyConfig, "New Name")
        assertEquals("New Name", result.name)
    }

    @Test
    fun `all operations preserve immutable config id`() {
        val result = ConfigEditHelper.addApp(
            ConfigEditHelper.updateName(emptyConfig, "Updated"),
            appA
        )
        assertEquals("1", result.id)
        assertEquals("Updated", result.name)
        assertTrue(result.apps.isNotEmpty())
    }
}
