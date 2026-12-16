package ru.pavlig43.peshehod.data.network

import io.supabase.SupabaseClientBuilder
import io.supabase.compose.auth.ComposeAuth
import io.supabase.compose.auth.googleNativeLogin

internal actual fun SupabaseClientBuilder.installPlatformAuth() {
    install(ComposeAuth) {
        googleNativeLogin(serverClientId = "YOUR_WEB_CLIENT_ID")
    }
}
