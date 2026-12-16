package ru.pavlig43.peshehod.feature.auth.ui

import org.jetbrains.compose.resources.StringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_error_cancelled
import peshehod.theme.generated.resources.auth_error_email_already_exists
import peshehod.theme.generated.resources.auth_error_email_not_confirmed
import peshehod.theme.generated.resources.auth_error_empty_password
import peshehod.theme.generated.resources.auth_error_invalid_credentials
import peshehod.theme.generated.resources.auth_error_invalid_email
import peshehod.theme.generated.resources.auth_error_invalid_or_expired_code
import peshehod.theme.generated.resources.auth_error_provider
import peshehod.theme.generated.resources.auth_error_same_password
import peshehod.theme.generated.resources.auth_error_too_many_requests
import peshehod.theme.generated.resources.auth_error_weak_password
import peshehod.theme.generated.resources.common_error_network
import peshehod.theme.generated.resources.common_error_server
import peshehod.theme.generated.resources.common_error_unknown
import peshehod.theme.generated.resources.empty_reset_token
import peshehod.theme.generated.resources.not_equal_password
import ru.pavlig43.peshehod.feature.auth.data.AuthError

@Suppress("CyclomaticComplexMethod")
internal fun AuthError.messageResource(): StringResource = when (this) {
    AuthError.InvalidEmail -> Res.string.auth_error_invalid_email
    AuthError.EmptyPassword -> Res.string.auth_error_empty_password
    AuthError.WeakPassword -> Res.string.auth_error_weak_password
    AuthError.SamePassword -> Res.string.auth_error_same_password
    AuthError.InvalidCredentials -> Res.string.auth_error_invalid_credentials
    AuthError.EmailAlreadyExists -> Res.string.auth_error_email_already_exists
    AuthError.EmailNotConfirmed -> Res.string.auth_error_email_not_confirmed
    AuthError.InvalidOrExpiredCode -> Res.string.auth_error_invalid_or_expired_code
    AuthError.TooManyRequests -> Res.string.auth_error_too_many_requests
    AuthError.NotEqualPassword -> Res.string.not_equal_password
    AuthError.EmptyResetToken -> Res.string.empty_reset_token
    AuthError.Network -> Res.string.common_error_network
    AuthError.Server -> Res.string.common_error_server
    AuthError.ProviderError -> Res.string.auth_error_provider
    AuthError.Cancelled -> Res.string.auth_error_cancelled
    AuthError.Unknown -> Res.string.common_error_unknown
}
