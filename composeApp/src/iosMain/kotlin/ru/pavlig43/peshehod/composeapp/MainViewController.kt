package ru.pavlig43.peshehod.composeapp

import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.ApplicationLifecycle
import dev.zacsweers.metro.createGraph
import io.supabase.compose.auth.composeAuth
import platform.UIKit.UIViewController
import ru.pavlig43.peshehod.composeapp.di.createRootComponent

private object IosApplication {
    val graph = createGraph<IosAppGraph>()
    val root = graph.createRootComponent(DefaultComponentContext(ApplicationLifecycle()))
}

fun MainViewController(): UIViewController {
    val app = IosApplication
    return ComposeUIViewController {
        ComposeApp(app.root, app.graph.client.composeAuth)
    }
}
