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

@DependencyGraph(AppScope::class)
internal interface AndroidAppGraph : AppGraph {
    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides context: Context): AndroidAppGraph
    }

    @SingleIn(AppScope::class)
    @Provides
    fun providesDataBase(context: Context): PeshehodDatabase = getDatabase(getDatabaseBuilder(context))
}

fun createAndroidAppGraph(context: Context): AppGraph = createGraphFactory<AndroidAppGraph.Factory>().create(context)
