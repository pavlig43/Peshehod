package ru.pavlig43.peshehod.composeapp.di

import com.arkivanov.decompose.ComponentContext
import io.supabase.SupabaseClient
import ru.pavlig43.peshehod.composeapp.DefaultRootComponent
import ru.pavlig43.peshehod.composeapp.RootComponent
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.network.MessageManager
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.feature.auth.data.AuthRepository

interface AppGraph {
    val database: PeshehodDatabase
    val client: SupabaseClient
    val messageManager: MessageManager
    val authRepository: AuthRepository
    val sessionRepository: SessionRepository
}

fun AppGraph.createRootComponent(componentContext: ComponentContext): RootComponent = DefaultRootComponent(
    componentContext = componentContext,
    authRepository = authRepository,
    sessionRepository = sessionRepository,
    messageManager = messageManager,
)
