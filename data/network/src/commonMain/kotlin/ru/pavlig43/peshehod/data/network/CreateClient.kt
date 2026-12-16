package ru.pavlig43.peshehod.data.network

import io.supabase.auth.Auth
import io.supabase.auth.FlowType
import io.supabase.auth.minimalConfig
import io.supabase.compose.auth.ComposeAuth
import io.supabase.compose.auth.googleNativeLogin
import io.supabase.createSupabaseClient
import io.supabase.logging.LogLevel
import io.supabase.postgrest.Postgrest



fun createClient(config: NetworkConfig) = createSupabaseClient(
    supabaseUrl = config.url,
    supabaseKey = config.key,

) {
    defaultLogLevel = LogLevel.DEBUG
    install(Postgrest)
    install(Auth) {
//        platformGoTrueConfig()
        flowType = FlowType.PKCE
    }
    install(ComposeAuth) {
        googleNativeLogin(serverClientId = "YOUR_WEB_CLIENT_ID")
    }
}
fun createRecoveryClient(config: NetworkConfig) = createSupabaseClient(
    supabaseUrl = config.url,
    supabaseKey = config.key,
) {
    install(Auth) {
        minimalConfig()
    }
}
data class NetworkConfig(val url: String, val key: String)
