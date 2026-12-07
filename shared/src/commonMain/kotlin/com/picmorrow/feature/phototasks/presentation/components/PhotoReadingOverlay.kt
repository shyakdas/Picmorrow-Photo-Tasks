@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.domain.reading.PhotoReading
import com.picmorrow.feature.phototasks.domain.reading.ReadTextLine
import com.picmorrow.feature.phototasks.presentation.model.PhotoReadingUiState
import com.picmorrow.ui.motion.motionEnabled
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * The visible "AI is reading" moment drawn over the photo. While the device reads the text, a light
 * band with a bright leading edge sweeps down the photo and the edge glows. When text is found, each
 * line lights up with a glowing outline, top to bottom, in the place it was found; then [onRevealed]
 * fires so the form can fill itself in, and the outlines fade away. Draws nothing when [state] is
 * idle, and skips straight to [onRevealed] when motion is reduced.
 */
@Composable
fun PhotoReadingOverlay(
    state: PhotoReadingUiState,
    modifier: Modifier = Modifier,
    onRevealed: () -> Unit = {},
) {
    val animate = motionEnabled()
    val currentOnRevealed by rememberUpdatedState(onRevealed)
    val sweep = remember { Animatable(0f) }
    val sweepAlpha = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    val outlineAlpha = remember { Animatable(1f) }

    val isReading = state == PhotoReadingUiState.Reading
    LaunchedEffect(isReading, animate) {
        if (!isReading || !animate) return@LaunchedEffect
        sweepAlpha.snapTo(1f)
        while (true) {
            sweep.snapTo(0f)
            sweep.animateTo(1f, tween(SWEEP_MILLIS, easing = FastOutSlowInEasing))
        }
    }

    val found = state as? PhotoReadingUiState.Found
    LaunchedEffect(found) {
        if (found == null) {
            if (state == PhotoReadingUiState.NothingFound) sweepAlpha.animateTo(0f, tween(FADE_MILLIS))
            return@LaunchedEffect
        }
        if (!animate) {
            currentOnRevealed()
            return@LaunchedEffect
        }
        // Let the current pass of the sweep reach the bottom, so even an instant result is "read".
        if (sweepAlpha.value > 0f && sweep.value < 1f) {
            sweep.animateTo(1f, tween(((1f - sweep.value) * SWEEP_MILLIS).toInt(), easing = LinearEasing))
        }
        launch { sweepAlpha.animateTo(0f, tween(FADE_MILLIS)) }
        val lineCount = found.reading.lines.size.coerceAtLeast(1)
        reveal.snapTo(0f)
        reveal.animateTo(1f, tween(REVEAL_BASE_MILLIS + lineCount * REVEAL_PER_LINE_MILLIS, easing = LinearEasing))
        currentOnRevealed()
        delay(OUTLINE_HOLD_MILLIS)
        outlineAlpha.animateTo(0f, tween(OUTLINE_FADE_MILLIS))
    }

    Canvas(modifier = modifier) {
        if (!animate) return@Canvas
        val sweepOpacity = sweepAlpha.value
        if (sweepOpacity > 0f) drawSweep(sweep.value, sweepOpacity)
        if (found != null && outlineAlpha.value > 0f) {
            drawLineOutlines(found.reading, reveal.value, outlineAlpha.value)
        }
    }
}

private fun DrawScope.drawSweep(progress: Float, opacity: Float) {
    val edgeY = size.height * progress
    val bandHeight = size.height * BAND_HEIGHT_FRACTION
    drawRect(
        brush = Brush.verticalGradient(
            0f to Color.Transparent,
            0.85f to ReadingCoral.copy(alpha = BAND_ALPHA * opacity),
            1f to Color.White.copy(alpha = EDGE_ALPHA * opacity),
            startY = edgeY - bandHeight,
            endY = edgeY,
        ),
        topLeft = Offset(0f, edgeY - bandHeight),
        size = Size(size.width, bandHeight),
    )
    drawLine(
        color = Color.White.copy(alpha = opacity),
        start = Offset(0f, edgeY),
        end = Offset(size.width, edgeY),
        strokeWidth = EDGE_LINE_WIDTH.toPx(),
    )
    // A soft coral-to-violet glow around the frame while the reading runs.
    drawRoundRect(
        brush = Brush.linearGradient(listOf(ReadingCoral, ReadingViolet, ReadingCoral)),
        alpha = (FRAME_GLOW_MIN + FRAME_GLOW_RANGE * progress) * opacity,
        cornerRadius = CornerRadius(FRAME_CORNER.toPx()),
        style = Stroke(width = FRAME_GLOW_WIDTH.toPx()),
    )
}

