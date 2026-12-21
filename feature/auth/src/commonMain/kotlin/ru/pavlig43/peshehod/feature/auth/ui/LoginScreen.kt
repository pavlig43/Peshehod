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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.supabase.compose.auth.ComposeAuth
import io.supabase.compose.auth.composable.NativeSignInResult
import io.supabase.compose.auth.composable.rememberSignInWithGoogle
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_browse_as_guest
import peshehod.theme.generated.resources.common_or
import ru.pavlig43.peshehod.components.LoadingDialog
import ru.pavlig43.peshehod.components.NocombroLabel
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent
import ru.pavlig43.peshehod.feature.auth.component.AuthState
import ru.pavlig43.peshehod.feature.auth.data.AuthError
import ru.pavlig43.peshehod.feature.auth.ui.components.AuthWithEmail
import ru.pavlig43.peshehod.feature.auth.ui.components.SocialAuth
import ru.pavlig43.peshehod.feature.auth.ui.components.SocialProvider
import ru.pavlig43.peshehod.theme.PeshehodTheme

/** Передаёт нажатия кнопок входа и результат Google в [AuthComponent]. */
@Composable
fun LoginScreen(component: AuthComponent, composeAuth: ComposeAuth, modifier: Modifier = Modifier) {
    val authState by component.authState.collectAsState()
    val action = composeAuth.rememberSignInWithGoogle(
        onResult = { result ->
            val error = when (result) {
                NativeSignInResult.ClosedByUser, is NativeSignInResult.Success -> null
                is NativeSignInResult.Error -> AuthError.ProviderError
                is NativeSignInResult.NetworkError -> AuthError.Network
            }
            component.onGoogleResult(error)
        },
        fallback = { component.onGoogleResult(AuthError.ProviderError) },
    )

    Box(modifier = modifier.fillMaxSize().imePadding()) {
        LoginScreen(
            onSendMagicLink = component::sendMagicLink,
            onGuestScreen = component.onGuestScreen,
            emailState = component.emailState,
            onVkSignIn = component::authWithVk,
            onGoogleSignIn = { if (component.onGoogleSignInStarted()) action.startFlow() },
        )
    }

    if (authState == AuthState.Loading) {
        LoadingDialog()
    }
}

@Composable
private fun LoginScreen(
    onSendMagicLink: () -> Unit,
    onGuestScreen: () -> Unit,
    emailState: TextFieldState,
    onVkSignIn: () -> Unit,
    onGoogleSignIn: () -> Unit,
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
        AuthWithEmail(
            emailState = emailState,
            onEnter = onSendMagicLink,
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
            onClick = onVkSignIn,
        )
        Spacer(Modifier.padding(top = 24.dp))
        SocialAuth(
            provider = SocialProvider.Google,
            onClick = onGoogleSignIn,
        )
        Spacer(Modifier.padding(top = 24.dp))
        TextButton(onClick = onGuestScreen) {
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
                onSendMagicLink = {},
                onGuestScreen = {},
                emailState = TextFieldState(),
                onVkSignIn = {},
                onGoogleSignIn = {},
            )
        }
    }
}
