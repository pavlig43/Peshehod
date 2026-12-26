package ru.pavlig43.peshehod.feature.main.component

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.feature.profile.main.component.ProfileMainComponent
import ru.pavlig43.peshehod.feature.profile.main.component.ProfileMainComponentImpl
import ru.pavlig43.utils.componentCoroutineScope

interface MainComponent {
    val childStack: Value<ChildStack<Config, Child>>

    fun selectTab(config: Config)

    val onExit: () -> Unit

    sealed interface Child {
        data object Routes : Child
        data class Profile(val component: ProfileMainComponent) : Child
    }
}

@AssistedInject
class MainComponentImpl(
    @Assisted componentContext: ComponentContext,
    private val sessionRepository: SessionRepository,
    @Assisted exit: () -> Unit,
    private val profileFactory: ProfileMainComponentImpl.Factory,
) : ComponentContext by componentContext,
    MainComponent {

    private val coroutineScope = componentCoroutineScope()
    private var exitJob: Job? = null

    override val onExit: () -> Unit = {
        if (exitJob?.isActive != true) {
            exitJob = coroutineScope.launch {
                if (!sessionRepository.isGuest) sessionRepository.signOut()
                exit()
            }
        }
    }

    private val navigation = StackNavigation<Config>()
    override val childStack: Value<ChildStack<Config, MainComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        initialConfiguration = Config.Routes,
        handleBackButton = true,
        childFactory = ::childFactory,
    )

    override fun selectTab(config: Config) {
        navigation.bringToFront(config)
    }

    private fun childFactory(config: Config, context: ComponentContext): MainComponent.Child = when (config) {
        Config.Profile -> MainComponent.Child.Profile(
            profileFactory.create(
                componentContext = context,
                userId = sessionRepository.userId,
                onExit = onExit,
            ),
        )

        Config.Routes -> MainComponent.Child.Routes
    }
}

@Serializable
sealed interface Config {

    @Serializable
    data object Routes : Config

    @Serializable
    data object Profile : Config
    companion object {
        val entries: List<Config> = listOf(
            Routes,
            Profile,
        )
    }
}
