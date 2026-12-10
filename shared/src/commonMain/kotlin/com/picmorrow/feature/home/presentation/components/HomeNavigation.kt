@file:Suppress("MagicNumber", "TooManyFunctions")

package com.picmorrow.feature.home.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.CoralGradient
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

/**
 * A floating dock instead of a flat bar: a rounded capsule lifted off the bottom edge with a coral
 * glow, and a gradient pill that springs across to the tab you pick. The picked tab shows its icon
 * and label in white on the pill; the other tab stays quiet.
 */
@Composable
internal fun HomeBottomBar(
    selectedTab: HomeTab,
    colors: HomeColors,
    onTabSelected: (HomeTab) -> Unit,
    modifier: Modifier = Modifier,
    completedBump: Int = 0,
) {
    val shape = RoundedCornerShape(DOCK_HEIGHT / 2)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(start = DOCK_SIDE_MARGIN, end = DOCK_SIDE_MARGIN, bottom = DOCK_BOTTOM_MARGIN)
            .heightIn(min = DOCK_HEIGHT)
            .shadow(DOCK_ELEVATION, shape, ambientColor = Coral, spotColor = Coral)
            .clip(shape)
            .background(colors.bottomBarBackground)
            .border(BOTTOM_BAR_BORDER_WIDTH, colors.bottomBarBorder, shape)
            .padding(DOCK_INNER_PADDING),
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val half = maxWidth / 2
            val pillOffset by animateDpAsState(
                targetValue = if (selectedTab == HomeTab.Completed) half else 0.dp,
                animationSpec = PicmorrowMotion.bouncy(),
            )
            Box(
                modifier = Modifier
                    .offset(x = pillOffset)
                    .width(half)
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(CoralGradient),
            )
            Row(modifier = Modifier.fillMaxSize()) {
                DockItem(
                    item = HomeBottomBarItem(Res.drawable.ic_filter_grid, stringResource(Res.string.active_title)),
                    selected = selectedTab == HomeTab.Active,
                    inactiveColor = colors.inactiveBottomItem,
                    onClick = { onTabSelected(HomeTab.Active) },
                    modifier = Modifier.weight(1f),
                )
                DockItem(
                    item = HomeBottomBarItem(
                        iconRes = Res.drawable.ic_bottom_check,
                        label = stringResource(Res.string.active_completed_tab),
                        bump = completedBump,
                    ),
                    selected = selectedTab == HomeTab.Completed,
                    inactiveColor = colors.inactiveBottomItem,
                    onClick = { onTabSelected(HomeTab.Completed) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun DockItem(
    item: HomeBottomBarItem,
    selected: Boolean,
    inactiveColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor by animateColorAsState(if (selected) Color.White else inactiveColor)
    val haptics = rememberHaptics()
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        onClick = {
            if (!selected) haptics.tick()
            onClick()
        },
        modifier = modifier
            .fillMaxHeight()
            .semantics {
                this.selected = selected
                role = Role.Tab
            },
        shape = CircleShape,
        color = Color.Transparent,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.pressBounce(interactionSource),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(item.iconRes),
                contentDescription = null,
                modifier = Modifier
                    .bumpOn(item.bump)
                    .size(BOTTOM_BAR_ICON_SIZE),
                tint = contentColor,
            )
            Spacer(modifier = Modifier.width(DOCK_LABEL_SPACING))
            Text(
                text = item.label,
                color = contentColor,
                fontSize = DOCK_LABEL_TEXT_SIZE,
                lineHeight = BOTTOM_BAR_LABEL_LINE_HEIGHT,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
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
        modifier = modifier
            .heightIn(min = BOTTOM_BAR_HEIGHT)
            .semantics {
                this.selected = selected
                role = Role.Tab
            },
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

// The dock plus its bottom margin fill the same 72dp the flat bar did, so nothing above it moves.
private val DOCK_HEIGHT = 60.dp
private val DOCK_BOTTOM_MARGIN = 12.dp
private val DOCK_SIDE_MARGIN = 16.dp
private val DOCK_INNER_PADDING = 6.dp
private val DOCK_ELEVATION = 14.dp
private val DOCK_LABEL_SPACING = 8.dp
private val DOCK_LABEL_TEXT_SIZE = 14.sp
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
