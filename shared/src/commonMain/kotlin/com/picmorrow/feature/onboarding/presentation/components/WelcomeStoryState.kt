package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.onSizeChanged
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.rememberHaptics
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Holds the welcome story's scroll position. [progress] is the story's chapter position (0 to the last
 * chapter); one more swipe up past the last chapter fills [actionsReveal], which brings in the start
 * buttons. It pages like a pager: one swipe up moves exactly one step forward and one swipe down one
 * step back, however hard the flick, and [showNext] steps forward on tap.
 */
@Stable
class WelcomeStoryState(initialProgress: Float = 0f) {
    private var position by mutableFloatStateOf(WelcomeStoryTimeline.clampScroll(initialProgress))

    /** The step the current swipe started on; a swipe can't move the story more than one step from it. */
    private var swipeStart: Int? = null

    /** The story's chapter position; stays on the last chapter while the buttons come in. */
    val progress: Float get() = WelcomeStoryTimeline.clamp(position)

    /** How far the start buttons have come in, from 0 (hidden) to 1 (shown). */
    val actionsReveal: Float get() = WelcomeStoryTimeline.actionsReveal(position)

    /** Pixels of drag that move the story by one chapter; set from the scroll area's height. */
    internal var pixelsPerChapter: Float = DEFAULT_PIXELS_PER_CHAPTER

    internal val scrollableState = ScrollableState { delta ->
        val before = position
        val start = swipeStart ?: before.roundToInt().also { swipeStart = it }
        // A drag up (negative delta) moves the story forward, at most one step from where it started.
        position = WelcomeStoryTimeline.clampScroll(before - delta / pixelsPerChapter)
            .coerceIn(start - 1f, start + 1f)
        (before - position) * pixelsPerChapter
    }

    /** Snaps to the step a finished swipe points at: the next, the previous, or back where it began. */
    internal val flingBehavior = object : FlingBehavior {
        override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
            val start = swipeStart ?: position.roundToInt()
            // Scroll velocity is in pixels per second, negative when flicking up (forward).
            val target = WelcomeStoryTimeline.swipeTarget(start, position, -initialVelocity / pixelsPerChapter)
            try {
                animateTo(target, SwipeSpring)
            } finally {
                // A new swipe that interrupts this one starts from wherever the story is then.
                swipeStart = null
            }
            return 0f
        }
    }

    /** Moves to the nearest step, for a swipe that ended without a fling. */
    internal suspend fun settle(animate: Boolean) {
        goTo(position.roundToInt(), animate)
    }

    /** Moves to the next chapter, and after the last one brings in the start buttons. */
    suspend fun showNext(animate: Boolean) {
        goTo(WelcomeStoryTimeline.nextChapter(position), animate)
    }

    private suspend fun goTo(step: Int, animate: Boolean) {
        // Starting a scroll that moves nothing would wake the settle watcher again and loop.
        if (step.toFloat() == position) return
        swipeStart = position.roundToInt()
        try {
            scrollableState.scroll { animateTo(step, if (animate) SwipeSpring else snap()) }
        } finally {
            swipeStart = null
        }
    }

    private suspend fun ScrollScope.animateTo(step: Int, spec: AnimationSpec<Float>) {
        val distance = (step - position) * pixelsPerChapter
        if (distance == 0f) return
        var scrolled = 0f
        animate(initialValue = 0f, targetValue = distance, animationSpec = spec) { value, _ ->
            // Scrolling down (positive) moves the story back, so scroll by the negative distance.
            scrollBy(-(value - scrolled))
            scrolled = value
        }
    }

    private companion object {
        const val DEFAULT_PIXELS_PER_CHAPTER = 900f
        val SwipeSpring: AnimationSpec<Float> = spring(stiffness = Spring.StiffnessMediumLow)
    }
}

@Composable
fun rememberWelcomeStoryState(initialProgress: Float = 0f): WelcomeStoryState =
    remember { WelcomeStoryState(initialProgress) }

/**
 * Lets vertical swipes anywhere in this area page the story one step at a time, and ticks a light
 * haptic each time a step lands.
 */
fun Modifier.welcomeStoryScroll(state: WelcomeStoryState): Modifier = composed {
    val animate = motionEnabled()
    val haptics = rememberHaptics()
    LaunchedEffect(state, animate) {
        launch {
            snapshotFlow { state.scrollableState.isScrollInProgress }
                .distinctUntilChanged()
                // Skip the first "not scrolling" so a story opened mid-chapter is not snapped back.
                .drop(1)
                .filter { inProgress -> !inProgress }
                // Normally the fling already landed on a step; this catches a swipe cut short.
                .collect { launch { state.settle(animate) } }
        }
        snapshotFlow { WelcomeStoryTimeline.isSettled(state.progress + state.actionsReveal) }
            .distinctUntilChanged()
            .drop(1)
            .filter { settled -> settled }
            .collect { haptics.tick() }
    }
    Modifier
        .onSizeChanged { size ->
            if (size.height > 0) state.pixelsPerChapter = size.height * DRAG_FRACTION_PER_CHAPTER
        }
        .scrollable(
            state = state.scrollableState,
            orientation = Orientation.Vertical,
            flingBehavior = state.flingBehavior,
        )
}

/** A drag over this share of the scroll area's height moves one chapter. */
private const val DRAG_FRACTION_PER_CHAPTER = 0.4f
