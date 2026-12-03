package com.picmorrow.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import com.picmorrow.feature.onboarding.presentation.model.WelcomeUiState
import com.picmorrow.resources.Res
import com.picmorrow.resources.onboarding_hero_dark
import com.picmorrow.resources.onboarding_hero_light
import com.picmorrow.ui.theme.DarkSecondaryText
import com.picmorrow.ui.theme.LightSecondaryText

class WelcomeViewModel : ViewModel() {
    fun uiState(darkTheme: Boolean): WelcomeUiState =
        if (darkTheme) {
            WelcomeUiState(
                heroRes = Res.drawable.onboarding_hero_dark,
                secondaryTextColor = DarkSecondaryText,
            )
        } else {
            WelcomeUiState(
                heroRes = Res.drawable.onboarding_hero_light,
                secondaryTextColor = LightSecondaryText,
            )
        }
}
