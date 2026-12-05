package com.picmorrow.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/**
 * A coral check orb that arcs from the middle of the screen to [target] (for example the Completed
 * tab) and shrinks as it goes, then calls [onLanded]. Fires on each new [trigger] above zero.
 */
@Composable
fun CompletionFlight(
    trigger: Int,
    color: Color,
    target: (Size) -> Offset,
    modifier: Modifier = Modifier,
    onLanded: () -> Unit = {},
) {
    val enabled = motionEnabled()
    val progress = remember { Animatable(1f) }
    val currentOnLanded by rememberUpdatedState(onLanded)
    LaunchedEffect(trigger) {
        if (trigger <= 0) return@LaunchedEffect
        if (enabled) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(FLIGHT_MILLIS, easing = FastOutSlowInEasing))
        }
        currentOnLanded()
    }
    Canvas(modifier = modifier) {
        val t = progress.value
        if (t >= 1f || trigger <= 0) return@Canvas
        val start = Offset(size.width / 2f, size.height * START_HEIGHT_FRACTION)
        val end = target(size)
        // Quadratic Bezier with the control point lifted above both ends, for a throw-like arc.
        val control = Offset((start.x + end.x) / 2f, minOf(start.y, end.y) - size.height * ARC_LIFT_FRACTION)
        val inverse = 1f - t
        val position = start * (inverse * inverse) + control * (2f * inverse * t) + end * (t * t)
        val radius = ORB_RADIUS.toPx() * (1f - t * SHRINK_FRACTION)
        drawCircle(color = color, radius = radius, center = position)
        val check = Path().apply {
            moveTo(position.x - radius * CHECK_LEFT_X, position.y)
            lineTo(position.x - radius * CHECK_MID_X, position.y + radius * CHECK_MID_Y)
            lineTo(position.x + radius * CHECK_RIGHT_X, position.y - radius * CHECK_RIGHT_Y)
        }
        drawPath(check, Color.White, style = Stroke(width = radius * CHECK_STROKE, cap = StrokeCap.Round))
    }
}

private const val FLIGHT_MILLIS = 700
private const val START_HEIGHT_FRACTION = 0.4f
private const val ARC_LIFT_FRACTION = 0.12f
private val ORB_RADIUS = 28.dp
private const val SHRINK_FRACTION = 0.65f
private const val CHECK_LEFT_X = 0.45f
private const val CHECK_MID_X = 0.1f
private const val CHECK_MID_Y = 0.35f
private const val CHECK_RIGHT_X = 0.45f
private const val CHECK_RIGHT_Y = 0.35f
private const val CHECK_STROKE = 0.18f
