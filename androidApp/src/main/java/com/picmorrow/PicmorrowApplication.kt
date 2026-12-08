package com.picmorrow

import android.app.Application
import android.util.Log
import com.picmorrow.di.ReminderScopeQualifier
import com.picmorrow.di.appModule
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderRescheduler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class PicmorrowApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@PicmorrowApplication)
            modules(appModule)
        }
        rescheduleReminders()
    }

    /**
     * Android drops alarms on force stop, and reminders saved by older versions were WorkManager jobs.
     * Setting every upcoming reminder again on start covers both; it replaces alarms that already exist.
     */
    @Suppress("TooGenericExceptionCaught")
    private fun rescheduleReminders() {
        val rescheduler: TaskReminderRescheduler = get()
        get<CoroutineScope>(ReminderScopeQualifier).launch {
            try {
                rescheduler.rescheduleAll()
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                Log.e("PicmorrowApplication", "Could not set reminders again", exception)
            }
        }
    }
}
