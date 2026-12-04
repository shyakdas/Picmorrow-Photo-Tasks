package com.picmorrow.feature.onboarding.presentation

import com.picmorrow.feature.onboarding.presentation.model.WelcomeUiState
import com.picmorrow.resources.Res
import com.picmorrow.resources.onboarding_hero_dark
import com.picmorrow.resources.onboarding_hero_light
import com.picmorrow.ui.theme.DarkSecondaryText
import com.picmorrow.ui.theme.LightSecondaryText
import org.junit.Assert.assertEquals
import org.junit.Test

class WelcomeUiStateTest {
    @Test
    fun uiState_returnsLightThemeState() {
        val uiState = WelcomeUiState.forTheme(darkTheme = false)

        assertEquals(Res.drawable.onboarding_hero_light, uiState.heroRes)
        assertEquals(LightSecondaryText, uiState.secondaryTextColor)
    }

    @Test
    fun uiState_returnsDarkThemeState() {
        val uiState = WelcomeUiState.forTheme(darkTheme = true)

        assertEquals(Res.drawable.onboarding_hero_dark, uiState.heroRes)
        assertEquals(DarkSecondaryText, uiState.secondaryTextColor)
    }
}
