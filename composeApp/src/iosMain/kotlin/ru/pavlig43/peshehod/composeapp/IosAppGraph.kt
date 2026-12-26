package ru.pavlig43.peshehod.composeapp

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import platform.Foundation.NSBundle
import ru.pavlig43.data.datastore.createDataStore
import ru.pavlig43.peshehod.composeapp.di.AppGraph
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.database.getDatabase
import ru.pavlig43.peshehod.data.database.getDatabaseBuilder
import ru.pavlig43.peshehod.data.network.NetworkConfig

@DependencyGraph(AppScope::class)
internal interface IosAppGraph : AppGraph {
    @Provides
    fun provideNetworkConfig(): NetworkConfig = NetworkConfig(
        url = BuildKonfig.API_URL,
        key = BuildKonfig.API_KEY,
        scheme = requireNotNull(NSBundle.mainBundle.bundleIdentifier),
    )

    @Provides
    @SingleIn(AppScope::class)
    fun provideDatabase(): PeshehodDatabase = getDatabase(getDatabaseBuilder())

    @Provides
    @SingleIn(AppScope::class)
    fun provideDataStore(): DataStore<Preferences> = createDataStore()
}
