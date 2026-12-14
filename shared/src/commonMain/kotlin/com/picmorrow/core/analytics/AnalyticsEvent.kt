package com.picmorrow.core.analytics

/**
 * Every analytics event the app sends, so names and parameters stay fixed in one place. Names and
 * keys follow Firebase rules: snake_case, at most 40 characters, starting with a letter. Values are
 * short fixed words (a category, a source), never photo text, task titles or notes.
 *
 * The onboarding funnel, in order: [OnboardingStarted], [OnboardingChapterViewed],
 * [OnboardingStoryCompleted], [OnboardingChoice], [CameraOpened], [PhotoCaptured], [TaskCreated].
 * Screen views come on top of these from the navigation host, plus one for each Home tab.
 */
sealed class AnalyticsEvent(val name: String, val params: Map<String, String> = emptyMap()) {
    // Onboarding

    /** The welcome screen appeared. [layout] is `story` (scroll story) or `hero` (short landscape). */
    data class OnboardingStarted(val layout: String) :
        AnalyticsEvent("onboarding_started", mapOf("layout" to layout))

    /** A welcome story chapter (1 to 4) came to rest on screen, once per chapter. */
    data class OnboardingChapterViewed(val chapter: Int) :
        AnalyticsEvent("onboarding_chapter_viewed", mapOf("chapter" to chapter.toString()))

    /** The user swiped past the last chapter and the start buttons appeared. */
    data object OnboardingStoryCompleted : AnalyticsEvent("onboarding_story_completed")

    /** The start button the user picked. */
    data class OnboardingChoice(val choice: Choice) :
        AnalyticsEvent("onboarding_choice", mapOf("choice" to choice.value))

    // Camera

    data class CameraOpened(val source: Source) : AnalyticsEvent("camera_opened", mapOf("source" to source.value))

    data class CameraPermissionResult(val status: String) :
        AnalyticsEvent("camera_permission_result", mapOf("status" to status))

    data object CameraPermissionSettingsOpened : AnalyticsEvent("camera_permission_settings_opened")

    data class CameraFlashToggled(val enabled: Boolean) :
        AnalyticsEvent("camera_flash_toggled", mapOf("enabled" to enabled.toString()))

    data class CameraCategorySelected(val category: String) :
        AnalyticsEvent("camera_category_selected", mapOf("category" to category))

    /** A photo was taken. [category] is the one picked before the shot, if any. */
    data class PhotoCaptured(val category: String?) :
        AnalyticsEvent("photo_captured", mapOf("category" to (category ?: NoCategory)))

    data object PhotoCaptureFailed : AnalyticsEvent("photo_capture_failed")

    data object CameraClosed : AnalyticsEvent("camera_closed")

    // New task

    /**
     * The on-device text reading finished. [result] is `found`, `nothing` or `error`; [lines] is
     * a rough bucket of how many lines were read; [suggestedCategory] is the category the text
     * pointed to; [deadlineFound] says whether it named a date or time; [suggestionSource] says
     * whether the suggested title came from the text, from what the photo shows, or was not offered.
     */
    data class PhotoTextRead(
        val result: String,
        val lines: Int = 0,
        val suggestedCategory: String? = null,
        val deadlineFound: Boolean = false,
        val suggestionSource: SuggestionSource = SuggestionSource.None,
    ) : AnalyticsEvent(
        name = "photo_text_read",
        params = mapOf(
            "result" to result,
            "lines" to lineBucket(lines),
            "suggested_category" to (suggestedCategory ?: NoCategory),
            "deadline_found" to deadlineFound.toString(),
            "suggestion_source" to suggestionSource.value,
        ),
    )

    /**
     * A task was saved. [aiSuggested] says the photo's text offered a title; [aiTitleKept] says the
     * saved title is that suggestion unchanged; [deadlineSuggested] says the text named a deadline.
     */
    data class TaskCreated(
        val category: String?,
        val aiSuggested: Boolean,
        val aiTitleKept: Boolean,
        val hasReminder: Boolean,
        val hasNotes: Boolean,
        val deadlineSuggested: Boolean,
    ) : AnalyticsEvent(
        name = "task_created",
        params = mapOf(
            "category" to (category ?: NoCategory),
            "ai_suggested" to aiSuggested.toString(),
            "ai_title_kept" to aiTitleKept.toString(),
            "has_reminder" to hasReminder.toString(),
            "has_notes" to hasNotes.toString(),
            "deadline_suggested" to deadlineSuggested.toString(),
        ),
    )

