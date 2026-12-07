package com.picmorrow.feature.onboarding.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.welcome_story_next
import com.picmorrow.ui.motion.motionEnabled
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

/**
 * A double chevron that bobs upward under the story, so it is clear that swiping up continues. It fades
 * and folds away as the start buttons come in, and a tap on it shows the next step too.
 */
@Composable
fun WelcomeSwipeUpArrow(
    state: WelcomeStoryState,
    modifier: Modifier = Modifier,
) {
    val animate = motionEnabled()
    val scope = rememberCoroutineScope()
    val color = MaterialTheme.colorScheme.primary
    val bob by rememberInfiniteTransition(label = "swipe-up-arrow").animateFloat(
        initialValue = 0f,
        targetValue = if (animate) 1f else 0f,
        animationSpec = infiniteRepeatable(tween(BOB_MILLIS, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val height = (placeable.height * (1f - state.actionsReveal)).roundToInt()
                layout(placeable.width, height) { placeable.place(0, 0) }
            }
            .graphicsLayer { alpha = 1f - state.actionsReveal },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            modifier = Modifier
                .size(ARROW_SIZE)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    onClickLabel = stringResource(Res.string.welcome_story_next),
                    role = Role.Button,
                ) { scope.launch { state.showNext(animate) } }
                .graphicsLayer { translationY = -bob * BOB_DISTANCE.toPx() },
        ) {
            drawChevron(color, top = size.height * UPPER_CHEVRON_TOP, alpha = UPPER_CHEVRON_ALPHA)
            drawChevron(color, top = size.height * LOWER_CHEVRON_TOP, alpha = 1f)
        }
    }
}

private fun DrawScope.drawChevron(color: Color, top: Float, alpha: Float) {
    val halfWidth = size.width * CHEVRON_HALF_WIDTH
    val height = size.height * CHEVRON_HEIGHT
    val tip = Offset(size.width / 2f, top)
    val stroke = CHEVRON_STROKE.toPx()
    val tinted = color.copy(alpha = color.alpha * alpha)
    drawLine(tinted, Offset(tip.x - halfWidth, top + height), tip, stroke, StrokeCap.Round)
    drawLine(tinted, Offset(tip.x + halfWidth, top + height), tip, stroke, StrokeCap.Round)
}

private val ARROW_SIZE = 36.dp
private val BOB_DISTANCE = 6.dp
private val CHEVRON_STROKE = 3.dp
private const val BOB_MILLIS = 700
private const val CHEVRON_HALF_WIDTH = 0.28f
private const val CHEVRON_HEIGHT = 0.22f
private const val UPPER_CHEVRON_TOP = 0.2f
private const val LOWER_CHEVRON_TOP = 0.48f
private const val UPPER_CHEVRON_ALPHA = 0.5f
