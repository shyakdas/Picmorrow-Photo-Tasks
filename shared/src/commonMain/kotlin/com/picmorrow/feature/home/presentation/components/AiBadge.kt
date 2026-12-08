@file:Suppress("MagicNumber")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.resources.Res
import com.picmorrow.resources.home_ai_badge
import com.picmorrow.resources.home_ai_badge_content_description
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.pressBounce
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs

/**
 * A small "✦ AI" pill beside the home title that says on-device photo reading is on. The sparkle
 * twinkles now and then (still when motion is reduced) and a tap opens the "AI is on" sheet.
 */
@Composable
internal fun AiBadge(
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val description = stringResource(Res.string.home_ai_badge_content_description)
    Surface(
        onClick = onClick,
        modifier = modifier
            .testTag(AiBadgeTestTag)
            .semantics { contentDescription = description }
            .pressBounce(interactionSource),
        interactionSource = interactionSource,
        shape = CircleShape,
        color = accent.copy(alpha = BADGE_WASH_ALPHA),
        border = BorderStroke(BADGE_BORDER_WIDTH, accent.copy(alpha = BADGE_BORDER_ALPHA)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = BADGE_HORIZONTAL_PADDING, vertical = BADGE_VERTICAL_PADDING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                modifier = Modifier.size(BADGE_ICON_SIZE).twinkle(),
                tint = accent,
            )
            Spacer(Modifier.width(BADGE_ICON_GAP))
            Text(
                text = stringResource(Res.string.home_ai_badge),
                color = accent,
                fontSize = 12.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

/** A quick grow-and-turn of the sparkle, then a long rest, so it catches the eye without nagging. */
private fun Modifier.twinkle(): Modifier = composed {
    if (!motionEnabled()) return@composed Modifier
    val pulse = rememberInfiniteTransition(label = "aiTwinkle").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(TWINKLE_PERIOD_MILLIS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "aiTwinkleProgress",
    )
    graphicsLayer {
        // Only the first slice of each period moves: 0 -> 1 -> 0 as a bump.
        val active = (pulse.value / TWINKLE_ACTIVE_FRACTION).coerceAtMost(1f)
        val bump = if (active < 1f) 1f - abs(active * 2f - 1f) else 0f
        val scale = 1f + bump * TWINKLE_SCALE_BOOST
        scaleX = scale
        scaleY = scale
        rotationZ = bump * TWINKLE_DEGREES
    }
}

internal const val AiBadgeTestTag = "home_ai_badge"
private const val BADGE_WASH_ALPHA = 0.12f
private const val BADGE_BORDER_ALPHA = 0.35f
private val BADGE_BORDER_WIDTH = 1.dp
private val BADGE_HORIZONTAL_PADDING = 8.dp
private val BADGE_VERTICAL_PADDING = 4.dp
private val BADGE_ICON_SIZE = 14.dp
private val BADGE_ICON_GAP = 4.dp
private const val TWINKLE_PERIOD_MILLIS = 4_000
private const val TWINKLE_ACTIVE_FRACTION = 0.2f
private const val TWINKLE_SCALE_BOOST = 0.3f
private const val TWINKLE_DEGREES = 20f
