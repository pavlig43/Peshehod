package ru.pavlig43.peshehod.feature.auth.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import io.supabase.compose.auth.ComposeAuth
import io.supabase.compose.auth.composable.NativeSignInResult
import io.supabase.compose.auth.composable.rememberSignInWithGoogle
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.rememberResourceEnvironment
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_browse_as_guest
import peshehod.theme.generated.resources.common_or
import ru.pavlig43.peshehod.components.LoadingDialog
import ru.pavlig43.peshehod.components.NocombroLabel
import ru.pavlig43.peshehod.components.SnackBarPeshehod
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent
import ru.pavlig43.peshehod.feature.auth.component.AuthIntent
import ru.pavlig43.peshehod.feature.auth.component.AuthState
import ru.pavlig43.peshehod.feature.auth.component.ConfirmCodeComponent
import ru.pavlig43.peshehod.feature.auth.component.NewPasswordComponent
import ru.pavlig43.peshehod.feature.auth.data.AuthError
import ru.pavlig43.peshehod.feature.auth.ui.components.AuthMbs
import ru.pavlig43.peshehod.feature.auth.ui.components.ConfirmEmailMbs
import ru.pavlig43.peshehod.feature.auth.ui.components.CredAuth
import ru.pavlig43.peshehod.feature.auth.ui.components.NewPasswordMbs
import ru.pavlig43.peshehod.feature.auth.ui.components.SocialAuth
import ru.pavlig43.peshehod.feature.auth.ui.components.SocialProvider
import ru.pavlig43.peshehod.theme.PeshehodTheme

@Composable
fun LoginScreen(component: AuthComponent, composeAuth: ComposeAuth, modifier: Modifier = Modifier) {
    val snackbarHostState = remember { SnackbarHostState() }
    val environment by rememberUpdatedState(rememberResourceEnvironment())
    val googleAction = composeAuth.rememberSignInWithGoogle(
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
    LaunchedEffect(component) {
        component.authErrorChannel.collectLatest { error ->
            snackbarHostState.showSnackbar(getString(environment, error.messageResource()))
        }
    }
    val dialog by component.dialog.subscribeAsState()
    val authState by component.authState.collectAsState()

    Box(modifier = modifier.fillMaxSize().imePadding()) {
        LoginScreen(
            onHandleIntent = component::onHandleIntent,
            emailState = component.emailState,
            passwordState = component.passwordState,
            googleActionStart = {
                if (component.onGoogleSignInStarted()) googleAction.startFlow()
            },
        )

        dialog.child?.instance?.also { child ->
            AuthMbs(onDismissClick = child.onDismissClick) {
                when (child) {
                    is ConfirmCodeComponent -> ConfirmEmailMbs(confirmCodeComponent = child)
                    is NewPasswordComponent -> NewPasswordMbs(component = child)
                }
            }
        }

        // Ошибки всех форм показываем над логотипом, вне прокрутки.
        // Открытый Mbs затемняет сообщение вместе с остальным экраном входа.
        SnackBarPeshehod(
            snackbarHostState = snackbarHostState,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }

    if (authState == AuthState.Loading) {
        LoadingDialog()
    }
}

@Composable
private fun LoginScreen(
    onHandleIntent: (AuthIntent) -> Unit,
    emailState: TextFieldState,
    passwordState: TextFieldState,
    googleActionStart: () -> Unit,
) {
    val scrollState = rememberScrollState()
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        NocombroLabel()
        Spacer(Modifier.padding(bottom = 12.dp))
        CredAuth(
            emailState = emailState,
            passwordState = passwordState,
            onForgetPassword = { onHandleIntent(AuthIntent.ForgetPassword) },
            onEnter = { onHandleIntent(AuthIntent.Cred) },
            onCreateAccount = { onHandleIntent(AuthIntent.Register) },
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(
                Modifier.weight(1f),
                thickness = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(stringResource(Res.string.common_or), Modifier.padding(horizontal = 12.dp))
            HorizontalDivider(
                Modifier.weight(1f),
                thickness = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(Modifier.padding(top = 24.dp))
        SocialAuth(
            provider = SocialProvider.VK,
            onClick = { onHandleIntent(AuthIntent.Vk) },
        )
        Spacer(Modifier.padding(top = 24.dp))
        SocialAuth(
            provider = SocialProvider.Google,
            onClick = googleActionStart,
        )
        Spacer(Modifier.padding(top = 24.dp))
        TextButton(onClick = { onHandleIntent(AuthIntent.SeeWithoutAuth) }) {
            Text(
                text = stringResource(Res.string.auth_browse_as_guest),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = TextDecoration.Underline,
            )
        }
    }
}


@PreviewLightDark
@Composable
private fun LoginScreenPreview() {
    PeshehodTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            LoginScreen(
                onHandleIntent = {},
                emailState = TextFieldState(),
                passwordState = TextFieldState(),
                googleActionStart = {},
            )
        }
    }
}
