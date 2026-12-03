package com.picmorrow.di

import com.picmorrow.MainViewModel
import com.picmorrow.feature.camera.data.CameraPermissionRequestTracker
import com.picmorrow.feature.camera.presentation.CameraViewModel
import com.picmorrow.feature.home.presentation.HomeViewModel
import com.picmorrow.feature.onboarding.presentation.WelcomeViewModel
import com.picmorrow.feature.phototasks.data.reminder.AndroidTaskReminderNotifier
import com.picmorrow.feature.phototasks.data.reminder.AndroidTaskReminderScheduler
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderDelivery
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderNotificationPublisher
import com.picmorrow.feature.phototasks.data.reminder.TaskReminderWorker
import com.picmorrow.feature.phototasks.domain.reminder.TaskReminderScheduler
import com.picmorrow.feature.phototasks.presentation.NewPhotoTaskViewModel
import com.picmorrow.feature.settings.presentation.ThemeSettingsViewModel
import com.picmorrow.feature.taskdetails.data.AndroidTaskPhotoStorage
import com.picmorrow.feature.taskdetails.domain.TaskPhotoStorage
import com.picmorrow.feature.taskdetails.presentation.TaskDetailsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    includes(sharedDataModule)

    single { CameraPermissionRequestTracker(androidContext()) }

    single<TaskReminderScheduler> { AndroidTaskReminderScheduler(androidContext()) }
    single<TaskReminderNotificationPublisher> { AndroidTaskReminderNotifier(androidContext()) }
    singleOf(::TaskReminderDelivery)
    workerOf(::TaskReminderWorker)

    single<TaskPhotoStorage> { AndroidTaskPhotoStorage(androidContext()) }

    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::NewPhotoTaskViewModel)
    viewModelOf(::ThemeSettingsViewModel)
    viewModelOf(::CameraViewModel)
    viewModelOf(::WelcomeViewModel)
    viewModel { (taskId: Long) -> TaskDetailsViewModel(taskId, get(), get()) }
}
