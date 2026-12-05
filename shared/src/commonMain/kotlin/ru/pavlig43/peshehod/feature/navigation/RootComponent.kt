package ru.pavlig43.peshehod.feature.navigation

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value

interface RootComponent {
    val stack: Value<ChildStack<*, Child>>

    sealed interface Child {
        class DebugMap(val component: DebugMapComponent) : Child
    }
}
