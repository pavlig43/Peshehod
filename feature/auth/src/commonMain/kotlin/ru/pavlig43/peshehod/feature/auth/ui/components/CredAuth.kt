package ru.pavlig43.peshehod.feature.auth.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import ru.pavlig43.peshehod.theme.PeshehodTheme


@Composable
internal fun CredAuth(
    mailState: TextFieldState,
    passwordState: TextFieldState,
    onForgetPassword: () -> Unit,
    onEnter: () -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        val labelModifier = Modifier.align(Alignment.End).padding(end = 8.dp)
        Text("Почта", labelModifier)
        OutlinedTextField(
            state = mailState,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Пароль", labelModifier)
        OutlinedTextField(
            state = passwordState,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.padding(top = 12.dp))
        TextButton(onForgetPassword, labelModifier) {
            Text(
                "Забыл пароль?",
                style = MaterialTheme.typography.titleMedium,
                textDecoration = TextDecoration.Underline
            )
        }
        Button(
            onEnter,
            Modifier.fillMaxWidth().height(48.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Войти", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.padding(top = 24.dp))
        TextButton(onCreateAccount, Modifier.align(Alignment.CenterHorizontally)) {
            Text(
                "Создать аккаунт",
                style = MaterialTheme.typography.titleMedium,
                textDecoration = TextDecoration.Underline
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
                onCreateAccount = {}
            )
        }

    }

}
