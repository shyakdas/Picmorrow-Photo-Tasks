package com.picmorrow.feature.widget

import android.content.Context
import android.util.Log
import androidx.glance.appwidget.updateAll
import com.picmorrow.core.crash.CrashReporter
import com.picmorrow.feature.widget.domain.ObserveNextReminderUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Redraws placed widgets whenever the next reminder changes while the app runs (a task saved,
 * completed or deleted). The widget's own 30 minute refresh covers a reminder that has just passed.
 */
internal class NextReminderWidgetUpdater(
    private val context: Context,
    private val observeNextReminder: ObserveNextReminderUseCase,
    private val scope: CoroutineScope,
    private val crashReporter: CrashReporter,
) {
    @Suppress("TooGenericExceptionCaught")
    fun start() {
        scope.launch {
            // The first value also redraws on launch, in case a reminder passed since the last update.
            observeNextReminder().collect {
                try {
                    NextReminderWidget().updateAll(context)
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    Log.w(LogTag, "Could not update the next reminder widget", exception)
                    crashReporter.recordNonFatal(exception)
                }
            }
        }
    }

    private companion object {
        const val LogTag = "NextReminderWidget"
    }
}
