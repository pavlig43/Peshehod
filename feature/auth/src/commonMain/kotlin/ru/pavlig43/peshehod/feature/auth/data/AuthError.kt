package ru.pavlig43.peshehod.feature.auth.data

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.HttpStatusCode
import io.supabase.auth.exception.AuthErrorCode
import io.supabase.auth.exception.AuthRestException
import io.supabase.exceptions.HttpRequestException
import io.supabase.exceptions.RestException
import kotlin.coroutines.cancellation.CancellationException

enum class AuthError {
    InvalidEmail,
    EmptyPassword,
    WeakPassword,
    SamePassword,
    InvalidCredentials,
    EmailAlreadyExists,
    EmailNotConfirmed,
    InvalidOrExpiredCode,
    TooManyRequests,
    NotEqualPassword,
    EmptyResetToken,
    Network,
    Server,
    ProviderError,
    Cancelled,
    Unknown,
}

@Suppress("CyclomaticComplexMethod")
internal fun Throwable.toAuthError(): AuthError = when (this) {
    is CancellationException -> throw this

    is AuthRestException -> when (errorCode) {
        AuthErrorCode.EmailExists,
        AuthErrorCode.UserAlreadyExists,
        -> AuthError.EmailAlreadyExists

        AuthErrorCode.WeakPassword -> AuthError.WeakPassword

        AuthErrorCode.SamePassword -> AuthError.SamePassword

        AuthErrorCode.EmailAddressInvalid -> AuthError.InvalidEmail

        AuthErrorCode.InvalidCredentials -> AuthError.InvalidCredentials

        AuthErrorCode.EmailNotConfirmed -> AuthError.EmailNotConfirmed

        AuthErrorCode.OtpExpired -> AuthError.InvalidOrExpiredCode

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

private fun RestException.authErrorByStatus(): AuthError = when (statusCode) {
    HttpStatusCode.TooManyRequests.value -> AuthError.TooManyRequests
    in 500..599 -> AuthError.Server
    else -> AuthError.Unknown
}
