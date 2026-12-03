package com.picmorrow.core.data.local

import android.content.Context
import androidx.room.Room

/**
 * Keeps the Android database file and SQLite implementation exactly as before the KMP move,
 * so existing users keep their tasks.
 */
fun createAppDatabase(context: Context): AppDatabase =
    Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        AppDatabaseFileName,
    ).build()
