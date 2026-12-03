package com.picmorrow.di

import com.picmorrow.core.data.local.createAppDatabase
import com.picmorrow.core.data.preferences.SettingsDataStoreFileName
import com.picmorrow.core.data.preferences.createSettingsDataStore
import com.picmorrow.feature.phototasks.domain.photo.PhotoFileChecker
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module
import java.io.File

actual val platformDataModule: Module = module {
    single { createAppDatabase(androidContext()) }
    single {
        // Same file the old preferencesDataStore("settings") delegate used, so the theme survives.
        val context = androidContext()
        createSettingsDataStore {
            File(context.filesDir, "datastore/$SettingsDataStoreFileName").absolutePath
        }
    }
    single<PhotoFileChecker> { PhotoFileChecker { path -> File(path).isFile } }
}
