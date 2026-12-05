package com.picmorrow.ui.mascot

/**
 * The Kai mascot clips bundled in `composeResources/files`.
 *
 * [stillProgress] is the pose shown when Reduce Motion is on, and [showMillis] is how long a one-shot
 * cheer stays on screen before it slides away.
 */
enum class KaiClip(
    val path: String,
    val loop: Boolean,
    val stillProgress: Float,
    val showMillis: Long,
) {
    Hello(path = "files/kai_hello.json", loop = true, stillProgress = 0.25f, showMillis = 0L),
    GotIt(path = "files/kai_got_it.json", loop = false, stillProgress = 0.5f, showMillis = 2_200L),
    Wow(path = "files/kai_wow.json", loop = false, stillProgress = 0.73f, showMillis = 2_600L),
}
