package ru.pavlig43.peshehod.composeapp

import androidx.compose.runtime.Composable
import ru.pavlig43.peshehod.composeapp.di.AppGraph
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent

@Composable
internal actual fun AppGraph.rememberGoogleSignInAction(component: AuthComponent): (() -> Unit)? = null
