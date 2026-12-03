package com.picmorrow.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import okio.Path.Companion.toPath

/** File name used by the pre-KMP `preferencesDataStore(name = "settings")` delegate. */
internal const val SettingsDataStoreFileName = "settings.preferences_pb"

internal fun createSettingsDataStore(absolutePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { absolutePath().toPath() })
