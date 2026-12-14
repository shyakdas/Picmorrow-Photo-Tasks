@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.screen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.picmorrow.core.analytics.AnalyticsEvent
import com.picmorrow.core.analytics.LocalAnalyticsTracker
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
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.PhotoTaskCategory
import com.picmorrow.feature.phototasks.presentation.common.model.TaskListLayout
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_completed_tab
import com.picmorrow.resources.active_title
import com.picmorrow.ui.adaptive.LocalAdaptiveLayoutInfo
import com.picmorrow.ui.mascot.KaiClip
import com.picmorrow.ui.mascot.LocalMascot
import com.picmorrow.ui.motion.CompletionFlight
import com.picmorrow.ui.motion.ConfettiBurst
import com.picmorrow.ui.motion.GlassHeaderLayout
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.glassBackdrop
import com.picmorrow.ui.motion.rememberCollapsingHeaderState
import com.picmorrow.ui.scroll.CollapsingHeaderState
import com.picmorrow.ui.theme.ConfettiColors
import com.picmorrow.ui.theme.PicmorrowTheme
import com.picmorrow.ui.theme.isPicmorrowDarkTheme

@Composable
@Suppress("LongParameterList", "LongMethod")
fun HomeScreen(
    onTakePhotoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isPicmorrowDarkTheme(),
    contentState: HomeContentState = HomeContentState(),
    onCompleteClick: (Long) -> Unit = {},
    onTaskClick: (Long) -> Unit = {},
    initialTab: HomeTab = HomeTab.Active,
    onAiBadgeClick: () -> Unit = {},
) {
    var selectedTab by rememberSaveable { mutableStateOf(initialTab) }
    var selectedCategory by rememberSaveable { mutableStateOf<PhotoTaskCategory?>(null) }
    val colors = homeColors(darkTheme)
    val useSideNavigation = LocalAdaptiveLayoutInfo.current.useWideLayout
    val fabScroll = remember { FabScrollState() }
    val celebration = remember { HomeCelebration() }
    val mascot = LocalMascot.current
    val completeWithConfetti = celebration.celebrating(onCompleteClick) { mascot.cheer(KaiClip.Wow) }
    val header = rememberCollapsingHeaderState()
    var layout by rememberSaveable { mutableStateOf(TaskListLayout.Cards) }
    val analytics = LocalAnalyticsTracker.current
    // A new tab or layout starts its list at the top, so the header opens with it.
    val selectTab: (HomeTab) -> Unit = {
        header.reset()
        if (it != selectedTab) analytics.logScreen(it.screenName)
        selectedTab = it
    }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            if (useSideNavigation) {
                HomeSideNavigation(
                    selectedTab = selectedTab,
                    colors = colors,
                    onTabSelected = selectTab,
                    completedBump = celebration.completedBump,
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxHeight().nestedScroll(fabScroll.connection)) {
                HomeContent(
                    selectedTab = selectedTab,
                    colors = colors,
                    contentState = contentState,
                    selectedCategory = selectedCategory,
                    onCategorySelected = {
                        if (it != selectedCategory) analytics.logEvent(AnalyticsEvent.TaskFilterChanged(it?.name))
                        selectedCategory = it
                    },
                    darkTheme = darkTheme,
                    onCompleteClick = completeWithConfetti,
                    onTaskClick = onTaskClick,
                    onTakePhotoClick = onTakePhotoClick,
                    onSettingsClick = onSettingsClick,
                    onAiBadgeClick = onAiBadgeClick,
                    showBottomBar = !useSideNavigation,
                    header = header,
                    layout = layout,
                    onLayoutToggle = {
                        header.reset()
                        layout = layout.toggled()
                        analytics.logEvent(AnalyticsEvent.TaskLayoutChanged(layout.name.lowercase()))
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = HOME_CONTENT_MAX_WIDTH),
                )

                HomeCameraFab(
                    onTakePhotoClick = onTakePhotoClick,
                    showBottomBar = !useSideNavigation,
                    visible = showsCameraFab(selectedTab, contentState, selectedCategory, fabScroll),
                    modifier = Modifier.align(Alignment.BottomEnd),
                )

                if (!useSideNavigation) {
                    HomeBottomBar(
                        selectedTab = selectedTab,
                        colors = colors,
                        onTabSelected = selectTab,
                        modifier = Modifier.align(Alignment.BottomCenter),
                        completedBump = celebration.completedBump,
                    )
                }
                CompletionCelebration(celebration = celebration, sideNavigation = useSideNavigation)
            }
        }
    }
}

