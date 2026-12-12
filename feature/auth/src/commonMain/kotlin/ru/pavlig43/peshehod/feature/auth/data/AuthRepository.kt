package ru.pavlig43.peshehod.feature.auth.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding

interface AuthRepository {
    suspend fun authWithCred(mail: String, password: String): Result<Unit>
    suspend fun authWithGoogle(): Result<Unit>
    suspend fun authWithVk(): Result<Unit>
    suspend fun register(mail: String, password: String): Result<Unit>
    suspend fun saveNewPassword(mail: String, resetCode: String, newPassword: String): Result<Unit>
}
sealed class EnterException(cause: Throwable? = null) : Exception(cause) {
    class EmailNotFound : EnterException()
    class WrongPassword : EnterException()
    class ServerError(val statusCode: Int) : EnterException()
    class InvalidResponse(cause: Throwable? = null) : EnterException(cause)
    class Unknown : EnterException()
}

sealed class RegisterException(cause: Throwable? = null) : Exception(cause) {
    class EmailIsExist : RegisterException()
    class ServerError(val statusCode: Int) : RegisterException()
    class InvalidResponse(cause: Throwable? = null) : RegisterException(cause)
    class Unknown : RegisterException()
}
sealed class ResetPasswordException(cause: Throwable? = null) : Exception(cause) {
    class EmailNotFound : ResetPasswordException() // Почта не найдена
    class InvalidCode : ResetPasswordException() // Неверный код
    class ExpiredCode : ResetPasswordException() // Код просрочен
    class ServerError(val statusCode: Int) : ResetPasswordException() // Ошибка сервера
    class InvalidResponse(cause: Throwable? = null) : ResetPasswordException(cause) // Некорректный ответ
    class Unknown : ResetPasswordException() // Неизвестная ошибка
}
sealed class SocialAuthException(cause: Throwable? = null) : Exception(cause) {
    class Cancelled : SocialAuthException()
    class Network(cause: Throwable) : SocialAuthException(cause)
    class ProviderError(cause: Throwable? = null) : SocialAuthException(cause)
    class ServerError(val statusCode: Int) : SocialAuthException()
    class InvalidResponse(cause: Throwable? = null) : SocialAuthException(cause)
}

@ContributesBinding(AppScope::class)
class DemoAuthRepository : AuthRepository {

    override suspend fun authWithCred(mail: String, password: String): Result<Unit> =
        Result.failure(EnterException.Unknown())

    override suspend fun authWithGoogle(): Result<Unit> = Result.failure(SocialAuthException.ProviderError())

    override suspend fun authWithVk(): Result<Unit> = Result.failure(SocialAuthException.ProviderError())

    override suspend fun register(mail: String, password: String): Result<Unit> =
        Result.failure(RegisterException.Unknown())

    override suspend fun saveNewPassword(mail: String, resetCode: String, newPassword: String): Result<Unit> =
        Result.failure(ResetPasswordException.Unknown())
}
