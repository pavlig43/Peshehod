package ru.pavlig43.peshehod.composeapp

import com.arkivanov.decompose.ComponentContext
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.feature.auth.component.AuthComponentImpl

interface AppGraph {
    val authComponentFactory: AuthComponentImpl.Factory
    val database: PeshehodDatabase
}
fun AppGraph.createRootComponent(componentContext: ComponentContext): RootComponent = DefaultRootComponent(
    componentContext = componentContext,
    authComponentFactory = authComponentFactory,
)
