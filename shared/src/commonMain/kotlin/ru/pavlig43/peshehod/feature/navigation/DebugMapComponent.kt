package ru.pavlig43.peshehod.feature.navigation

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleOwner

interface DebugMapComponent : LifecycleOwner

internal class DefaultDebugMapComponent(
    componentContext: ComponentContext,
) : DebugMapComponent, ComponentContext by componentContext
