package ru.pavlig43.peshehod.data.network

import io.supabase.SupabaseClient
import io.supabase.auth.handleDeeplinks
import kotlinx.coroutines.CancellationException
import platform.Foundation.NSURL

fun handleMagicLink(client: SupabaseClient, url: NSURL, onError: (SessionError) -> Unit) {
    client.handleDeeplinks(url, onError = { error ->
        if (error !is CancellationException) onError(error.toSessionError())
    })
}
