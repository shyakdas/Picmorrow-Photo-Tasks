package com.picmorrow.feature.onboarding.presentation

import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WelcomeStoryTimelineTest {
    @Test
    fun clamp_keepsProgressInsideTheStory() {
        assertEquals(0f, WelcomeStoryTimeline.clamp(-2f))
        assertEquals(WelcomeStoryTimeline.LastProgress, WelcomeStoryTimeline.clamp(9f))
        assertEquals(1.5f, WelcomeStoryTimeline.clamp(1.5f))
    }

    @Test
    fun segment_mapsAWindowToZeroToOne() {
        assertEquals(0f, WelcomeStoryTimeline.segment(0.1f, start = 0.2f, end = 0.6f))
        assertEquals(0.5f, WelcomeStoryTimeline.segment(0.4f, start = 0.2f, end = 0.6f), absoluteTolerance = 0.0001f)
        assertEquals(1f, WelcomeStoryTimeline.segment(0.9f, start = 0.2f, end = 0.6f))
    }

    @Test
    fun chapterAt_picksTheNearestChapter() {
        assertEquals(0, WelcomeStoryTimeline.chapterAt(0.4f))
        assertEquals(1, WelcomeStoryTimeline.chapterAt(0.6f))
        assertEquals(3, WelcomeStoryTimeline.chapterAt(7f))
    }

    @Test
    fun captionAlpha_isFullOnAChapterAndHiddenBetweenChapters() {
        assertEquals(1f, WelcomeStoryTimeline.captionAlpha(2f))
        assertEquals(0f, WelcomeStoryTimeline.captionAlpha(1.5f))
        assertTrue(WelcomeStoryTimeline.captionAlpha(1.1f) in 0.6f..0.8f)
    }

    @Test
    fun nextChapter_advancesThenRevealsTheButtons() {
        assertEquals(1, WelcomeStoryTimeline.nextChapter(0f))
        assertEquals(2, WelcomeStoryTimeline.nextChapter(1.4f))
        assertEquals(4, WelcomeStoryTimeline.nextChapter(WelcomeStoryTimeline.LastProgress))
        assertEquals(4, WelcomeStoryTimeline.nextChapter(WelcomeStoryTimeline.ActionsProgress))
    }

    @Test
    fun actionsReveal_onlyAfterTheLastChapter() {
        assertEquals(0f, WelcomeStoryTimeline.actionsReveal(1f))
        assertEquals(0f, WelcomeStoryTimeline.actionsReveal(WelcomeStoryTimeline.LastProgress))
        assertEquals(0.5f, WelcomeStoryTimeline.actionsReveal(WelcomeStoryTimeline.LastProgress + 0.5f))
        assertEquals(1f, WelcomeStoryTimeline.actionsReveal(WelcomeStoryTimeline.ActionsProgress))
        assertEquals(WelcomeStoryTimeline.ActionsProgress, WelcomeStoryTimeline.clampScroll(9f))
    }

    @Test
    fun swipeTarget_movesOneStepAtMost() {
        // A hard flick forward from step 1 lands on step 2, not further.
        assertEquals(2, WelcomeStoryTimeline.swipeTarget(start = 1, position = 1.9f, velocity = 12f))
        assertEquals(0, WelcomeStoryTimeline.swipeTarget(start = 1, position = 0.95f, velocity = -5f))
        // A slow drag needs to pass a fifth of the way, or it springs back.
        assertEquals(1, WelcomeStoryTimeline.swipeTarget(start = 1, position = 1.1f, velocity = 0f))
        assertEquals(2, WelcomeStoryTimeline.swipeTarget(start = 1, position = 1.3f, velocity = 0f))
        assertEquals(1, WelcomeStoryTimeline.swipeTarget(start = 2, position = 1.7f, velocity = 0f))
        // It never leaves the story's range.
        assertEquals(0, WelcomeStoryTimeline.swipeTarget(start = 0, position = 0f, velocity = -9f))
        assertEquals(4, WelcomeStoryTimeline.swipeTarget(start = 4, position = 4f, velocity = 9f))
    }

    @Test
    fun isSettled_onlyOnWholeChapters() {
        assertTrue(WelcomeStoryTimeline.isSettled(2f))
        assertFalse(WelcomeStoryTimeline.isSettled(2.2f))
    }
}
