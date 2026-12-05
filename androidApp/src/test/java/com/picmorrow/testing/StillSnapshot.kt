package com.picmorrow.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalInspectionMode
import app.cash.paparazzi.Paparazzi
import com.picmorrow.ui.motion.LocalReduceMotion

/**
 * Snapshots [content] the way a preview renders it: inspection mode and reduced motion on, so
 * entrance animations (cascades, pops) render their final frame and the async Kai mascot gives way
 * to the static empty-state icon. Paparazzi does not set LocalInspectionMode for us.
 */
fun Paparazzi.stillSnapshot(name: String? = null, content: @Composable () -> Unit) {
    snapshot(name = name) {
        CompositionLocalProvider(
            LocalInspectionMode provides true,
            LocalReduceMotion provides true,
            content = content,
        )
    }
}