    /** The category was changed on the New task form. */
    data class TaskCategoryChanged(val category: String) :
        AnalyticsEvent("task_category_changed", mapOf("category" to category))

    /** A reminder time was picked on the New task form. [choice] says how (see [ReminderChoice]). */
    data class ReminderSet(val choice: ReminderChoice) :
        AnalyticsEvent("reminder_set", mapOf("choice" to choice.value))

    data object ReminderRemoved : AnalyticsEvent("reminder_removed")

    /** The parking spot read from the photo was removed from the New task form. */
    data object ParkingSpotRemoved : AnalyticsEvent("parking_spot_removed")

    data object TaskTitleMissing : AnalyticsEvent("task_title_missing")

    data object TaskSaveFailed : AnalyticsEvent("task_save_failed")

    /** The new task was abandoned. [action] is `cancel` or `retake`. */
    data class TaskDiscarded(val action: String) : AnalyticsEvent("task_discarded", mapOf("action" to action))

    // Tasks

    data class TaskOpened(val source: Source) : AnalyticsEvent("task_opened", mapOf("source" to source.value))

    data class TaskCompleted(val source: Source, val savedToGallery: Boolean = false) :
        AnalyticsEvent(
            name = "task_completed",
            params = mapOf("source" to source.value, "saved_to_gallery" to savedToGallery.toString()),
        )

    /** Completing failed. [reason] is `gallery_denied`, `gallery_failed` or `failed`. */
    data class TaskCompleteFailed(val reason: String) :
        AnalyticsEvent("task_complete_failed", mapOf("reason" to reason))

    data object TaskDeleted : AnalyticsEvent("task_deleted")

    /** The task card image was handed to the share sheet (the user may still cancel there). */
    data class TaskShared(val category: String) : AnalyticsEvent("task_shared", mapOf("category" to category))

    data object TaskDeleteFailed : AnalyticsEvent("task_delete_failed")

    // Home

    /** The "AI is on" sheet opened, on its own the first time (`auto`) or from the badge (`badge`). */
    data class AiIntroShown(val trigger: String) : AnalyticsEvent("ai_intro_shown", mapOf("trigger" to trigger))

    data object AiIntroDismissed : AnalyticsEvent("ai_intro_dismissed")

    data object SettingsOpened : AnalyticsEvent("settings_opened")

    /** The category filter above the active list changed; `all` when it was cleared. */
    data class TaskFilterChanged(val category: String?) :
        AnalyticsEvent("task_filter_changed", mapOf("category" to (category ?: AllCategories)))

    /** The list layout toggle in the Home header: `cards` or `wall`. */
    data class TaskLayoutChanged(val layout: String) :
        AnalyticsEvent("task_layout_changed", mapOf("layout" to layout))

    // Sheets

    /** A bottom sheet or picker opened. Sheets with their own event (AI intro) are not repeated here. */
    data class SheetOpened(val sheet: Sheet) : AnalyticsEvent("sheet_opened", mapOf("sheet" to sheet.value))

    // Reminders and notifications

    data class NotificationPermissionResult(val granted: Boolean) :
        AnalyticsEvent("notification_permission_result", mapOf("granted" to granted.toString()))

    /** A reminder notification was shown (Android; iOS shows them without the app running). */
    data object ReminderShown : AnalyticsEvent("reminder_shown")

    data object ReminderMarkedDoneFromNotification : AnalyticsEvent("reminder_done_from_notification")

    /** The app opened a screen from outside: a reminder tap or the camera shortcut. */
    data class DeepLinkOpened(val screen: String) : AnalyticsEvent("deep_link_opened", mapOf("screen" to screen))

    // Settings

    data class ThemeChanged(val mode: String) : AnalyticsEvent("theme_changed", mapOf("mode" to mode))

