package ru.pavlig43.peshehod.feature.main.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import ru.pavlig43.peshehod.feature.main.component.Config
import ru.pavlig43.peshehod.feature.main.component.MainComponent
import ru.pavlig43.peshehod.feature.profile.main.ui.ProfileMainScreen

@Composable
fun MainScreen(component: MainComponent, modifier: Modifier = Modifier) {
    val childStack by component.childStack.subscribeAsState()
    Scaffold(
        modifier = modifier,
        bottomBar = {
            MainBottomBar(
                items = Config.entries,
                selectedConfig = childStack.active.configuration,
                onSelectTab = component::selectTab,
            )
        },
    ) { paddingValues ->
        Children(
            stack = childStack,
            modifier = Modifier.padding(paddingValues).consumeWindowInsets(paddingValues),
        ) { child ->
            when (val instance = child.instance) {
                is MainComponent.Child.Profile -> ProfileMainScreen(component = instance.component)
                MainComponent.Child.Routes -> Text("routes")
            }
        }
    }
}

