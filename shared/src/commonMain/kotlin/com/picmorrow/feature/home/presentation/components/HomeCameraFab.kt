@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.completed.presentation.screen.CompletedScreen
import com.picmorrow.feature.home.presentation.model.HomeColors
import com.picmorrow.feature.home.presentation.model.HomeContentState
import com.picmorrow.feature.home.presentation.model.HomeTab
import com.picmorrow.feature.home.presentation.model.homeColors
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_camera_content_description
import com.picmorrow.resources.active_completed_tab
import com.picmorrow.resources.active_settings_content_description
import com.picmorrow.resources.active_title
import com.picmorrow.resources.filter_all
import com.picmorrow.resources.ic_bottom_check
import com.picmorrow.resources.ic_filter_buy
import com.picmorrow.resources.ic_filter_car
import com.picmorrow.resources.ic_filter_grid
import com.picmorrow.ui.adaptive.LocalAdaptiveLayoutInfo
import com.picmorrow.ui.theme.PicmorrowTheme
import com.picmorrow.ui.theme.isPicmorrowDarkTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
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
