package com.picmorrow.testing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import app.cash.paparazzi.Paparazzi
import com.picmorrow.ui.motion.LocalReduceMotion

/**
 * Snapshots [content] with reduced motion on, so entrance animations (cascades, pops) render their
 * final frame instead of the first one. Paparazzi does not set LocalInspectionMode for us.
 */
fun Paparazzi.stillSnapshot(name: String? = null, content: @Composable () -> Unit) {
    snapshot(name = name) {
        CompositionLocalProvider(LocalReduceMotion provides true, content = content)
    }
}
