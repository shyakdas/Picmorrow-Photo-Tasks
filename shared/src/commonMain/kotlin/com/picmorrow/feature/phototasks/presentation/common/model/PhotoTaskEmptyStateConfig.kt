package com.picmorrow.feature.phototasks.presentation.common.model

import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource


data class PhotoTaskEmptyStateConfig(
    val titleRes: StringResource,
    val bodyRes: StringResource,
    val actionRes: StringResource,
    val iconRes: DrawableResource,
    val actionIconRes: DrawableResource = iconRes,
)
