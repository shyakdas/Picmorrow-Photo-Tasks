package com.picmorrow.core.common

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/** App version shown on the About screen; each platform provides its own build values. */
@Immutable
data class AppVersion(
    val name: String,
    val code: Int,
)

val LocalAppVersion = staticCompositionLocalOf { AppVersion(name = "1.0", code = 1) }
