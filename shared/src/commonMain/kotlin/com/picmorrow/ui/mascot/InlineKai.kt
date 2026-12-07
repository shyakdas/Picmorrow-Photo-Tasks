package com.picmorrow.ui.mascot

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.motionEnabled

/**
 * Kai as part of a screen (the empty home). He drops in with a bounce, waves, and when a screen
 * cheers he plays that clip right here with his bubble above his head, so the overlay Kai stays away.
 */
@Composable
fun InlineKai(size: Dp, modifier: Modifier = Modifier) {
    val controller = LocalMascot.current
    DisposableEffect(controller) {
        controller.attachInlineHost()
        onDispose { controller.detachInlineHost() }
    }
    val cheer = controller.cheer
    val animate = motionEnabled()
    val drop = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(Unit) {
        if (drop.value < 1f) drop.animateTo(1f, PicmorrowMotion.bouncy())
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.graphicsLayer {
            val value = drop.value
            val remaining = 1f - value
            translationY = remaining * -DROP_DISTANCE.toPx()
            val scale = DROP_START_SCALE + (1f - DROP_START_SCALE) * value
            scaleX = scale
            scaleY = scale
            alpha = value.coerceIn(0f, 1f)
            transformOrigin = TransformOrigin(CENTER, 1f)
        },
    ) {
        // Keying on the cheer restarts the clip for each new cheer and returns to the wave after.
        key(cheer?.id) {
            KaiMascot(clip = cheer?.clip ?: KaiClip.Hello, modifier = Modifier.size(size))
        }
        if (cheer != null) {
            MascotBubble(
                cheer = cheer,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = -BUBBLE_LIFT),
            )
        }
    }
}

private const val DROP_START_SCALE = 0.5f
private const val CENTER = 0.5f
private val DROP_DISTANCE = 120.dp
private val BUBBLE_LIFT = 24.dp
