package com.picmorrow.feature.phototasks.presentation.common.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CategoryGradientTest {
    @Test
    fun everyCategoryHasATwoStopGradient() {
        PhotoTaskCategory.entries.forEach { category ->
            assertEquals(2, category.gradientColors.size, "$category")
            assertTrue(category.gradientColors.distinct().size == 2, "$category stops should differ")
        }
    }

    @Test
    fun categoriesDoNotShareColors() {
        val all = PhotoTaskCategory.entries.flatMap { it.gradientColors }
        assertEquals(all.size, all.distinct().size)
    }

    @Test
    fun whiteLabelStaysReadableOnEveryStop() {
        PhotoTaskCategory.entries.forEach { category ->
            category.gradientColors.forEach { color ->
                assertTrue(contrastWithWhite(color) >= MIN_CONTRAST, "$category $color")
            }
        }
    }

    private fun contrastWithWhite(color: Color): Float =
        (Color.White.luminance() + LUMINANCE_OFFSET) / (color.luminance() + LUMINANCE_OFFSET)

    private companion object {
        const val MIN_CONTRAST = 3f
        const val LUMINANCE_OFFSET = 0.05f
    }
}
