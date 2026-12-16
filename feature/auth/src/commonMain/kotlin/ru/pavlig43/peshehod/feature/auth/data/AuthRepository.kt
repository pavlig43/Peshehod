package ru.pavlig43.peshehod.feature.auth.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Provider
import dev.zacsweers.metro.Qualifier
import io.supabase.SupabaseClient
import io.supabase.auth.OtpType
import io.supabase.auth.OtpVerifyResult
import io.supabase.auth.auth
import io.supabase.auth.providers.builtin.Email
import io.supabase.auth.user.UserSession
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

interface AuthRepository {
    suspend fun authWithCred(email: String, password: String): Result<Unit>
    suspend fun authWithVk(): Result<Unit>
    suspend fun register(email: String, password: String): Result<Unit>

    suspend fun confirmEmail(email: String, code: String): Result<Unit>

    /** Повторно запрашивает код для подтверждения почты при регистрации. */
    suspend fun resendEmailConfirmationCode(email: String): Result<Unit>

    /** Запрашивает код сброса пароля. Для первого и последующих писем запрос одинаковый. */
    suspend fun requestPasswordReset(email: String): Result<Unit>

    /** Проверяет код сброса. Сам пароль меняется при вызове [saveNewPassword]. */
    suspend fun confirmPasswordReset(email: String, code: String): Result<Unit>

    // Установка нового пароля
    suspend fun saveNewPassword(password: String): Result<Unit>

    fun cancelPasswordReset()
}

@Qualifier
annotation class Recovery

@ContributesBinding(AppScope::class)
class AuthRepositoryImpl(
    private val client: SupabaseClient,
    @Recovery private val recoveryClientProvider: () -> SupabaseClient,
) : AuthRepository {
    private var recoverySession: UserSession? = null

    private suspend fun <T> withRecoveryClient(block: suspend (SupabaseClient) -> T): T {
        val recoveryClient = recoveryClientProvider()
        return try {
            block(recoveryClient)
        } finally {
            withContext(NonCancellable) {
                recoveryClient.close()
            }
        }
    }

    private suspend fun authRequest(block: suspend () -> Unit): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun authWithCred(email: String, password: String): Result<Unit> = authRequest {
        client.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun authWithVk(): Result<Unit> = Result.success(Unit)

    override suspend fun register(email: String, password: String): Result<Unit> = authRequest {
        client.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    override suspend fun confirmEmail(email: String, code: String): Result<Unit> = authRequest {
        val result = client.auth.verifyEmailOtp(
            type = OtpType.Email.SIGNUP,
            email = email,
            token = code,
        )
        check(result is OtpVerifyResult.Authenticated)
    }

    override suspend fun resendEmailConfirmationCode(email: String): Result<Unit> = authRequest {
        client.auth.resendEmail(
            type = OtpType.Email.SIGNUP,
            email = email,
        )
    }

    override suspend fun requestPasswordReset(email: String): Result<Unit> = authRequest {
        client.auth.resetPasswordForEmail(email)
    }

    override suspend fun confirmPasswordReset(email: String, code: String): Result<Unit> = authRequest {
        withRecoveryClient { recovery ->
            val result = recovery.auth.verifyEmailOtp(
                type = OtpType.Email.RECOVERY,
                email = email,
                token = code,
            )
            check(result is OtpVerifyResult.Authenticated)
            currentCoroutineContext().ensureActive()
            recoverySession = result.session
        }
    }

    override suspend fun saveNewPassword(password: String): Result<Unit> = authRequest {
        val session = checkNotNull(recoverySession)
        val updateSession = withRecoveryClient { recovery ->
            recovery.auth.importSession(session)
            recovery.auth.updateUser {
                this.password = password
            }
            checkNotNull(recovery.auth.currentSessionOrNull())
        }
        currentCoroutineContext().ensureActive()
        client.auth.importSession(updateSession)
        recoverySession = null
    }

    override fun cancelPasswordReset() {
        recoverySession = null
    }
}
