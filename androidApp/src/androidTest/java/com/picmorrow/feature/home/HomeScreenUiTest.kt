package com.picmorrow.feature.home

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.picmorrow.core.common.AppDateFormat
import com.picmorrow.core.common.formatDate
import com.picmorrow.feature.home.presentation.components.AiIntroSheetContent
import com.picmorrow.feature.home.presentation.model.HomeContentState
import com.picmorrow.feature.home.presentation.screen.HomeScreen
import com.picmorrow.feature.phototasks.domain.model.PhotoTask
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.resources.Res
import com.picmorrow.resources.active_camera_content_description
import com.picmorrow.resources.active_completed_tab
import com.picmorrow.resources.active_empty_body
import com.picmorrow.resources.active_empty_title
import com.picmorrow.resources.active_settings_content_description
import com.picmorrow.resources.active_take_photo
import com.picmorrow.resources.active_title
import com.picmorrow.resources.ai_intro_deadline
import com.picmorrow.resources.ai_intro_fill
import com.picmorrow.resources.ai_intro_got_it
import com.picmorrow.resources.ai_intro_privacy
import com.picmorrow.resources.ai_intro_title
import com.picmorrow.resources.completed_empty_body
import com.picmorrow.resources.completed_empty_storage_note
import com.picmorrow.resources.completed_empty_title
import com.picmorrow.resources.filter_all
import com.picmorrow.resources.filter_buy
import com.picmorrow.resources.filter_parking
import com.picmorrow.resources.home_ai_badge_content_description
import com.picmorrow.ui.theme.Coral
import com.picmorrow.ui.theme.PicmorrowTheme
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class HomeScreenUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun homeScreen_showsHeaderFiltersAndActiveEmptyState() {
        showHome()
        composeRule.onAllNodesWithText(string(Res.string.active_title)).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.filter_all)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.filter_parking)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.filter_buy)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.active_empty_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.active_empty_body)).assertIsDisplayed()
    }

    @Test
    fun homeScreen_showsBottomNavigationItems() {
        showHome()
        composeRule.onAllNodesWithText(string(Res.string.active_title)).onFirst().assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.active_completed_tab)).assertIsDisplayed()
    }

    @Test
    fun homeScreen_actionsAreClickable() {
        showHome()
        composeRule
            .onNodeWithContentDescription(string(Res.string.active_take_photo))
            .assertHasClickAction()
        composeRule
            .onNodeWithContentDescription(string(Res.string.active_settings_content_description))
            .assertHasClickAction()
        // The empty state has its own camera button, so the floating one stays hidden.
        composeRule
            .onNodeWithContentDescription(string(Res.string.active_camera_content_description))
            .assertDoesNotExist()
    }

    @Test
    fun homeScreen_showsCameraFabOverTaskList() {
        showHome(HomeContentState(activeTasks = listOf(task(7, TaskCategory.Parking, "Find car"))))
        composeRule
            .onNodeWithContentDescription(string(Res.string.active_camera_content_description))
            .assertHasClickAction()
        composeRule.onNodeWithContentDescription(string(Res.string.active_take_photo)).assertDoesNotExist()
    }

    @Test
    fun homeScreen_showsSavedCardsAndCompletesTask() {
        var completedId: Long? = null
        var openedId: Long? = null
        showHome(
            HomeContentState(
                activeTasks = listOf(
                    task(7, TaskCategory.Parking, "Car - B2, pillar C14"),
                    task(8, TaskCategory.Buy, "Check this bulb size"),
                ),
            ),
            onCompleteClick = { completedId = it },
            onTaskClick = { openedId = it },
        )

        composeRule.onNodeWithText("Car - B2, pillar C14").assertIsDisplayed()
        composeRule.onNodeWithText("Check this bulb size").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Complete Car - B2, pillar C14").performClick()
        assertEquals(7L, completedId)
        composeRule.onNodeWithText("Check this bulb size").performClick()
        assertEquals(8L, openedId)
    }

    @Test
    fun homeScreen_filtersByCategoryAndShowsCompletedTasks() {
        val completedAt = Instant.parse("2026-09-07T12:00:00Z").toEpochMilli()
        showHome(
            HomeContentState(
                activeTasks = listOf(task(7, TaskCategory.Parking, "Find car"), task(8, TaskCategory.Buy, "Buy milk")),
                completedTasks = listOf(
                    task(9, TaskCategory.Collect, "Pick up parcel").copy(completedAtMillis = completedAt),
                ),
            ),
        )

        // The Buy filter chip, not the "Buy" category label on the Buy milk card: only chips are selectable.
        composeRule
            .onNode(
                hasText(string(Res.string.filter_buy)) and
                    SemanticsMatcher.keyIsDefined(SemanticsProperties.Selected),
            )
            .performClick()
        composeRule.onNodeWithText("Buy milk").assertIsDisplayed()
        composeRule.onNodeWithText("Find car").assertDoesNotExist()
        composeRule.onNodeWithText(string(Res.string.filter_all)).performClick()
        composeRule.onNodeWithText(string(Res.string.active_completed_tab)).performClick()
        composeRule.onNodeWithText("Pick up parcel").assertIsDisplayed()
        composeRule
            .onNodeWithText("Completed ${formatDate(completedAt, AppDateFormat.DayMonth)}")
            .assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.filter_all)).assertDoesNotExist()
        composeRule.onNodeWithContentDescription(
            string(Res.string.active_camera_content_description),
        ).assertDoesNotExist()
    }

    @Test
    fun homeScreen_aiBadgeOpensTheIntro() {
        var aiClicks = 0
        showHome(onAiBadgeClick = { aiClicks++ })

        composeRule.onNodeWithContentDescription(string(Res.string.home_ai_badge_content_description))
            .assertIsDisplayed()
            .assertHasClickAction()
            .performClick()

        assertEquals(1, aiClicks)
    }

    @Test
    fun aiIntroSheet_showsFeaturesAndPrivacyPromise() {
        var gotIt = 0
        composeRule.setContent {
            PicmorrowTheme { AiIntroSheetContent(accent = Coral, onGotIt = { gotIt++ }) }
        }

        composeRule.onNodeWithText(string(Res.string.ai_intro_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.ai_intro_fill)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.ai_intro_deadline)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.ai_intro_privacy)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.ai_intro_got_it)).performClick()

        assertEquals(1, gotIt)
    }

    @Test
    fun homeScreen_showsCompletedEmptyState() {
        showHome()

        composeRule.onNodeWithText(string(Res.string.active_completed_tab)).performClick()

        composeRule.onNodeWithText(string(Res.string.completed_empty_title)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.completed_empty_body)).assertIsDisplayed()
        composeRule.onNodeWithText(string(Res.string.completed_empty_storage_note)).assertIsDisplayed()
    }

    private fun showHome(
        state: HomeContentState = HomeContentState(),
        onCompleteClick: (Long) -> Unit = {},
        onTaskClick: (Long) -> Unit = {},
        onAiBadgeClick: () -> Unit = {},
    ) {
        composeRule.setContent {
            PicmorrowTheme {
                HomeScreen(
                    onTakePhotoClick = {},
                    onSettingsClick = {},
                    onCompleteClick = onCompleteClick,
                    onTaskClick = onTaskClick,
                    contentState = state,
                    onAiBadgeClick = onAiBadgeClick,
                )
            }
        }
    }

    private fun task(id: Long, category: TaskCategory, title: String) =
        PhotoTask(id, "", category, title, "", null, null)

    private fun string(resource: StringResource): String = runBlocking { getString(resource) }
}
