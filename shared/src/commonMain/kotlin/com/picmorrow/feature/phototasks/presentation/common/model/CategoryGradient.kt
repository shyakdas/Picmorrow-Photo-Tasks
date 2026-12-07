@file:Suppress("MagicNumber")

package com.picmorrow.feature.phototasks.presentation.common.model

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * The two-stop gradient that fills this category's chip. Each category has its own hue, deep enough
 * that white text and icons stay readable on it in both themes.
 */
val PhotoTaskCategory.gradientColors: List<Color>
    get() = when (this) {
        PhotoTaskCategory.Parking -> listOf(Color(0xFF3B82F6), Color(0xFF6D4AFF))
        PhotoTaskCategory.Buy -> listOf(Color(0xFFF5505A), Color(0xFFE0407B))
        PhotoTaskCategory.Collect -> listOf(Color(0xFFE07400), Color(0xFFD9480F))
        PhotoTaskCategory.Remember -> listOf(Color(0xFF0E9F8F), Color(0xFF1272D6))
    }

/** A diagonal brush over [gradientColors], drawn from the chip's top start to its bottom end. */
val PhotoTaskCategory.gradientBrush: Brush
    get() = Brush.linearGradient(gradientColors)
