package ru.pavlig43.peshehod.feature.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.arkivanov.decompose.extensions.compose.stack.Children
import ru.pavlig43.peshehod.feature.routes.DebugMapScreen

@Composable
fun RootNavigation(
    component: RootComponent,
    modifier: Modifier = Modifier,
) {
    Children(
        stack = component.stack,
        modifier = modifier,
    ) {
        when (it.instance) {
            is RootComponent.Child.DebugMap -> DebugMapScreen()
        }
    }
}
