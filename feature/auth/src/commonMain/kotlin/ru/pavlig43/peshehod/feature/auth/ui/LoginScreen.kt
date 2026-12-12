package ru.pavlig43.peshehod.feature.auth.ui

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
import androidx.compose.material3.Scaffold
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
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.rememberResourceEnvironment
import org.jetbrains.compose.resources.stringResource
import peshehod.feature.auth.generated.resources.Res
import peshehod.feature.auth.generated.resources.auth_browse_as_guest
import peshehod.theme.generated.resources.common_or
import ru.pavlig43.peshehod.components.NocombroLabel
import ru.pavlig43.peshehod.components.SnackBarPeshehod
import ru.pavlig43.peshehod.feature.auth.component.AuthComponent
import ru.pavlig43.peshehod.feature.auth.component.AuthIntent
import ru.pavlig43.peshehod.feature.auth.component.AuthState
import ru.pavlig43.peshehod.feature.auth.ui.components.CredAuth
import ru.pavlig43.peshehod.feature.auth.ui.components.ForgetPasswordMbs
import ru.pavlig43.peshehod.feature.auth.ui.components.SocialAuth
import ru.pavlig43.peshehod.feature.auth.ui.components.SocialProvider
import ru.pavlig43.peshehod.theme.PeshehodTheme
import peshehod.theme.generated.resources.Res as ThemeRes

@Composable
fun LoginScreen(component: AuthComponent, modifier: Modifier = Modifier) {
    val snackbarHostState = remember { SnackbarHostState() }
    val environment by rememberUpdatedState(rememberResourceEnvironment())
    LaunchedEffect(component) {
        component.authErrorChannel.collectLatest { error ->
            snackbarHostState.showSnackbar(getString(environment, error.messageResource()))
        }
    }
    val dialog by component.dialog.subscribeAsState()
    val resetPassword = dialog.child?.instance
    val authState by component.authState.collectAsState()
    Scaffold(
        snackbarHost = {
            if (resetPassword == null) SnackBarPeshehod(snackbarHostState)
        },
        modifier = modifier.imePadding(),
    ) {
        LoginScreen(
            onHandleIntent = component::onHandleIntent,
            mailState = component.mailState,
            passwordState = component.passwordState,
            authState = authState,
        )
        if (resetPassword != null) {
            ForgetPasswordMbs(component = resetPassword, snackbarHostState = snackbarHostState)
        }
    }
}

@Composable
private fun LoginScreen(
    onHandleIntent: (AuthIntent) -> Unit,
    mailState: TextFieldState,
    passwordState: TextFieldState,
    authState: AuthState,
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
            mailState = mailState,
            passwordState = passwordState,
            onForgetPassword = { onHandleIntent(AuthIntent.ForgetPassword) },
            onEnter = { onHandleIntent(AuthIntent.Cred) },
            authState = authState,
            onCreateAccount = { onHandleIntent(AuthIntent.Register) },
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(
                Modifier.weight(1f),
                thickness = 3.dp,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(stringResource(ThemeRes.string.common_or), Modifier.padding(horizontal = 12.dp))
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
            onClick = { onHandleIntent(AuthIntent.Google) },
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
                mailState = TextFieldState(),
                passwordState = TextFieldState(),
                authState = AuthState.Idle,
            )
        }
    }
}
