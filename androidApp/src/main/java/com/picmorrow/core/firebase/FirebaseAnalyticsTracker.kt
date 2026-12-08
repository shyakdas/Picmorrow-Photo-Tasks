package com.picmorrow.core.firebase

import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker

/** Sends [AnalyticsEvent]s and screen views to Firebase Analytics. */
class FirebaseAnalyticsTracker(private val analytics: FirebaseAnalytics) : AnalyticsTracker {
    override fun logEvent(event: AnalyticsEvent) {
        val bundle = Bundle()
        event.params.forEach { (key, value) -> bundle.putString(key, value) }
        analytics.logEvent(event.name, bundle)
    }

    override fun logScreen(screenName: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        analytics.setAnalyticsCollectionEnabled(enabled)
    }
}
