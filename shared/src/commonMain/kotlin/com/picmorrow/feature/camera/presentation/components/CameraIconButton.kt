package com.picmorrow.feature.camera.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.ic_camera_flash_on
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun CameraIconButton(
    iconRes: DrawableResource,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val haptics = rememberHaptics()
    IconButton(
        onClick = {
            haptics.tick()
            onClick()
        },
        interactionSource = interactionSource,
        modifier = modifier.size(CAMERA_ICON_BUTTON_SIZE).pressBounce(interactionSource, pressedScale = PRESSED_SCALE),
    ) {
        // Swapping icons (flash on/off) pops the new one in with a little spin.
        AnimatedContent(
            targetState = iconRes,
            transitionSpec = {
                (scaleIn(PicmorrowMotion.bouncy(), initialScale = ICON_ENTER_SCALE) + fadeIn()) togetherWith
                    (scaleOut(targetScale = ICON_ENTER_SCALE) + fadeOut())
            },
            label = "cameraIcon",
        ) { shownIcon ->
            Icon(
                painter = painterResource(shownIcon),
                contentDescription = contentDescription,
                modifier = Modifier.size(CAMERA_TOP_ICON_SIZE),
                tint = Color.White,
            )
        }
    }
}

@Preview(
    name = "Camera icon button",
    showBackground = true,
    backgroundColor = 0xFF101010,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun CameraIconButtonPreview() {
    PicmorrowTheme(darkTheme = true) {
        Box(
            modifier = Modifier
                .background(CameraBackground)
                .padding(16.dp),
        ) {
            CameraIconButton(
                iconRes = Res.drawable.ic_camera_flash_on,
                contentDescription = "Flash on",
                onClick = {},
            )
        }
    }
}

private val CAMERA_ICON_BUTTON_SIZE = 40.dp
private val CAMERA_TOP_ICON_SIZE = 24.dp

private const val PRESSED_SCALE = 0.85f
private const val ICON_ENTER_SCALE = 0.4f
