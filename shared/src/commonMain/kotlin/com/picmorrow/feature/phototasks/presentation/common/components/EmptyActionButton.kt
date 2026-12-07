@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskEmptyStateConfig
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.CoralGradient
import com.picmorrow.ui.theme.PicmorrowTheme
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun EmptyActionButton(
    config: PhotoTaskEmptyStateConfig,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    // A round camera-only button: the big icon reads better than a small icon next to a label.
    Button(
        onClick = onActionClick,
        modifier = modifier
            .size(EMPTY_BUTTON_SIZE)
            .pressBounce(interactionSource)
            .shadow(GLOW_ELEVATION, CircleShape, ambientColor = Coral, spotColor = Coral),
        interactionSource = interactionSource,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = Color.White,
        ),
        contentPadding = PaddingValues(),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().background(CoralGradient),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(config.actionIconRes),
                contentDescription = stringResource(config.actionRes),
                modifier = Modifier.size(BUTTON_ICON_SIZE),
            )
        }
    }
}

@Preview(name = "Empty Action Button - Light", showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun EmptyActionButtonLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        EmptyActionButtonPreviewContent()
    }
}

@Preview(name = "Empty Action Button - Dark", showBackground = true)
@Composable
@Suppress("UnusedPrivateMember")
private fun EmptyActionButtonDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        EmptyActionButtonPreviewContent()
    }
}

@Composable
private fun EmptyActionButtonPreviewContent() {
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.padding(COMPONENT_PREVIEW_PADDING),
    ) {
        EmptyActionButton(
            config = previewEmptyStateConfig(),
            onActionClick = {},
        )
    }
}

private val EMPTY_BUTTON_SIZE = 72.dp
private val BUTTON_ICON_SIZE = 32.dp
private val COMPONENT_PREVIEW_PADDING = 24.dp
private val GLOW_ELEVATION = 12.dp
