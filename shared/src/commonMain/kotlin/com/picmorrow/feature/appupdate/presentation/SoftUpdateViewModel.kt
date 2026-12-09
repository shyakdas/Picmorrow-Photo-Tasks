package com.picmorrow.feature.appupdate.presentation

import androidx.lifecycle.ViewModel
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.feature.appupdate.domain.SoftUpdateController
import com.picmorrow.feature.appupdate.domain.SoftUpdateState
import kotlinx.coroutines.flow.StateFlow

/** Drives the "new version" banner: checks once per launch and forwards the user's choice. */
class SoftUpdateViewModel(
    private val controller: SoftUpdateController,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
) : ViewModel() {
    val state: StateFlow<SoftUpdateState> = controller.state

    private var shownLogged = false

    init {
        controller.check()
    }

    /** Called when the banner first appears on screen; logged once per launch. */
    fun onShown() {
        if (shownLogged) return
        shownLogged = true
        analytics.logEvent(AnalyticsEvent.SoftUpdateShown)
    }

    fun onUpdate() {
        analytics.logEvent(AnalyticsEvent.SoftUpdateAccepted)
        controller.startUpdate()
    }

    fun onRestart() {
        analytics.logEvent(AnalyticsEvent.SoftUpdateRestarted)
        controller.completeUpdate()
    }

    fun onLater() {
        analytics.logEvent(AnalyticsEvent.SoftUpdateLater)
        controller.dismiss()
    }
}
