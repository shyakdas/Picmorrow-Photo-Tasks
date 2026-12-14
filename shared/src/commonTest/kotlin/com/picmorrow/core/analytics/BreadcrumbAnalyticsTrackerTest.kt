package com.picmorrow.core.analytics

import com.picmorrow.core.crash.RecordingCrashReporter
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BreadcrumbAnalyticsTrackerTest {
    private val analytics = RecordingAnalyticsTracker()
    private val crashReporter = RecordingCrashReporter()
    private val tracker = BreadcrumbAnalyticsTracker(analytics, crashReporter)

    @Test
    fun eventsReachAnalyticsAndBecomeTheLastEventKey() {
        tracker.logEvent(AnalyticsEvent.SettingsOpened)
        tracker.logEvent(AnalyticsEvent.ThemeChanged("dark"))

        assertEquals(listOf(AnalyticsEvent.SettingsOpened, AnalyticsEvent.ThemeChanged("dark")), analytics.events)
        assertEquals("theme_changed", crashReporter.customKeys["last_event"])
    }

    @Test
    fun screensReachAnalyticsAndSetTheScreenKeyWithABreadcrumb() {
        tracker.logScreen("home")
        tracker.logScreen("settings")

        assertEquals(listOf("home", "settings"), analytics.screens)
        assertEquals("settings", crashReporter.customKeys["screen"])
        assertEquals(listOf("screen: home", "screen: settings"), crashReporter.logs)
    }

    @Test
    fun parametersNeverReachCrashlytics() {
        tracker.logEvent(AnalyticsEvent.TaskShared(category = "Parking"))

        val reported = crashReporter.logs + crashReporter.customKeys.values
        assertTrue(reported.none { "Parking" in it }, "parameter leaked into Crashlytics: $reported")
    }

    @Test
    fun collectionSwitchGoesToAnalyticsOnly() {
        tracker.setCollectionEnabled(false)

        assertEquals(false, analytics.collectionEnabled)
        assertEquals(null, crashReporter.collectionEnabled)
    }
}
