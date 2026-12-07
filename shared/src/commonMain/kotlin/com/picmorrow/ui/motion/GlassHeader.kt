package com.picmorrow.ui.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.picmorrow.ui.scroll.CollapsingHeaderState

@Composable
fun rememberCollapsingHeaderState(collapseRange: Dp = DefaultCollapseRange): CollapsingHeaderState {
    val rangePx = with(LocalDensity.current) { collapseRange.toPx() }
    return remember(rangePx) { CollapsingHeaderState(rangePx) }
}

/**
 * Frosted header backdrop: a see-through wash of [color] that thickens with [fraction], a soft
 * shadow fading onto the content below and a hairline along the bottom edge. Drawn outside the
 * bounds at the bottom, so it never changes the header's size.
 */
fun Modifier.glassBackdrop(fraction: Float, color: Color, hairline: Color): Modifier = drawBehind {
    if (fraction <= 0f) return@drawBehind
    drawRect(color.copy(alpha = GLASS_ALPHA * fraction))
    val fade = FADE_HEIGHT.toPx()
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(color.copy(alpha = FADE_ALPHA * fraction), Color.Transparent),
            startY = size.height,
            endY = size.height + fade,
        ),
        topLeft = Offset(0f, size.height),
        size = size.copy(height = fade),
    )
    drawRect(
        color = hairline.copy(alpha = hairline.alpha * fraction),
        topLeft = Offset(0f, size.height - HAIRLINE.toPx()),
        size = size.copy(height = HAIRLINE.toPx()),
    )
}

private val DefaultCollapseRange = 72.dp
private val FADE_HEIGHT = 18.dp
private val HAIRLINE = 1.dp
private const val GLASS_ALPHA = 0.88f
private const val FADE_ALPHA = 0.6f

/**
 * Lays [header] over [content] so the content scrolls on underneath it. [content] gets the
 * header's open height as its top padding, held steady while the header collapses so the list
 * never jumps. Scrolls inside [content] drive [state].
 */
@Composable
fun GlassHeaderLayout(
    state: CollapsingHeaderState,
    header: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (topPadding: Dp) -> Unit,
) {
    val openHeight = remember { HeightMemo() }
    SubcomposeLayout(modifier.nestedScroll(state.connection)) { constraints ->
        val headerPlaceables = subcompose(HeaderSlot, header).map { it.measure(constraints.copy(minHeight = 0)) }
        val headerHeight = headerPlaceables.maxOfOrNull { it.height } ?: 0
        if (state.fraction == 0f || openHeight.px == 0) openHeight.px = headerHeight
        val topPadding = openHeight.px.toDp()
        val contentPlaceables = subcompose(ContentSlot) { content(topPadding) }.map { it.measure(constraints) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            contentPlaceables.forEach { it.place(0, 0) }
            headerPlaceables.forEach { it.place(0, 0) }
        }
    }
}

/** The header's height while open, remembered across measures without triggering any. */
private class HeightMemo {
    var px = 0
}

private const val HeaderSlot = "glassHeader"
private const val ContentSlot = "glassContent"
