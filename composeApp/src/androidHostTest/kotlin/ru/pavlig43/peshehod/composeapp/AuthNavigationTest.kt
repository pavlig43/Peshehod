package ru.pavlig43.peshehod.composeapp

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.resume
import dev.brewkits.kmpworkmanager.testing.FakeBackgroundTaskScheduler
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ru.pavlig43.data.datastore.SettingsRepository
import ru.pavlig43.peshehod.composeapp.RootComponent.Child
import ru.pavlig43.peshehod.composeapp.sync.SyncRequester
import ru.pavlig43.peshehod.data.network.MessageManager
import ru.pavlig43.peshehod.data.network.SessionError
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.data.network.SessionState
import ru.pavlig43.peshehod.feature.auth.data.AuthRepository
import ru.pavlig43.peshehod.feature.avatar.data.AvatarRepository
import ru.pavlig43.peshehod.feature.main.component.Config
import ru.pavlig43.peshehod.feature.main.component.MainComponent
import ru.pavlig43.peshehod.feature.profile.main.data.UserInfo
import ru.pavlig43.peshehod.feature.profile.main.data.UserInfoRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@DependencyGraph
internal interface NavigationGraph {
    val rootFactory: DefaultRootComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides session: SessionRepository, @Provides messages: MessageManager): NavigationGraph
    }

    @Provides
    fun syncRequester(): SyncRequester = SyncRequester(FakeBackgroundTaskScheduler())

    @Provides
    fun settingsRepository(): SettingsRepository = SettingsRepository(
        object : DataStore<Preferences> {
            override val data = flowOf(emptyPreferences())
            override suspend fun updateData(transform: suspend (t: Preferences) -> Preferences): Preferences =
                error("Unexpected settings change")
        },
    )

    @Provides
    fun userInfoRepository(): UserInfoRepository = object : UserInfoRepository {
        override fun getUserInfoFlow(userId: String) = flowOf<UserInfo?>(null)
        override suspend fun saveUserInfo(userId: String, userInfo: UserInfo) = error("Unexpected profile change")
    }

    @Provides
    fun avatarRepository(): AvatarRepository = object : AvatarRepository {
        override fun getLocalAvatar(userId: String) = flowOf<PlatformFile?>(null)
        override suspend fun saveLocalAvatar(userId: String, file: PlatformFile) = error("Unexpected avatar change")
        override suspend fun deleteLocalAvatar(userId: String) = error("Unexpected avatar deletion")
    }

    @Provides
    fun authRepository(): AuthRepository = object : AuthRepository {
        override suspend fun sendMagicLink(email: String) = error("Unexpected email request")
        override suspend fun authWithVk() = error("Unexpected VK request")
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class AuthNavigationTest {
    private val state = MutableStateFlow<SessionState>(SessionState.Initializing)
    private val session = object : SessionRepository {
        override val isGuest get() = state.value == SessionState.NotAuthenticated
        override val userId get() = if (isGuest) null else "test-user"
        override fun authFlow() = state
        override fun errorFlow() = emptyFlow<SessionError>()
        override suspend fun signOut() = state.update { SessionState.NotAuthenticated }
    }
    private val back = BackDispatcher()
    private lateinit var root: RootComponent
    private val stack get() = root.childStack.value
    private val active get() = stack.active.instance
    private val main get() = assertIs<Child.Main>(active).component

    private fun scenario(check: () -> Unit) {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val lifecycle = LifecycleRegistry()
        try {
            lifecycle.resume()
            val graph = createGraphFactory<NavigationGraph.Factory>().create(session, MessageManager())
            root = graph.rootFactory.create(DefaultComponentContext(lifecycle = lifecycle, backHandler = back))
            assertIs<Child.Splash>(active)
            check()
        } finally {
            lifecycle.destroy()
            Dispatchers.resetMain()
        }
    }

    private fun guest() {
        state.update { SessionState.NotAuthenticated }
        assertIs<Child.Auth>(active).component.onGuestScreen()
        assertIs<Child.Main>(active)
        assertIs<Child.Auth>(stack.backStack.single().instance)
        assertTrue(session.isGuest)
    }

    @Test fun n1_guestLogin() = scenario {
        guest()
        state.update { SessionState.Authenticated }
        assertFalse(session.isGuest)
        assertTrue(stack.backStack.isEmpty())
        assertFalse(back.back())
        assertIs<Child.Main>(active)
    }

    @Test fun n2_refreshFailure() = scenario {
        state.update { SessionState.Authenticated }
        val original = main
        for (next in listOf(SessionState.RefreshFailure, SessionState.Authenticated)) {
            state.update { next }
            assertTrue(original === main)
            assertTrue(stack.backStack.isEmpty())
            assertFalse(session.isGuest)
        }
    }

    @Test fun n3_sessionLost() = scenario {
        state.update { SessionState.Authenticated }
        main.selectTab(Config.Profile)
        assertIs<MainComponent.Child.Profile>(main.childStack.value.active.instance)
        state.update { SessionState.NotAuthenticated }
        assertTrue(session.isGuest)
        assertTrue(active is Child.Main || active is Child.Auth)
        assertTrue(stack.backStack.isEmpty())
        back.back()
        assertTrue(session.isGuest)
        if (active is Child.Main) assertIs<MainComponent.Child.Routes>(main.childStack.value.active.instance)
    }

    @Test fun n5_noReturnToProfile() = scenario {
        state.update { SessionState.Authenticated }
        main.selectTab(Config.Profile)
        assertIs<MainComponent.Child.Profile>(main.childStack.value.active.instance)
        main.onExit()
        assertTrue(session.isGuest)
        assertIs<Child.Auth>(active)
        assertTrue(stack.backStack.isEmpty())
        assertFalse(back.back())
        assertIs<Child.Auth>(active)
    }

    @Test fun n6_guestBack() = scenario {
        guest()
        assertTrue(back.back())
        assertIs<Child.Auth>(active)
        assertTrue(stack.backStack.isEmpty())
    }
}
