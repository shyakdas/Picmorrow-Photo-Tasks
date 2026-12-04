package com.picmorrow.feature.phototasks.data.reminder

import co.touchlab.kermit.Logger
import com.picmorrow.feature.phototasks.data.local.PhotoTaskDao
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import com.picmorrow.navigation.AppDestination
import com.picmorrow.resources.Res
import com.picmorrow.resources.reminder_notification_title
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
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
 *
 * Scheduling has to read the task first, so requests go through one queue processed in order:
 * a cancel issued right after a schedule (save, then complete) can never be overtaken by it.
 */
class IosTaskReminderScheduler(
    private val dao: PhotoTaskDao,
    private val scope: CoroutineScope,
) : TaskReminderScheduler {
    private val center: UNUserNotificationCenter
        get() = UNUserNotificationCenter.currentNotificationCenter()

    private val requests = Channel<ReminderRequest>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (request in requests) process(request)
        }
    }

    @Suppress("TooGenericExceptionCaught")
    private suspend fun process(request: ReminderRequest) {
        try {
            when (request) {
                is ReminderRequest.Schedule -> addNotification(request.taskId, request.reminderAtMillis)
                is ReminderRequest.Cancel -> removeNotification(request.taskId)
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            // One failed request must not stop the queue for every later reminder.
            Logger.withTag("IosTaskReminderScheduler").e(exception) { "Reminder request failed: $request" }
        }
    }

    override fun schedule(
        taskId: Long,
        reminderAtMillis: Long,
    ) {
        requests.trySend(ReminderRequest.Schedule(taskId, reminderAtMillis))
    }

    override fun cancel(taskId: Long) {
        requests.trySend(ReminderRequest.Cancel(taskId))
    }

    @OptIn(ExperimentalTime::class)
    private suspend fun addNotification(
        taskId: Long,
        reminderAtMillis: Long,
    ) {
        val task = dao.findById(taskId)
        if (task != null) {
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

    private fun removeNotification(taskId: Long) {
        val identifiers = listOf(identifier(taskId))
        center.removePendingNotificationRequestsWithIdentifiers(identifiers)
        center.removeDeliveredNotificationsWithIdentifiers(identifiers)
    }

    private fun identifier(taskId: Long): String = "photo-task-reminder-$taskId"

    private sealed interface ReminderRequest {
        data class Schedule(val taskId: Long, val reminderAtMillis: Long) : ReminderRequest

        data class Cancel(val taskId: Long) : ReminderRequest
    }

    companion object {
        /** userInfo key holding the route a tap on the notification should open. */
        const val RouteKey = "route"
        private const val MinimumDelaySeconds = 1.0
        private const val MillisPerSecond = 1000.0
    }
}
