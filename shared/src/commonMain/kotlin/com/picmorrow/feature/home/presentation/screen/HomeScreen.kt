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
import com.picmorrow.feature.home.presentation.components.ActiveFilters
import com.picmorrow.feature.home.presentation.components.HomeBottomBar
import com.picmorrow.feature.home.presentation.components.HomeCameraFab
import com.picmorrow.feature.home.presentation.components.HomeSideNavigation
import com.picmorrow.feature.home.presentation.components.HomeTopBar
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
private val FILTER_TOP_SPACING = 20.dp
private val COMPLETED_LIST_TOP_SPACING = 16.dp
private val BOTTOM_BAR_HEIGHT = 72.dp
private val HOME_CONTENT_MAX_WIDTH = 1_280.dp
private val WIDE_CONTENT_BOTTOM_PADDING = 16.dp
private const val PHONE_PREVIEW_WIDTH = 411
private const val PHONE_PREVIEW_HEIGHT = 891
