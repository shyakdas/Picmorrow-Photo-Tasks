@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_camera_content_description
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeCameraFab(
    onTakePhotoClick: () -> Unit,
    showBottomBar: Boolean,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = onTakePhotoClick,
        modifier = modifier
            .navigationBarsPadding()
            .padding(
                end = FAB_END_PADDING,
                bottom = if (showBottomBar) BOTTOM_BAR_HEIGHT + FAB_BOTTOM_SPACING else FAB_BOTTOM_SPACING,
            )
            .size(FAB_SIZE),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = RoundedCornerShape(FAB_CORNER_RADIUS),
    ) {
        Icon(
            imageVector = Icons.Filled.CameraAlt,
            contentDescription = stringResource(Res.string.active_camera_content_description),
            modifier = Modifier.size(FAB_ICON_SIZE),
        )
    }
}

private val BOTTOM_BAR_HEIGHT = 72.dp
private val FAB_SIZE = 56.dp
private val FAB_ICON_SIZE = 28.dp
private val FAB_CORNER_RADIUS = 16.dp
private val FAB_END_PADDING = 22.dp
private val FAB_BOTTOM_SPACING = 20.dp
