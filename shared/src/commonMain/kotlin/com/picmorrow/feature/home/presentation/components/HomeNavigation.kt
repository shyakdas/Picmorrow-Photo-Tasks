@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.picmorrow.feature.home.presentation.model.HomeColors
import com.picmorrow.feature.home.presentation.model.HomeTab
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_completed_tab
import com.picmorrow.resources.active_title
import com.picmorrow.resources.ic_bottom_check
import com.picmorrow.resources.ic_filter_grid
import com.picmorrow.ui.motion.PicmorrowMotion
import com.picmorrow.ui.motion.bumpOn
import com.picmorrow.ui.motion.motionEnabled
import com.picmorrow.ui.motion.pressBounce
import com.picmorrow.ui.motion.rememberHaptics
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun HomeSideNavigation(
    selectedTab: HomeTab,
    colors: HomeColors,
    onTabSelected: (HomeTab) -> Unit,
    completedBump: Int = 0,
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
                    bump = completedBump,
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
internal fun HomeBottomBar(
    selectedTab: HomeTab,
    colors: HomeColors,
    onTabSelected: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
    completedBump: Int = 0,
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
                    bump = completedBump,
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
    val contentColor by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.primary else colors.inactiveBottomItem,
    )
    val labelWeight = if (selected) FontWeight.Bold else FontWeight.Medium
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier.height(BOTTOM_BAR_HEIGHT),
        color = Color.Transparent,
        onClick = {
            if (!selected) haptics.tick()
            onClick()
        },
        interactionSource = interactionSource,
    ) {
        Column(
            modifier = Modifier.pressBounce(interactionSource),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BottomBarIcon(iconRes = item.iconRes, selected = selected, tint = contentColor, bump = item.bump)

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

/** A springy pill grows behind the selected icon, and the icon pops up a little. */
@Composable
private fun BottomBarIcon(iconRes: DrawableResource, selected: Boolean, tint: Color, bump: Int) {
    val pillWidth by animateDpAsState(
        targetValue = if (selected) PILL_SELECTED_WIDTH else PILL_IDLE_WIDTH,
        animationSpec = PicmorrowMotion.bouncy(),
    )
    val pillAlpha by animateFloatAsState(if (selected) 1f else 0f, PicmorrowMotion.snappy())
    val iconScale by animateFloatAsState(
        targetValue = if (selected && motionEnabled()) SELECTED_ICON_SCALE else 1f,
        animationSpec = PicmorrowMotion.bouncy(),
    )
    val pillColor = MaterialTheme.colorScheme.primary.copy(alpha = PILL_COLOR_ALPHA)
    Box(
        modifier = Modifier
            .bumpOn(bump)
            .size(width = pillWidth, height = PILL_HEIGHT)
            // Fade only the pill: fading the whole box would hide the unselected tab's icon too.
            .background(pillColor.copy(alpha = pillColor.alpha * pillAlpha), RoundedCornerShape(PILL_HEIGHT / 2)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            modifier = Modifier
                .size(BOTTOM_BAR_ICON_SIZE)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                },
            tint = tint,
        )
    }
}

private data class HomeBottomBarItem(
    val iconRes: DrawableResource,
    val label: String,
    val bump: Int = 0,
)

private val BOTTOM_BAR_HEIGHT = 72.dp
private val BOTTOM_BAR_BORDER_WIDTH = 1.dp
private val BOTTOM_BAR_ICON_SIZE = 22.dp
private val PILL_SELECTED_WIDTH = 56.dp
private val PILL_IDLE_WIDTH = 24.dp
private val PILL_HEIGHT = 30.dp
private const val PILL_COLOR_ALPHA = 0.14f
private const val SELECTED_ICON_SCALE = 1.12f
private val BOTTOM_BAR_LABEL_TOP_SPACING = 3.dp
private val SIDE_NAVIGATION_WIDTH = 96.dp
private val SIDE_NAVIGATION_TOP_PADDING = 72.dp
private val BOTTOM_BAR_LABEL_TEXT_SIZE = 11.sp
private val BOTTOM_BAR_LABEL_LINE_HEIGHT = 16.sp
