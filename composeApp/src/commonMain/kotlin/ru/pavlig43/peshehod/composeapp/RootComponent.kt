package ru.pavlig43.peshehod.composeapp

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import ru.pavlig43.peshehod.data.network.AppMessage
import ru.pavlig43.peshehod.data.network.MessageManager
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.data.network.SessionState
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent
import ru.pavlig43.peshehod.feature.auth.component.AuthComponentImpl
import ru.pavlig43.utils.componentCoroutineScope

interface RootComponent {
    val childStack: Value<ChildStack<*, Child>>

    /** Сообщения для общего SnackBar. */
    val messageFlow: Flow<AppMessage>

    sealed interface Child {
        data class Auth(val component: AuthComponent) : Child

        data object Splash : Child
        data object Main : Child
    }
}

/**
 * Выбирает экран по состоянию сессии. При сбое обновления оставляет доступ к главной.
 * В гостевом режиме главная открыта поверх формы, чтобы «Назад» вернуло к входу.
 */
class DefaultRootComponent(
    componentContext: ComponentContext,
    private val authComponentFactory: AuthComponentImpl.Factory,
    private val sessionRepository: SessionRepository,
    private val messageManager: MessageManager,
) : RootComponent,
    ComponentContext by componentContext {

    private val coroutineScope = componentCoroutineScope()
    override val messageFlow = messageManager.messageFlow

    private val navigation = StackNavigation<Config>()
    override val childStack: Value<ChildStack<*, RootComponent.Child>> =
        childStack(
            source = navigation,
            serializer = Config.serializer(),
            initialConfiguration = Config.Splash,
            handleBackButton = true,
            childFactory = ::createChildFactory,
        )

    private fun createChildFactory(config: Config, context: ComponentContext): RootComponent.Child = when (config) {
        Config.Auth -> RootComponent.Child.Auth(
            authComponentFactory.create(
                componentContext = context,
                onGuestScreen = { navigation.pushNew(Config.Main) },
            ),
        )

        Config.Main -> RootComponent.Child.Main
        Config.Splash -> RootComponent.Child.Splash
    }

    init {
        coroutineScope.launch {
            sessionRepository.authFlow().collect { state ->
                when (state) {
                    SessionState.Initializing -> navigation.replaceAll(Config.Splash)
                    SessionState.Authenticated,
                    SessionState.RefreshFailure -> navigation.replaceAll(Config.Main)

                    SessionState.NotAuthenticated -> {
                        val stack = childStack.value
                        val isGuest = stack.active.instance == RootComponent.Child.Main &&
                            stack.backStack.lastOrNull()?.instance is RootComponent.Child.Auth
                        if (!isGuest) navigation.replaceAll(Config.Auth)
                    }
                }
            }
        }
        coroutineScope.launch {
            sessionRepository.errorFlow().collect(messageManager::sendMessage)
        }
    }
}

@Serializable
private sealed interface Config {
    @Serializable
    data object Auth : Config

    @Serializable
    data object Main : Config

    @Serializable
    data object Splash : Config
}

