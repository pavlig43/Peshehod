package ru.pavlig43.peshehod.composeapp.sync

import dev.brewkits.kmpworkmanager.background.domain.Worker
import dev.brewkits.kmpworkmanager.background.domain.WorkerEnvironment
import dev.brewkits.kmpworkmanager.background.domain.WorkerResult
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.data.network.SessionState
import ru.pavlig43.peshehod.data.network.SyncableResult

expect interface PlatformWorker : Worker

@Inject
class SyncWorker(
    private val globalSync: GlobalSync,
    private val sessionRepository: SessionRepository,
) : PlatformWorker {

    override suspend fun doWork(
        input: String?,
        env: WorkerEnvironment,
    ): WorkerResult {
        val state = sessionRepository.authFlow().first { it != SessionState.Initializing }
        if (state == SessionState.RefreshFailure) {
            return WorkerResult.Retry("Session refresh failed")
        }

        val userId = sessionRepository.userId ?: return WorkerResult.Success()

        // Только полная синхронизация привязана к пользователю, который её запросил.
        val requestedUserId = input?.let { Json.decodeFromString<String>(it) }
        if (requestedUserId != null && requestedUserId != userId) {
            return WorkerResult.Success()
        }

        val result = globalSync.run(userId, isFullSync = requestedUserId != null)
        return when (result) {
            SyncableResult.Success -> WorkerResult.Success()
            SyncableResult.Retry -> WorkerResult.Retry("Network error")
            SyncableResult.Failure -> WorkerResult.Failure("Sync failed")
        }
    }
}
