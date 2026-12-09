package com.picmorrow.core.analytics

/** Keeps every event and screen it is given, so tests can check what a class logged. */
class RecordingAnalyticsTracker : AnalyticsTracker {
    val events = mutableListOf<AnalyticsEvent>()
    val screens = mutableListOf<String>()
    var collectionEnabled: Boolean? = null

    override fun logEvent(event: AnalyticsEvent) {
        events += event
    }

    override fun logScreen(screenName: String) {
        screens += screenName
    }

    override fun setCollectionEnabled(enabled: Boolean) {
        collectionEnabled = enabled
    }
}
