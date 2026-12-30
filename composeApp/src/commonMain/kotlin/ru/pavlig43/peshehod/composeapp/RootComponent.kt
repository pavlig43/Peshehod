package ru.pavlig43.peshehod.composeapp

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.router.stack.pushNew
import com.arkivanov.decompose.router.stack.replaceAll
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import ru.pavlig43.data.datastore.SettingsRepository
import ru.pavlig43.data.datastore.Theme
import ru.pavlig43.peshehod.composeapp.sync.SyncRequester
import ru.pavlig43.peshehod.data.network.AppMessage
import ru.pavlig43.peshehod.data.network.MessageManager
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.data.network.SessionState
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent
import ru.pavlig43.peshehod.feature.auth.component.AuthComponentImpl
import ru.pavlig43.peshehod.feature.main.component.MainComponent
import ru.pavlig43.peshehod.feature.main.component.MainComponentImpl
import ru.pavlig43.utils.componentCoroutineScope

interface RootComponent {
    val childStack: Value<ChildStack<*, Child>>
    val theme: Flow<Theme>

    /** Сообщения для общего SnackBar. */
    val messageFlow: Flow<AppMessage>

    sealed interface Child {
        data class Auth(val component: AuthComponent) : Child

        data object Splash : Child
        data class Main(val component: MainComponent) : Child
    }
}

/**
 * Выбирает первый экран по сессии. С главной к форме входа возвращает кнопка выхода.
 * В гостевом режиме главная открыта поверх формы, чтобы «Назад» вернуло к входу.
 */
@AssistedInject
class DefaultRootComponent(
    @Assisted componentContext: ComponentContext,
    private val mainFactory: MainComponentImpl.Factory,
    private val authFactory: AuthComponentImpl.Factory,
    private val sessionRepository: SessionRepository,
    private val syncRequester: SyncRequester,
    private val messageManager: MessageManager,
    settingsRepository: SettingsRepository,
) : RootComponent,
    ComponentContext by componentContext {

    private val coroutineScope = componentCoroutineScope()
    override val theme = settingsRepository.getTheme()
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
            authFactory.create(
                componentContext = context,
                onGuestScreen = { navigation.pushNew(Config.Main) },
            ),
        )

        Config.Main -> RootComponent.Child.Main(
            mainFactory.create(
                componentContext = context,
                exit = { navigation.replaceAll(Config.Auth) },
            ),
        )

        Config.Splash -> RootComponent.Child.Splash
    }

    init {
        coroutineScope.launch {
            sessionRepository.authFlow().collect { state ->
                when (state) {
                    SessionState.Initializing -> navigation.replaceAll(Config.Splash)

                    SessionState.NotAuthenticated -> {
                        syncRequester.cancelPeriodicSync()
                        if (childStack.value.active.instance == RootComponent.Child.Splash) {
                            navigation.replaceAll(Config.Auth)
                        }
                    }

                    SessionState.Authenticated -> {
                        navigation.replaceAll(Config.Main)
                        sessionRepository.userId?.let { userId ->
                            syncRequester.periodicSync()
                            syncRequester.fullSync(userId)
                        }
                    }

                    SessionState.RefreshFailure -> navigation.replaceAll(Config.Main)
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

