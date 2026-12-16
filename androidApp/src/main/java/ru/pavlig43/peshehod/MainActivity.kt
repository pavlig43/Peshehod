package ru.pavlig43.peshehod

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.arkivanov.decompose.defaultComponentContext
import ru.pavlig43.peshehod.composeapp.ComposeApp
import ru.pavlig43.peshehod.composeapp.di.createRootComponent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appGraph = (application as PeshehodApp).appGraph
        val rootComponent = appGraph.createRootComponent(defaultComponentContext())
        setContent {
            ComposeApp(rootComponent, appGraph.composeAuth)
        }
    }
}
