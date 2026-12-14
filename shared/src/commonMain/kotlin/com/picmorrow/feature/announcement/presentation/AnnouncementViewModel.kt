package com.picmorrow.feature.announcement.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.feature.announcement.domain.Announcement
import com.picmorrow.feature.announcement.domain.DismissedAnnouncementRepository
import com.picmorrow.feature.announcement.domain.ReadAnnouncementUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Drives the announcement banner: shows what Remote Config holds (first the values already on the
 * device, then fresh ones), unless the user closed that announcement before.
 */
class AnnouncementViewModel(
    private val readAnnouncement: ReadAnnouncementUseCase,
    private val featureFlags: FeatureFlags,
    private val repository: DismissedAnnouncementRepository,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
) : ViewModel() {
    private val current = MutableStateFlow(readAnnouncement())
    private var shownId: String? = null

    val announcement: StateFlow<Announcement?> =
        combine(current, repository.dismissedId) { announcement, dismissedId ->
            announcement?.takeIf { it.id != dismissedId }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)

    init {
        viewModelScope.launch {
            refreshRemoteSettings()
            current.value = readAnnouncement()
        }
    }

    /** Called when the banner appears; logged once per announcement and launch. */
    fun onShown(announcement: Announcement) {
        if (shownId == announcement.id) return
        shownId = announcement.id
        analytics.logEvent(AnalyticsEvent.AnnouncementShown(announcement.id))
    }

    fun onLinkOpened(announcement: Announcement) {
        analytics.logEvent(AnalyticsEvent.AnnouncementLinkOpened(announcement.id))
    }

    @Suppress("TooGenericExceptionCaught")
    fun onDismiss(announcement: Announcement) {
        analytics.logEvent(AnalyticsEvent.AnnouncementDismissed(announcement.id))
        viewModelScope.launch {
            try {
                repository.dismiss(announcement.id)
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Logger.withTag(LogTag).w(exception) { "Could not save the dismissed announcement" }
                crashReporter.recordNonFatal(exception)
            }
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun refreshRemoteSettings() {
        try {
            featureFlags.refresh()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Logger.withTag(LogTag).w(exception) { "Could not refresh remote settings" }
        }
    }

    private companion object {
        const val LogTag = "Announcement"
    }
}
