package com.picmorrow.feature.onboarding.presentation

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.RecordingAnalyticsTracker
import com.picmorrow.feature.onboarding.presentation.model.OnboardingFunnel
import kotlin.test.Test
import kotlin.test.assertEquals

class OnboardingFunnelTest {
    private val analytics = RecordingAnalyticsTracker()
    private val funnel = OnboardingFunnel(analytics)

    @Test
    fun logsStartEachChapterOnceAndCompletion() {
        funnel.onStarted(OnboardingFunnel.LayoutStory)
        funnel.onStarted(OnboardingFunnel.LayoutStory)
        listOf(0f, 0.5f, 1f, 2f, 1f, 3f).forEach { funnel.onStoryPosition(it, actionsReveal = 0f) }
        funnel.onStoryPosition(3f, actionsReveal = 0.5f)
        funnel.onStoryPosition(3f, actionsReveal = 1f)
        funnel.onStoryPosition(3f, actionsReveal = 1f)

        assertEquals(
            listOf<AnalyticsEvent>(
                AnalyticsEvent.OnboardingStarted("story"),
                AnalyticsEvent.OnboardingChapterViewed(1),
                AnalyticsEvent.OnboardingChapterViewed(2),
                AnalyticsEvent.OnboardingChapterViewed(3),
                AnalyticsEvent.OnboardingChapterViewed(4),
                AnalyticsEvent.OnboardingStoryCompleted,
            ),
            analytics.events,
        )
    }

    @Test
    fun heroLayoutIsNamed() {
        funnel.onStarted(OnboardingFunnel.LayoutHero)

        assertEquals(listOf<AnalyticsEvent>(AnalyticsEvent.OnboardingStarted("hero")), analytics.events)
    }
}
