package com.picmorrow.feature.onboarding

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.picmorrow.MainActivity
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_empty_title
import com.picmorrow.resources.active_take_photo
import com.picmorrow.resources.active_title
import com.picmorrow.resources.welcome_body
import com.picmorrow.resources.welcome_explore_first
import com.picmorrow.resources.welcome_take_first_photo
import com.picmorrow.resources.welcome_title
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WelcomeScreenUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun welcomeScreen_showsContentAfterLaunch() {
        composeRule.onNodeWithText(string(Res.string.welcome_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.welcome_body)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.welcome_take_first_photo)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.welcome_explore_first)).assertIsDisplayed()
    }

    @Test
    fun welcomeScreen_actionsAreClickable() {
        composeRule
            .onNodeWithText(string(Res.string.welcome_take_first_photo))
            .assertHasClickAction()
        composeRule
            .onNodeWithText(string(Res.string.welcome_explore_first))
            .assertHasClickAction()
    }

    @Test
    fun clickingExploreFirst_opensActiveScreen() {
        composeRule.onNodeWithText(string(Res.string.welcome_explore_first)).performClick()
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText(string(Res.string.active_title)).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.active_empty_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.active_take_photo)).assertIsDisplayed()
    }

    private fun string(resource: StringResource): String = runBlocking { getString(resource) }
}
