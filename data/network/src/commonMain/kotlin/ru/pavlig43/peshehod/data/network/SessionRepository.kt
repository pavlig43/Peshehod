package ru.pavlig43.peshehod.data.network

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.supabase.SupabaseClient
import io.supabase.annotations.SupabaseExperimental
import io.supabase.auth.auth
import io.supabase.auth.event.AuthEvent
import io.supabase.auth.exception.AuthErrorCode
import io.supabase.auth.exception.AuthRestException
import io.supabase.auth.status.RefreshFailureCause
import io.supabase.auth.status.SessionStatus
import io.supabase.exceptions.HttpRequestException
import io.supabase.exceptions.RestException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow

interface SessionRepository {
    /** Сообщает о смене состояния сессии для выбора экрана. */
    fun authFlow(): Flow<SessionState>

    /** Передаёт ошибки из ссылки и ошибки обновления сессии независимо от навигации. */
    fun errorFlow(): Flow<SessionError>
}

sealed interface SessionState {
    data object Authenticated : SessionState
    data object NotAuthenticated : SessionState
    data object RefreshFailure : SessionState
    data object Initializing : SessionState
}

enum class SessionError : AppMessage {
    Network,
    Server,
    InvalidOrExpiredLink,
    Unknown,
}

class SessionRepositoryImpl(
    private val client: SupabaseClient
) : SessionRepository {
    override fun authFlow(): Flow<SessionState> {
        return client.auth.sessionStatus.map { status ->
            when (status) {
                is SessionStatus.Authenticated -> SessionState.Authenticated
                SessionStatus.Initializing -> SessionState.Initializing
                is SessionStatus.NotAuthenticated -> SessionState.NotAuthenticated
                is SessionStatus.RefreshFailure -> SessionState.RefreshFailure
            }
        }.distinctUntilChanged()
    }

    @OptIn(SupabaseExperimental::class)
    override fun errorFlow(): Flow<SessionError> {
        return client.auth.events.map { event ->
            when (event) {
                is AuthEvent.OtpError -> event.errorCode.toSessionError()
                is AuthEvent.RefreshFailure ->
                    when (event.cause) {
                        is RefreshFailureCause.InternalServerError -> SessionError.Server
                        is RefreshFailureCause.NetworkError -> SessionError.Network
                    }
            }
        }
    }
}

/** Объединяет ошибки просроченной ссылки и неверного кода проверки PKCE. */
private fun AuthErrorCode?.toSessionError(): SessionError = when (this) {
    AuthErrorCode.OtpExpired,
    AuthErrorCode.FlowStateExpired,
    AuthErrorCode.FlowStateNotFound,
    AuthErrorCode.BadCodeVerifier -> SessionError.InvalidOrExpiredLink

    else -> SessionError.Unknown
}

/** Определяет причину сбоя при обмене кода из ссылки на сессию. */
internal fun Throwable.toSessionError(): SessionError = when (this) {
    is HttpRequestException, is HttpRequestTimeoutException -> SessionError.Network
    // Supabase не нашёл сохранённый код проверки PKCE.
    is IllegalArgumentException -> SessionError.InvalidOrExpiredLink
    is RestException -> when {
        statusCode in 500..599 -> SessionError.Server
        this is AuthRestException -> errorCode.toSessionError()
        statusCode == 400 || statusCode == 422 -> SessionError.InvalidOrExpiredLink
        else -> SessionError.Unknown
    }
    else -> SessionError.Unknown
}

/** Тип сообщения. Текст на текущем языке выбирает интерфейс. */
interface AppMessage

/** Передаёт сообщения приложения общему SnackBar. */
class MessageManager {
    private val messageChannel = Channel<AppMessage>(Channel.CONFLATED)
    val messageFlow = messageChannel.receiveAsFlow()

    /** Пока получатель занят, канал хранит только последнее сообщение. */
    suspend fun sendMessage(message: AppMessage) {
        messageChannel.send(message)
    }
}
