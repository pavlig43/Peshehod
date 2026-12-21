package ru.pavlig43.peshehod.data.network

import android.content.Intent
import com.vk.id.AccessToken
import com.vk.id.VKID
import com.vk.id.VKIDAuthFail
import com.vk.id.auth.AuthCodeData
import com.vk.id.auth.VKIDAuthCallback
import io.supabase.SupabaseClient
import io.supabase.auth.handleDeeplinks
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred

/**
 * Supabase разбирает ссылку и передаёт ошибки из неё в [SessionRepository.errorFlow].
 * Если обмен кода на сессию не удался, вызывает [onError].
 */
fun SupabaseClient.handleMagicLink(intent: Intent, onError: (SessionError) -> Unit) {
    handleDeeplinks(intent, onError = { error ->
        if (error !is CancellationException) onError(error.toSessionError())
    })
}

class VkAuth : VkAuthRepository {

    override suspend fun authVk(): Result<VkData?> {
        val result = CompletableDeferred<Result<VkData?>>()
        val callback = object : VKIDAuthCallback {
            private var deviceId = ""

            override fun onAuthCode(data: AuthCodeData, isCompletion: Boolean) {
                if (isCompletion) {
                    result.complete(Result.failure(IllegalStateException("VK ID returned only an authorization code")))
                    return
                }
                deviceId = data.deviceId
            }

            override fun onAuth(accessToken: AccessToken) {
                val data = VkData(token = accessToken.token, deviceId = deviceId)
                result.complete(Result.success(data))
            }

            override fun onFail(fail: VKIDAuthFail) {
                val authResult: Result<VkData?> = when (fail) {
                    is VKIDAuthFail.Canceled -> Result.success(null)

                    is VKIDAuthFail.FailedApiCall -> Result.failure(fail.throwable)

                    is VKIDAuthFail.FailedRedirectActivity ->
                        Result.failure(IllegalStateException(fail.description, fail.throwable))

                    is VKIDAuthFail.NoBrowserAvailable ->
                        Result.failure(IllegalStateException(fail.description, fail.throwable))

                    is VKIDAuthFail.FailedOAuth,
                    is VKIDAuthFail.FailedOAuthState,
                    -> Result.failure(IllegalStateException(fail.description))
                }
                result.complete(authResult)
            }
        }

        return try {
            val vkInstance = VKID.instance
            vkInstance.authorize(callback = callback)
            result.await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
