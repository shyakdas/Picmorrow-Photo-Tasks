package com.picmorrow.core.data.local

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.picmorrow.core.common.applicationSupportDirectoryPath
import com.picmorrow.core.common.moveLegacyDocumentsFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

fun createAppDatabase(): AppDatabase {
    // Earlier builds kept the database in Documents; SQLite's side files move with it.
    listOf("", "-wal", "-shm").forEach { suffix -> moveLegacyDocumentsFile("$AppDatabaseFileName$suffix") }
    return Room.databaseBuilder<AppDatabase>(name = "${applicationSupportDirectoryPath()}/$AppDatabaseFileName")
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}
