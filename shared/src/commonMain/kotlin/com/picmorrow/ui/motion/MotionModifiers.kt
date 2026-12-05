package com.picmorrow.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Squishes the element while it is pressed and springs it back on release. */
fun Modifier.pressBounce(
    interactionSource: InteractionSource,
    pressedScale: Float = PicmorrowMotion.PressedScale,
): Modifier = composed {
    val enabled = motionEnabled()
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) pressedScale else 1f,
        animationSpec = PicmorrowMotion.bouncy(),
        label = "pressBounce",
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Rises the element in from below with a slight tilt, delayed by its [index] so a list cascades.
 * Pass [play] = false for items that appear later (scrolling), so only the first screenful animates.
 */
fun Modifier.cascadeIn(index: Int, play: Boolean = true): Modifier = composed {
    val animate = play && motionEnabled()
    val progress = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (progress.value < 1f) {
            delay(index.coerceAtMost(PicmorrowMotion.MaxStaggeredItems) * PicmorrowMotion.StaggerMillis)
            progress.animateTo(1f, PicmorrowMotion.bouncy())
        }
    }
    graphicsLayer {
        val value = progress.value
        val remaining = 1f - value
        alpha = value.coerceIn(0f, 1f)
        translationY = remaining * CascadeOffset.toPx()
        rotationZ = remaining * CascadeTiltDegrees
        val scale = CascadeStartScale + (1f - CascadeStartScale) * value
        scaleX = scale
        scaleY = scale
    }
}

/** Shakes the element sideways each time [trigger] changes to a new non-null value (errors). */
fun Modifier.shakeOn(trigger: Any?): Modifier = composed {
    val offset = remember { Animatable(0f) }
    val enabled = motionEnabled()
    LaunchedEffect(trigger) {
        if (trigger != null && enabled) {
            offset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = ShakeDurationMillis
                    -ShakeDistance at 60
                    ShakeDistance at 120
                    -ShakeDistance * 0.6f at 180
                    ShakeDistance * 0.6f at 240
                    -ShakeDistance * 0.3f at 300
                },
            )
        }
    }
    graphicsLayer { translationX = offset.value * density }
}

/** Gives the element a playful wiggle whenever [selected] turns true (not on first show). */
fun Modifier.wiggleOnSelect(selected: Boolean): Modifier = composed {
    val rotation = remember { Animatable(0f) }
    val enabled = motionEnabled()
    val firstRun = remember { FirstRun() }
    LaunchedEffect(selected) {
        val isFirstRun = firstRun.consume()
        if (selected && enabled && !isFirstRun) {
            rotation.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = WiggleDurationMillis
                    -WiggleDegrees at 80
                    WiggleDegrees at 160
                    -WiggleDegrees * 0.5f at 240
                },
            )
        }
    }
    graphicsLayer { rotationZ = rotation.value }
}

/** Plain holder so an effect can tell its first launch apart without triggering recomposition. */
private class FirstRun {
    private var pending = true

    fun consume(): Boolean = pending.also { pending = false }
}

private val CascadeOffset = 48.dp
private const val CascadeTiltDegrees = -3f
private const val CascadeStartScale = 0.92f
private const val ShakeDurationMillis = 360
private const val ShakeDistance = 10f
private const val WiggleDurationMillis = 400
private const val WiggleDegrees = 12f
