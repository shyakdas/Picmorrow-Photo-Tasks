package com.picmorrow.feature.onboarding.presentation.model

import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.AnalyticsTracker

/**
 * Turns the welcome story's scroll position into onboarding funnel events: the start, each chapter
 * (numbered from 1) the first time it comes to rest, and the moment the start buttons are fully shown.
 * Each event is logged once per welcome screen, however often the user scrolls back and forth.
 */
class OnboardingFunnel(private val analytics: AnalyticsTracker) {
    private var started = false
    private val chaptersSeen = mutableSetOf<Int>()
    private var completed = false

    fun onStarted(layout: String) {
        if (started) return
        started = true
        analytics.logEvent(AnalyticsEvent.OnboardingStarted(layout))
    }

    fun onStoryPosition(progress: Float, actionsReveal: Float) {
        if (WelcomeStoryTimeline.isSettled(progress)) {
            val chapter = WelcomeStoryTimeline.chapterAt(progress) + 1
            if (chaptersSeen.add(chapter)) analytics.logEvent(AnalyticsEvent.OnboardingChapterViewed(chapter))
        }
        if (!completed && actionsReveal >= 1f) {
            completed = true
            analytics.logEvent(AnalyticsEvent.OnboardingStoryCompleted)
        }
    }

    companion object {
        const val LayoutStory = "story"
        const val LayoutHero = "hero"
    }
}
