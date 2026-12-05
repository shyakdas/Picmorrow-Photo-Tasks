@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.ic_empty_camera
import com.picmorrow.ui.motion.cascadeIn
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.theme.DarkEmptyIconBackground
import com.picmorrow.ui.theme.LightEmptyIconBackground
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun EmptyIcon(
    iconRes: DrawableResource,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
) {
    // Gently floats up and down, with a soft breathing scale, so the empty screen feels alive.
    val animate = motionEnabled()
    val float by rememberInfiniteTransition(label = "emptyIconFloat").animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(FLOAT_PERIOD_MILLIS, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "emptyIconFloatValue",
    )
    Surface(
        modifier = modifier
            .cascadeIn(index = 0)
            .graphicsLayer {
                if (animate) {
                    translationY = float * FLOAT_DISTANCE.toPx()
                    val scale = 1f + float * BREATH_SCALE
                    scaleX = scale
                    scaleY = scale
                }
            }
            .size(EMPTY_ICON_BACKGROUND_SIZE),
        shape = CircleShape,
        color = backgroundColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(EMPTY_ICON_SIZE),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview(name = "Empty Icon - Light", showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun EmptyIconLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(COMPONENT_PREVIEW_PADDING),
        ) {
            EmptyIcon(
                iconRes = Res.drawable.ic_empty_camera,
                backgroundColor = LightEmptyIconBackground,
            )
        }
    }
}

@Preview(name = "Empty Icon - Dark", showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun EmptyIconDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        Surface(
            color = MaterialTheme.colorScheme.background,
            modifier = Modifier.padding(COMPONENT_PREVIEW_PADDING),
        ) {
            EmptyIcon(
                iconRes = Res.drawable.ic_empty_camera,
                backgroundColor = DarkEmptyIconBackground,
            )
        }
    }
}

private val EMPTY_ICON_BACKGROUND_SIZE = 100.dp
private val EMPTY_ICON_SIZE = 36.dp
private val COMPONENT_PREVIEW_PADDING = 24.dp

private const val FLOAT_PERIOD_MILLIS = 1_600
private val FLOAT_DISTANCE = 6.dp
private const val BREATH_SCALE = 0.03f
