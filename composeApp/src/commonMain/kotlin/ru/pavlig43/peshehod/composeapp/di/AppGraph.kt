package ru.pavlig43.peshehod.composeapp.di

import com.arkivanov.decompose.ComponentContext
import io.supabase.SupabaseClient
import ru.pavlig43.peshehod.composeapp.DefaultRootComponent
import ru.pavlig43.peshehod.composeapp.RootComponent
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.network.MessageManager
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.feature.auth.component.AuthComponentImpl

interface AppGraph {
    val authComponentFactory: AuthComponentImpl.Factory
    val database: PeshehodDatabase
    val client: SupabaseClient
    val messageManager: MessageManager
    val sessionRepository: SessionRepository
}
fun AppGraph.createRootComponent(componentContext: ComponentContext): RootComponent = DefaultRootComponent(
    componentContext = componentContext,
    authComponentFactory = authComponentFactory,
    sessionRepository = sessionRepository,
    messageManager = messageManager,
)
