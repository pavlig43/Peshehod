package ru.pavlig43.peshehod.composeapp.sync

import dev.brewkits.kmpworkmanager.background.domain.AndroidWorker
import dev.brewkits.kmpworkmanager.background.domain.AndroidWorkerFactory
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.Provider

@Inject
class SyncWorkerFactory(
    private val syncWorker: Provider<SyncWorker>,
) : AndroidWorkerFactory {
    override fun createWorker(workerClassName: String): AndroidWorker? = when (workerClassName) {
        SYNC_WORKER -> syncWorker()
        else -> null
    }
}
