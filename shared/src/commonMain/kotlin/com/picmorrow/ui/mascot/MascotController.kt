package com.picmorrow.ui.mascot

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** Lets any screen ask Kai to cheer; [MascotOverlay] or an inline Kai shows the current [cheer]. */
@Stable
class MascotController {
    var cheer by mutableStateOf<MascotCheer?>(null)
        private set

    /**
     * How many on-screen Kais can play a cheer themselves (the empty home). While one is showing,
     * the overlay stays hidden so Kai never appears twice or covers that screen's button.
     */
    var inlineHosts by mutableIntStateOf(0)
        private set

    private var nextId = 0

    fun attachInlineHost() {
        inlineHosts++
    }

    fun detachInlineHost() {
        inlineHosts--
    }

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
