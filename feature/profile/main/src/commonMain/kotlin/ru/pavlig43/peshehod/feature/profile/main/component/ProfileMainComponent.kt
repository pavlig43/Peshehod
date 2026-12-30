package ru.pavlig43.peshehod.feature.profile.main.component

import androidx.datastore.core.IOException
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.router.slot.dismiss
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import ru.pavlig43.data.datastore.SettingsRepository
import ru.pavlig43.data.datastore.Theme
import ru.pavlig43.peshehod.feature.avatar.data.AvatarRepository
import ru.pavlig43.peshehod.feature.profile.main.component.ProfileMainComponent.Child
import ru.pavlig43.peshehod.feature.profile.main.data.UserInfo
import ru.pavlig43.peshehod.feature.profile.main.data.UserInfoRepository
import ru.pavlig43.utils.componentCoroutineScope

interface ProfileMainComponent {
    val childStack: Value<ChildStack<*, Child>>
    val mbsSlot: Value<ChildSlot<*, MbsChild>>

    val nameState: Flow<String>?
    val avatar: Flow<PlatformFile?>
    val theme: Flow<Theme>

    fun onNavigation(config: Config)

    val onExit: () -> Unit

    fun onEditAvatar()

    fun upsertAvatar(file: PlatformFile)

    fun deleteAvatar()

    fun onSaveName(name: String)

    fun onEditTheme()

    fun onSelectTheme(theme: Theme)

    fun onDismissMbs()

    sealed interface Child {
        data object Main : Child
        data object Favourites : Child
        data object History : Child
        data object SaveRoutes : Child
    }
}

@AssistedInject
class ProfileMainComponentImpl(
    @Assisted componentContext: ComponentContext,
    private val avatarRepository: AvatarRepository,
    private val userInfoRepository: UserInfoRepository,
    private val settingsRepository: SettingsRepository,
    @Assisted private val userId: String?,
    @Assisted override val onExit: () -> Unit,
) : ComponentContext by componentContext,
    ProfileMainComponent {

    private val coroutineScope = componentCoroutineScope()

    override val nameState = userId?.let { id ->
        userInfoRepository.getUserInfoFlow(id).map { it?.name.orEmpty() }
    }
    override val avatar = userId?.let(avatarRepository::getLocalAvatar) ?: flowOf(null)
    override val theme = settingsRepository.getTheme()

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
        MbsConfig.Avatar -> MbsChild.Avatar
        MbsConfig.Settings -> MbsChild.Setting
    }

    override fun onNavigation(config: Config) {
        navigation.bringToFront(config)
    }

    override fun onEditAvatar() {
        mbsNavigation.activate(MbsConfig.Avatar)
    }

    override fun upsertAvatar(file: PlatformFile) {
        coroutineScope.launch {
            userId?.let { avatarRepository.saveLocalAvatar(it, file) }
        }
        onDismissMbs()
    }

    override fun deleteAvatar() {
        coroutineScope.launch {
            userId?.let { avatarRepository.deleteLocalAvatar(it) }
        }
        onDismissMbs()
    }

    override fun onSaveName(name: String) {
        if (userId == null) return
        coroutineScope.launch {
            userInfoRepository.saveUserInfo(userId, UserInfo(name))
        }
    }

    override fun onEditTheme() {
        mbsNavigation.activate(MbsConfig.Settings)
    }

    override fun onDismissMbs() {
        mbsNavigation.dismiss()
    }

    override fun onSelectTheme(theme: Theme) {
        onDismissMbs()
        coroutineScope.launch {
            try {
                settingsRepository.saveTheme(theme)
            } catch (_: IOException) {
                // Остаётся последняя сохранённая тема.
            }
        }
    }

    private fun createChild(config: Config, context: ComponentContext): Child = when (config) {
        Config.Favourites -> Child.Favourites
        Config.History -> Child.History
        Config.Main -> Child.Main
        Config.SaveRoutes -> Child.SaveRoutes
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
}

sealed interface MbsChild {
    data object Avatar : MbsChild
    data object Setting : MbsChild
}

@Serializable
sealed interface MbsConfig {
    @Serializable
    data object Avatar : MbsConfig

    @Serializable
    data object Settings : MbsConfig
}
