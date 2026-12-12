package ru.pavlig43.peshehod.feature.auth.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import peshehod.feature.auth.generated.resources.Res
import peshehod.feature.auth.generated.resources.auth_create_account
import peshehod.feature.auth.generated.resources.auth_email
import peshehod.feature.auth.generated.resources.auth_forgot_password
import peshehod.feature.auth.generated.resources.auth_password
import peshehod.feature.auth.generated.resources.auth_sign_in
import ru.pavlig43.peshehod.feature.auth.component.AuthState
import ru.pavlig43.peshehod.theme.PeshehodTheme


@Suppress("LongParameterList")
@Composable
internal fun CredAuth(
    mailState: TextFieldState,
    passwordState: TextFieldState,
    onForgetPassword: () -> Unit,
    onEnter: () -> Unit,
    onCreateAccount: () -> Unit,
    authState: AuthState,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            state = mailState,
            label = { Text(stringResource(Res.string.auth_email), style = MaterialTheme.typography.bodyLarge) },
            labelPosition = TextFieldLabelPosition.Above(Alignment.End),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedSecureTextField(
            state = passwordState,
            label = { Text(stringResource(Res.string.auth_password), style = MaterialTheme.typography.bodyLarge) },
            labelPosition = TextFieldLabelPosition.Above(Alignment.End),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.padding(top = 12.dp))
        TextButton(onForgetPassword, Modifier.align(Alignment.End).padding(end = 8.dp)) {
            Text(
                stringResource(Res.string.auth_forgot_password),
                style = MaterialTheme.typography.titleMedium,
                textDecoration = TextDecoration.Underline,
            )
        }
        Button(
            onEnter,
            enabled = authState == AuthState.Idle,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = stringResource(Res.string.auth_sign_in),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
        }
        Spacer(Modifier.padding(top = 24.dp))
        TextButton(onCreateAccount, Modifier.align(Alignment.CenterHorizontally)) {
            Text(
                text = stringResource(Res.string.auth_create_account),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = TextDecoration.Underline,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun CredAuthPreview() {
    PeshehodTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            CredAuth(
                mailState = TextFieldState(),
                passwordState = TextFieldState(),
                onForgetPassword = {},
                onEnter = {},
                onCreateAccount = {},
                authState = AuthState.Idle,
            )
        }
    }
}
