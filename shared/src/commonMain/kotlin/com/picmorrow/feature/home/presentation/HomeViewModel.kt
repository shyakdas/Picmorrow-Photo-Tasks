package com.picmorrow.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.analytics.NoOpAnalyticsTracker
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import com.picmorrow.feature.home.domain.repository.AiIntroRepository
import com.picmorrow.feature.home.presentation.model.HomeContentState
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import com.picmorrow.feature.review.domain.NoReviewMoments
import com.picmorrow.feature.review.domain.ReviewMoments
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class HomeViewModel(
    private val repository: PhotoTaskListingRepository,
    private val aiIntroRepository: AiIntroRepository,
    private val analytics: AnalyticsTracker = NoOpAnalyticsTracker,
    private val reviewMoments: ReviewMoments = NoReviewMoments,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
) : ViewModel() {
    val contentState = combine(repository.observeActive(), repository.observeCompleted()) { active, completed ->
        HomeContentState(activeTasks = active, completedTasks = completed)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(SUBSCRIPTION_TIMEOUT_MILLIS),
        HomeContentState(isLoading = true),
    )

    private val _aiIntroVisible = MutableStateFlow(false)

    /** The "AI is on" sheet: shown once on its own, and again whenever the AI badge is tapped. */
    val aiIntroVisible: StateFlow<Boolean> = _aiIntroVisible.asStateFlow()

    init {
        viewModelScope.launch {
            val seen = readIntroSeen()
            if (!seen) {
                _aiIntroVisible.value = true
                analytics.logEvent(AnalyticsEvent.AiIntroShown(trigger = "auto"))
            }
        }
    }

    fun onNotificationPermissionResult(granted: Boolean) {
        analytics.logEvent(AnalyticsEvent.NotificationPermissionResult(granted))
    }

    fun showAiIntro() {
        _aiIntroVisible.value = true
        analytics.logEvent(AnalyticsEvent.AiIntroShown(trigger = "badge"))
    }

    @Suppress("TooGenericExceptionCaught")
    fun dismissAiIntro() {
        _aiIntroVisible.value = false
        analytics.logEvent(AnalyticsEvent.AiIntroDismissed)
        viewModelScope.launch {
            try {
                aiIntroRepository.markIntroSeen()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // Worst case the introduction shows once more on the next launch.
                Logger.withTag("HomeViewModel").e(exception) { "Failed to remember the AI introduction" }
                crashReporter.recordNonFatal(exception)
            }
        }
    }

    @OptIn(ExperimentalTime::class)
    @Suppress("TooGenericExceptionCaught")
    fun complete(id: Long) {
        viewModelScope.launch {
            try {
                repository.complete(id, Clock.System.now().toEpochMilliseconds())
                analytics.logEvent(AnalyticsEvent.TaskCompleted(source = AnalyticsEvent.Source.Home))
                reviewMoments.onTaskCompleted()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                // The task simply stays in the active list; an uncaught error here would crash the app.
                Logger.withTag("HomeViewModel").e(exception) { "Failed to complete task $id" }
                analytics.logEvent(AnalyticsEvent.TaskCompleteFailed(reason = "failed"))
                crashReporter.recordNonFatal(exception)
            }
        }
    }

    /** An unreadable settings file counts as "seen", so a broken store never nags on every launch. */
    @Suppress("TooGenericExceptionCaught")
    private suspend fun readIntroSeen(): Boolean =
        try {
            aiIntroRepository.introSeen.first()
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Logger.withTag("HomeViewModel").e(exception) { "Failed to read the AI introduction flag" }
            crashReporter.recordNonFatal(exception)
            true
        }

    private companion object {
        const val SUBSCRIPTION_TIMEOUT_MILLIS = 5_000L
    }
}
