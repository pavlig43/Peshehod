package ru.pavlig43.peshehod.composeapp

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import org.jetbrains.compose.resources.stringResource
import peshehod.composeapp.generated.resources.Res
import peshehod.composeapp.generated.resources.navigation_guest
import peshehod.composeapp.generated.resources.navigation_main
import ru.pavlig43.peshehod.feature.auth.ui.LoginScreen
import ru.pavlig43.peshehod.theme.PeshehodTheme

@Composable
fun ComposeApp(component: RootComponent, modifier: Modifier = Modifier) {
    val childStack by component.childStack.subscribeAsState()

    PeshehodTheme {
        Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
            Surface(
                modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding),
                color = MaterialTheme.colorScheme.background,
            ) {
                Children(childStack) { child ->
                    when (val instance = child.instance) {
                        is RootComponent.Child.Auth -> LoginScreen(instance.component)
                        RootComponent.Child.Guest -> Text(stringResource(Res.string.navigation_guest))
                        RootComponent.Child.Main -> Text(stringResource(Res.string.navigation_main))
                    }
                }
            }
        }
    }
}
