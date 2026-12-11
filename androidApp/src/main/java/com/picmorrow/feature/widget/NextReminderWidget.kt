@file:Suppress("MagicNumber") // Widget sizes in dp and sp.

package com.picmorrow.feature.widget

import android.content.Context
import android.content.Intent
import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.picmorrow.MainActivity
import com.picmorrow.R
import com.picmorrow.feature.widget.domain.NextReminder
import com.picmorrow.feature.widget.domain.ObserveNextReminderUseCase
import com.picmorrow.navigation.AppDestination
import kotlinx.coroutines.flow.first
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Home screen widget with the next reminder: the task's title and when it fires. A tap opens that
 * task; with no reminder ahead it offers the camera instead.
 */
class NextReminderWidget : GlanceAppWidget(), KoinComponent {
    private val observeNextReminder: ObserveNextReminderUseCase by inject()

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val next = observeNextReminder().first()
        val content = NextReminderWidgetContent.from(context, next)
        provideContent {
            GlanceTheme {
                NextReminderCard(content = content, openIntent = openIntent(context, next))
            }
        }
    }

    internal companion object {
        /** Opens the task behind [next], or the camera when there is none. */
        fun openIntent(context: Context, next: NextReminder?): Intent =
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                val route = next?.let { AppDestination.TaskDetails.route(it.taskId) } ?: AppDestination.Camera.route
                putExtra(MainActivity.EXTRA_START_DESTINATION, route)
            }
    }
}

/** The three lines the widget shows, worked out before Glance draws them. */
internal data class NextReminderWidgetContent(val label: String, val title: String, val detail: String) {
    companion object {
        fun from(context: Context, next: NextReminder?): NextReminderWidgetContent =
            if (next == null) {
                NextReminderWidgetContent(
                    label = context.getString(R.string.widget_next_reminder_name),
                    title = context.getString(R.string.widget_no_reminders),
                    detail = context.getString(R.string.widget_take_photo),
                )
            } else {
                NextReminderWidgetContent(
                    label = context.getString(R.string.widget_next_reminder_name),
                    title = next.title.ifBlank { context.getString(R.string.widget_untitled_task) },
                    detail = DateUtils.formatDateTime(context, next.reminderAtMillis, TimeFormat),
                )
            }

        private const val TimeFormat =
            DateUtils.FORMAT_SHOW_WEEKDAY or DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or
                DateUtils.FORMAT_ABBREV_ALL
    }
}

@Composable
private fun NextReminderCard(content: NextReminderWidgetContent, openIntent: Intent) {
    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .cornerRadius(20.dp)
            .background(GlanceTheme.colors.widgetBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable(actionStartActivity(openIntent)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = content.label,
            style = TextStyle(color = GlanceTheme.colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Medium),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = content.title,
            style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 16.sp, fontWeight = FontWeight.Bold),
            maxLines = 2,
        )
        Spacer(modifier = GlanceModifier.height(2.dp))
        Text(
            text = content.detail,
            style = TextStyle(color = GlanceTheme.colors.onSurfaceVariant, fontSize = 13.sp),
            maxLines = 1,
        )
    }
}
