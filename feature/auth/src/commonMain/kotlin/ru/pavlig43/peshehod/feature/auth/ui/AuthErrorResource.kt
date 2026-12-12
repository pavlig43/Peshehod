package ru.pavlig43.peshehod.feature.auth.ui

import org.jetbrains.compose.resources.StringResource
import peshehod.feature.auth.generated.resources.Res
import peshehod.feature.auth.generated.resources.auth_error_cancelled
import peshehod.feature.auth.generated.resources.auth_error_email_already_exists
import peshehod.feature.auth.generated.resources.auth_error_email_not_found
import peshehod.feature.auth.generated.resources.auth_error_empty_password
import peshehod.feature.auth.generated.resources.auth_error_expired_code
import peshehod.feature.auth.generated.resources.auth_error_invalid_code
import peshehod.feature.auth.generated.resources.auth_error_invalid_email
import peshehod.feature.auth.generated.resources.auth_error_invalid_provider_response
import peshehod.feature.auth.generated.resources.auth_error_provider
import peshehod.feature.auth.generated.resources.auth_error_unknown_password_reset
import peshehod.feature.auth.generated.resources.auth_error_unknown_registration
import peshehod.feature.auth.generated.resources.auth_error_unreadable_response
import peshehod.feature.auth.generated.resources.auth_error_wrong_password
import peshehod.feature.auth.generated.resources.empty_reset_token
import peshehod.feature.auth.generated.resources.not_equal_password
import peshehod.theme.generated.resources.common_error_invalid_response
import peshehod.theme.generated.resources.common_error_network
import peshehod.theme.generated.resources.common_error_server
import peshehod.theme.generated.resources.common_error_unknown
import ru.pavlig43.peshehod.feature.auth.component.AuthError
import peshehod.theme.generated.resources.Res as ThemeRes

@Suppress("CyclomaticComplexMethod")
internal fun AuthError.messageResource(): StringResource = when (this) {
    AuthError.InvalidEmail -> Res.string.auth_error_invalid_email
    AuthError.EmptyPassword -> Res.string.auth_error_empty_password
    AuthError.EmailNotFound -> Res.string.auth_error_email_not_found
    AuthError.WrongPassword -> Res.string.auth_error_wrong_password
    AuthError.EmailAlreadyExists -> Res.string.auth_error_email_already_exists
    AuthError.InvalidCode -> Res.string.auth_error_invalid_code
    AuthError.ExpiredCode -> Res.string.auth_error_expired_code
    AuthError.Network -> ThemeRes.string.common_error_network
    AuthError.Server -> ThemeRes.string.common_error_server
    AuthError.InvalidResponse -> ThemeRes.string.common_error_invalid_response
    AuthError.UnreadableResponse -> Res.string.auth_error_unreadable_response
    AuthError.Cancelled -> Res.string.auth_error_cancelled
    AuthError.ProviderError -> Res.string.auth_error_provider
    AuthError.InvalidProviderResponse -> Res.string.auth_error_invalid_provider_response
    AuthError.UnknownRegistration -> Res.string.auth_error_unknown_registration
    AuthError.UnknownPasswordReset -> Res.string.auth_error_unknown_password_reset
    AuthError.Unknown -> ThemeRes.string.common_error_unknown
    AuthError.NotEqualPassword -> Res.string.not_equal_password
    AuthError.EmptyResetToken -> Res.string.empty_reset_token
}
