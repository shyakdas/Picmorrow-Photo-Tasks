package com.picmorrow.feature.pushmessages.domain

import com.picmorrow.navigation.AppDestination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PushMessagesTest {
    @Test
    fun opensKnownScreens() {
        assertEquals(AppDestination.Camera.route, PushMessages.routeFor("camera"))
        assertEquals(AppDestination.Settings.route, PushMessages.routeFor("settings"))
    }

    @Test
    fun ignoresCaseAndSpaces() {
        assertEquals(AppDestination.Camera.route, PushMessages.routeFor(" Camera "))
    }

    @Test
    fun opensTheAppForAnythingElse() {
        assertNull(PushMessages.routeFor(null))
        assertNull(PushMessages.routeFor(""))
        assertNull(PushMessages.routeFor("task-detail/1"))
        assertNull(PushMessages.routeFor("https://example.com"))
    }

    @Test
    fun listsTheValuesItAccepts() {
        assertEquals(setOf("camera", "settings"), PushMessages.openValues)
    }
}
