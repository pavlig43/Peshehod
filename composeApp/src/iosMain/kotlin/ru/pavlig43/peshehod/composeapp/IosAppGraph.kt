package ru.pavlig43.peshehod.composeapp

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import dev.brewkits.kmpworkmanager.background.domain.BackgroundTaskScheduler
import dev.brewkits.kmpworkmanager.background.domain.Constraints
import dev.brewkits.kmpworkmanager.background.domain.ExistingPolicy
import dev.brewkits.kmpworkmanager.background.domain.ScheduleResult
import dev.brewkits.kmpworkmanager.background.domain.TaskTrigger
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import platform.Foundation.NSBundle
import ru.pavlig43.data.datastore.createDataStore
import ru.pavlig43.peshehod.composeapp.di.AppGraph
import ru.pavlig43.peshehod.composeapp.sync.SYNC_WORKER
import ru.pavlig43.peshehod.composeapp.sync.SyncWorkerFactory
import ru.pavlig43.peshehod.data.database.PeshehodDatabase
import ru.pavlig43.peshehod.data.database.getDatabase
import ru.pavlig43.peshehod.data.database.getDatabaseBuilder
import ru.pavlig43.peshehod.data.network.NetworkConfig

@DependencyGraph(AppScope::class)
internal interface IosAppGraph : AppGraph {
    val syncWorkerFactory: SyncWorkerFactory

    @Provides
    @SingleIn(AppScope::class)
    fun provideBackgroundTaskScheduler(): BackgroundTaskScheduler {
        val manager = IosApplication.workManager
        val scheduler = manager.backgroundTaskScheduler
        return object : BackgroundTaskScheduler by scheduler {
            override suspend fun enqueue(
                id: String,
                trigger: TaskTrigger,
                workerClassName: String,
                constraints: Constraints,
                inputJson: String?,
                policy: ExistingPolicy,
                tags: Set<String>,
                deadlineMs: Long?,
            ): ScheduleResult {
                val result = scheduler.enqueue(
                    id, trigger, workerClassName, constraints, inputJson, policy, tags, deadlineMs,
                )
                // После входа обрабатываем ту же очередь сразу, пока приложение открыто.
                if (workerClassName == SYNC_WORKER && trigger is TaskTrigger.OneTime) {
                    IosApplication.coroutineScope.launch(Dispatchers.Default) {
                        manager.dynamicTaskDispatcher.resetShutdownState()
                        manager.dynamicTaskDispatcher.executePendingTasks(scheduler)
                    }
                }
                return result
            }
        }
    }

    @Provides
    fun provideNetworkConfig(): NetworkConfig = NetworkConfig(
        url = BuildKonfig.API_URL,
        key = BuildKonfig.API_KEY,
        scheme = requireNotNull(NSBundle.mainBundle.bundleIdentifier),
    )

    @Provides
    @SingleIn(AppScope::class)
    fun provideDatabase(): PeshehodDatabase = getDatabase(getDatabaseBuilder())

    @Provides
    @SingleIn(AppScope::class)
    fun provideDataStore(): DataStore<Preferences> = createDataStore()
}
