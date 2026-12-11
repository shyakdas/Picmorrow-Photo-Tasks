package com.picmorrow.feature.widget

import android.content.Context
import app.cash.paparazzi.Paparazzi
import com.picmorrow.MainActivity
import com.picmorrow.R
import com.picmorrow.feature.phototasks.domain.model.TaskCategory
import com.picmorrow.feature.widget.domain.NextReminder
import com.picmorrow.navigation.AppDestination
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito

class NextReminderWidgetTest {
    @get:Rule
    val paparazzi = Paparazzi()

    @Test
    fun tapOpensTheTask() {
        val intent = NextReminderWidget.openIntent(context(), reminder)

        assertEquals(MainActivity::class.java.name, intent.component?.className)
        assertEquals(AppDestination.TaskDetails.route(42), intent.getStringExtra(MainActivity.EXTRA_START_DESTINATION))
    }

    @Test
    fun withNothingAheadTapOpensTheCamera() {
        val intent = NextReminderWidget.openIntent(context(), next = null)

        assertEquals(AppDestination.Camera.route, intent.getStringExtra(MainActivity.EXTRA_START_DESTINATION))
    }

    @Test
    fun emptyStateInvitesANewTask() {
        val content = NextReminderWidgetContent.from(context(), next = null)

        assertEquals(NextReminderWidgetContent("Next reminder", "No reminders coming up", "Tap to snap"), content)
    }

    private fun context(): Context {
        val context = Mockito.mock(Context::class.java)
        Mockito.`when`(context.packageName).thenReturn("com.picmorrow")
        Mockito.`when`(context.getString(R.string.widget_next_reminder_name)).thenReturn("Next reminder")
        Mockito.`when`(context.getString(R.string.widget_no_reminders)).thenReturn("No reminders coming up")
        Mockito.`when`(context.getString(R.string.widget_take_photo)).thenReturn("Tap to snap")
        return context
    }

    private companion object {
        val reminder =
            NextReminder(
                taskId = 42,
                title = "Pick up parcel",
                category = TaskCategory.Collect,
                reminderAtMillis = 1_000L,
            )
    }
}
