package com.picmorrow.core.analytics

import com.picmorrow.feature.camera.presentation.model.CameraPermissionState
import com.picmorrow.feature.home.presentation.model.HomeTab
import com.picmorrow.feature.phototasks.presentation.model.ReminderPreset
import com.picmorrow.feature.phototasks.presentation.model.analyticsChoice
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AnalyticsEventTest {
    private val allEvents =
        listOf(
            AnalyticsEvent.OnboardingStarted("story"),
            AnalyticsEvent.OnboardingChapterViewed(2),
            AnalyticsEvent.OnboardingStoryCompleted,
            AnalyticsEvent.OnboardingChoice(AnalyticsEvent.Choice.TakePhoto),
            AnalyticsEvent.CameraOpened(AnalyticsEvent.Source.Welcome),
            AnalyticsEvent.CameraPermissionResult("granted"),
            AnalyticsEvent.CameraPermissionSettingsOpened,
            AnalyticsEvent.CameraFlashToggled(true),
            AnalyticsEvent.CameraCategorySelected("Parking"),
            AnalyticsEvent.PhotoCaptured(null),
            AnalyticsEvent.PhotoCaptureFailed,
            AnalyticsEvent.CameraClosed,
            AnalyticsEvent.PhotoTextRead("found", lines = 3, suggestedCategory = "Buy", deadlineFound = true),
            createdEvent(),
            AnalyticsEvent.TaskTitleMissing,
            AnalyticsEvent.TaskSaveFailed,
            AnalyticsEvent.TaskDiscarded("retake"),
            AnalyticsEvent.TaskOpened(AnalyticsEvent.Source.Home),
            AnalyticsEvent.TaskCompleted(AnalyticsEvent.Source.Notification),
            AnalyticsEvent.TaskCompleteFailed("failed"),
            AnalyticsEvent.TaskDeleted,
            AnalyticsEvent.TaskDeleteFailed,
            AnalyticsEvent.AiIntroShown("auto"),
            AnalyticsEvent.AiIntroDismissed,
            AnalyticsEvent.SettingsOpened,
            AnalyticsEvent.NotificationPermissionResult(true),
            AnalyticsEvent.ReminderShown,
            AnalyticsEvent.ReminderMarkedDoneFromNotification,
            AnalyticsEvent.DeepLinkOpened("task-detail"),
            AnalyticsEvent.ThemeChanged("dark"),
            AnalyticsEvent.NotificationSettingsOpened,
            AnalyticsEvent.CameraShortcutRequested,
            AnalyticsEvent.ForceUpdateShown,
            AnalyticsEvent.ForceUpdateTapped,
            AnalyticsEvent.SoftUpdateShown,
            AnalyticsEvent.SoftUpdateAccepted,
            AnalyticsEvent.SoftUpdateLater,
            AnalyticsEvent.SoftUpdateRestarted,
            AnalyticsEvent.AnnouncementShown("outage-2027-01"),
            AnalyticsEvent.AnnouncementLinkOpened("outage-2027-01"),
            AnalyticsEvent.AnnouncementDismissed("x".repeat(200)),
            AnalyticsEvent.ExperimentExposure("home_empty_state", "control"),
            AnalyticsEvent.ReviewPromptRequested(3),
            AnalyticsEvent.TaskShared("Buy"),
            AnalyticsEvent.TaskCategoryChanged("Parking"),
            AnalyticsEvent.ReminderSet(AnalyticsEvent.ReminderChoice.Custom),
            AnalyticsEvent.ReminderRemoved,
            AnalyticsEvent.ParkingSpotRemoved,
            AnalyticsEvent.TaskFilterChanged(null),
            AnalyticsEvent.TaskLayoutChanged("wall"),
            AnalyticsEvent.SheetOpened(AnalyticsEvent.Sheet.Theme),
            AnalyticsEvent.AboutOpened,
            AnalyticsEvent.PrivacyPolicyOpened(AnalyticsEvent.Source.Settings),
            AnalyticsEvent.ExternalLinkOpened(AnalyticsEvent.Link.SourceCode, AnalyticsEvent.Source.About),
        )

    @Test
    fun namesFollowFirebaseRules() {
        allEvents.forEach { event ->
            assertTrue(event.name.matches(FirebaseNamePattern), "bad event name ${event.name}")
            event.params.keys.forEach { key ->
                assertTrue(key.matches(FirebaseNamePattern), "bad param key $key")
            }
            event.params.values.forEach { value ->
                assertTrue(value.length <= MaxParamValueLength, "param value too long: $value")
            }
        }
    }

    @Test
    fun eventNamesAreUnique() {
        val names = allEvents.map { it.name }

        assertEquals(names.size, names.toSet().size)
    }

    @Test
    fun taskCreatedCarriesItsDetails() {
        val event = createdEvent()

        assertEquals("task_created", event.name)
        assertEquals(
            mapOf(
                "category" to "Buy",
                "ai_suggested" to "true",
                "ai_title_kept" to "false",
                "has_reminder" to "true",
                "has_notes" to "false",
                "deadline_suggested" to "true",
            ),
            event.params,
        )
    }

    @Test
    fun missingCategoryIsSentAsNone() {
        assertEquals("none", createdEvent(category = null).params["category"])
        assertEquals("none", AnalyticsEvent.PhotoCaptured(null).params["category"])
        assertEquals("none", AnalyticsEvent.PhotoTextRead("nothing").params["suggested_category"])
    }

    @Test
    fun suggestionSourceUsesFixedWords() {
        assertEquals("none", AnalyticsEvent.PhotoTextRead("nothing").params["suggestion_source"])
        assertEquals(
            listOf("text", "image", "none"),
            AnalyticsEvent.SuggestionSource.entries.map {
                AnalyticsEvent.PhotoTextRead("found", suggestionSource = it).params["suggestion_source"]
            },
        )
    }

    @Test
    fun textLineCountsAreBucketed() {
        val buckets = listOf(0, 1, 5, 6, 20, 21, 400).map { AnalyticsEvent.PhotoTextRead("found", it).params["lines"] }

        assertEquals(listOf("0", "1-5", "1-5", "6-20", "6-20", "21+", "21+"), buckets)
    }

    @Test
    fun sourcesChoicesAndPermissionStatesUseFixedWords() {
        assertEquals("notification", AnalyticsEvent.TaskCompleted(AnalyticsEvent.Source.Notification).params["source"])
        assertEquals("explore", AnalyticsEvent.OnboardingChoice(AnalyticsEvent.Choice.Explore).params["choice"])
        assertEquals(
            listOf("granted", "requestable", "denied", "permanently_denied"),
            CameraPermissionState.entries.map { it.analyticsValue },
        )
    }

    @Test
    fun fixedWordsAreSnakeCase() {
        val words = AnalyticsEvent.Source.entries.map { it.value } +
            AnalyticsEvent.Sheet.entries.map { it.value } +
            AnalyticsEvent.ReminderChoice.entries.map { it.value } +
            AnalyticsEvent.Link.entries.map { it.value }

        words.forEach { assertTrue(it.matches(FirebaseNamePattern), "not snake_case: $it") }
    }

    @Test
    fun newScreenAndActionEventsCarryTheirDetails() {
        assertEquals(mapOf("category" to "all"), AnalyticsEvent.TaskFilterChanged(null).params)
        assertEquals(mapOf("category" to "Buy"), AnalyticsEvent.TaskFilterChanged("Buy").params)
        assertEquals(mapOf("sheet" to "task_share"), AnalyticsEvent.SheetOpened(AnalyticsEvent.Sheet.TaskShare).params)
        assertEquals(
            mapOf("choice" to "deadline"),
            AnalyticsEvent.ReminderSet(AnalyticsEvent.ReminderChoice.Deadline).params,
        )
        assertEquals(
            mapOf("link" to "license", "source" to "about"),
            AnalyticsEvent.ExternalLinkOpened(AnalyticsEvent.Link.License, AnalyticsEvent.Source.About).params,
        )
        assertEquals(
            mapOf("source" to "about"),
            AnalyticsEvent.PrivacyPolicyOpened(AnalyticsEvent.Source.About).params,
        )
    }

    @Test
    fun reminderPresetsMapToTheirChoice() {
        assertEquals(
            listOf("in_one_hour", "this_evening", "tomorrow_morning"),
            ReminderPreset.entries.map { it.analyticsChoice.value },
        )
    }

    @Test
    fun homeTabsHaveScreenNames() {
        assertEquals(listOf("home", "completed"), HomeTab.entries.map { it.screenName })
    }

    @Test
    fun noOpTrackerAcceptsEverything() {
        allEvents.forEach(NoOpAnalyticsTracker::logEvent)
        NoOpAnalyticsTracker.logScreen("home")
        NoOpAnalyticsTracker.setCollectionEnabled(false)
    }

    private fun createdEvent(category: String? = "Buy") =
        AnalyticsEvent.TaskCreated(
            category = category,
            aiSuggested = true,
            aiTitleKept = false,
            hasReminder = true,
            hasNotes = false,
            deadlineSuggested = true,
        )

    private companion object {
        val FirebaseNamePattern = Regex("^[a-z][a-z0-9_]{0,39}$")
        const val MaxParamValueLength = 100
    }
}
