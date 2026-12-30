package ru.pavlig43.peshehod.feature.main.component

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.resume
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ru.pavlig43.data.datastore.SettingsRepository
import ru.pavlig43.peshehod.data.network.SessionError
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.data.network.SessionState
import ru.pavlig43.peshehod.feature.avatar.data.AvatarRepository
import ru.pavlig43.peshehod.feature.profile.main.data.UserInfo
import ru.pavlig43.peshehod.feature.profile.main.data.UserInfoRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@DependencyGraph
internal interface ProfileGraph {
    val mainFactory: MainComponentImpl.Factory

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides session: SessionRepository): ProfileGraph
    }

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
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileExitTest {
    @Test fun n4_exitProfile() {
        val calls = mutableListOf<String>()
        val session = object : SessionRepository {
            override val isGuest get() = "logout" in calls
            override val userId get() = if (isGuest) null else "test-user"
            override fun authFlow() = emptyFlow<SessionState>()
            override fun errorFlow() = emptyFlow<SessionError>()
            override suspend fun signOut() {
                calls += "logout"
            }
        }
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val lifecycle = LifecycleRegistry()
        try {
            lifecycle.resume()
            val graph = createGraphFactory<ProfileGraph.Factory>().create(session)
            val main = graph.mainFactory.create(DefaultComponentContext(lifecycle)) { calls += "exit" }
            main.selectTab(Config.Profile)
            assertIs<MainComponent.Child.Profile>(main.childStack.value.active.instance)
            main.onExit()
            assertTrue(session.isGuest)
            assertEquals(listOf("logout", "exit"), calls)
        } finally {
            lifecycle.destroy()
            Dispatchers.resetMain()
        }
    }
}