private fun DrawScope.drawLineOutlines(reading: PhotoReading, reveal: Float, opacity: Float) {
    val lines = reading.lines.sortedBy { it.top }
    val corner = CornerRadius(OUTLINE_CORNER.toPx())
    val padding = OUTLINE_PADDING.toPx()
    lines.forEachIndexed { index, line ->
        val lineAlpha = ((reveal * lines.size - index) * REVEAL_SHARPNESS).coerceIn(0f, 1f) * opacity
        if (lineAlpha <= 0f) return@forEachIndexed
        val box = mapToView(line, reading.imageAspectRatio, size).inflate(padding)
        if (box.width <= 0f || box.height <= 0f) return@forEachIndexed
        drawRoundRect(
            color = Color.White.copy(alpha = OUTLINE_FILL_ALPHA * lineAlpha),
            topLeft = box.topLeft,
            size = box.size,
            cornerRadius = corner,
        )
        drawRoundRect(
            color = ReadingCoral.copy(alpha = OUTLINE_GLOW_ALPHA * lineAlpha),
            topLeft = box.topLeft,
            size = box.size,
            cornerRadius = corner,
            style = Stroke(width = OUTLINE_GLOW_WIDTH.toPx()),
        )
        drawRoundRect(
            color = Color.White.copy(alpha = lineAlpha),
            topLeft = box.topLeft,
            size = box.size,
            cornerRadius = corner,
            style = Stroke(width = OUTLINE_WIDTH.toPx()),
        )
    }
}

/** Maps a line's fractional box onto a view that shows the photo with `ContentScale.Crop`. */
internal fun mapToView(line: ReadTextLine, imageAspectRatio: Float, viewSize: Size): Rect {
    val viewAspectRatio = viewSize.width / viewSize.height
    val shownWidth: Float
    val shownHeight: Float
    if (imageAspectRatio > viewAspectRatio) {
        shownHeight = viewSize.height
        shownWidth = viewSize.height * imageAspectRatio
    } else {
        shownWidth = viewSize.width
        shownHeight = viewSize.width / imageAspectRatio
    }
    val offsetX = (viewSize.width - shownWidth) / 2f
    val offsetY = (viewSize.height - shownHeight) / 2f
    return Rect(
        left = offsetX + line.left * shownWidth,
        top = offsetY + line.top * shownHeight,
        right = offsetX + line.right * shownWidth,
        bottom = offsetY + line.bottom * shownHeight,
    )
}

private val ReadingCoral = Color(0xFFFF7056)
private val ReadingViolet = Color(0xFF9B7BFF)
private const val SWEEP_MILLIS = 1_100
private const val FADE_MILLIS = 300
private const val REVEAL_BASE_MILLIS = 300
private const val REVEAL_PER_LINE_MILLIS = 90
private const val OUTLINE_HOLD_MILLIS = 1_600L
private const val OUTLINE_FADE_MILLIS = 600
private const val REVEAL_SHARPNESS = 2f
private const val BAND_HEIGHT_FRACTION = 0.28f
private const val BAND_ALPHA = 0.35f
private const val EDGE_ALPHA = 0.6f
private const val FRAME_GLOW_MIN = 0.45f
private const val FRAME_GLOW_RANGE = 0.4f
private const val OUTLINE_FILL_ALPHA = 0.16f
private const val OUTLINE_GLOW_ALPHA = 0.55f
private val EDGE_LINE_WIDTH = 2.dp
private val FRAME_GLOW_WIDTH = 6.dp
private val FRAME_CORNER = 14.dp
private val OUTLINE_CORNER = 6.dp
private val OUTLINE_PADDING = 3.dp
private val OUTLINE_WIDTH = 1.5.dp
private val OUTLINE_GLOW_WIDTH = 5.dp
