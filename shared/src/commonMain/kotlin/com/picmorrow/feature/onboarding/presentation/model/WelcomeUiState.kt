package com.picmorrow.feature.onboarding.presentation.model

import androidx.compose.ui.graphics.Color
import com.picmorrow.resources.Res
import com.picmorrow.resources.onboarding_hero_dark
import com.picmorrow.resources.onboarding_hero_light
import com.picmorrow.ui.theme.DarkSecondaryText
import com.picmorrow.ui.theme.LightSecondaryText
import org.jetbrains.compose.resources.DrawableResource

data class WelcomeUiState(
    val heroRes: DrawableResource,
    val secondaryTextColor: Color,
) {
    companion object {
        /** Welcome has no data to load; its look only depends on the theme. */
        fun forTheme(darkTheme: Boolean): WelcomeUiState =
            if (darkTheme) {
                WelcomeUiState(heroRes = Res.drawable.onboarding_hero_dark, secondaryTextColor = DarkSecondaryText)
            } else {
                WelcomeUiState(heroRes = Res.drawable.onboarding_hero_light, secondaryTextColor = LightSecondaryText)
            }
    }
}
