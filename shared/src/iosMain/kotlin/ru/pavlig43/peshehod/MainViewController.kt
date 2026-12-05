package ru.pavlig43.peshehod

import androidx.compose.ui.window.ComposeUIViewController
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.ApplicationLifecycle
import platform.Foundation.NSThread
import platform.UIKit.UIViewController
import ru.pavlig43.peshehod.core.network.IosDebugEnvironment
import ru.pavlig43.peshehod.core.network.initKoin
import ru.pavlig43.peshehod.feature.navigation.DefaultRootComponent

fun MainViewController(): UIViewController {
    check(NSThread.isMainThread) { "MainViewController must be created on the main thread" }
    initKoin(IosDebugEnvironment)
    val rootComponent = IosRoot.component
    return ComposeUIViewController {
        App(rootComponent = rootComponent)
    }
}

// The single SwiftUI root and its components live for the whole application lifetime.
private object IosRoot {
    val component = DefaultRootComponent(
        componentContext = DefaultComponentContext(lifecycle = ApplicationLifecycle()),
    )
}
