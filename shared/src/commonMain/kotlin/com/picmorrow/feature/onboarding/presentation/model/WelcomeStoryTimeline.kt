package com.picmorrow.feature.onboarding.presentation.model

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * The welcome story's timeline. Scrolling moves one [progress] value from 0 to [LastProgress]; each whole
 * number is a chapter that rests on screen (the car park, the snap, the reminder, the list), and the
 * fractions in between are the transitions the stage draws. One more swipe past the last chapter moves the
 * scroll to [ActionsProgress], which reveals the start buttons. Everything here is pure so it can be tested.
 */
object WelcomeStoryTimeline {
    const val ChapterCount = 4
    const val LastProgress = (ChapterCount - 1).toFloat()

    /** The scroll position past the last chapter where the start buttons are fully shown. */
    const val ActionsProgress = LastProgress + 1f

    /** How far into a chapter's fade a caption is fully gone (0.5 would be the midpoint). */
    private const val CaptionFadeDistance = 0.35f

    fun clamp(progress: Float): Float = progress.coerceIn(0f, LastProgress)

    /** Clamps a scroll position, which can go one step past the story to reveal the buttons. */
    fun clampScroll(position: Float): Float = position.coerceIn(0f, ActionsProgress)

    /** How far the start buttons have come in (0 to 1) at scroll [position]. */
    fun actionsReveal(position: Float): Float = segment(position, LastProgress, ActionsProgress)

    /** Where [progress] sits inside the window [start]..[end], clamped to 0..1. */
    fun segment(progress: Float, start: Float, end: Float): Float =
        ((progress - start) / (end - start)).coerceIn(0f, 1f)

    /** The chapter whose caption is shown: the nearest whole step. */
    fun chapterAt(progress: Float): Int = clamp(progress).roundToInt()

    /** Captions fade out as you leave a chapter and back in as you reach the next one. */
    fun captionAlpha(progress: Float): Float {
        val clamped = clamp(progress)
        val distance = abs(clamped - clamped.roundToInt())
        return (1f - distance / CaptionFadeDistance).coerceIn(0f, 1f)
    }

    /** The step a "next" tap goes to: the following chapter, and after the last one the start buttons. */
    fun nextChapter(position: Float): Int {
        val next = floor(clampScroll(position) + SettleTolerance).toInt() + 1
        return next.coerceAtMost(ActionsProgress.toInt())
    }

    /**
     * The step a swipe that started on step [start] lands on: one step forward or back, never more.
     * A quick flick (a [velocity] in steps per second, positive is forward) moves one step its way;
     * a slow drag moves one step once it has gone past [SwipeDistance] of the way, otherwise it
     * springs back to [start].
     */
    fun swipeTarget(start: Int, position: Float, velocity: Float): Int {
        val target = when {
            velocity > SwipeVelocity -> start + 1
            velocity < -SwipeVelocity -> start - 1
            position - start > SwipeDistance -> start + 1
            start - position > SwipeDistance -> start - 1
            else -> start
        }
        return target.coerceIn(0, ActionsProgress.toInt())
    }

    /** True once [progress] rests on a chapter rather than between two. */
    fun isSettled(progress: Float): Boolean = abs(progress - progress.roundToInt()) < SettleTolerance

    fun lerp(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction

    private const val SettleTolerance = 0.001f

    /** Steps per second above which a lifted finger counts as a flick. */
    private const val SwipeVelocity = 0.6f

    /** Share of a step a slow drag must cover to move on to the next one. */
    private const val SwipeDistance = 0.2f
}
