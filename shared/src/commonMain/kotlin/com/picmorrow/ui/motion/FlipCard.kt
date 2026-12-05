package com.picmorrow.ui.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * A card with two faces that turns over in 3D when [flipped] changes. The back face is mirrored so
 * it reads correctly once the card has turned. With reduced motion the faces simply swap.
 */
@Composable
fun FlipCard(
    flipped: Boolean,
    modifier: Modifier = Modifier,
    back: @Composable () -> Unit,
    front: @Composable () -> Unit,
) {
    val animate = motionEnabled()
    val rotation by animateFloatAsState(
        targetValue = if (flipped) HalfTurn else 0f,
        animationSpec = if (animate) spring(dampingRatio = FlipDamping, stiffness = FlipStiffness) else spring(),
        label = "flipCard",
    )
    val shownRotation = if (animate) {
        rotation
    } else if (flipped) {
        HalfTurn
    } else {
        0f
    }
    Box(
        modifier = modifier.graphicsLayer {
            rotationY = shownRotation
            cameraDistance = FlipCameraDistance * density
        },
    ) {
        if (shownRotation <= QuarterTurn) {
            front()
        } else {
            Box(Modifier.graphicsLayer { rotationY = HalfTurn }) { back() }
        }
    }
}

private const val HalfTurn = 180f
private const val QuarterTurn = 90f
private const val FlipDamping = 0.6f
private const val FlipStiffness = 120f
private const val FlipCameraDistance = 16f
