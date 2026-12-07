@file:Suppress("MagicNumber")

package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** The reminder chip slides out under the Polaroid and its clock spins to the time. */
internal fun DrawScope.drawReminderChip(story: WelcomeStoryDrawContext) {
    val enter = story.ease(story.window(story.lockIn, 0.3f, 0.6f))
    val alpha = enter * (1f - story.window(story.landing, 0.1f, 0.35f))
    if (alpha <= 0f) return
    val chipHeight = size.height * 0.1f
    val chipWidth = min(size.width * 0.74f, chipHeight * 6.5f)
    val centerY = min(
        polaroidPose(story).bottom + size.height * 0.04f + chipHeight / 2f + (1f - enter) * size.height * 0.04f,
        size.height - chipHeight * 0.6f,
    )
    val chip = Rect(Offset(size.width / 2f - chipWidth / 2f, centerY - chipHeight / 2f), Size(chipWidth, chipHeight))
    val corner = CornerRadius(chipHeight / 2f)
    drawRoundRect(Color.Black, chip.topLeft + Offset(0f, chipHeight * 0.08f), chip.size, corner, alpha = 0.14f * alpha)
    drawRoundRect(story.colors.card, chip.topLeft, chip.size, corner, alpha = alpha)
    drawClock(story, Offset(chip.left + chipHeight / 2f, chip.center.y), chipHeight * 0.32f, alpha)
    val fontPx = chipHeight * 0.34f
    with(story) {
        drawLineOfText(
            text = labels.reminder,
            topLeft = Offset(chip.left + chipHeight * 0.95f, chip.center.y - fontPx * 0.68f),
            maxWidth = chip.width - chipHeight * 1.2f,
            fontPx = fontPx,
            color = colors.cardText.copy(alpha = alpha),
        )
    }
}

private fun DrawScope.drawClock(story: WelcomeStoryDrawContext, center: Offset, radius: Float, alpha: Float) {
    val turn = story.ease(story.window(story.lockIn, 0.45f, 0.95f))
    drawCircle(story.colors.coral, radius, center, alpha = alpha)
    // The hour hand ends on six and the minute hand spins four times back to twelve: 6:00.
    drawClockHand(center, degrees = turn * 180f, length = radius * 0.5f, width = radius * 0.17f, alpha = alpha)
    drawClockHand(center, degrees = turn * 360f * 4f, length = radius * 0.74f, width = radius * 0.12f, alpha = alpha)
}

private fun DrawScope.drawClockHand(center: Offset, degrees: Float, length: Float, width: Float, alpha: Float) {
    val radians = degrees * PI.toFloat() / 180f
    val end = center + Offset(sin(radians) * length, -cos(radians) * length)
    drawLine(Color.White, center, end, width, cap = StrokeCap.Round, alpha = alpha)
}

/** The list makes room: two cards slide in, then the parking card settles under the landing Polaroid. */
internal fun DrawScope.drawTaskList(story: WelcomeStoryDrawContext) {
    if (story.landing <= 0f) return
    val layout = TaskListLayout(size)
    CARD_APPEAR_STARTS.forEachIndexed { index, start ->
        val appear = story.ease(story.window(story.landing, start, start + 0.3f))
        if (appear > 0f) drawTaskCard(story, layout, index, appear)
    }
}

private fun DrawScope.drawTaskCard(story: WelcomeStoryDrawContext, layout: TaskListLayout, index: Int, appear: Float) {
    val colors = story.colors
    val card = Rect(
        offset = Offset(layout.cardLeft, layout.cardTop(index) + (1f - appear) * size.height * 0.05f),
        size = Size(layout.cardWidth, layout.cardHeight),
    )
    val corner = CornerRadius(layout.cardHeight * 0.16f)
    drawRoundRect(colors.card, card.topLeft, card.size, corner, alpha = appear)
    val outline = Stroke(size.width * 0.004f)
    drawRoundRect(colors.ink, card.topLeft, card.size, corner, style = outline, alpha = appear * 0.5f)
    if (index > 0) {
        val tint = colors.categoryTints[index - 1]
        val thumbTopLeft = Offset(card.left + layout.padding, card.top + layout.padding)
        val thumbSize = Size(layout.thumb, layout.thumb)
        drawRoundRect(tint, thumbTopLeft, thumbSize, CornerRadius(layout.thumb * 0.12f), alpha = appear * 0.35f)
        drawCircle(tint, layout.thumb * 0.18f, thumbTopLeft + thumbSize.center, alpha = appear)
    }
    val textLeft = card.left + layout.padding * 2f + layout.thumb
    val textWidth = card.right - textLeft - layout.padding
    val fontPx = layout.cardHeight * 0.17f
    with(story) {
        drawLineOfText(
            text = labels.tasks[index],
            topLeft = Offset(textLeft, card.top + layout.padding),
            maxWidth = textWidth,
            fontPx = fontPx,
            color = colors.cardText.copy(alpha = appear),
        )
        if (index == 0) {
            val badgeHeight = fontPx * 1.5f
            val badge = Rect(
                offset = Offset(textLeft, card.bottom - layout.padding - badgeHeight),
                size = Size(min(textWidth, fontPx * 8f), badgeHeight),
            )
            drawRoundRect(colors.coral, badge.topLeft, badge.size, CornerRadius(badgeHeight / 2f), alpha = appear)
            drawCenteredText(labels.reminder, badge.center, fontPx * 0.78f, Color.White.copy(alpha = appear), true)
        } else {
            val barTop = card.bottom - layout.padding - fontPx * 0.6f
            val barSize = Size(textWidth * 0.55f, fontPx * 0.5f)
            drawRoundRect(colors.ink, Offset(textLeft, barTop), barSize, CornerRadius(fontPx), alpha = appear * 0.5f)
        }
    }
}

/** When each card starts sliding in during the landing: the parking card waits for its Polaroid. */
private val CARD_APPEAR_STARTS = listOf(0.6f, 0.25f, 0.35f)
