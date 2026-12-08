package com.picmorrow

import android.app.Application
import com.picmorrow.core.config.FeatureFlags
import com.picmorrow.di.AppScopeQualifier
import com.picmorrow.di.ReminderScopeQualifier
import com.picmorrow.di.appModule
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderRescheduler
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
        // Android drops alarms on force stop, and older versions saved reminders as WorkManager jobs:
        // set every upcoming reminder again. It replaces alarms that already exist.
        get<TaskReminderRescheduler>().launchRescheduleAll(get(ReminderScopeQualifier))
        // Fetch Remote Config in the background; until it arrives, flags use their in-app defaults.
        val featureFlags = get<FeatureFlags>()
        get<CoroutineScope>(AppScopeQualifier).launch { featureFlags.refresh() }
    }
}
