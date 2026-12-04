@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.screen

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
@Suppress("LongParameterList")
fun HomeScreen(
    onTakePhotoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isPicmorrowDarkTheme(),
    contentState: HomeContentState = HomeContentState(),
    onCompleteClick: (Long) -> Unit = {},
    onTaskClick: (Long) -> Unit = {},
    initialTab: HomeTab = HomeTab.Active,
) {
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    var selectedCategory by rememberSaveable { mutableStateOf<PhotoTaskCategory?>(null) }
    val colors = homeColors(darkTheme)
    val useSideNavigation = LocalAdaptiveLayoutInfo.current.useWideLayout

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (useSideNavigation) {
                HomeSideNavigation(
                    selectedTab = selectedTab,
                    colors = colors,
                    onTabSelected = { selectedTab = it },
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                HomeContent(
                    selectedTab = selectedTab,
                    colors = colors,
                    contentState = contentState,
                    selectedCategory = selectedCategory,
                    onCategorySelected = { selectedCategory = it },
                    darkTheme = darkTheme,
                    onCompleteClick = onCompleteClick,
                    onTaskClick = onTaskClick,
                    onTakePhotoClick = onTakePhotoClick,
                    onSettingsClick = onSettingsClick,
                    showBottomBar = !useSideNavigation,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = HOME_CONTENT_MAX_WIDTH),
                )

                if (selectedTab == HomeTab.Active) {
                    HomeCameraFab(
                        onTakePhotoClick = onTakePhotoClick,
                        showBottomBar = !useSideNavigation,
                        modifier = Modifier.align(Alignment.BottomEnd),
                    )
                }

                if (!useSideNavigation) {
                    HomeBottomBar(
                        selectedTab = selectedTab,
                        colors = colors,
                        onTabSelected = { selectedTab = it },
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

@Composable
@Suppress("LongParameterList")
private fun HomeContent(
    selectedTab: HomeTab,
    colors: HomeColors,
    contentState: HomeContentState,
    selectedCategory: PhotoTaskCategory?,
    onCategorySelected: (PhotoTaskCategory?) -> Unit,
    darkTheme: Boolean,
    onCompleteClick: (Long) -> Unit,
    onTaskClick: (Long) -> Unit,
    onTakePhotoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    showBottomBar: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = SCREEN_HORIZONTAL_PADDING),
    ) {
        HomeTopBar(
            titleRes = if (selectedTab == HomeTab.Active) Res.string.active_title else Res.string.active_completed_tab,
            iconTint = colors.taskList.primaryText,
            onSettingsClick = onSettingsClick,
        )

        if (selectedTab == HomeTab.Active) {
            Spacer(modifier = Modifier.height(FILTER_TOP_SPACING))
            ActiveFilters(colors = colors, selectedCategory = selectedCategory, onCategorySelected = onCategorySelected)
        } else {
            Spacer(modifier = Modifier.height(COMPLETED_LIST_TOP_SPACING))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(bottom = if (showBottomBar) BOTTOM_BAR_HEIGHT else WIDE_CONTENT_BOTTOM_PADDING),
        ) {
            if (contentState.isLoading) return@Box
            when (selectedTab) {
                HomeTab.Active -> {
                    ActiveScreen(
                        tasks = contentState.activeTasks.filter {
                            selectedCategory == null || it.category == selectedCategory.taskCategory
                        },
                        colors = colors.taskList,
                        darkTheme = darkTheme,
                        onCompleteClick = onCompleteClick,
                        onTaskClick = onTaskClick,
                        onTakePhotoClick = onTakePhotoClick,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                HomeTab.Completed -> {
                    CompletedScreen(
                        tasks = contentState.completedTasks,
                        colors = colors.taskList,
                        darkTheme = darkTheme,
                        onTaskClick = onTaskClick,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    titleRes: StringResource,
    iconTint: Color,
    onSettingsClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = TOP_BAR_TOP_PADDING),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(titleRes),
            color = iconTint,
            fontSize = SCREEN_TITLE_TEXT_SIZE,
            lineHeight = SCREEN_TITLE_LINE_HEIGHT,
            fontWeight = FontWeight.Bold,
        )

        Spacer(modifier = Modifier.weight(1f))

        IconButton(onClick = onSettingsClick, modifier = Modifier.size(SETTINGS_BUTTON_SIZE)) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = stringResource(Res.string.active_settings_content_description),
                modifier = Modifier.size(SETTINGS_ICON_SIZE),
                tint = iconTint,
            )
        }
    }
}

@Composable
private fun ActiveFilters(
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
private fun FilterChip(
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

@Composable
private fun HomeCameraFab(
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

@Composable
private fun HomeSideNavigation(
    selectedTab: HomeTab,
    colors: HomeColors,
    onTabSelected: (HomeTab) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxHeight().width(SIDE_NAVIGATION_WIDTH),
        color = colors.bottomBarBackground,
        border = BorderStroke(BOTTOM_BAR_BORDER_WIDTH, colors.bottomBarBorder),
    ) {
        Column(
            modifier = Modifier.statusBarsPadding().navigationBarsPadding().padding(top = SIDE_NAVIGATION_TOP_PADDING),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BottomBarItem(
                item = HomeBottomBarItem(
                    iconRes = Res.drawable.ic_filter_grid,
                    label = stringResource(Res.string.active_title),
                ),
                selected = selectedTab == HomeTab.Active,
                onClick = { onTabSelected(HomeTab.Active) },
                colors = colors,
                modifier = Modifier.fillMaxWidth(),
            )
            BottomBarItem(
                item = HomeBottomBarItem(
                    iconRes = Res.drawable.ic_bottom_check,
                    label = stringResource(Res.string.active_completed_tab),
                ),
                selected = selectedTab == HomeTab.Completed,
                onClick = { onTabSelected(HomeTab.Completed) },
                colors = colors,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun HomeBottomBar(
    selectedTab: HomeTab,
    colors: HomeColors,
    onTabSelected: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = colors.bottomBarBackground,
        border = BorderStroke(BOTTOM_BAR_BORDER_WIDTH, colors.bottomBarBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(BOTTOM_BAR_HEIGHT),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomBarItem(
                item = HomeBottomBarItem(
                    iconRes = Res.drawable.ic_filter_grid,
                    label = stringResource(Res.string.active_title),
                ),
                selected = selectedTab == HomeTab.Active,
                onClick = { onTabSelected(HomeTab.Active) },
                colors = colors,
                modifier = Modifier.weight(1f),
            )
            BottomBarItem(
                item = HomeBottomBarItem(
                    iconRes = Res.drawable.ic_bottom_check,
                    label = stringResource(Res.string.active_completed_tab),
                ),
                selected = selectedTab == HomeTab.Completed,
                onClick = { onTabSelected(HomeTab.Completed) },
                colors = colors,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BottomBarItem(
    item: HomeBottomBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    colors: HomeColors,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) MaterialTheme.colorScheme.primary else colors.inactiveBottomItem
    val labelWeight = if (selected) FontWeight.Bold else FontWeight.Medium

    Surface(
        modifier = modifier.height(BOTTOM_BAR_HEIGHT),
        color = Color.Transparent,
        onClick = onClick,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(item.iconRes),
                contentDescription = null,
                modifier = Modifier.size(BOTTOM_BAR_ICON_SIZE),
                tint = contentColor,
            )

            Spacer(modifier = Modifier.height(BOTTOM_BAR_LABEL_TOP_SPACING))

            Text(
                text = item.label,
                color = contentColor,
                fontSize = BOTTOM_BAR_LABEL_TEXT_SIZE,
                lineHeight = BOTTOM_BAR_LABEL_LINE_HEIGHT,
                fontWeight = labelWeight,
            )
        }
    }
}

private data class HomeBottomBarItem(
    val iconRes: DrawableResource,
    val label: String,
)

@Preview(
    name = "Home Active Empty - Light",
    showBackground = true,
    showSystemUi = true,
    widthDp = PHONE_PREVIEW_WIDTH,
    heightDp = PHONE_PREVIEW_HEIGHT,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun HomeActiveEmptyLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        HomeScreen(
            darkTheme = false,
            onTakePhotoClick = {},
            onSettingsClick = {},
        )
    }
}

@Preview(
    name = "Home Active Empty - Dark",
    showBackground = true,
    showSystemUi = true,
    widthDp = PHONE_PREVIEW_WIDTH,
    heightDp = PHONE_PREVIEW_HEIGHT,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun HomeActiveEmptyDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        HomeScreen(
            darkTheme = true,
            onTakePhotoClick = {},
            onSettingsClick = {},
        )
    }
}

@Preview(
    name = "Home Active Tasks - Light",
    showBackground = true,
    showSystemUi = true,
    widthDp = PHONE_PREVIEW_WIDTH,
    heightDp = PHONE_PREVIEW_HEIGHT,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun HomeActiveTasksLightPreview() {
    PicmorrowTheme(darkTheme = false) {
        HomeScreen(
            darkTheme = false,
            onTakePhotoClick = {},
            onSettingsClick = {},
            contentState = HomeContentState(activeTasks = previewTasks),
        )
    }
}

@Preview(
    name = "Home Active Tasks - Dark",
    showBackground = true,
    showSystemUi = true,
    widthDp = PHONE_PREVIEW_WIDTH,
    heightDp = PHONE_PREVIEW_HEIGHT,
)
@Composable
@Suppress("UnusedPrivateMember")
private fun HomeActiveTasksDarkPreview() {
    PicmorrowTheme(darkTheme = true) {
        HomeScreen(
            darkTheme = true,
            onTakePhotoClick = {},
            onSettingsClick = {},
            contentState = HomeContentState(activeTasks = previewTasks),
        )
    }
}

private val previewTasks = listOf(
    PhotoTask(1, "", "Parking", "Car - B2, pillar C14", "", null, null),
    PhotoTask(2, "", "Buy", "Check this bulb size", "", null, null),
)

private val SCREEN_HORIZONTAL_PADDING = 20.dp
private val TOP_BAR_TOP_PADDING = 20.dp
private val FILTER_TOP_SPACING = 20.dp
private val COMPLETED_LIST_TOP_SPACING = 16.dp
private val FILTER_SPACING = 8.dp
private val CHIP_HEIGHT = 40.dp
private val CHIP_CORNER_RADIUS = 20.dp
private val CHIP_BORDER_WIDTH = 1.dp
private val CHIP_HORIZONTAL_PADDING = 14.dp
private val CHIP_ICON_SIZE = 14.dp
private val CHIP_ICON_SPACING = 6.dp
private val BOTTOM_BAR_HEIGHT = 72.dp
private val BOTTOM_BAR_BORDER_WIDTH = 1.dp
private val BOTTOM_BAR_ICON_SIZE = 22.dp
private val BOTTOM_BAR_LABEL_TOP_SPACING = 3.dp
private val FAB_SIZE = 56.dp
private val FAB_ICON_SIZE = 28.dp
private val FAB_CORNER_RADIUS = 16.dp
private val FAB_END_PADDING = 22.dp
private val FAB_BOTTOM_SPACING = 20.dp
private val HOME_CONTENT_MAX_WIDTH = 1_280.dp
private val SIDE_NAVIGATION_WIDTH = 96.dp
private val SIDE_NAVIGATION_TOP_PADDING = 72.dp
private val WIDE_CONTENT_BOTTOM_PADDING = 16.dp
private val SETTINGS_BUTTON_SIZE = 44.dp
private val SETTINGS_ICON_SIZE = 24.dp
private val SCREEN_TITLE_TEXT_SIZE = 28.sp
private val SCREEN_TITLE_LINE_HEIGHT = 34.sp
private val CHIP_TEXT_SIZE = 14.sp
private val CHIP_LINE_HEIGHT = 20.sp
private val BOTTOM_BAR_LABEL_TEXT_SIZE = 11.sp
private val BOTTOM_BAR_LABEL_LINE_HEIGHT = 16.sp
private const val PHONE_PREVIEW_WIDTH = 411
private const val PHONE_PREVIEW_HEIGHT = 891
