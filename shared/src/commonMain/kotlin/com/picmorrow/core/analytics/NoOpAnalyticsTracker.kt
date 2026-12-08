package com.picmorrow.core.analytics

/** Drops every event. Used where no analytics backend is wired yet (iOS until Firebase is added there). */
object NoOpAnalyticsTracker : AnalyticsTracker {
    override fun logEvent(event: AnalyticsEvent) = Unit

    override fun logScreen(screenName: String) = Unit

    override fun setCollectionEnabled(enabled: Boolean) = Unit
}
