package com.picmorrow

import android.app.Application
import com.picmorrow.di.ReminderScopeQualifier
import com.picmorrow.di.appModule
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderRescheduler
import com.picmorrow.feature.widget.NextReminderWidgetUpdater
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
        // Android drops alarms on force stop, and older versions saved reminders as WorkManager jobs:
        // set every upcoming reminder again. It replaces alarms that already exist.
        get<TaskReminderRescheduler>().launchRescheduleAll(get(ReminderScopeQualifier))
        // Keeps the "Next reminder" home screen widget in step with tasks while the app runs.
        NextReminderWidgetUpdater(this, get(), get(ReminderScopeQualifier)).start()
    }
}
