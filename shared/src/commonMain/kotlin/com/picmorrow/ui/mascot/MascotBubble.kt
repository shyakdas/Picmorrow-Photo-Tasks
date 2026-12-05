package com.picmorrow.ui.mascot

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.mascot_got_it
import com.picmorrow.resources.mascot_wow
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.motionEnabled
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Kai's speech bubble. It pops out of his head with an overshoot and a little tilt each time a new
 * cheer arrives, and reads its text out politely to screen readers.
 */
@Composable
internal fun MascotBubble(cheer: MascotCheer, modifier: Modifier = Modifier) {
    val animate = motionEnabled()
    val pop = remember(cheer.id) { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(cheer.id) {
        if (pop.value < 1f) {
            delay(BUBBLE_DELAY_MILLIS)
            pop.animateTo(1f, PicmorrowMotion.bouncy())
        }
    }
    Surface(
        shape = RoundedCornerShape(BUBBLE_CORNER),
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = BUBBLE_ELEVATION,
        modifier = modifier
            .graphicsLayer {
                val value = pop.value
                scaleX = value
                scaleY = value
                alpha = value.coerceIn(0f, 1f)
                rotationZ = (1f - value) * BUBBLE_TILT_DEGREES
                transformOrigin = TransformOrigin(BUBBLE_ORIGIN_X, 1f)
            }
            .semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        Text(
            text = cheer.bubbleText(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = BUBBLE_HORIZONTAL_PADDING, vertical = BUBBLE_VERTICAL_PADDING),
        )
    }
}

@Composable
private fun MascotCheer.bubbleText(): String = when (clip) {
    KaiClip.GotIt -> stringResource(Res.string.mascot_got_it)
    KaiClip.Wow -> stringResource(Res.string.mascot_wow)
    KaiClip.Hello -> ""
}

private const val BUBBLE_DELAY_MILLIS = 180L
private const val BUBBLE_TILT_DEGREES = -14f
private const val BUBBLE_ORIGIN_X = 0.2f
private val BUBBLE_CORNER = 18.dp
private val BUBBLE_ELEVATION = 6.dp
private val BUBBLE_HORIZONTAL_PADDING = 16.dp
private val BUBBLE_VERTICAL_PADDING = 10.dp
