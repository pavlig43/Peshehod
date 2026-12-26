package ru.pavlig43.peshehod.data.network

import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.supabase.SupabaseClient
import io.supabase.auth.Auth
import io.supabase.auth.MemoryCodeVerifierCache
import io.supabase.auth.MemorySessionManager
import io.supabase.auth.auth
import io.supabase.auth.user.UserInfo
import io.supabase.auth.user.UserSession
import io.supabase.createSupabaseClient
import io.supabase.logging.LogLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class SessionRepositoryTest {
    private val storage = MemorySessionManager()
    private var failure = 0
    private var refreshCount = 0
    private var logoutCount = 0
    private val headers = headersOf("Content-Type", "application/json")
    private lateinit var client: SupabaseClient
    private lateinit var repository: SessionRepositoryImpl

    private fun start() {
        client = createSupabaseClient("https://auth.test", "test") {
            defaultLogLevel = LogLevel.NONE
            osInformation = null
            httpEngine = MockEngine { request ->
                when (request.url.encodedPath.substringAfterLast('/')) {
                    "token" -> {
                        refreshCount++
                        when (failure) {
                            -1 -> throw IOException("offline")

                            500 -> respond("""{"message":"retry"}""", HttpStatusCode.InternalServerError, headers)

                            400 -> respond(
                                """{"error_code":"refresh_token_not_found","msg":"rejected"}""",
                                HttpStatusCode.BadRequest,
                                headers,
                            )

                            else -> respond(
                                """{"access_token":"renewed","refresh_token":"new","expires_in":3600,
                                   "token_type":"bearer","user":{"id":"A","aud":"authenticated"}}""",
                                headers = headers,
                            )
                        }
                    }

                    "user" -> {
                        val id = when (request.headers["Authorization"]) {
                            "Bearer renewed", "Bearer A" -> "A"
                            "Bearer B" -> "B"
                            else -> error("Unexpected credentials")
                        }
                        respond("""{"id":"$id","aud":"authenticated"}""", headers = headers)
                    }

                    "logout" -> {
                        logoutCount++
                        if (failure == -1) throw IOException("offline")
                        respond("", HttpStatusCode.NoContent)
                    }

                    else -> error("Unexpected Auth request")
                }
            }
            install(Auth) {
                sessionManager = storage
                codeVerifierCache = MemoryCodeVerifierCache()
                enableLifecycleCallbacks = false
                retryDelay = 1.seconds
            }
        }
        repository = SessionRepositoryImpl(client)
    }

    private suspend fun await(state: SessionState) {
        withTimeout(8.seconds) { repository.authFlow().first { it == state } }
    }

    private suspend fun restart() {
        client.close()
        start()
    }

    private suspend fun login(id: String) {
        client.auth.importSession(
            UserSession(
                id,
                "refresh",
                expiresIn = 3600,
                tokenType = "bearer",
                user = UserInfo(id = id, aud = "authenticated"),
            ),
        )
        assertEquals(id, storage.loadSession().user?.id)
    }

    private fun scenario(expired: Boolean = false, response: Int = 0, check: suspend () -> Unit) = runTest {
        // Ktor and the SDK use real worker threads. Keep the timeout on the same clock.
        withContext(Dispatchers.Default) {
            start()
            try {
                await(SessionState.NotAuthenticated)
                login("A")
                client.close()
                if (expired) {
                    storage.saveSession(
                        storage.loadSession().copy(expiresAt = kotlin.time.Instant.DISTANT_PAST),
                    )
                }
                failure = response
                start()
                check()
            } finally {
                client.close()
            }
        }
    }

    private suspend fun authenticated(id: String) {
        await(SessionState.Authenticated)
        assertEquals(id, client.auth.currentUserOrNull()?.id)
        assertEquals(id, client.auth.retrieveUserForCurrentSession().id)
    }

    private suspend fun guest() {
        await(SessionState.NotAuthenticated)
        assertTrue(repository.isGuest)
        assertNull(client.auth.currentSessionOrNull())
        assertNull(storage.loadSessionOrNull())
    }

    private suspend fun retry() {
        await(SessionState.RefreshFailure)
        assertEquals("A", storage.loadSession().user?.id)
        failure = 0
        authenticated("A")
        assertEquals("renewed", storage.loadSession().accessToken)
        assertTrue(refreshCount >= 2)
    }

    @Test fun s09_restore() = scenario {
        authenticated("A")
        assertEquals(0, refreshCount)
    }

    @Test fun s10_refresh() = scenario(expired = true) {
        authenticated("A")
        assertEquals("renewed", storage.loadSession().accessToken)
        assertEquals(1, refreshCount)
    }

    @Test fun s11_offline() = scenario(true, -1) {
        await(SessionState.RefreshFailure)
        assertEquals("A", storage.loadSession().user?.id)
    }

    @Test fun s12_reconnect() = scenario(true, -1) { retry() }

    @Test fun s13_serverError() = scenario(true, 500) { retry() }

    @Test fun s14_rejected() = scenario(true, 400) {
        guest()
        assertEquals(1, refreshCount)
        restart()
        guest()
    }

    @Test fun s15_logoutOffline() = scenario {
        authenticated("A")
        failure = -1
        repository.signOut()
        assertTrue(logoutCount > 0)
        guest()
    }

    @Test fun s16_noResurrection() = scenario(true, -1) {
        await(SessionState.RefreshFailure)
        repository.signOut()
        guest()
        failure = 0
        restart()
        guest()
        assertEquals(1, refreshCount)
    }

    @Test fun s17_switchAccount() = scenario {
        authenticated("A")
        repository.signOut()
        guest()
        login("B")
        authenticated("B")
        restart()
        authenticated("B")
    }
}
