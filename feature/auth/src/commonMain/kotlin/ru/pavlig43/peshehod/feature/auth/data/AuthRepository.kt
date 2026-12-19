package ru.pavlig43.peshehod.feature.auth.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import io.supabase.SupabaseClient
import io.supabase.auth.auth
import io.supabase.auth.providers.builtin.OTP
import kotlinx.coroutines.CancellationException

interface AuthRepository {
    suspend fun sendMagicLink(email: String): Result<Unit>
    suspend fun authWithVk(): Result<Unit>
}

@ContributesBinding(AppScope::class)
@Inject
class AuthRepositoryImpl(
    private val client: SupabaseClient,
) : AuthRepository {

    private suspend fun authRequest(block: suspend () -> Unit): Result<Unit> = try {
        block()
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun sendMagicLink(email: String): Result<Unit> = authRequest {
        client.auth.signInWith(OTP) {
            this.email = email
        }
    }

    override suspend fun authWithVk(): Result<Unit> = Result.success(Unit)
}
