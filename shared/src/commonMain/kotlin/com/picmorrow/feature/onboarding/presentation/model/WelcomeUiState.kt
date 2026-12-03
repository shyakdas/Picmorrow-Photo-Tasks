package com.picmorrow.feature.onboarding.presentation.model

import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource

data class WelcomeUiState(
    val heroRes: DrawableResource,
    val secondaryTextColor: Color,
)
