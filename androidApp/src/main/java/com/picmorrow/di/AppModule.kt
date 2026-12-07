package com.picmorrow.di

import com.picmorrow.feature.camera.data.CameraPermissionRequestTracker
import com.picmorrow.feature.phototasks.data.reading.MlKitPhotoTextReader
import com.picmorrow.feature.phototasks.data.reminder.AndroidTaskReminderNotifier
import com.picmorrow.feature.phototasks.data.reminder.AndroidTaskReminderScheduler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderActionHandler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderDelivery
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationCanceller
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationPublisher
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderWorker
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import com.picmorrow.feature.taskdetails.data.AndroidTaskPhotoStorage
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/**
 * Reminder notifications and the work behind their "Mark as done" button. Declared before [appModule],
 * which includes it, so it is initialised first.
 */
internal val reminderNotificationModule = module {
    single { AndroidTaskReminderNotifier(androidContext()) }
    single<TaskReminderNotificationPublisher> { get<AndroidTaskReminderNotifier>() }
    single<TaskReminderNotificationCanceller> { get<AndroidTaskReminderNotifier>() }
    single {
        TaskReminderActionHandler(
            repository = get(),
            notificationCanceller = get(),
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
            nowMillis = System::currentTimeMillis,
        )
    }
}

val appModule = module {
    includes(sharedDataModule, sharedUiModule, reminderNotificationModule)

    single { CameraPermissionRequestTracker(androidContext()) }

    single<TaskReminderScheduler> { AndroidTaskReminderScheduler(androidContext()) }
    singleOf(::TaskReminderDelivery)
    workerOf(::TaskReminderWorker)

    single<TaskPhotoStorage> { AndroidTaskPhotoStorage(androidContext()) }
    single<PhotoTextReader> { MlKitPhotoTextReader(androidContext()) }
}
