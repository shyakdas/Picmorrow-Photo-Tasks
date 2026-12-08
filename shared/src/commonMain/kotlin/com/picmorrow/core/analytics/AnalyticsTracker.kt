package com.picmorrow.core.analytics

/**
 * Records how the app is used. Android sends events to Firebase Analytics; platforms without a
 * backend yet use [NoOpAnalyticsTracker]. Never pass photo text, task titles or notes in an event.
 */
interface AnalyticsTracker {
    fun logEvent(event: AnalyticsEvent)

    /** Records a screen view. [screenName] is a route pattern such as `home` (see [screenNameForRoute]). */
    fun logScreen(screenName: String)

    /** Turns collection on or off, e.g. from a privacy setting. */
    fun setCollectionEnabled(enabled: Boolean)
}
