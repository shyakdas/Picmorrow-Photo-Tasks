package com.picmorrow.ui.motion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback

/** Small vocabulary of haptics so every screen answers taps the same way on Android and iOS. */
@Immutable
class PicmorrowHaptics internal constructor(private val feedback: HapticFeedback) {
    /** Light tick for selections: chips, tabs, toggles. */
    fun tick() = feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)

    /** A meaningful action went through: capture, save, complete. */
    fun confirm() = feedback.performHapticFeedback(HapticFeedbackType.Confirm)

    /** Something failed or was refused. */
    fun reject() = feedback.performHapticFeedback(HapticFeedbackType.Reject)

    /** A card was lifted with a long press. */
    fun longPress() = feedback.performHapticFeedback(HapticFeedbackType.LongPress)
}

@Composable
fun rememberHaptics(): PicmorrowHaptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { PicmorrowHaptics(feedback) }
}
