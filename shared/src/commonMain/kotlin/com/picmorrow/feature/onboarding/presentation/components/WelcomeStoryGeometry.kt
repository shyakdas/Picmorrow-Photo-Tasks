@file:Suppress("MagicNumber")

package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size

/** Where the Polaroid is: it lifts after the shutter, rises for the reminder, then flies into the list. */
internal class PolaroidPose(
    val center: Offset,
    val width: Float,
    val height: Float,
    val scale: Float,
    val rotation: Float,
    val lift: Float,
) {
    val bottom: Float get() = center.y + height * scale / 2f
}

/** Where the three task cards sit once the story lands: full width, high enough to leave Kai's corner free. */
internal class TaskListLayout(size: Size) {
    val cardLeft = size.width * 0.06f
    val cardWidth = size.width * 0.88f
    val cardHeight = size.height * 0.17f
    val padding = cardHeight * 0.14f
    val thumb = cardHeight - padding * 2f
    private val top = size.height * 0.07f
    private val gap = size.height * 0.04f

    fun cardTop(index: Int): Float = top + index * (cardHeight + gap)

    fun thumbCenter(index: Int): Offset = Offset(cardLeft + padding + thumb / 2f, cardTop(index) + cardHeight / 2f)
}
