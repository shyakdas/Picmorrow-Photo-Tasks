package com.picmorrow.feature.onboarding.presentation.model

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * The welcome story's timeline. Scrolling moves one [progress] value from 0 to [LastProgress]; each whole
 * number is a chapter that rests on screen (the car park, the snap, the reminder, the list), and the
 * fractions in between are the transitions the stage draws. Everything here is pure so it can be tested.
 */
object WelcomeStoryTimeline {
    const val ChapterCount = 4
    const val LastProgress = (ChapterCount - 1).toFloat()

    /** How far into a chapter's fade a caption is fully gone (0.5 would be the midpoint). */
    private const val CaptionFadeDistance = 0.35f

    fun clamp(progress: Float): Float = progress.coerceIn(0f, LastProgress)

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

    /** The chapter a "next" tap goes to: the following one, or back to the start after the last. */
    fun nextChapter(progress: Float): Int {
        val next = floor(clamp(progress) + SettleTolerance).toInt() + 1
        return if (next > LastProgress) 0 else next
    }

    /** True once [progress] rests on a chapter rather than between two. */
    fun isSettled(progress: Float): Boolean = abs(progress - progress.roundToInt()) < SettleTolerance

    fun lerp(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction

    private const val SettleTolerance = 0.001f
}
