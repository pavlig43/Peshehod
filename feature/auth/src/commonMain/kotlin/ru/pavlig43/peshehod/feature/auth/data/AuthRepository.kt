package ru.pavlig43.peshehod.feature.auth.data

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import io.ktor.client.call.body
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.headersOf
import io.supabase.SupabaseClient
import io.supabase.auth.OtpType
import io.supabase.auth.OtpVerifyResult
import io.supabase.auth.auth
import io.supabase.auth.providers.builtin.OTP
import io.supabase.functions.functions
import kotlinx.coroutines.CancellationException
import ru.pavlig43.peshehod.data.network.VkAuthRepository

interface AuthRepository {
    suspend fun sendMagicLink(email: String): Result<Unit>
    suspend fun authWithVk(): Result<Unit>
}

@ContributesBinding(AppScope::class)
@Inject
class AuthRepositoryImpl(
    private val client: SupabaseClient,
    private val vkAuthRepository: VkAuthRepository,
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

    override suspend fun authWithVk(): Result<Unit> = authRequest {
        val vkData = vkAuthRepository.authVk().getOrThrow() ?: return@authRequest
        val response = client.functions.invoke(
            function = "vk-auth",
            body = mapOf(
                "accessToken" to vkData.token,
                "deviceId" to vkData.deviceId,
            ),
            headers = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString()),
        )
        val hashedToken = response.body<Map<String, String>>().getValue("hashed_token")
        check(hashedToken.isNotBlank())
        val result = client.auth.verifyEmailOtp(
            type = OtpType.Email.MAGIC_LINK,
            tokenHash = hashedToken,
        )
        check(result is OtpVerifyResult.Authenticated)
    }
}
