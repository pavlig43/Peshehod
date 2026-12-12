package ru.pavlig43.peshehod.feature.auth.component

import ru.pavlig43.peshehod.feature.auth.data.EnterException
import ru.pavlig43.peshehod.feature.auth.data.RegisterException
import ru.pavlig43.peshehod.feature.auth.data.ResetPasswordException
import ru.pavlig43.peshehod.feature.auth.data.SocialAuthException

enum class AuthError {
    InvalidEmail,
    EmptyPassword,
    EmailNotFound,
    WrongPassword,
    EmailAlreadyExists,
    InvalidCode,
    ExpiredCode,
    Network,
    Server,
    InvalidResponse,
    UnreadableResponse,
    Cancelled,
    ProviderError,
    InvalidProviderResponse,
    UnknownRegistration,
    UnknownPasswordReset,

    NotEqualPassword,

    EmptyResetToken,

    Unknown,
}

@Suppress("CyclomaticComplexMethod")
internal fun Throwable.toAuthError(): AuthError = when (this) {
    is EnterException -> when (this) {
        is EnterException.EmailNotFound -> AuthError.EmailNotFound
        is EnterException.WrongPassword -> AuthError.WrongPassword
        is EnterException.ServerError -> AuthError.Server
        is EnterException.InvalidResponse -> AuthError.UnreadableResponse
        is EnterException.Unknown -> AuthError.Unknown
    }

    is RegisterException -> when (this) {
        is RegisterException.EmailIsExist -> AuthError.EmailAlreadyExists
        is RegisterException.ServerError -> AuthError.Server
        is RegisterException.InvalidResponse -> AuthError.InvalidResponse
        is RegisterException.Unknown -> AuthError.UnknownRegistration
    }

    is ResetPasswordException -> when (this) {
        is ResetPasswordException.EmailNotFound -> AuthError.EmailNotFound
        is ResetPasswordException.InvalidCode -> AuthError.InvalidCode
        is ResetPasswordException.ExpiredCode -> AuthError.ExpiredCode
        is ResetPasswordException.ServerError -> AuthError.Server
        is ResetPasswordException.InvalidResponse -> AuthError.InvalidResponse
        is ResetPasswordException.Unknown -> AuthError.UnknownPasswordReset
    }

    is SocialAuthException -> when (this) {
        is SocialAuthException.Cancelled -> AuthError.Cancelled
        is SocialAuthException.Network -> AuthError.Network
        is SocialAuthException.ProviderError -> AuthError.ProviderError
        is SocialAuthException.ServerError -> AuthError.Server
        is SocialAuthException.InvalidResponse -> AuthError.InvalidProviderResponse
    }

    else -> AuthError.Unknown
}
