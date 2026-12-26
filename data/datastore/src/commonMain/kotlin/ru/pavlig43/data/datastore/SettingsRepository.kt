package ru.pavlig43.data.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    private val themeKey = stringPreferencesKey("theme")
    fun getTheme(): Flow<Theme> = dataStore.data.map { mapEntry ->
        mapEntry[themeKey]?.let { Theme.valueOf(it) } ?: Theme.System
    }

    suspend fun saveTheme(theme: Theme) {
        dataStore.edit { mapEntry ->
            mapEntry[themeKey] = theme.name
        }
    }
}

enum class Theme {
    Light,
    Dark,
    System,
}
