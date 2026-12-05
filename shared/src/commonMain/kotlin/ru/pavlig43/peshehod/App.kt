package ru.pavlig43.peshehod

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.pavlig43.peshehod.core.designsystem.PeshehodTheme
import ru.pavlig43.peshehod.feature.navigation.RootComponent
import ru.pavlig43.peshehod.feature.navigation.RootNavigation

@Composable
fun App(
    rootComponent: RootComponent,
    modifier: Modifier = Modifier,
) {
    PeshehodTheme {
        RootNavigation(component = rootComponent, modifier = modifier)
    }
}
