package com.picmorrow.core.privacy

import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.performance.PerformanceMonitor
import com.picmorrow.core.performance.PerformanceTrace
import com.picmorrow.feature.settings.domain.model.DataSharing
import kotlin.test.Test
import kotlin.test.assertEquals

class TelemetryConsentTest {
    private val analytics = RecordingAnalyticsTracker()
    private val crashReporter = SwitchRecorder()
    private val performance = SwitchRecorder()
    private val consent = TelemetryConsent(analytics, crashReporter, performance)

    @Test
    fun usageDataSwitchesAnalyticsAndPerformance() {
        consent.apply(DataSharing(usageData = false, crashReports = true))

        assertEquals(false, analytics.collectionEnabled)
        assertEquals(false, performance.enabled)
        assertEquals(true, crashReporter.enabled)
    }

    @Test
    fun crashReportsSwitchOnlyCrashlytics() {
        consent.apply(DataSharing(usageData = true, crashReports = false))

        assertEquals(true, analytics.collectionEnabled)
        assertEquals(true, performance.enabled)
        assertEquals(false, crashReporter.enabled)
    }

    private class SwitchRecorder : CrashReporter, PerformanceMonitor {
        var enabled: Boolean? = null

        override fun log(message: String) = Unit

        override fun recordNonFatal(throwable: Throwable) = Unit

        override fun createTrace(name: String): PerformanceTrace = error("Not used")

        override fun setCollectionEnabled(enabled: Boolean) {
            this.enabled = enabled
        }
    }
}
