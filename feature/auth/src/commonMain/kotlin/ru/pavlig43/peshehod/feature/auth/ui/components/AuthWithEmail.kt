package ru.pavlig43.peshehod.feature.auth.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_email
import peshehod.theme.generated.resources.auth_sign_in
import ru.pavlig43.peshehod.theme.PeshehodTheme


@Composable
internal fun AuthWithEmail(
    emailState: TextFieldState,
    onEnter: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            state = emailState,
            label = { Text(stringResource(Res.string.auth_email), style = MaterialTheme.typography.bodyLarge) },
            labelPosition = TextFieldLabelPosition.Above(Alignment.End),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.padding(top = 12.dp))
        Button(
            onEnter,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = MaterialTheme.shapes.medium,
        ) {
            Text(
                text = stringResource(Res.string.auth_sign_in),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun AuthWithEmailPreview() {
    PeshehodTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            AuthWithEmail(
                emailState = TextFieldState(),
                onEnter = {},
            )
        }
    }
}
