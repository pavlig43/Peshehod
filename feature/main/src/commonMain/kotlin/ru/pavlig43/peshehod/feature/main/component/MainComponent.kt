package ru.pavlig43.peshehod.feature.main.component

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.utils.componentCoroutineScope

interface MainComponent {
    val childStack: Value<ChildStack<Config, Child>>

    fun selectTab(config: Config)

    val exitProfile: () -> Unit

    fun interface Factory {
        fun create(componentContext: ComponentContext, exit: () -> Unit): MainComponent
    }

    sealed interface Child {
        data object Routes : Child
        data object Profile : Child
    }
}

@AssistedInject
class MainComponentImpl(
    @Assisted componentContext: ComponentContext,
    private val sessionRepository: SessionRepository,
    @Assisted private val exit: () -> Unit,
) : ComponentContext by componentContext,
    MainComponent {

    @ContributesBinding(AppScope::class)
    @AssistedFactory
    fun interface Factory : MainComponent.Factory {
        override fun create(componentContext: ComponentContext, exit: () -> Unit): MainComponentImpl
    }

    private val coroutineScope = componentCoroutineScope()
    private var exitJob: Job? = null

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

    override val exitProfile: () -> Unit = {
        if (exitJob?.isActive != true) {
            exitJob = coroutineScope.launch {
                if (!sessionRepository.isGuest) sessionRepository.signOut()
                exit()
            }
        }
    }

    private fun childFactory(config: Config, context: ComponentContext): MainComponent.Child = when (config) {
        Config.Profile -> MainComponent.Child.Profile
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
