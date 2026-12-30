package ru.pavlig43.peshehod.composeapp.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.supabase.SupabaseClient
import ru.pavlig43.peshehod.data.network.AvatarRemoteDataSource
import ru.pavlig43.peshehod.data.network.AvatarRemoteDataSourceImpl
import ru.pavlig43.peshehod.data.network.MessageManager
import ru.pavlig43.peshehod.data.network.NetworkConfig
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.data.network.SessionRepositoryImpl
import ru.pavlig43.peshehod.data.network.createClient

@BindingContainer
@ContributesTo(AppScope::class)
object NetworkProvider {

    @Provides
    @SingleIn(AppScope::class)
    fun provideSupabaseClient(config: NetworkConfig): SupabaseClient = createClient(config)

    @Provides
    @SingleIn(AppScope::class)
    fun provideMessageManager(): MessageManager = MessageManager()

    @Provides
    @SingleIn(AppScope::class)
    fun provideSessionRepository(client: SupabaseClient): SessionRepository = SessionRepositoryImpl(client)

    @Provides
    @SingleIn(AppScope::class)
    fun provideAvatarRemoteDataSource(client: SupabaseClient): AvatarRemoteDataSource = AvatarRemoteDataSourceImpl(client)
}
