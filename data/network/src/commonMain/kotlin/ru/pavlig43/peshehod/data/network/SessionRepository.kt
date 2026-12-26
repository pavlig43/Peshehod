package ru.pavlig43.peshehod.data.network

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.supabase.SupabaseClient
import io.supabase.annotations.SupabaseExperimental
import io.supabase.auth.auth
import io.supabase.auth.event.AuthEvent
import io.supabase.auth.exception.AuthErrorCode
import io.supabase.auth.exception.AuthRestException
import io.supabase.auth.status.SessionStatus
import io.supabase.exceptions.HttpRequestException
import io.supabase.exceptions.RestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.receiveAsFlow

interface SessionRepository {
    val isGuest: Boolean
    val userId: String?

    /** Сообщает о смене состояния сессии для выбора экрана. */
    fun authFlow(): Flow<SessionState>

    /** Передаёт ошибки входа по ссылке. Сбои фонового обновления остаются в authFlow(). */
    fun errorFlow(): Flow<SessionError>

    /** При сбое запроса завершает сессию на устройстве. */
    suspend fun signOut()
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

class SessionRepositoryImpl(private val client: SupabaseClient) : SessionRepository {
    override val isGuest: Boolean
        get() = client.auth.sessionStatus.value is SessionStatus.NotAuthenticated

    override var userId: String? = client.auth.currentUserOrNull()?.id
        private set

    override fun authFlow(): Flow<SessionState> = client.auth.sessionStatus.mapNotNull { status ->
        val session = when (status) {
            is SessionStatus.Authenticated -> status.session

            is SessionStatus.NotAuthenticated -> null

            SessionStatus.Initializing, is SessionStatus.RefreshFailure ->
                client.auth.sessionManager.loadSessionOrNull()
        }
        // Пока читали хранилище, Supabase мог уже сменить сессию.
        if (client.auth.sessionStatus.value != status) return@mapNotNull null

        userId = session?.user?.id
        when (status) {
            SessionStatus.Initializing -> if (session != null) SessionState.Authenticated else SessionState.Initializing
            is SessionStatus.Authenticated -> SessionState.Authenticated
            is SessionStatus.NotAuthenticated -> SessionState.NotAuthenticated
            is SessionStatus.RefreshFailure -> SessionState.RefreshFailure
        }
    }.distinctUntilChanged()

    @OptIn(SupabaseExperimental::class)
    override fun errorFlow(): Flow<SessionError> = client.auth.events
        .filterIsInstance<AuthEvent.OtpError>()
        .map { event -> event.errorCode.toSessionError() }

    override suspend fun signOut() {
        try {
            client.auth.signOut()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // При ошибке ответа сервера Supabase мог уже удалить сессию.
            if (!isGuest) client.auth.clearSession()
        }
    }
}

/** Объединяет ошибки просроченной ссылки и неверного кода проверки PKCE. */
private fun AuthErrorCode?.toSessionError(): SessionError = when (this) {
    AuthErrorCode.OtpExpired,
    AuthErrorCode.FlowStateExpired,
    AuthErrorCode.FlowStateNotFound,
    AuthErrorCode.BadCodeVerifier,
    -> SessionError.InvalidOrExpiredLink

    else -> SessionError.Unknown
}

/** Определяет причину сбоя при обмене кода из ссылки на сессию. */
@Suppress("MagicNumber")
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
