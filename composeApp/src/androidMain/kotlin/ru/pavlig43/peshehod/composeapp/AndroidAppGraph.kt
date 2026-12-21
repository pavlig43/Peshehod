package ru.pavlig43.peshehod.composeapp

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import dev.zacsweers.metro.createGraphFactory
import ru.pavlig43.peshehod.composeapp.di.AppGraph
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

    @SingleIn(AppScope::class)
    @Provides
    fun providesDataBase(context: Context): PeshehodDatabase = getDatabase(getDatabaseBuilder(context))

    @SingleIn(AppScope::class)
    @Provides
    fun provideVkAuthRepository(): VkAuthRepository = VkAuth()
}

fun createAndroidAppGraph(context: Context, config: NetworkConfig): AppGraph =
    createGraphFactory<AndroidAppGraph.Factory>().create(context, config)
