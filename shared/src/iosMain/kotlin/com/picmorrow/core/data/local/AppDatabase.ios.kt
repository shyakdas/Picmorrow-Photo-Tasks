package com.picmorrow.core.data.local

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.picmorrow.core.common.documentsDirectoryPath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

fun createAppDatabase(): AppDatabase =
    Room.databaseBuilder<AppDatabase>(name = "${documentsDirectoryPath()}/$AppDatabaseFileName")
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
