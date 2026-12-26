package ru.pavlig43.peshehod.composeapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import com.arkivanov.decompose.extensions.compose.stack.Children
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import io.github.vinceglb.filekit.coil.addPlatformFileSupport
import io.supabase.compose.auth.ComposeAuth
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.rememberResourceEnvironment
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_check_email
import peshehod.theme.generated.resources.auth_error_invalid_or_expired_link
import peshehod.theme.generated.resources.common_error_network
import peshehod.theme.generated.resources.common_error_server
import peshehod.theme.generated.resources.common_error_unknown
import ru.pavlig43.data.datastore.Theme
import ru.pavlig43.peshehod.components.NocombroLabel
import ru.pavlig43.peshehod.components.SnackBarPeshehod
import ru.pavlig43.peshehod.data.network.SessionError
import ru.pavlig43.peshehod.feature.auth.data.AuthError
import ru.pavlig43.peshehod.feature.auth.data.AuthMessage
import ru.pavlig43.peshehod.feature.auth.ui.LoginScreen
import ru.pavlig43.peshehod.feature.auth.ui.messageResource
import ru.pavlig43.peshehod.feature.main.ui.MainScreen
import ru.pavlig43.peshehod.theme.PeshehodTheme

/** Показывает текущий экран и общий SnackBar поверх него. */
@Composable
fun ComposeApp(component: RootComponent, composeAuth: ComposeAuth, modifier: Modifier = Modifier) {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context)
            .components { addPlatformFileSupport() }
            .build()
    }

    val childStack by component.childStack.subscribeAsState()
    val theme by component.theme.collectAsState(initial = Theme.System)
    val snackbarHostState = remember { SnackbarHostState() }
    val environment by rememberUpdatedState(rememberResourceEnvironment())

    LaunchedEffect(component.messageFlow) {
        component.messageFlow.collectLatest { message ->
            val resource = when (message) {
                AuthMessage.CheckEmail -> Res.string.auth_check_email
                is AuthError -> message.messageResource()
                SessionError.Network -> Res.string.common_error_network
                SessionError.Server -> Res.string.common_error_server
                SessionError.InvalidOrExpiredLink -> Res.string.auth_error_invalid_or_expired_link
                else -> Res.string.common_error_unknown
            }
            snackbarHostState.showSnackbar(getString(environment, resource))
        }
    }

    PeshehodTheme(
        darkTheme = when (theme) {
            Theme.Light -> false
            Theme.Dark -> true
            Theme.System -> isSystemInDarkTheme()
        },
    ) {
        Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
            Surface(
                modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding),
                color = MaterialTheme.colorScheme.background,
            ) {
                Box(Modifier.fillMaxSize()) {
                    Children(childStack) { child ->
                        when (val instance = child.instance) {
                            is RootComponent.Child.Auth -> LoginScreen(
                                component = instance.component,
                                composeAuth = composeAuth,
                            )

                            RootComponent.Child.Splash -> Splash()

                            is RootComponent.Child.Main -> MainScreen(instance.component)
                        }
                    }
                    SnackBarPeshehod(snackbarHostState, Modifier.align(Alignment.TopCenter))
                }
            }
        }
    }
}

@Composable
private fun Splash(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        NocombroLabel()
    }
}

@PreviewLightDark
@Composable
private fun SplashPreview() {
    PeshehodTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Splash()
        }
    }
}
