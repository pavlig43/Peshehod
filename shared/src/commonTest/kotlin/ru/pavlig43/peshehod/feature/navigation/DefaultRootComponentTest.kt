package ru.pavlig43.peshehod.feature.navigation

import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import com.arkivanov.essenty.lifecycle.destroy
import com.arkivanov.essenty.lifecycle.pause
import com.arkivanov.essenty.lifecycle.resume
import com.arkivanov.essenty.lifecycle.start
import com.arkivanov.essenty.lifecycle.stop
import com.arkivanov.essenty.statekeeper.SerializableContainer
import com.arkivanov.essenty.statekeeper.StateKeeperDispatcher
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotEquals
import kotlin.test.assertNotSame
import kotlin.test.assertSame
import kotlin.test.assertTrue

class DefaultRootComponentTest {
    @Test
    fun startsWithOnlyTheExistingDebugMapScreen() {
        val lifecycle = LifecycleRegistry()
        val root = DefaultRootComponent(DefaultComponentContext(lifecycle))

        assertIs<RootComponent.Child.DebugMap>(root.stack.value.active.instance)
        assertTrue(root.stack.value.backStack.isEmpty())

        lifecycle.create()
        lifecycle.destroy()
    }

    @Test
    fun mapLifecycleFollowsTheHostIncludingBackgroundAndDestroy() {
        val lifecycle = LifecycleRegistry()
        val root = DefaultRootComponent(DefaultComponentContext(lifecycle))
        val map = assertIs<RootComponent.Child.DebugMap>(root.stack.value.active.instance).component

        lifecycle.create()
        assertEquals(Lifecycle.State.CREATED, map.lifecycle.state)
        lifecycle.start()
        assertEquals(Lifecycle.State.STARTED, map.lifecycle.state)
        lifecycle.resume()
        assertEquals(Lifecycle.State.RESUMED, map.lifecycle.state)
        lifecycle.pause()
        assertEquals(Lifecycle.State.STARTED, map.lifecycle.state)
        lifecycle.stop()
        assertEquals(Lifecycle.State.CREATED, map.lifecycle.state)
        lifecycle.resume()
        assertEquals(Lifecycle.State.RESUMED, map.lifecycle.state)
        lifecycle.destroy()
        assertEquals(Lifecycle.State.DESTROYED, map.lifecycle.state)
    }

    @Test
    fun mapInheritsAnAlreadyResumedHostLifecycle() {
        val lifecycle = LifecycleRegistry().apply { resume() }
        val root = DefaultRootComponent(DefaultComponentContext(lifecycle))
        val map = assertIs<RootComponent.Child.DebugMap>(root.stack.value.active.instance).component

        assertEquals(Lifecycle.State.RESUMED, map.lifecycle.state)

        lifecycle.destroy()
        assertEquals(Lifecycle.State.DESTROYED, map.lifecycle.state)
    }

    @Test
    fun savesSerializableStackAndRestoresItIntoANewRoot() {
        val lifecycle = LifecycleRegistry().apply { resume() }
        val stateKeeper = StateKeeperDispatcher()
        val root = DefaultRootComponent(DefaultComponentContext(lifecycle, stateKeeper = stateKeeper))
        val originalMap = assertIs<RootComponent.Child.DebugMap>(root.stack.value.active.instance).component
        val savedJson = Json.encodeToString(SerializableContainer.serializer(), stateKeeper.save())
        val emptyStateJson = Json.encodeToString(SerializableContainer.serializer(), StateKeeperDispatcher().save())

        // A fresh root also opens the map, so check that the stack was actually saved.
        assertNotEquals(emptyStateJson, savedJson)
        lifecycle.destroy()

        val restoredLifecycle = LifecycleRegistry().apply { resume() }
        val restoredState = Json.decodeFromString(SerializableContainer.serializer(), savedJson)
        val restoredRoot = DefaultRootComponent(
            DefaultComponentContext(restoredLifecycle, stateKeeper = StateKeeperDispatcher(restoredState)),
        )
        val restoredMap = assertIs<RootComponent.Child.DebugMap>(restoredRoot.stack.value.active.instance).component

        assertNotSame(originalMap, restoredMap)
        assertTrue(restoredRoot.stack.value.backStack.isEmpty())
        assertEquals(Lifecycle.State.RESUMED, restoredMap.lifecycle.state)

        restoredLifecycle.destroy()
        assertEquals(Lifecycle.State.DESTROYED, restoredMap.lifecycle.state)
    }

    @Test
    fun backAtTheOnlyScreenFallsThroughToTheHost() {
        val lifecycle = LifecycleRegistry().apply { resume() }
        val backDispatcher = BackDispatcher()
        val root = DefaultRootComponent(DefaultComponentContext(lifecycle, backHandler = backDispatcher))
        val initialChild = root.stack.value.active.instance

        assertFalse(backDispatcher.isEnabled)
        assertFalse(backDispatcher.back())
        assertSame(initialChild, root.stack.value.active.instance)
        assertTrue(root.stack.value.backStack.isEmpty())

        lifecycle.destroy()
    }
}
