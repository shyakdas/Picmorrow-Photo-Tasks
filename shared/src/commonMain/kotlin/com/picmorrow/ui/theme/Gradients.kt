@file:Suppress("MagicNumber")

package com.picmorrow.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Warm peach through coral to rose: the fill for the app's main camera and save buttons. */
val CoralGradientColors = listOf(Color(0xFFFF8A5B), Coral, Color(0xFFD9406A))

/** A diagonal brush over [CoralGradientColors]. */
val CoralGradient: Brush = Brush.linearGradient(CoralGradientColors)
