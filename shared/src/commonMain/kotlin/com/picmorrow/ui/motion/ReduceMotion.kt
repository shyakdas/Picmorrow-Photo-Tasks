package com.picmorrow.ui.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.lifecycle.compose.LifecycleResumeEffect

/** True when the user asked the OS for reduced motion; provided once at the app root. */
val LocalReduceMotion = staticCompositionLocalOf { false }

/**
 * Whether playful motion (3D tilt, bounces, cascades, shared elements) should run. Off when the OS
 * asks for reduced motion, and in previews and snapshot tests so they render the final state.
 */
@Composable
@ReadOnlyComposable
fun motionEnabled(): Boolean = !LocalReduceMotion.current && !LocalInspectionMode.current

/** Reads the OS reduce-motion setting and re-reads it whenever the app comes back to the foreground. */
@Composable
fun rememberSystemReduceMotion(): Boolean {
    val read = systemReduceMotionReader()
    var reduced by remember(read) { mutableStateOf(read()) }
    LifecycleResumeEffect(read) {
        reduced = read()
        onPauseOrDispose { }
    }
    return reduced
}

/** Android: "Remove animations" (animator duration scale 0). iOS: Reduce Motion. */
@Composable
internal expect fun systemReduceMotionReader(): () -> Boolean
