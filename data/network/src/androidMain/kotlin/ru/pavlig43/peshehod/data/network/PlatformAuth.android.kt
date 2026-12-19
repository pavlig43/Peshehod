package ru.pavlig43.peshehod.data.network

import android.content.Intent
import io.supabase.SupabaseClient
import io.supabase.auth.handleDeeplinks
import kotlinx.coroutines.CancellationException

/**
 * Supabase разбирает ссылку и передаёт ошибки из неё в [SessionRepository.errorFlow].
 * Если обмен кода на сессию не удался, вызывает [onError].
 */
fun SupabaseClient.handleMagicLink(intent: Intent, onError: (SessionError) -> Unit) {
    handleDeeplinks(intent, onError = { error ->
        if (error !is CancellationException) onError(error.toSessionError())
    })
}
