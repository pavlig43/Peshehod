package ru.pavlig43.peshehod.composeapp

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.brewkits.kmpworkmanager.KmpWorkManager
import dev.brewkits.kmpworkmanager.background.domain.BackgroundTaskScheduler
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory
import ru.pavlig43.data.datastore.createDataStore
import ru.pavlig43.peshehod.composeapp.di.AppGraph
import ru.pavlig43.peshehod.composeapp.sync.SyncWorkerFactory
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.database.getDatabase
import ru.pavlig43.peshehod.data.database.getDatabaseBuilder
import ru.pavlig43.peshehod.data.network.NetworkConfig
import ru.pavlig43.peshehod.data.network.VkAuth
import ru.pavlig43.peshehod.data.network.VkAuthRepository

@DependencyGraph(AppScope::class)
internal interface AndroidAppGraph : AppGraph {
    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides context: Context, @Provides config: NetworkConfig): AndroidAppGraph
    }

    val syncWorkerFactory: SyncWorkerFactory

    @SingleIn(AppScope::class)
    @Provides
    fun provideBackgroundTaskScheduler(): BackgroundTaskScheduler =
        KmpWorkManager.getInstance().backgroundTaskScheduler

    @SingleIn(AppScope::class)
    @Provides
    fun providesDataBase(context: Context): PeshehodDatabase = getDatabase(getDatabaseBuilder(context))

    @SingleIn(AppScope::class)
    @Provides
    fun provideVkAuthRepository(): VkAuthRepository = VkAuth()

    @Provides
    @SingleIn(AppScope::class)
    fun provideDataStore(context: Context): DataStore<Preferences> = createDataStore(context)
}

fun createAndroidAppGraph(context: Context, config: NetworkConfig): AppGraph {
    val graph = createGraphFactory<AndroidAppGraph.Factory>().create(context, config)
    KmpWorkManager.initialize(context = context, workerFactory = graph.syncWorkerFactory)
    return graph
}
