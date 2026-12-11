package com.picmorrow.di

import com.picmorrow.core.common.applicationSupportDirectoryPath
import com.picmorrow.core.common.moveLegacyDocumentsFile
import com.picmorrow.core.common.resolvePhotoPath
import com.picmorrow.core.data.local.createAppDatabase
import com.picmorrow.core.data.preferences.SettingsDataStoreFileName
import com.picmorrow.core.data.preferences.createSettingsDataStore
import com.picmorrow.feature.phototasks.data.reading.VisionPhotoLabeler
import com.picmorrow.feature.phototasks.data.reading.VisionPhotoTextReader
import com.picmorrow.feature.phototasks.domain.photo.PhotoFileChecker
import com.picmorrow.feature.phototasks.domain.reading.PhotoLabeler
import com.picmorrow.feature.phototasks.domain.reading.PhotoTextReader
import kotlinx.cinterop.BooleanVar
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSFileManager

actual val platformDataModule: Module = module {
    single { createAppDatabase() }
    single {
        moveLegacyDocumentsFile(SettingsDataStoreFileName)
        createSettingsDataStore { "${applicationSupportDirectoryPath()}/$SettingsDataStoreFileName" }
    }
    single<PhotoFileChecker> { PhotoFileChecker(::isRegularFile) }
    single<PhotoTextReader> { VisionPhotoTextReader() }
    single<PhotoLabeler> { VisionPhotoLabeler() }
}

@OptIn(ExperimentalForeignApi::class)
private fun isRegularFile(path: String): Boolean = memScoped {
    val isDirectory = alloc<BooleanVar>()
    NSFileManager.defaultManager.fileExistsAtPath(resolvePhotoPath(path), isDirectory.ptr) && !isDirectory.value
}
