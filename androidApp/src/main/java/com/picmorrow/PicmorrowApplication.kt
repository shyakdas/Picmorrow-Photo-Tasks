package com.picmorrow

import android.app.Application
import com.google.firebase.messaging.FirebaseMessaging
import com.picmorrow.di.ReminderScopeQualifier
import com.picmorrow.di.appModule
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderRescheduler
import com.picmorrow.feature.pushmessages.data.PushNotificationPublisher
import com.picmorrow.feature.pushmessages.data.PushTopicSubscriber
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
        // Push messages for update news: the channel Firebase shows them on, and the topic they go to.
        PushNotificationPublisher(this).createChannel()
        PushTopicSubscriber(FirebaseMessaging::getInstance).subscribe()
        // Keeps the "Next reminder" home screen widget in step with tasks while the app runs.
        NextReminderWidgetUpdater(this, get(), get(ReminderScopeQualifier)).start()
    }
}
