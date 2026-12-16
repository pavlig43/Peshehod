package ru.pavlig43.peshehod.composeapp

import androidx.compose.runtime.Composable
import io.supabase.compose.auth.composable.NativeSignInResult
import io.supabase.compose.auth.composable.rememberSignInWithGoogle
import io.supabase.compose.auth.composeAuth
import ru.pavlig43.peshehod.composeapp.di.AppGraph
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent
import ru.pavlig43.peshehod.feature.auth.data.AuthError

@Composable
internal actual fun AppGraph.rememberGoogleSignInAction(component: AuthComponent): (() -> Unit)? {
    val action = client.composeAuth.rememberSignInWithGoogle(
        onResult = { result ->
            val error = when (result) {
                NativeSignInResult.ClosedByUser -> AuthError.Cancelled
                is NativeSignInResult.Error -> AuthError.ProviderError
                is NativeSignInResult.NetworkError -> AuthError.Network
                is NativeSignInResult.Success -> null
            }
            component.onGoogleResult(error)
        },
        fallback = { component.onGoogleResult(AuthError.ProviderError) },
    )
    return {
        if (component.onGoogleSignInStarted()) action.startFlow()
    }
}
