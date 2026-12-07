package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.animateScrollBy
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
 * buttons. Dragging up moves forward, the scroll settles on the nearest step when the finger lifts, and
 * [showNext] steps forward on tap.
 */
@Stable
class WelcomeStoryState(initialProgress: Float = 0f) {
    private var position by mutableFloatStateOf(WelcomeStoryTimeline.clampScroll(initialProgress))

    /** The story's chapter position; stays on the last chapter while the buttons come in. */
    val progress: Float get() = WelcomeStoryTimeline.clamp(position)

    /** How far the start buttons have come in, from 0 (hidden) to 1 (shown). */
    val actionsReveal: Float get() = WelcomeStoryTimeline.actionsReveal(position)

    /** Pixels of drag that move the story by one chapter; set from the scroll area's height. */
    internal var pixelsPerChapter: Float = DEFAULT_PIXELS_PER_CHAPTER

    internal val scrollableState = ScrollableState { delta ->
        val before = position
        // A drag up (negative delta) moves the story forward.
        position = WelcomeStoryTimeline.clampScroll(before - delta / pixelsPerChapter)
        (before - position) * pixelsPerChapter
    }

    /** Moves to the nearest chapter. Interrupted (and cancelled) as soon as the user drags again. */
    internal suspend fun settle(animate: Boolean) {
        goTo(position.roundToInt(), animate)
    }

    /** Moves to the next chapter, and after the last one brings in the start buttons. */
    suspend fun showNext(animate: Boolean) {
        goTo(WelcomeStoryTimeline.nextChapter(position), animate)
    }

    private suspend fun goTo(chapter: Int, animate: Boolean) {
        val distance = (chapter - position) * pixelsPerChapter
        if (distance == 0f) return
        val spec: AnimationSpec<Float> = if (animate) spring(stiffness = Spring.StiffnessMediumLow) else snap()
        scrollableState.animateScrollBy(value = -distance, animationSpec = spec)
    }

    private companion object {
        const val DEFAULT_PIXELS_PER_CHAPTER = 900f
    }
}

@Composable
fun rememberWelcomeStoryState(initialProgress: Float = 0f): WelcomeStoryState =
    remember { WelcomeStoryState(initialProgress) }

/**
 * Lets vertical drags anywhere in this area scrub the story, settles on a chapter after a fling, and
 * ticks a light haptic each time a chapter lands.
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
                // A new drag cancels a running settle; that only ends the child job.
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
        .scrollable(state = state.scrollableState, orientation = Orientation.Vertical)
}

/** A drag over this share of the scroll area's height moves one chapter. */
private const val DRAG_FRACTION_PER_CHAPTER = 0.55f