    data object NotificationSettingsOpened : AnalyticsEvent("notification_settings_opened")

    data object CameraShortcutRequested : AnalyticsEvent("camera_shortcut_requested")

    data object AboutOpened : AnalyticsEvent("about_opened")

    /** The in-app privacy policy opened, from Settings or About. */
    data class PrivacyPolicyOpened(val source: Source) :
        AnalyticsEvent("privacy_policy_opened", mapOf("source" to source.value))

    /** A web page outside the app opened from [source] (About or the privacy policy). */
    data class ExternalLinkOpened(val link: Link, val source: Source) :
        AnalyticsEvent("external_link_opened", mapOf("link" to link.value, "source" to source.value))

    // App updates

    data object ForceUpdateShown : AnalyticsEvent("force_update_shown")

    data object ForceUpdateTapped : AnalyticsEvent("force_update_tapped")

    data object SoftUpdateShown : AnalyticsEvent("soft_update_shown")

    data object SoftUpdateAccepted : AnalyticsEvent("soft_update_accepted")

    data object SoftUpdateLater : AnalyticsEvent("soft_update_later")

    data object SoftUpdateRestarted : AnalyticsEvent("soft_update_restarted")

    // Announcements

    /** The Remote Config announcement banner appeared ([id] is the announcement's own id). */
    data class AnnouncementShown(val id: String) :
        AnalyticsEvent("announcement_shown", mapOf("announcement_id" to id.take(MaxParamLength)))

    data class AnnouncementLinkOpened(val id: String) :
        AnalyticsEvent("announcement_link_opened", mapOf("announcement_id" to id.take(MaxParamLength)))

    data class AnnouncementDismissed(val id: String) :
        AnalyticsEvent("announcement_dismissed", mapOf("announcement_id" to id.take(MaxParamLength)))

    // Experiments

    /** An A/B test's variant was read where the UI branches (once per experiment and launch). */
    data class ExperimentExposure(val experiment: String, val variant: String) :
        AnalyticsEvent("experiment_exposure", mapOf("experiment" to experiment, "variant" to variant))

    // Ratings

    /** The store's rating sheet was requested (the store may still not show it). */
    data class ReviewPromptRequested(val completedTasks: Int) :
        AnalyticsEvent("review_prompt_requested", mapOf("completed_tasks" to completedTasks.toString()))

    /** Where an action started. */
    enum class Source(val value: String) {
        Welcome("welcome"),
        Home("home"),
        Details("details"),
        Notification("notification"),
        Settings("settings"),
        About("about"),
        PrivacyPolicy("privacy_policy"),
    }

    /** Bottom sheets and pickers, for [SheetOpened]. */
    enum class Sheet(val value: String) {
        Reminder("reminder"),
        ReminderDateTime("reminder_date_time"),
        Theme("theme"),
        TaskCompletion("task_completion"),
        TaskShare("task_share"),
    }

    /** How a reminder time was picked: a preset, the date and time picker, or the photo's deadline. */
    enum class ReminderChoice(val value: String) {
        InOneHour("in_one_hour"),
        ThisEvening("this_evening"),
        TomorrowMorning("tomorrow_morning"),
        Custom("custom"),
        Deadline("deadline"),
    }

    /** Pages outside the app, for [ExternalLinkOpened]. */
    enum class Link(val value: String) {
        Support("support"),
        SourceCode("source_code"),
        License("license"),
        PrivacyPolicyWeb("privacy_policy_web"),
    }

    enum class SuggestionSource(val value: String) {
        Text("text"),
        Image("image"),
        None("none"),
    }

    enum class Choice(val value: String) {
        TakePhoto("take_photo"),
        Explore("explore"),
    }

    private companion object {
        const val NoCategory = "none"
        const val AllCategories = "all"
        const val FewLines = 5
        const val SomeLines = 20

        /** Firebase drops parameter values longer than this. */
        const val MaxParamLength = 100

        /** Buckets keep the parameter's values few, so reports group cleanly. */
        fun lineBucket(lines: Int): String =
            when {
                lines <= 0 -> "0"
                lines <= FewLines -> "1-5"
                lines <= SomeLines -> "6-20"
                else -> "21+"
            }
    }
}
