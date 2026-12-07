package com.picmorrow.ui.scroll

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import kotlin.test.Test
import kotlin.test.assertEquals

class CollapsingHeaderStateTest {
    private val state = CollapsingHeaderState(collapseRangePx = 100f)

    @Test
    fun startsOpen() {
        assertEquals(0f, state.fraction)
    }

    @Test
    fun collapsesAsTheListScrollsUpAndClampsAtTheRange() {
        scroll(consumedY = -40f)
        assertEquals(0.4f, state.fraction)

        scroll(consumedY = -500f)
        assertEquals(1f, state.fraction)
        assertEquals(100f, state.scrolledPx)
    }

    @Test
    fun opensAgainWhenTheListScrollsBackDown() {
        scroll(consumedY = -80f)
        scroll(consumedY = 30f)
        assertEquals(0.5f, state.fraction)
    }

    @Test
    fun leftoverDownwardScrollMeansTheTopWasReached() {
        scroll(consumedY = -80f)
        scroll(consumedY = 10f, availableY = 25f)
        assertEquals(0f, state.fraction)
    }

    @Test
    fun resetOpensTheHeader() {
        scroll(consumedY = -60f)
        state.reset()
        assertEquals(0f, state.fraction)
    }

    @Test
    fun zeroRangeCountsAsCollapsed() {
        assertEquals(1f, CollapsingHeaderState(collapseRangePx = 0f).fraction)
    }

    @Test
    fun scrollStateFractionFollowsItsValue() {
        assertEquals(0f, ScrollState(initial = 0).collapseFraction(50f))
        assertEquals(0.5f, ScrollState(initial = 25).collapseFraction(50f))
        assertEquals(1f, ScrollState(initial = 400).collapseFraction(50f))
        assertEquals(1f, ScrollState(initial = 0).collapseFraction(0f))
    }

    private fun scroll(consumedY: Float, availableY: Float = 0f) {
        state.connection.onPostScroll(Offset(0f, consumedY), Offset(0f, availableY), NestedScrollSource.UserInput)
    }
}
