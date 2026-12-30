package ru.pavlig43.peshehod.composeapp.sync

import dev.brewkits.kmpworkmanager.background.domain.WorkerFactory
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Provider

expect interface PlatformWorkerFactory : WorkerFactory {
    override fun createWorker(workerClassName: String): PlatformWorker?
}

@Inject
class SyncWorkerFactory(
    private val syncWorker: Provider<SyncWorker>,
) : PlatformWorkerFactory {
    override fun createWorker(workerClassName: String): PlatformWorker? = when (workerClassName) {
        SYNC_WORKER -> syncWorker()
        else -> null
    }
}
