package com.picmorrow.core.analytics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ScreenNameTest {
    @Test
    fun keepsPlainRoute() {
        assertEquals("home", screenNameForRoute("home"))
    }

    @Test
    fun dropsPathArgumentPattern() {
        assertEquals("task-detail", screenNameForRoute("task-detail/{taskId}"))
    }

    @Test
    fun dropsPathArgumentValue() {
        assertEquals("task-detail", screenNameForRoute("task-detail/42"))
    }

    @Test
    fun dropsQueryArguments() {
        assertEquals("new-photo-task", screenNameForRoute("new-photo-task?photoPath={photoPath}&category={category}"))
    }

    @Test
    fun returnsNullForMissingOrBlankRoute() {
        assertNull(screenNameForRoute(null))
        assertNull(screenNameForRoute(""))
        assertNull(screenNameForRoute("/42"))
    }
}
