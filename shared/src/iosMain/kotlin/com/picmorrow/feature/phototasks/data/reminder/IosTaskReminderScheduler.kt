package com.picmorrow.feature.phototasks.data.reminder

import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import com.picmorrow.navigation.AppDestination
import com.picmorrow.resources.Res
import com.picmorrow.resources.reminder_notification_title
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNTimeIntervalNotificationTrigger
import platform.UserNotifications.UNUserNotificationCenter
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Schedules reminders as local notifications. A notification with the same identifier replaces
 * the previous one, and completing or deleting a task removes it.
 */
class IosTaskReminderScheduler(
    private val dao: PhotoTaskDao,
    private val scope: CoroutineScope,
) : TaskReminderScheduler {
    private val center: UNUserNotificationCenter
        get() = UNUserNotificationCenter.currentNotificationCenter()

    @OptIn(ExperimentalTime::class)
    override fun schedule(
        taskId: Long,
        reminderAtMillis: Long,
    ) {
        scope.launch {
            val task = dao.findById(taskId) ?: return@launch
            val notificationTitle = getString(Res.string.reminder_notification_title)
            val content = UNMutableNotificationContent().apply {
                setTitle(notificationTitle)
                setBody(task.title)
                setSound(UNNotificationSound.defaultSound)
                setUserInfo(mapOf<Any?, Any?>(RouteKey to AppDestination.TaskDetails.route(taskId)))
            }
            val delayMillis = reminderAtMillis - Clock.System.now().toEpochMilliseconds()
            val trigger = UNTimeIntervalNotificationTrigger.triggerWithTimeInterval(
                timeInterval = maxOf(MinimumDelaySeconds, delayMillis / MillisPerSecond),
                repeats = false,
            )
            val request = UNNotificationRequest.requestWithIdentifier(identifier(taskId), content, trigger)
            center.addNotificationRequest(request, withCompletionHandler = null)
        }
    }

    override fun cancel(taskId: Long) {
        val identifiers = listOf(identifier(taskId))
        center.removePendingNotificationRequestsWithIdentifiers(identifiers)
        center.removeDeliveredNotificationsWithIdentifiers(identifiers)
    }

    private fun identifier(taskId: Long): String = "photo-task-reminder-$taskId"

    companion object {
        /** userInfo key holding the route a tap on the notification should open. */
        const val RouteKey = "route"
        private const val MinimumDelaySeconds = 1.0
        private const val MillisPerSecond = 1000.0
    }
}
