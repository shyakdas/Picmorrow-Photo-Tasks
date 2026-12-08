package com.picmorrow.core.analytics

/**
 * Every analytics event the app sends, so names and parameters stay fixed in one place. Names and
 * keys follow Firebase rules: snake_case, at most 40 characters, starting with a letter.
 */
sealed class AnalyticsEvent(val name: String, val params: Map<String, String> = emptyMap()) {
    data object WelcomeStoryCompleted : AnalyticsEvent("welcome_story_completed")

    data object FirstPhotoTaken : AnalyticsEvent("first_photo_taken")

    data class TaskCreated(val category: String?, val filledByAi: Boolean, val hasReminder: Boolean) :
        AnalyticsEvent(
            name = "task_created",
            params = mapOf(
                "category" to (category ?: NoCategory),
                "filled_by_ai" to filledByAi.toString(),
                "has_reminder" to hasReminder.toString(),
            ),
        )

    data object TaskCompleted : AnalyticsEvent("task_completed")

    data object ReminderMarkedDoneFromNotification : AnalyticsEvent("reminder_done_from_notification")

    private companion object {
        const val NoCategory = "none"
    }
}
