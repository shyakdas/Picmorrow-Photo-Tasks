package com.picmorrow.feature.camera.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.camera_capture_content_description
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun CameraCaptureButton(
    onCaptureClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentDescription = stringResource(Res.string.camera_capture_content_description)
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    // The inner disc squishes harder than the ring, like a real shutter key.
    val pressed by interactionSource.collectIsPressedAsState()
    val innerScale by animateFloatAsState(
        targetValue = if (pressed && motionEnabled()) INNER_PRESSED_SCALE else 1f,
        animationSpec = PicmorrowMotion.bouncy(),
    )

    Surface(
        onClick = {
            haptics.confirm()
            onCaptureClick()
        },
        interactionSource = interactionSource,
        modifier = modifier
            .size(CAPTURE_BUTTON_SIZE)
            .pressBounce(interactionSource)
            .semantics {
                this.contentDescription = contentDescription
            },
        shape = CircleShape,
        color = Color.Transparent,
        border = BorderStroke(CAPTURE_RING_WIDTH, Color.White),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(CAPTURE_BUTTON_INNER_SIZE)
                    .graphicsLayer {
                        scaleX = innerScale
                        scaleY = innerScale
                    }
                    .clip(CircleShape)
                    .background(Color.White),
            )
        }
    }
}

@Preview(
    name = "Camera capture button",
    showBackground = true,
    backgroundColor = 0xFF101010,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun CameraCaptureButtonPreview() {
    PicmorrowTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(CameraBackground)
                .padding(24.dp),
        ) {
            CameraCaptureButton(onCaptureClick = {})
        }
    }
}

private val CAPTURE_BUTTON_SIZE = 78.dp
private val CAPTURE_BUTTON_INNER_SIZE = 58.dp
private val CAPTURE_RING_WIDTH = 4.dp

private const val INNER_PRESSED_SCALE = 0.82f
