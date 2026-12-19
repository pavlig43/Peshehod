package ru.pavlig43.peshehod.feature.auth.ui

import org.jetbrains.compose.resources.StringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_error_cancelled
import peshehod.theme.generated.resources.auth_error_invalid_email
import peshehod.theme.generated.resources.auth_error_provider
import peshehod.theme.generated.resources.auth_error_too_many_requests
import peshehod.theme.generated.resources.common_error_network
import peshehod.theme.generated.resources.common_error_server
import peshehod.theme.generated.resources.common_error_unknown
import ru.pavlig43.peshehod.feature.auth.data.AuthError

/** Подбирает текст ошибки входа для общего SnackBar. */
fun AuthError.messageResource(): StringResource = when (this) {
    AuthError.InvalidEmail -> Res.string.auth_error_invalid_email
    AuthError.TooManyRequests -> Res.string.auth_error_too_many_requests
    AuthError.Network -> Res.string.common_error_network
    AuthError.Server -> Res.string.common_error_server
    AuthError.ProviderError -> Res.string.auth_error_provider
    AuthError.Cancelled -> Res.string.auth_error_cancelled
    AuthError.Unknown -> Res.string.common_error_unknown
}
