package com.picmorrow.feature.onboarding

import android.Manifest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.picmorrow.MainActivity
import com.picmorrow.feature.onboarding.presentation.model.WelcomeStoryTimeline
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_empty_title
import com.picmorrow.resources.active_take_photo
import com.picmorrow.resources.active_title
import com.picmorrow.resources.welcome_body
import com.picmorrow.resources.welcome_explore_first
import com.picmorrow.resources.welcome_story_next
import com.picmorrow.resources.welcome_take_first_photo
import com.picmorrow.resources.welcome_title
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement

@RunWith(AndroidJUnit4::class)
class WelcomeScreenUiTest {

    // Home asks for the notification permission on first show. Granting it before launch keeps the
    // system dialog from covering the app, which would hide its Compose tree from the test.
    @get:Rule(order = 0)
    val notificationPermission = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                val instrumentation = InstrumentationRegistry.getInstrumentation()
                instrumentation.uiAutomation.grantRuntimePermission(
                    instrumentation.targetContext.packageName,
                    Manifest.permission.POST_NOTIFICATIONS,
                )
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun welcomeScreen_showsStoryWithoutActionsAfterLaunch() {
        composeRule.onNodeWithText(string(Res.string.welcome_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.welcome_body)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.welcome_take_first_photo)).assertDoesNotExist()
        composeRule.onNodeWithText(string(Res.string.welcome_explore_first)).assertDoesNotExist()
    }

    @Test
    fun welcomeScreen_actionsAppearAfterTheLastStep() {
        revealActions()
        composeRule.onNodeWithText(string(Res.string.welcome_take_first_photo)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.welcome_explore_first)).assertIsDisplayed()
    }

    @Test
    fun welcomeScreen_actionsAreClickable() {
        revealActions()
        composeRule
            .onNodeWithText(string(Res.string.welcome_take_first_photo))
            .assertHasClickAction()
        composeRule
            .onNodeWithText(string(Res.string.welcome_explore_first))
            .assertHasClickAction()
    }

    @Test
    fun clickingExploreFirst_opensActiveScreen() {
        revealActions()
        composeRule.onNodeWithText(string(Res.string.welcome_explore_first)).performClick()
        composeRule.waitForIdle()

        composeRule.onAllNodesWithText(string(Res.string.active_title)).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.active_empty_title)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(string(Res.string.active_take_photo)).assertIsDisplayed()
    }

    /** Taps the story through its four chapters and once more, which brings in the start buttons. */
    private fun revealActions() {
        val nextStepLabel = string(Res.string.welcome_story_next)
        val storyStage = SemanticsMatcher("has click label $nextStepLabel") { node ->
            node.config.getOrNull(SemanticsActions.OnClick)?.label == nextStepLabel
        }
        repeat(WelcomeStoryTimeline.ChapterCount) {
            composeRule.onAllNodes(storyStage).onFirst().performClick()
            composeRule.waitForIdle()
        }
    }

    private fun string(resource: StringResource): String = runBlocking { getString(resource) }
}
