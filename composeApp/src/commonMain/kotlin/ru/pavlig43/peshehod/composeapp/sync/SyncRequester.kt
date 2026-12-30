package ru.pavlig43.peshehod.composeapp.sync

import dev.brewkits.kmpworkmanager.background.domain.BackgroundTaskScheduler
import dev.brewkits.kmpworkmanager.background.domain.Constraints
import dev.brewkits.kmpworkmanager.background.domain.ExistingPolicy
import dev.brewkits.kmpworkmanager.background.domain.ScheduleResult
import dev.brewkits.kmpworkmanager.background.domain.TaskTrigger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.serialization.json.Json
import kotlin.time.Duration.Companion.minutes

private val syncInterval = 15.minutes

const val SYNC_WORKER = "SyncWorker"

private const val PERIODIC_SYNC = "PeriodicSync"
private const val FULL_SYNC = "FullSync"

@SingleIn(AppScope::class)
@Inject
class SyncRequester(
    private val scheduler: BackgroundTaskScheduler
) {
    private val constraints = Constraints(
        requiresNetwork = true
    )
    suspend fun periodicSync(): ScheduleResult{
        return scheduler.enqueue(
            id = PERIODIC_SYNC,
            trigger = TaskTrigger.Periodic(
                intervalMs = syncInterval.inWholeMilliseconds,
                runImmediately = false
            ),
            workerClassName = SYNC_WORKER,
            constraints = constraints,
            policy = ExistingPolicy.KEEP,
        )
    }
    suspend fun fullSync(userId: String): ScheduleResult{
        return scheduler.enqueue(
            id = "$FULL_SYNC-$userId",
            trigger = TaskTrigger.OneTime(),
            workerClassName = SYNC_WORKER,
            constraints = constraints,
            inputJson = Json.encodeToString(userId),
            policy = ExistingPolicy.KEEP,
        )
    }
    fun cancelPeriodicSync() {
        scheduler.cancel(PERIODIC_SYNC)
    }
}
