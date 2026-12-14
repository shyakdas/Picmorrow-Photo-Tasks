package com.picmorrow.di

import com.picmorrow.core.data.local.AppDatabase
import com.picmorrow.core.experiments.ExperimentAssignments
import com.picmorrow.core.privacy.TelemetryConsent
import com.picmorrow.feature.announcement.data.AnnouncementPreferencesDataSource
import com.picmorrow.feature.announcement.domain.DismissedAnnouncementRepository
import com.picmorrow.feature.announcement.domain.ReadAnnouncementUseCase
import com.picmorrow.feature.appupdate.domain.CheckForceUpdateUseCase
import com.picmorrow.feature.home.data.local.AiIntroPreferencesDataSource
import com.picmorrow.feature.home.domain.repository.AiIntroRepository
import com.picmorrow.feature.phototasks.data.repository.PhotoTaskRepositoryImpl
import com.picmorrow.feature.phototasks.domain.reading.FindDeadlineUseCase
import com.picmorrow.feature.phototasks.domain.reading.SuggestTaskFromLabelsUseCase
import com.picmorrow.feature.phototasks.domain.reading.SuggestTaskUseCase
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskDetailsRepository
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskListingRepository
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskRepository
import com.picmorrow.feature.phototasks.domain.repository.PhotoTaskStatusRepository
import com.picmorrow.feature.phototasks.domain.usecase.HasPhotoTasksUseCase
import com.picmorrow.feature.phototasks.domain.usecase.SavePhotoTaskUseCase
import com.picmorrow.feature.review.data.local.ReviewHistoryPreferencesDataSource
import com.picmorrow.feature.review.domain.AskForReviewUseCase
import com.picmorrow.feature.review.domain.ReviewHistoryRepository
import com.picmorrow.feature.review.domain.ReviewMoments
import com.picmorrow.feature.settings.data.local.DataSharingPreferencesDataSource
import com.picmorrow.feature.settings.data.local.ThemePreferencesDataSource
import com.picmorrow.feature.settings.data.repository.ThemePreferenceRepositoryImpl
import com.picmorrow.feature.settings.domain.repository.DataSharingRepository
import com.picmorrow.feature.settings.domain.repository.ThemePreferenceRepository
import com.picmorrow.feature.settings.domain.usecase.ObserveThemeModeUseCase
import com.picmorrow.feature.settings.domain.usecase.SetThemeModeUseCase
import com.picmorrow.feature.widget.domain.ObserveNextReminderUseCase
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/**
 * Repositories and use cases shared by every platform. [platformDataModule] provides the
 * database, settings store and file checks they depend on.
 */
val sharedDataModule = module {
    includes(platformDataModule)

    single { get<AppDatabase>().photoTaskDao() }
    singleOf(::PhotoTaskRepositoryImpl)
    single<PhotoTaskRepository> { get<PhotoTaskRepositoryImpl>() }
    single<PhotoTaskListingRepository> { get<PhotoTaskRepositoryImpl>() }
    single<PhotoTaskStatusRepository> { get<PhotoTaskRepositoryImpl>() }
    single<PhotoTaskDetailsRepository> { get<PhotoTaskRepositoryImpl>() }

    singleOf(::ThemePreferencesDataSource)
    singleOf(::ThemePreferenceRepositoryImpl)
    single<ThemePreferenceRepository> { get<ThemePreferenceRepositoryImpl>() }
    single<AiIntroRepository> { AiIntroPreferencesDataSource(get()) }
    single<DataSharingRepository> { DataSharingPreferencesDataSource(get()) }
    single<ReviewHistoryRepository> { ReviewHistoryPreferencesDataSource(get()) }
    single<DismissedAnnouncementRepository> { AnnouncementPreferencesDataSource(get()) }
    // One per process, so each experiment's exposure is logged once per launch.
    singleOf(::ExperimentAssignments)

    factoryOf(::HasPhotoTasksUseCase)
    factoryOf(::CheckForceUpdateUseCase)
    factoryOf(::ReadAnnouncementUseCase)
    factoryOf(::SavePhotoTaskUseCase)
    factoryOf(::SuggestTaskUseCase)
    factoryOf(::SuggestTaskFromLabelsUseCase)
    factoryOf(::FindDeadlineUseCase)
    factoryOf(::ObserveThemeModeUseCase)
    factoryOf(::SetThemeModeUseCase)
    factory { ObserveNextReminderUseCase(get()) }
    factoryOf(::TelemetryConsent)
    // The platform module provides ReviewPrompter (Play in-app review / StoreKit).
    factory<ReviewMoments> { AskForReviewUseCase(get(), get(), get(), get(), crashReporter = get()) }
}

/** Database, settings DataStore and [com.picmorrow.feature.phototasks.domain.photo.PhotoFileChecker]. */
expect val platformDataModule: Module
