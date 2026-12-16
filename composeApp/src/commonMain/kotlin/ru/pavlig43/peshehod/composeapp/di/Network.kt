package ru.pavlig43.peshehod.composeapp.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import io.supabase.SupabaseClient
import ru.pavlig43.peshehod.composeapp.BuildKonfig
import ru.pavlig43.peshehod.data.network.NetworkConfig
import ru.pavlig43.peshehod.data.network.createClient
import ru.pavlig43.peshehod.data.network.createRecoveryClient
import ru.pavlig43.peshehod.feature.auth.data.Recovery

@BindingContainer
@ContributesTo(AppScope::class)
object NetworkConfigProvider {

    @Provides
    fun provideNetworkConfig(): NetworkConfig = NetworkConfig(BuildKonfig.API_URL, BuildKonfig.API_KEY)
}

@BindingContainer
@ContributesTo(AppScope::class)
object SupabaseClientProvider {

    @Provides
    @SingleIn(AppScope::class)
    fun provideSupabaseClient(config: NetworkConfig): SupabaseClient =
        createClient(config) // Metro передаёт конфигурацию

    @Provides
    @Recovery
    fun provideRecoveryClient(config: NetworkConfig): SupabaseClient = createRecoveryClient(config)
}
