package ru.pavlig43.peshehod.feature.main.component

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.resume
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.createGraphFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import ru.pavlig43.peshehod.data.network.SessionError
import ru.pavlig43.peshehod.data.network.SessionRepository
import ru.pavlig43.peshehod.data.network.SessionState
import ru.pavlig43.peshehod.feature.avatar.data.AvatarRepository

@DependencyGraph
internal interface ProfileGraph {
    val mainFactory: MainComponentImpl.Factory

    @DependencyGraph.Factory
    fun interface Factory {
        fun create(@Provides session: SessionRepository): ProfileGraph
    }

    @Provides
    fun avatarRepository(): AvatarRepository = error("Avatar editor should not open")
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileExitTest {
    @Test fun n4_exitProfile() {
        val calls = mutableListOf<String>()
        val session = object : SessionRepository {
            override val isGuest get() = "logout" in calls
            override fun authFlow() = emptyFlow<SessionState>()
            override fun errorFlow() = emptyFlow<SessionError>()
            override suspend fun signOut() { calls += "logout" }
        }
        Dispatchers.setMain(UnconfinedTestDispatcher())
        val lifecycle = LifecycleRegistry()
        try {
            lifecycle.resume()
            val graph = createGraphFactory<ProfileGraph.Factory>().create(session)
            val main = graph.mainFactory.create(DefaultComponentContext(lifecycle)) { calls += "exit" }
            main.selectTab(Config.Profile)
            assertIs<MainComponent.Child.Profile>(main.childStack.value.active.instance)
            main.exitProfile()
            assertTrue(session.isGuest)
            assertEquals(listOf("logout", "exit"), calls)
        } finally {
            lifecycle.destroy()
            Dispatchers.resetMain()
        }
    }
}
