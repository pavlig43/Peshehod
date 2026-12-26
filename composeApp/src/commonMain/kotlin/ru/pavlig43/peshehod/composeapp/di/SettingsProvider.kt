package ru.pavlig43.peshehod.composeapp.di

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import ru.pavlig43.data.datastore.SettingsRepository

@BindingContainer
@ContributesTo(AppScope::class)
object SettingsProvider {

    @Provides
    @SingleIn(AppScope::class)
    fun provideSettingsRepository(dataStore: DataStore<Preferences>): SettingsRepository = SettingsRepository(dataStore)
}
