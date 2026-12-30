package ru.pavlig43.peshehod.data.network

import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.utils.io.CancellationException
import io.supabase.exceptions.HttpRequestException
import io.supabase.exceptions.RestException

interface Syncable {
    suspend fun sync(userId: String): SyncableResult
    suspend fun pushChanges(userId: String): SyncableResult
    suspend fun syncResult(
        block: suspend () -> Unit
    ): SyncableResult {
        return try {
            block()
            SyncableResult.Success
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            when (e) {
                is HttpRequestException,
                is HttpRequestTimeoutException,
                    -> SyncableResult.Retry

                is RestException -> when (e.statusCode) {
                    408, 429, in 500..599 -> SyncableResult.Retry
                    else -> SyncableResult.Failure
                }

                else -> SyncableResult.Failure
            }
        }
    }
}

enum class SyncableResult {
    Success, Retry, Failure
}
