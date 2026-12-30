package ru.pavlig43.peshehod.data.network

import io.supabase.auth.Auth
import io.supabase.auth.FlowType
import io.supabase.compose.auth.ComposeAuth
import io.supabase.compose.auth.googleNativeLogin
import io.supabase.createSupabaseClient
import io.supabase.functions.Functions
import io.supabase.postgrest.Postgrest
import io.supabase.storage.Storage

/** Создаёт клиент Supabase с общей для Android и iOS настройкой входа. */
fun createClient(config: NetworkConfig) = createSupabaseClient(
    supabaseUrl = config.url,
    supabaseKey = config.key,
) {
    install(Postgrest)
    install(Auth) {
        flowType = FlowType.PKCE
        scheme = config.scheme
        host = "auth"
    }
    install(Functions)
    install(ComposeAuth) {
        googleNativeLogin(serverClientId = config.googleWebClientId)
    }
    install(Storage)
}

data class NetworkConfig(val url: String, val key: String, val scheme: String, val googleWebClientId: String = "")
