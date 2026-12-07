package com.picmorrow.feature.onboarding

import androidx.compose.runtime.Composable
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.android.resources.ScreenOrientation
import com.picmorrow.feature.onboarding.presentation.components.rememberWelcomeStoryState
import com.picmorrow.feature.onboarding.presentation.model.WelcomeUiState
import com.picmorrow.feature.onboarding.presentation.screen.WelcomeScreen
import com.picmorrow.resources.Res
import com.picmorrow.resources.onboarding_hero_dark
import com.picmorrow.resources.onboarding_hero_light
import com.picmorrow.ui.adaptive.AdaptiveLayoutInfo
import com.picmorrow.ui.adaptive.AdaptiveWidthClass
import com.picmorrow.ui.adaptive.ProvideAdaptiveLayoutInfo
import com.picmorrow.ui.theme.DarkSecondaryText
import com.picmorrow.ui.theme.LightSecondaryText
import com.picmorrow.ui.theme.PicmorrowTheme
import com.picmorrow.testing.stillSnapshot
import org.junit.Rule
import org.junit.Test

class WelcomeScreenScreenshotTest {

    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5)

    @Test
    fun welcome_light() {
        paparazzi.stillSnapshot {
            WelcomeSnapshotContent(darkTheme = false)
        }
    }

    @Test
    fun welcome_dark() {
        paparazzi.stillSnapshot {
            WelcomeSnapshotContent(darkTheme = true)
        }
    }

    @Test
    fun welcome_story_snap_light() {
        paparazzi.stillSnapshot {
            WelcomeSnapshotContent(darkTheme = false, storyProgress = 1f)
        }
    }

    @Test
    fun welcome_story_reminder_dark() {
        paparazzi.stillSnapshot {
            WelcomeSnapshotContent(darkTheme = true, storyProgress = 2f)
        }
    }

    @Test
    fun welcome_story_list_light() {
        paparazzi.stillSnapshot {
            WelcomeSnapshotContent(darkTheme = false, storyProgress = 3f)
        }
    }

    @Test
    fun welcome_story_actions_dark() {
        paparazzi.stillSnapshot {
            WelcomeSnapshotContent(darkTheme = true, storyProgress = 4f)
        }
    }

    @Test
    fun welcome_story_mid_transition_light() {
        paparazzi.stillSnapshot {
            WelcomeSnapshotContent(darkTheme = false, storyProgress = 0.4f)
        }
    }

    @Test
    fun welcome_compact_landscape_split_screen() {
        paparazzi.unsafeUpdateConfig(
            DeviceConfig.PIXEL_5.copy(
                screenWidth = 1_000,
                screenHeight = 700,
                density = Density.XHIGH,
                orientation = ScreenOrientation.LANDSCAPE,
            ),
        )
        paparazzi.stillSnapshot {
            ProvideAdaptiveLayoutInfo(
                AdaptiveLayoutInfo(AdaptiveWidthClass.Compact, true, false, false),
            ) {
                WelcomeSnapshotContent(darkTheme = false)
            }
        }
    }
}

@Composable
private fun WelcomeSnapshotContent(darkTheme: Boolean, storyProgress: Float = 0f) {
    PicmorrowTheme(darkTheme = darkTheme) {
        WelcomeScreen(
            uiState = welcomeUiState(darkTheme),
            onTakeFirstPhotoClick = {},
            onExploreFirstClick = {},
            storyState = rememberWelcomeStoryState(initialProgress = storyProgress),
        )
    }
}

private fun welcomeUiState(darkTheme: Boolean): WelcomeUiState =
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
