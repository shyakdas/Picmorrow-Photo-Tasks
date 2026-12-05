package com.picmorrow.ui.mascot

/** One request for Kai to pop up. [id] makes a repeat of the same clip restart it. */
data class MascotCheer(val clip: KaiClip, val id: Int)
