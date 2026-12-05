package com.picmorrow.ui.mascot

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** Lets any screen ask Kai to cheer; [MascotOverlay] shows the current [cheer] above the app. */
@Stable
class MascotController {
    var cheer by mutableStateOf<MascotCheer?>(null)
        private set

    private var nextId = 0

    fun cheer(clip: KaiClip) {
        nextId++
        cheer = MascotCheer(clip, nextId)
    }

    /** Hides [shown] unless a newer cheer has already replaced it. */
    fun dismiss(shown: MascotCheer) {
        if (cheer == shown) cheer = null
    }
}

/** Without a host (previews, snapshot tests) cheers are recorded but nothing draws them. */
val LocalMascot = staticCompositionLocalOf { MascotController() }
