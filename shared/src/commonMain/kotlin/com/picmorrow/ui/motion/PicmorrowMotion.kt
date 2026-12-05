package com.picmorrow.ui.motion

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring

/**
 * Shared motion language: physics-based springs so every animation can be interrupted and feels
 * alive. Use [bouncy] for presses and celebrations, [snappy] for layout and navigation.
 */
object PicmorrowMotion {
    const val BouncyDamping = 0.55f
    const val SnappyDamping = 0.85f
    const val PressedScale = 0.94f
    const val ScreenDurationMillis = 380
    const val FadeDurationMillis = 220
    const val StaggerMillis = 45L
    const val MaxStaggeredItems = 8

    fun <T> bouncy(): SpringSpec<T> = spring(dampingRatio = BouncyDamping, stiffness = Spring.StiffnessMediumLow)

    fun <T> snappy(): SpringSpec<T> = spring(dampingRatio = SnappyDamping, stiffness = Spring.StiffnessMedium)
}
