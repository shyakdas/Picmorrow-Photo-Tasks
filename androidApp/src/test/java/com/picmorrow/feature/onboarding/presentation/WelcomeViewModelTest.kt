package com.picmorrow.feature.onboarding.presentation

import com.picmorrow.resources.Res
import com.picmorrow.resources.onboarding_hero_dark
import com.picmorrow.resources.onboarding_hero_light
import com.picmorrow.ui.theme.DarkSecondaryText
import com.picmorrow.ui.theme.LightSecondaryText
import org.junit.Assert.assertEquals
import org.junit.Test

class WelcomeViewModelTest {
    private val viewModel = WelcomeViewModel()

    @Test
    fun uiState_returnsLightThemeState() {
        val uiState = viewModel.uiState(darkTheme = false)

        assertEquals(Res.drawable.onboarding_hero_light, uiState.heroRes)
        assertEquals(LightSecondaryText, uiState.secondaryTextColor)
    }

    @Test
    fun uiState_returnsDarkThemeState() {
        val uiState = viewModel.uiState(darkTheme = true)

        assertEquals(Res.drawable.onboarding_hero_dark, uiState.heroRes)
        assertEquals(DarkSecondaryText, uiState.secondaryTextColor)
    }
}