@Composable
@Suppress("LongParameterList", "LongMethod")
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
    onAiBadgeClick: () -> Unit,
    showBottomBar: Boolean,
    header: CollapsingHeaderState,
    layout: TaskListLayout,
    onLayoutToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GlassHeaderLayout(
        state = header,
        modifier = modifier.fillMaxSize(),
        header = {
            HomeHeader(
                selectedTab = selectedTab,
                colors = colors,
                selectedCategory = selectedCategory,
                onCategorySelected = onCategorySelected,
                onSettingsClick = onSettingsClick,
                onAiBadgeClick = onAiBadgeClick,
                collapse = header.fraction,
                layout = layout.takeIf { contentState.hasTasksOn(selectedTab) },
                onLayoutToggle = onLayoutToggle,
            )
        },
    ) { topPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = SCREEN_HORIZONTAL_PADDING)
                .padding(bottom = if (showBottomBar) BOTTOM_BAR_HEIGHT else WIDE_CONTENT_BOTTOM_PADDING),
        ) {
            if (contentState.isLoading) return@Box
            // Tabs slide sideways in the direction of the tab that was picked.
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { homeTabTransition(initialState, targetState) },
                label = "homeTab",
            ) { tab ->
                when (tab) {
                    HomeTab.Active -> ActiveScreen(
                        tasks = contentState.activeTasksIn(selectedCategory?.taskCategory),
                        colors = colors.taskList,
                        darkTheme = darkTheme,
                        onCompleteClick = onCompleteClick,
                        onTaskClick = onTaskClick,
                        onTakePhotoClick = onTakePhotoClick,
                        modifier = Modifier.fillMaxSize(),
                        layout = layout,
                        topPadding = topPadding + LIST_TOP_GAP,
                    )

                    HomeTab.Completed -> CompletedScreen(
                        tasks = contentState.completedTasks,
                        colors = colors.taskList,
                        darkTheme = darkTheme,
                        onTaskClick = onTaskClick,
                        modifier = Modifier.fillMaxSize(),
                        layout = layout,
                        topPadding = topPadding + LIST_TOP_GAP,
                    )
                }
            }
        }
    }
}

/**
 * The glass header: the screen title (which shrinks as the list slides under it), the on-device AI
 * badge, the layout toggle, the settings gear and, on Active, the category filters.
 */
@Composable
@Suppress("LongParameterList")
private fun HomeHeader(
    selectedTab: HomeTab,
    colors: HomeColors,
    selectedCategory: PhotoTaskCategory?,
    onCategorySelected: (PhotoTaskCategory?) -> Unit,
    onSettingsClick: () -> Unit,
    onAiBadgeClick: () -> Unit,
    collapse: Float,
    layout: TaskListLayout?,
    onLayoutToggle: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glassBackdrop(collapse, colors.background, colors.taskList.cardBorder)
            .statusBarsPadding()
            .padding(horizontal = SCREEN_HORIZONTAL_PADDING)
            .padding(bottom = HEADER_BOTTOM_PADDING),
    ) {
        HomeTopBar(
            titleRes = if (selectedTab == HomeTab.Active) Res.string.active_title else Res.string.active_completed_tab,
            iconTint = colors.taskList.primaryText,
            onSettingsClick = onSettingsClick,
            collapse = collapse,
            layout = layout,
            onLayoutToggle = onLayoutToggle,
            aiAccent = colors.aiAccent,
            onAiClick = onAiBadgeClick,
        )
        if (selectedTab == HomeTab.Active) {
            Spacer(modifier = Modifier.height(lerp(FILTER_TOP_SPACING, FILTER_COLLAPSED_SPACING, collapse)))
            ActiveFilters(colors = colors, selectedCategory = selectedCategory, onCategorySelected = onCategorySelected)
        }
    }
}

/** Whether [tab] has any task to show, so the layout toggle has something to switch. */
private fun HomeContentState.hasTasksOn(tab: HomeTab): Boolean =
    !isLoading && if (tab == HomeTab.Active) activeTasks.isNotEmpty() else completedTasks.isNotEmpty()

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
    PhotoTask(1, "", TaskCategory.Parking, "Car - B2, pillar C14", "", null, null),
    PhotoTask(2, "", TaskCategory.Buy, "Check this bulb size", "", null, null),
)

