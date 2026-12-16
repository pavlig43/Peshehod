package ru.pavlig43.peshehod.composeapp

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import ru.pavlig43.peshehod.composeapp.di.AppGraph
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.database.getDatabase
import ru.pavlig43.peshehod.data.database.getDatabaseBuilder

@DependencyGraph(AppScope::class)
internal interface IosAppGraph : AppGraph {
    @Provides
    @SingleIn(AppScope::class)
    fun provideDatabase(): PeshehodDatabase = getDatabase(getDatabaseBuilder())
}
