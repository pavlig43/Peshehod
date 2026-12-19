package ru.pavlig43.peshehod.composeapp

import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.ApplicationLifecycle
import dev.zacsweers.metro.createGraph
import io.supabase.compose.auth.composeAuth
import kotlinx.coroutines.launch
import platform.Foundation.NSURL
import platform.UIKit.UIViewController
import ru.pavlig43.peshehod.composeapp.di.createRootComponent
import ru.pavlig43.peshehod.data.network.handleMagicLink
import ru.pavlig43.utils.componentCoroutineScope

private object IosApplication {
    private val componentContext = DefaultComponentContext(ApplicationLifecycle())
    val graph = createGraph<IosAppGraph>()
    val root = graph.createRootComponent(componentContext)
    val coroutineScope = componentContext.componentCoroutineScope()
}

fun handleOpenUrl(url: NSURL) {
    val app = IosApplication
    handleMagicLink(app.graph.client, url) { error ->
        app.coroutineScope.launch { app.graph.messageManager.sendMessage(error) }
    }
}

fun MainViewController(): UIViewController {
    val app = IosApplication
    return ComposeUIViewController {
        ComposeApp(app.root, app.graph.client.composeAuth)
    }
}
