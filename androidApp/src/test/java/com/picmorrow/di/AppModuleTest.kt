package com.picmorrow.di

import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.review.ReviewManager
import com.picmorrow.core.config.RemoteNumber
import com.picmorrow.core.config.RemoteText
import com.picmorrow.feature.taskdetails.presentation.TaskDetailsViewModel
import kotlinx.coroutines.CoroutineScope
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.definition
import org.koin.test.verify.injectedParameters
import org.koin.test.verify.verify

@OptIn(KoinExperimentalAPI::class)
class AppModuleTest {
    @Test
    fun dependencyGraphIsComplete() {
        appModule.verify(
            extraTypes = listOf(
                Context::class,
                CoroutineScope::class,
                Function0::class,
                // InstalledAppInfo is built from BuildConfig, not injected.
                Int::class,
                RemoteNumber::class,
                RemoteText::class,
                // Made by AppUpdateManagerFactory, not injected.
                AppUpdateManager::class,
                // Made by ReviewManagerFactory, not injected.
                ReviewManager::class,
            ),
            injections = injectedParameters(
                definition<TaskDetailsViewModel>(Long::class),
            ),
        )
    }
}
