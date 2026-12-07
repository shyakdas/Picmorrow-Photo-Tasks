package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryColors
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline

/** The words drawn inside the illustration, resolved from string resources. */
@Immutable
data class WelcomeStoryLabels(
    val signLevel: String,
    val signBay: String,
    val photoCaption: String,
    val reminder: String,
    val tasks: List<String>,
)

/**
 * Everything one frame of the story needs. [snap], [lockIn] and [landing] are the 0..1 progress of the
 * three transitions: car park to Polaroid, Polaroid to reminder, reminder to list.
 */
internal class WelcomeStoryDrawContext(
    progress: Float,
    val colors: WelcomeStoryColors,
    val labels: WelcomeStoryLabels,
    private val textMeasurer: TextMeasurer,
) {
    val snap = WelcomeStoryTimeline.segment(progress, 0f, 1f)
    val lockIn = WelcomeStoryTimeline.segment(progress, 1f, 2f)
    val landing = WelcomeStoryTimeline.segment(progress, 2f, WelcomeStoryTimeline.LastProgress)

    /** The night tint comes in with the reminder and gives way to morning paper when the card lands. */
    val night = ease(WelcomeStoryTimeline.segment(lockIn, 0f, NIGHT_FADE_END))
    val morning = ease(WelcomeStoryTimeline.segment(landing, 0f, MORNING_FADE_END))
    val backdrop: Color = lerp(lerp(colors.coral, colors.evening, night), colors.paper, morning)

    fun ease(fraction: Float): Float = FastOutSlowInEasing.transform(fraction)

    fun window(value: Float, start: Float, end: Float): Float = WelcomeStoryTimeline.segment(value, start, end)

    /** Draws one line of text centered on [center], at [fontPx] pixels regardless of the font scale. */
    fun DrawScope.drawCenteredText(
        text: String,
        center: Offset,
        fontPx: Float,
        color: Color,
        bold: Boolean = false,
    ) {
        val layout = textMeasurer.measure(
            text = text,
            style = TextStyle(color = color, fontSize = fontPx.toDp().toSp(), fontWeight = weight(bold)),
            maxLines = 1,
            softWrap = false,
        )
        drawText(layout, topLeft = center - Offset(layout.size.width / 2f, layout.size.height / 2f))
    }

    /** Draws one bold line of text starting at [topLeft], cut with an ellipsis past [maxWidth]. */
    fun DrawScope.drawLineOfText(
        text: String,
        topLeft: Offset,
        maxWidth: Float,
        fontPx: Float,
        color: Color,
    ) {
        val layout = textMeasurer.measure(
            text = text,
            style = TextStyle(color = color, fontSize = fontPx.toDp().toSp(), fontWeight = FontWeight.Bold),
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            constraints = Constraints(maxWidth = maxWidth.toInt().coerceAtLeast(1)),
        )
        drawText(layout, topLeft = topLeft)
    }

    private fun weight(bold: Boolean): FontWeight = if (bold) FontWeight.Bold else FontWeight.Medium

    private companion object {
        const val NIGHT_FADE_END = 0.6f
        const val MORNING_FADE_END = 0.5f
    }
}
