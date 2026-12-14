package com.picmorrow.core.analytics

import com.picmorrow.core.crash.CrashKeys
import com.picmorrow.core.crash.CrashReporter

/**
 * The one analytics wrapper the app logs through. It hands every event and screen view to [delegate]
 * (Firebase Analytics) and keeps Crashlytics in step: the current screen and the last event become
 * custom keys, and each screen leaves a breadcrumb, so a crash or caught error shows where the user
 * was. Only screen names and event names reach Crashlytics, never parameters.
 */
class BreadcrumbAnalyticsTracker(
    private val delegate: AnalyticsTracker,
    private val crashReporter: CrashReporter,
) : AnalyticsTracker {
    override fun logEvent(event: AnalyticsEvent) {
        delegate.logEvent(event)
        crashReporter.setCustomKey(CrashKeys.LastEvent, event.name)
    }

    override fun logScreen(screenName: String) {
        delegate.logScreen(screenName)
        crashReporter.setCustomKey(CrashKeys.Screen, screenName)
        crashReporter.log("screen: $screenName")
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        delegate.setCollectionEnabled(enabled)
    }
}
