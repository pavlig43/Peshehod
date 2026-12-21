package ru.pavlig43.peshehod

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.arkivanov.decompose.defaultComponentContext
import com.vk.id.VKID
import io.supabase.compose.auth.composeAuth
import kotlinx.coroutines.launch
import ru.pavlig43.peshehod.composeapp.ComposeApp
import ru.pavlig43.peshehod.composeapp.di.createRootComponent
import ru.pavlig43.peshehod.data.network.SessionError
import ru.pavlig43.peshehod.data.network.handleMagicLink

class MainActivity : ComponentActivity() {
    private val appGraph by lazy {
        (application as PeshehodApp).appGraph
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        val rootComponent = appGraph.createRootComponent(defaultComponentContext())
        setContent {
            ComposeApp(rootComponent, appGraph.client.composeAuth)
        }
        if (savedInstanceState == null) appGraph.client.handleMagicLink(intent, ::onMagicLinkError)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        appGraph.client.handleMagicLink(intent, ::onMagicLinkError)
    }

    private fun onMagicLinkError(error: SessionError) {
        lifecycleScope.launch { appGraph.messageManager.sendMessage(error) }
    }
}
