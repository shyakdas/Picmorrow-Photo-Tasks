package com.picmorrow.feature.review.domain

import co.touchlab.kermit.Logger
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker
import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.core.crash.NoOpCrashReporter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.ExperimentalTime

/**
 * Counts completed tasks and, when [ReviewPromptPolicy] says so, asks the store for a rating a moment
 * after the task is ticked off, so the user sees it done first. Remote Config can turn it off
 * (`review_prompt_enabled`) or change how many tasks come first (`review_prompt_min_completed_tasks`).
 */
@Suppress("LongParameterList") // Defaults keep the tests short; Koin passes every dependency.
class AskForReviewUseCase(
    private val history: ReviewHistoryRepository,
    private val prompter: ReviewPrompter,
    private val featureFlags: FeatureFlags,
    private val analytics: AnalyticsTracker,
    private val currentTimeMillis: () -> Long = ::nowMillis,
    private val promptDelay: Duration = DefaultPromptDelay,
    private val crashReporter: CrashReporter = NoOpCrashReporter,
) : ReviewMoments {
    @Suppress("TooGenericExceptionCaught")
    override suspend fun onTaskCompleted() {
        try {
            val updated = history.recordCompletion(currentTimeMillis())
            val minCompletedTasks = featureFlags.number(RemoteNumber.ReviewPromptMinCompletedTasks)
            if (featureFlags.isEnabled(FeatureFlag.ReviewPromptEnabled) &&
                ReviewPromptPolicy.shouldAsk(updated, currentTimeMillis(), minCompletedTasks)
            ) {
                delay(promptDelay)
                history.markPrompted(currentTimeMillis())
                analytics.logEvent(AnalyticsEvent.ReviewPromptRequested(completedTasks = updated.completedTasks))
                prompter.requestReview()
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            // A review prompt is never worth breaking task completion for.
            Logger.withTag(LogTag).e(exception) { "Could not decide on a review prompt" }
            crashReporter.recordNonFatal(exception)
        }
    }

    private companion object {
        const val LogTag = "ReviewPrompt"
        val DefaultPromptDelay = 1_200.milliseconds
    }
}

@OptIn(ExperimentalTime::class)
private fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()
