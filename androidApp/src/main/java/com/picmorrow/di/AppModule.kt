package com.picmorrow.di

import com.picmorrow.feature.camera.data.CameraPermissionRequestTracker
import com.picmorrow.feature.phototasks.data.reading.MlKitPhotoTextReader
import com.picmorrow.feature.phototasks.data.reminder.AndroidTaskReminderNotifier
import com.picmorrow.feature.phototasks.data.reminder.AndroidTaskReminderScheduler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderDelivery
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationPublisher
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderWorker
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import com.picmorrow.feature.taskdetails.data.AndroidTaskPhotoStorage
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val appModule = module {
    includes(sharedDataModule, sharedUiModule)

    single { CameraPermissionRequestTracker(androidContext()) }

    single<TaskReminderScheduler> { AndroidTaskReminderScheduler(androidContext()) }
    single<TaskReminderNotificationPublisher> { AndroidTaskReminderNotifier(androidContext()) }
    singleOf(::TaskReminderDelivery)
    workerOf(::TaskReminderWorker)

    single<TaskPhotoStorage> { AndroidTaskPhotoStorage(androidContext()) }
    single<PhotoTextReader> { MlKitPhotoTextReader(androidContext()) }
}
