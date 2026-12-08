package com.picmorrow.core.analytics

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AnalyticsEventTest {
    private val allEvents =
        listOf(
            AnalyticsEvent.WelcomeStoryCompleted,
            AnalyticsEvent.FirstPhotoTaken,
            AnalyticsEvent.TaskCreated(category = "Parking", filledByAi = true, hasReminder = false),
            AnalyticsEvent.TaskCompleted,
            AnalyticsEvent.ReminderMarkedDoneFromNotification,
        )

    @Test
    fun namesFollowFirebaseRules() {
        allEvents.forEach { event ->
            assertTrue(event.name.matches(FirebaseNamePattern), "bad event name ${event.name}")
            event.params.keys.forEach { key ->
                assertTrue(key.matches(FirebaseNamePattern), "bad param key $key")
            }
        }
    }

    @Test
    fun taskCreatedCarriesItsDetails() {
        val event = AnalyticsEvent.TaskCreated(category = "Shopping", filledByAi = false, hasReminder = true)

        assertEquals("task_created", event.name)
        assertEquals(
            mapOf("category" to "Shopping", "filled_by_ai" to "false", "has_reminder" to "true"),
            event.params,
        )
    }

    @Test
    fun taskCreatedWithoutCategorySendsNone() {
        val event = AnalyticsEvent.TaskCreated(category = null, filledByAi = false, hasReminder = false)

        assertEquals("none", event.params["category"])
    }

    @Test
    fun noOpTrackerAcceptsEverything() {
        allEvents.forEach(NoOpAnalyticsTracker::logEvent)
        NoOpAnalyticsTracker.logScreen("home")
        NoOpAnalyticsTracker.setCollectionEnabled(false)
    }

    private companion object {
        val FirebaseNamePattern = Regex("^[a-z][a-z0-9_]{0,39}$")
    }
}
