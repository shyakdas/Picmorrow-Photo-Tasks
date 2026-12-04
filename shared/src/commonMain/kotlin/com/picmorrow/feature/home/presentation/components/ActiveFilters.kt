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
internal fun ActiveFilters(
    colors: HomeColors,
    selectedCategory: PhotoTaskCategory?,
    onCategorySelected: (PhotoTaskCategory?) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(FILTER_SPACING),
    ) {
        FilterChip(
            label = stringResource(Res.string.filter_all),
            iconRes = Res.drawable.ic_filter_grid,
            selected = selectedCategory == null,
            colors = colors,
            onClick = { onCategorySelected(null) },
        )
        PhotoTaskCategory.entries.forEach { category ->
            FilterChip(
                label = stringResource(category.labelRes),
                iconRes = when (category) {
                    PhotoTaskCategory.Parking -> Res.drawable.ic_filter_car
                    PhotoTaskCategory.Buy -> Res.drawable.ic_filter_buy
                    else -> category.iconRes
                },
                selected = selectedCategory == category,
                colors = colors,
                onClick = { onCategorySelected(category) },
            )
        }
    }
}

@Composable
internal fun FilterChip(
    label: String,
    iconRes: DrawableResource,
    selected: Boolean,
    colors: HomeColors,
    onClick: () -> Unit,
) {
    val contentColor = if (selected) colors.selectedChipContent else colors.taskList.secondaryText

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(CHIP_CORNER_RADIUS),
        color = if (selected) colors.selectedChipBackground else colors.taskList.cardBackground,
        border = BorderStroke(
            CHIP_BORDER_WIDTH,
            if (selected) colors.selectedChipBorder else colors.taskList.cardBorder,
        ),
    ) {
        Row(
            modifier = Modifier
                .height(CHIP_HEIGHT)
                .padding(horizontal = CHIP_HORIZONTAL_PADDING),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(CHIP_ICON_SIZE),
                tint = contentColor,
            )

            Spacer(modifier = Modifier.width(CHIP_ICON_SPACING))

            Text(
                text = label,
                color = contentColor,
                fontSize = CHIP_TEXT_SIZE,
                lineHeight = CHIP_LINE_HEIGHT,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

private val FILTER_SPACING = 8.dp
private val CHIP_HEIGHT = 40.dp
private val CHIP_CORNER_RADIUS = 20.dp
private val CHIP_BORDER_WIDTH = 1.dp
private val CHIP_HORIZONTAL_PADDING = 14.dp
private val CHIP_ICON_SIZE = 14.dp
private val CHIP_ICON_SPACING = 6.dp
private val CHIP_TEXT_SIZE = 14.sp
private val CHIP_LINE_HEIGHT = 20.sp
