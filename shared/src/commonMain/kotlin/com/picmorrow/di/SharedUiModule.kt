package com.picmorrow.di

import com.picmorrow.MainViewModel
import com.picmorrow.feature.announcement.presentation.AnnouncementViewModel
import com.picmorrow.feature.appupdate.presentation.SoftUpdateViewModel
import com.picmorrow.feature.camera.presentation.CameraViewModel
import com.picmorrow.feature.home.presentation.HomeViewModel
import com.picmorrow.feature.phototasks.presentation.NewPhotoTaskViewModel
import com.picmorrow.feature.settings.presentation.PrivacySettingsViewModel
import com.picmorrow.feature.settings.presentation.ThemeSettingsViewModel
import com.picmorrow.feature.taskdetails.presentation.TaskDetailsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

/** ViewModels for every shared screen. Platforms add reminders, gallery export and permissions. */
val sharedUiModule = module {
    viewModelOf(::MainViewModel)
    viewModelOf(::HomeViewModel)
    viewModelOf(::NewPhotoTaskViewModel)
    viewModelOf(::ThemeSettingsViewModel)
    viewModelOf(::PrivacySettingsViewModel)
    viewModelOf(::CameraViewModel)
    viewModelOf(::SoftUpdateViewModel)
    viewModelOf(::AnnouncementViewModel)
    viewModel { (taskId: Long) ->
        TaskDetailsViewModel(taskId, get(), get(), analytics = get(), reviewMoments = get(), crashReporter = get())
    }
}
