package ru.pavlig43.peshehod

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arkivanov.decompose.defaultComponentContext
import ru.pavlig43.peshehod.core.network.AndroidDebugEnvironment
import ru.pavlig43.peshehod.core.network.initKoin
import ru.pavlig43.peshehod.feature.navigation.DefaultRootComponent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        initKoin(AndroidDebugEnvironment)
        val rootComponent = DefaultRootComponent(componentContext = defaultComponentContext())
        setContent { App(rootComponent = rootComponent) }
    }
}
