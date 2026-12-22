package ru.pavlig43.peshehod.feature.auth.data

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.HttpStatusCode
import io.supabase.auth.exception.AuthErrorCode
import io.supabase.auth.exception.AuthRestException
import io.supabase.exceptions.HttpRequestException
import io.supabase.exceptions.RestException
import kotlinx.io.IOException
import ru.pavlig43.peshehod.data.network.AppMessage
import kotlin.coroutines.cancellation.CancellationException

sealed interface AuthMessage : AppMessage {
    data object CheckEmail : AuthMessage
}

enum class AuthError : AuthMessage {
    InvalidEmail,
    TooManyRequests,
    Network,
    Server,
    ProviderError,
    Unknown,
}

internal fun Throwable.toAuthError(): AuthError = when (this) {
    is CancellationException -> throw this

    is AuthRestException -> when (errorCode) {
        AuthErrorCode.EmailAddressInvalid -> AuthError.InvalidEmail

        AuthErrorCode.OverEmailSendRateLimit,
        AuthErrorCode.OverRequestRateLimit,
        -> AuthError.TooManyRequests

        else -> authErrorByStatus()
    }

    is HttpRequestException,
    is HttpRequestTimeoutException,
    -> AuthError.Network

    is RestException -> authErrorByStatus()

    else -> AuthError.Unknown
}

internal fun Throwable.toVkAuthError(): AuthError =
    if (this is IOException || toAuthError() == AuthError.Network) {
        AuthError.Network
    } else {
        AuthError.ProviderError
    }

private fun RestException.authErrorByStatus(): AuthError = when (statusCode) {
    HttpStatusCode.TooManyRequests.value -> AuthError.TooManyRequests
    in 500..599 -> AuthError.Server
    else -> AuthError.Unknown
}
