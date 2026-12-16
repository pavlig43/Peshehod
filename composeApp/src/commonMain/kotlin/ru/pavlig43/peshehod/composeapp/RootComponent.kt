package ru.pavlig43.peshehod.composeapp

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import kotlinx.serialization.Serializable
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent
import ru.pavlig43.peshehod.feature.auth.component.AuthComponentImpl

interface RootComponent {
    val childStack: Value<ChildStack<*, Child>>

    sealed interface Child {
        data class Auth(val component: AuthComponent) : Child
        data object Main : Child
        data object Guest : Child
    }
}
class DefaultRootComponent(
    componentContext: ComponentContext,
    private val authComponentFactory: AuthComponentImpl.Factory,
) : RootComponent,
    ComponentContext by componentContext {

    private val navigation = StackNavigation<Config>()
    override val childStack: Value<ChildStack<*, RootComponent.Child>> =
        childStack(
            source = navigation,
            serializer = Config.serializer(),
            initialConfiguration = Config.Auth,
            handleBackButton = true,
            childFactory = ::createChildFactory,
        )
    private fun createChildFactory(config: Config, context: ComponentContext): RootComponent.Child = when (config) {
        Config.Auth -> RootComponent.Child.Auth(
            authComponentFactory.create(
                componentContext = context,
                onMainScreen = { navigation.replaceAll(Config.Main) },
                onGuestScreen = { navigation.pushNew(Config.Guest) },
            ),
        )

        Config.Guest -> RootComponent.Child.Guest

        Config.Main -> RootComponent.Child.Main
    }
}

@Serializable
private sealed interface Config {
    @Serializable
    data object Auth : Config

    @Serializable
    data object Main : Config

    @Serializable
    data object Guest : Config
}


