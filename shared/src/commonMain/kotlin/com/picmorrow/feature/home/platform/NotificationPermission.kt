package com.picmorrow.feature.home.platform

import androidx.compose.runtime.Composable

/** Asks once per screen instance for permission to post reminder notifications. */
@Composable
expect fun RequestNotificationPermissionEffect()
