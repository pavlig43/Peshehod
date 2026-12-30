package ru.pavlig43.peshehod.composeapp

import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.ApplicationLifecycle
import dev.brewkits.kmpworkmanager.KmpWorkManager
import dev.brewkits.kmpworkmanager.background.data.IosBackgroundTaskHandler
import dev.zacsweers.metro.createGraph
import io.supabase.compose.auth.composeAuth
import kotlinx.coroutines.launch
import platform.BackgroundTasks.BGTask
import platform.Foundation.NSURL
import platform.UIKit.UIViewController
import ru.pavlig43.peshehod.composeapp.di.createRootComponent
import ru.pavlig43.peshehod.data.network.handleMagicLink
import ru.pavlig43.utils.componentCoroutineScope

internal object IosApplication {
    val graph = createGraph<IosAppGraph>().also {
        KmpWorkManager.initialize(workerFactory = it.syncWorkerFactory)
    }
    val workManager = KmpWorkManager.getInstance()

    // При фоновом запуске навигация и подписки экрана не нужны.
    private val componentContext by lazy { DefaultComponentContext(ApplicationLifecycle()) }
    val root by lazy { graph.createRootComponent(componentContext) }
    val coroutineScope by lazy { componentContext.componentCoroutineScope() }
}

fun handleBackgroundTask(task: BGTask) {
    val manager = IosApplication.workManager
    IosBackgroundTaskHandler.handleMasterDispatcherTask(
        task = task,
        dispatcher = manager.dynamicTaskDispatcher,
        scheduler = manager.backgroundTaskScheduler,
    )
}

fun handleOpenUrl(url: NSURL) {
    val app = IosApplication
    handleMagicLink(app.graph.client, url) { error ->
        app.coroutineScope.launch { app.graph.messageManager.sendMessage(error) }
    }
}

fun MainViewController(): UIViewController {
    val app = IosApplication
    val root = app.root
    return ComposeUIViewController {
        ComposeApp(root, app.graph.client.composeAuth)
    }
}
