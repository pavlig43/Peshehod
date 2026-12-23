package ru.pavlig43.peshehod.composeapp.di

import com.arkivanov.decompose.ComponentContext
import io.supabase.SupabaseClient
import ru.pavlig43.peshehod.composeapp.DefaultRootComponent
import ru.pavlig43.peshehod.composeapp.RootComponent
import ru.pavlig43.peshehod.data.network.MessageManager

interface AppGraph {
    val rootFactory: DefaultRootComponent.Factory
    val client: SupabaseClient
    val messageManager: MessageManager
}

fun AppGraph.createRootComponent(componentContext: ComponentContext): RootComponent =
    rootFactory.create(componentContext)
