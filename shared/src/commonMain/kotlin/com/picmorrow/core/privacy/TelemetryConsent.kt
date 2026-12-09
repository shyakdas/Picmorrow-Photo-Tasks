package com.picmorrow.core.privacy

import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.performance.PerformanceMonitor
import com.picmorrow.feature.settings.domain.model.DataSharing

/**
 * Turns Firebase collection on or off to match the user's [DataSharing] choice. Usage data covers
 * Analytics and Performance Monitoring; crash reports cover Crashlytics. Firebase keeps these
 * switches across launches itself, so this only needs to run when the user changes the setting.
 */
class TelemetryConsent(
    private val analytics: AnalyticsTracker,
    private val crashReporter: CrashReporter,
    private val performance: PerformanceMonitor,
) {
    fun apply(sharing: DataSharing) {
        analytics.setCollectionEnabled(sharing.usageData)
        performance.setCollectionEnabled(sharing.usageData)
        crashReporter.setCollectionEnabled(sharing.crashReports)
    }
}