/** A check orb flies from the middle of the screen into the Completed tab, which bumps when it lands. */
@Composable
private fun CompletionCelebration(celebration: HomeCelebration, sideNavigation: Boolean) {
    ConfettiBurst(trigger = celebration.confetti, colors = ConfettiColors, modifier = Modifier.fillMaxSize())
    val density = LocalDensity.current
    val navigationBottom = WindowInsets.navigationBars.getBottom(density).toFloat()
    val barHeight = with(density) { BOTTOM_BAR_HEIGHT.toPx() }
    CompletionFlight(
        trigger = celebration.confetti,
        color = MaterialTheme.colorScheme.primary,
        // Bottom bar: Completed is the right half. Side rail: it hugs the left edge of this pane.
        target = { size ->
            if (sideNavigation) {
                Offset(0f, size.height * SIDE_TARGET_HEIGHT_FRACTION)
            } else {
                Offset(size.width * BOTTOM_TARGET_X_FRACTION, size.height - navigationBottom - barHeight / 2f)
            }
        },
        modifier = Modifier.fillMaxSize(),
        onLanded = { celebration.completedBump++ },
    )
}

/** Counters that fire the confetti and the check flight, and bump the Completed tab when it lands. */
@Stable
private class HomeCelebration {
    var confetti by mutableIntStateOf(0)
    var completedBump by mutableIntStateOf(0)

    /** Wraps [onComplete] so completing a task also fires the confetti and [onCelebrate]. */
    fun celebrating(onComplete: (Long) -> Unit, onCelebrate: () -> Unit = {}): (Long) -> Unit = { taskId ->
        confetti++
        onCelebrate()
        onComplete(taskId)
    }
}

/**
 * The camera FAB shows on the Active tab over a task list. The empty state has its own camera
 * button, and the FAB tucks away while the list scrolls down.
 */
private fun showsCameraFab(
    tab: HomeTab,
    contentState: HomeContentState,
    category: PhotoTaskCategory?,
    fabScroll: FabScrollState,
): Boolean = tab == HomeTab.Active && contentState.hasActiveTasksIn(category?.taskCategory) && !fabScroll.scrolledAway

/** The camera FAB tucks away while the list scrolls down and pops back when it scrolls up. */
@Stable
private class FabScrollState {
    var scrolledAway by mutableStateOf(false)
        private set

    val connection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (available.y < -FAB_SCROLL_THRESHOLD) scrolledAway = true
            if (available.y > FAB_SCROLL_THRESHOLD) scrolledAway = false
            return Offset.Zero
        }
    }
}

private fun AnimatedContentTransitionScope<HomeTab>.homeTabTransition(
    from: HomeTab,
    to: HomeTab,
): ContentTransform {
    val direction = if (to.ordinal > from.ordinal) 1 else -1
    val slideSpec = PicmorrowMotion.snappy<IntOffset>()
    val enter = slideInHorizontally(slideSpec) { width -> direction * width / TAB_SLIDE_DIVISOR } + fadeIn()
    val exit = slideOutHorizontally(slideSpec) { width -> -direction * width / TAB_SLIDE_DIVISOR } + fadeOut()
    return enter togetherWith exit
}

private val SCREEN_HORIZONTAL_PADDING = 20.dp
private const val TAB_SLIDE_DIVISOR = 5
private const val FAB_SCROLL_THRESHOLD = 6f
private const val BOTTOM_TARGET_X_FRACTION = 0.75f
private const val SIDE_TARGET_HEIGHT_FRACTION = 0.2f
private val FILTER_TOP_SPACING = 20.dp
private val FILTER_COLLAPSED_SPACING = 10.dp
private val HEADER_BOTTOM_PADDING = 10.dp
private val LIST_TOP_GAP = 4.dp
private val BOTTOM_BAR_HEIGHT = 72.dp
private val HOME_CONTENT_MAX_WIDTH = 1_280.dp
private val WIDE_CONTENT_BOTTOM_PADDING = 16.dp
private const val PHONE_PREVIEW_WIDTH = 411
private const val PHONE_PREVIEW_HEIGHT = 891
