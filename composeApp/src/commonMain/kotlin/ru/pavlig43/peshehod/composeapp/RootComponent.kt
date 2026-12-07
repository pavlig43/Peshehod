package ru.pavlig43.peshehod.composeapp

import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.value.Value
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent

interface PeshehodRootInterface {
    val childStack: Value<ChildStack<*, Child>>

    sealed class Child {
        data class Auth(val component: AuthComponent): Child()
    }
}
