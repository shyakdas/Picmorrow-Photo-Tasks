package com.picmorrow.ui.adaptive

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AdaptiveLayoutInfoTest {
    @Test
    fun compactWidthWithoutHingeUsesSinglePaneLayout() {
        assertFalse(layoutInfo(AdaptiveWidthClass.Compact).useWideLayout)
    }

    @Test
    fun mediumAndExpandedWidthsUseWideLayout() {
        assertTrue(layoutInfo(AdaptiveWidthClass.Medium).useWideLayout)
        assertTrue(layoutInfo(AdaptiveWidthClass.Expanded).useWideLayout)
    }

    @Test
    fun verticalHingeUsesWideLayoutEvenWhenCompact() {
        assertTrue(layoutInfo(AdaptiveWidthClass.Compact, hasVerticalHinge = true).useWideLayout)
    }

    @Test
    fun shortHeightAndTabletopDoNotChangeWidthDecision() {
        val info = AdaptiveLayoutInfo(
            widthClass = AdaptiveWidthClass.Compact,
            isShortHeight = true,
            isTabletop = true,
            hasVerticalHinge = false,
        )

        assertFalse(info.useWideLayout)
    }

    private fun layoutInfo(
        widthClass: AdaptiveWidthClass,
        hasVerticalHinge: Boolean = false,
    ) = AdaptiveLayoutInfo(
        widthClass = widthClass,
        isShortHeight = false,
        isTabletop = false,
        hasVerticalHinge = hasVerticalHinge,
    )
}
