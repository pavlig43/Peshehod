package ru.pavlig43.peshehod.feature.profile.main.component

import androidx.compose.foundation.text.input.TextFieldState
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.stack.ChildStack
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import com.arkivanov.decompose.router.stack.childStack
import com.arkivanov.decompose.value.Value
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedInject
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.Serializable
import ru.pavlig43.peshehod.feature.avatar.component.AvatarComponent
import ru.pavlig43.peshehod.feature.avatar.component.AvatarComponentImpl
import ru.pavlig43.peshehod.feature.avatar.data.AvatarRepository
import ru.pavlig43.peshehod.feature.profile.main.component.ProfileMainComponent.Child

interface ProfileMainComponent {
    val childStack: Value<ChildStack<*, Child>>
    val mbsSlot: Value<ChildSlot<*, MbsChild>>

    val nameState: TextFieldState

    val avatar: Flow<PlatformFile?>

    fun onNavigation(config: Config)

    val onExit: () -> Unit

    fun onEditAvatar()

    sealed interface Child {
        data object Main : Child
        data object Favourites : Child
        data object History : Child
        data object SaveRoutes : Child

        data object Setting : Child
    }
}

@AssistedInject
class ProfileMainComponentImpl(
    @Assisted componentContext: ComponentContext,
    private val avatarFactory: AvatarComponentImpl.Factory,
    avatarRepository: AvatarRepository,
    @Assisted private val userId: String?,
    @Assisted override val onExit: () -> Unit,
) : ComponentContext by componentContext,
    ProfileMainComponent {

    override val nameState = TextFieldState()
    override val avatar = userId?.let(avatarRepository::getPhotoFlow) ?: flowOf(null)

    private val navigation = StackNavigation<Config>()

    override val childStack: Value<ChildStack<*, ProfileMainComponent.Child>> = childStack(
        source = navigation,
        serializer = Config.serializer(),
        handleBackButton = true,
        initialConfiguration = Config.Main,
        childFactory = ::createChild,
    )
    private val mbsNavigation = SlotNavigation<MbsConfig>()
    override val mbsSlot: Value<ChildSlot<*, MbsChild>> = childSlot(
        source = mbsNavigation,
        serializer = MbsConfig.serializer(),
        handleBackButton = true,
        childFactory = ::createMbsChild,
    )

    private fun createMbsChild(config: MbsConfig, context: ComponentContext): MbsChild = when (config) {
        is MbsConfig.Avatar -> MbsChild.Avatar(
            avatarFactory.create(
                componentContext = context,
                userId = config.userId,
            ),
        )
    }

    override fun onNavigation(config: Config) {
        navigation.bringToFront(config)
    }

    override fun onEditAvatar() {
        userId?.let { mbsNavigation.activate(MbsConfig.Avatar(it)) }
    }


    private fun createChild(config: Config, context: ComponentContext): Child = when (config) {
        Config.Favourites -> Child.Favourites
        Config.History -> Child.History
        Config.Main -> Child.Main
        Config.SaveRoutes -> Child.SaveRoutes
        Config.Settings -> Child.Setting
    }
}

@Serializable
sealed interface Config {
    @Serializable
    data object Main : Config

    @Serializable
    data object Favourites : Config

    @Serializable
    data object History : Config

    @Serializable
    data object SaveRoutes : Config

    @Serializable
    data object Settings : Config
}

sealed interface MbsChild {
    data class Avatar(val component: AvatarComponent) : MbsChild
}

@Serializable
sealed interface MbsConfig {
    @Serializable
    data class Avatar(val userId: String) : MbsConfig
}
