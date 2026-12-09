package com.picmorrow.feature.review.domain

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.core.config.FeatureFlag
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText
import com.picmorrow.feature.review.domain.ReviewPromptPolicy.MinUseMillis
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class AskForReviewUseCaseTest {
    private val analytics = RecordingAnalyticsTracker()
    private var prompts = 0
    private var now = 0L

    @Test
    fun asksOnTheThirdTaskOnALaterDay() = runTest {
        val history = FakeHistory()
        val useCase = useCase(history)

        useCase.onTaskCompleted()
        useCase.onTaskCompleted()
        now = MinUseMillis
        useCase.onTaskCompleted()

        assertEquals(1, prompts)
        assertEquals(MinUseMillis, history.state.lastPromptAtMillis)
        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.ReviewPromptRequested(completedTasks = 3)), analytics.events)
    }

    @Test
    fun doesNotAskTooEarly() = runTest {
        val history = FakeHistory()
        val useCase = useCase(history)

        repeat(times = 5) { useCase.onTaskCompleted() }

        assertEquals(0, prompts)
        assertEquals(5, history.state.completedTasks)
        assertTrue(analytics.events.isEmpty())
    }

    @Test
    fun remoteConfigCanTurnItOff() = runTest {
        val history = FakeHistory(ReviewHistory(completedTasks = 5, firstCompletionAtMillis = 0))
        val useCase = useCase(history, enabled = false)
        now = MinUseMillis

        useCase.onTaskCompleted()

        assertEquals(0, prompts)
    }

    @Test
    fun remoteConfigSetsHowManyTasksComeFirst() = runTest {
        val useCase = useCase(FakeHistory(), minCompletedTasks = 1)

        useCase.onTaskCompleted()
        now = MinUseMillis
        useCase.onTaskCompleted()

        assertEquals(1, prompts)
    }

    @Test
    fun aBrokenStoreNeverThrows() = runTest {
        val useCase = useCase(FakeHistory(failure = IllegalStateException("Disk full")))

        useCase.onTaskCompleted()

        assertEquals(0, prompts)
    }

    @Test
    fun aCancelledSaveStaysCancelled() = runTest {
        val useCase = useCase(FakeHistory(failure = CancellationException("Screen closed")))

        assertFailsWith<CancellationException> { useCase.onTaskCompleted() }
        assertEquals(0, prompts)
    }

    @Test
    fun usesTheRealClockByDefault() = runTest {
        val useCase = AskForReviewUseCase(
            history = FakeHistory(ReviewHistory(completedTasks = 5, firstCompletionAtMillis = 0)),
            prompter = { prompts++ },
            featureFlags = FakeFlags(enabled = true, minCompletedTasks = 3),
            analytics = analytics,
        )

        useCase.onTaskCompleted()

        assertEquals(1, prompts)
    }

    private fun useCase(
        history: ReviewHistoryRepository,
        enabled: Boolean = true,
        minCompletedTasks: Long = 3,
    ) = AskForReviewUseCase(
        history = history,
        prompter = { prompts++ },
        featureFlags = FakeFlags(enabled, minCompletedTasks),
        analytics = analytics,
        currentTimeMillis = { now },
    )

    private class FakeHistory(
        var state: ReviewHistory = ReviewHistory(),
        private val failure: Exception? = null,
    ) : ReviewHistoryRepository {
        override suspend fun recordCompletion(nowMillis: Long): ReviewHistory {
            failure?.let { throw it }
            state = state.copy(
                completedTasks = state.completedTasks + 1,
                firstCompletionAtMillis = state.firstCompletionAtMillis ?: nowMillis,
            )
            return state
        }

        override suspend fun markPrompted(nowMillis: Long) {
            state = state.copy(lastPromptAtMillis = nowMillis)
        }
    }

    private class FakeFlags(private val enabled: Boolean, private val minCompletedTasks: Long) : FeatureFlags {
        override fun isEnabled(flag: FeatureFlag): Boolean =
            if (flag == FeatureFlag.ReviewPromptEnabled) enabled else flag.defaultValue

        override fun number(setting: RemoteNumber): Long =
            if (setting == RemoteNumber.ReviewPromptMinCompletedTasks) minCompletedTasks else setting.defaultValue

        override fun text(setting: RemoteText): String = setting.defaultValue

        override suspend fun refresh() = Unit
    }
}
