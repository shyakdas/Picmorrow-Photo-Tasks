package com.picmorrow.feature.camera

import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.picmorrow.feature.camera.presentation.screen.CameraPermissionScreen
import com.picmorrow.resources.Res
import com.picmorrow.resources.camera_close_content_description
import com.picmorrow.resources.camera_permission_action
import com.picmorrow.resources.camera_permission_body
import com.picmorrow.resources.camera_permission_open_settings
import com.picmorrow.resources.camera_permission_permanent_body
import com.picmorrow.resources.camera_permission_permanent_title
import com.picmorrow.resources.camera_permission_rationale_body
import com.picmorrow.resources.camera_permission_title
import com.picmorrow.ui.theme.PicmorrowTheme
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CameraPermissionScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun cameraPermissionScreen_showsPermissionContent() {
        setContent()

        composeRule.onNodeWithText(string(Res.string.camera_permission_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.camera_permission_body)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.camera_permission_action)).assertIsDisplayed()
        composeRule
            .onNodeWithContentDescription(string(Res.string.camera_close_content_description))
            .assertIsDisplayed()
    }

    @Test
    fun cameraPermissionScreen_actionsAreClickable() {
        setContent()

        composeRule
            .onNodeWithText(string(Res.string.camera_permission_action))
            .assertHasClickAction()
        composeRule
            .onNodeWithContentDescription(string(Res.string.camera_close_content_description))
            .assertHasClickAction()
    }

    @Test
    fun cameraPermissionScreen_invokesActions() {
        var closeClickCount = 0
        var actionClickCount = 0

        setContent(
            onCloseClick = { closeClickCount++ },
            onActionClick = { actionClickCount++ },
        )

        composeRule
            .onNodeWithContentDescription(string(Res.string.camera_close_content_description))
            .performClick()
        composeRule.onNodeWithText(string(Res.string.camera_permission_action)).performClick()

        assertEquals(1, closeClickCount)
        assertEquals(1, actionClickCount)
    }

    @Test
    fun cameraPermissionScreen_showsSettingsActionForPermanentDenial() {
        setContent(isPermanentlyDenied = true)

        composeRule.onNodeWithText(string(Res.string.camera_permission_permanent_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.camera_permission_permanent_body)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.camera_permission_open_settings)).assertHasClickAction()
    }

    @Test
    fun cameraPermissionScreen_showsRationaleAfterRecoverableDenial() {
        setContent(showRationale = true)

        composeRule.onNodeWithText(string(Res.string.camera_permission_rationale_body)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.camera_permission_action)).assertHasClickAction()
    }

    private fun setContent(
        onCloseClick: () -> Unit = {},
        onActionClick: () -> Unit = {},
        showRationale: Boolean = false,
        isPermanentlyDenied: Boolean = false,
    ) {
        composeRule.setContent {
            PicmorrowTheme {
                CameraPermissionScreen(
                    onCloseClick = onCloseClick,
                    onActionClick = onActionClick,
                    showRationale = showRationale,
                    isPermanentlyDenied = isPermanentlyDenied,
                )
            }
        }
    }

    private fun string(resource: StringResource): String = runBlocking { getString(resource) }
}
