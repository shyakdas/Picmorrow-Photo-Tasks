@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_camera_content_description
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import com.picmorrow.ui.theme.CoralGradient
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeCameraFab(
    onTakePhotoClick: () -> Unit,
    showBottomBar: Boolean,
    modifier: Modifier = Modifier,
    visible: Boolean = true,
) {
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    // Pops in with a bounce (tab switch, scrolling back up) and shrinks away when hidden.
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = scaleIn(PicmorrowMotion.bouncy()) + fadeIn(),
        exit = scaleOut(PicmorrowMotion.snappy()) + fadeOut(),
    ) {
        CameraFab(
            onClick = {
                haptics.confirm()
                onTakePhotoClick()
            },
            showBottomBar = showBottomBar,
            interactionSource = interactionSource,
        )
    }
}

@Composable
private fun CameraFab(
    onClick: () -> Unit,
    showBottomBar: Boolean,
    interactionSource: MutableInteractionSource,
) {
    FloatingActionButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = Modifier
            .navigationBarsPadding()
            .padding(
                end = FAB_END_PADDING,
                bottom = if (showBottomBar) BOTTOM_BAR_HEIGHT + FAB_BOTTOM_SPACING else FAB_BOTTOM_SPACING,
            )
            .size(FAB_SIZE)
            .fabPulse()
            .pressBounce(interactionSource, pressedScale = FAB_PRESSED_SCALE),
        containerColor = Color.Transparent,
        contentColor = Color.White,
        shape = RoundedCornerShape(FAB_CORNER_RADIUS),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(CoralGradient),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.CameraAlt,
                contentDescription = stringResource(Res.string.active_camera_content_description),
                modifier = Modifier.size(FAB_ICON_SIZE),
            )
        }
    }
}

/** A soft sonar ring that keeps expanding out of the FAB, inviting the next photo. */
private fun Modifier.fabPulse(): Modifier = composed {
    if (!motionEnabled()) return@composed Modifier
    val color = MaterialTheme.colorScheme.primary
    val pulse by rememberInfiniteTransition(label = "fabPulse").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(PULSE_PERIOD_MILLIS, easing = LinearOutSlowInEasing)),
        label = "fabPulseValue",
    )
    Modifier.drawBehind {
        val grow = PULSE_MAX_GROWTH.toPx() * pulse
        drawRoundRect(
            color = color.copy(alpha = PULSE_START_ALPHA * (1f - pulse)),
            topLeft = Offset(-grow, -grow),
            size = Size(size.width + grow * 2, size.height + grow * 2),
            cornerRadius = CornerRadius(FAB_CORNER_RADIUS.toPx() + grow),
        )
    }
}

private val BOTTOM_BAR_HEIGHT = 72.dp
private const val PULSE_PERIOD_MILLIS = 2_200
private val PULSE_MAX_GROWTH = 14.dp
private const val PULSE_START_ALPHA = 0.35f
private val FAB_SIZE = 56.dp
private const val FAB_PRESSED_SCALE = 0.88f
private val FAB_ICON_SIZE = 28.dp
private val FAB_CORNER_RADIUS = 16.dp
private val FAB_END_PADDING = 22.dp
private val FAB_BOTTOM_SPACING = 20.dp
