package com.picmorrow.feature.home.platform

import androidx.compose.runtime.Composable

/**
 * Asks once per screen instance for permission to post reminder notifications. [onResult] gets the
 * answer only when the system prompt was actually shown, not when the answer was already stored.
 */
@Composable
expect fun RequestNotificationPermissionEffect(onResult: (granted: Boolean) -> Unit = {})
