package com.picmorrow.ui.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import platform.UIKit.UIAccessibilityIsReduceMotionEnabled

@Composable
internal actual fun systemReduceMotionReader(): () -> Boolean = remember { { UIAccessibilityIsReduceMotionEnabled() } }
