package com.picmorrow.ui.scroll

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource

/**
 * Follows how far a list under a header has scrolled, so the header can shrink its title and turn
 * to frosted glass as content slides beneath it. Attach [connection] with `Modifier.nestedScroll`.
 */
@Stable
class CollapsingHeaderState(private val collapseRangePx: Float) {
    var scrolledPx by mutableFloatStateOf(0f)
        private set

    /** 0 while the list rests at the top, 1 once it has scrolled the whole collapse range. */
    val fraction: Float
        get() = if (collapseRangePx <= 0f) 1f else (scrolledPx / collapseRangePx).coerceIn(0f, 1f)

    val connection = object : NestedScrollConnection {
        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            scrolledPx = (scrolledPx - consumed.y).coerceIn(0f, collapseRangePx)
            // Scroll left over in the down direction means the list hit its top.
            if (available.y > 0f) scrolledPx = 0f
            return Offset.Zero
        }
    }

    /** Opens the header again, for a new list (another tab or filter) that starts at the top. */
    fun reset() {
        scrolledPx = 0f
    }
}

/** How far a plain scrolling column has moved through [collapseRangePx], from 0 to 1. */
fun ScrollState.collapseFraction(collapseRangePx: Float): Float =
    if (collapseRangePx <= 0f) 1f else (value / collapseRangePx).coerceIn(0f, 1f)
