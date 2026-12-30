package ru.pavlig43.peshehod.composeapp.sync

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.pavlig43.peshehod.data.network.Syncable
import ru.pavlig43.peshehod.data.network.SyncableResult

@SingleIn(AppScope::class)
@Inject
class GlobalSync(
    private val syncables: Set<Syncable>
) {
    private val mutex = Mutex()
    suspend fun run(
        userId: String,
        isFullSync: Boolean
    ): SyncableResult {
        return mutex.withLock {
            val result = coroutineScope {
                syncables.map { syncable ->
                    async {
                        if (isFullSync) {
                            syncable.sync(userId)
                        } else {
                            syncable.pushChanges(userId)
                        }
                    }

                }
            }.awaitAll()
            when {
                SyncableResult.Retry in result -> SyncableResult.Retry
                SyncableResult.Failure in result -> SyncableResult.Failure
                else -> SyncableResult.Success
            }
        }

    }
}
