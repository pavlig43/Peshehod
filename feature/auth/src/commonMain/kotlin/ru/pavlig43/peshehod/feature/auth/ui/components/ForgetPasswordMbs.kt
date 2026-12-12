package ru.pavlig43.peshehod.feature.auth.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.feature.auth.generated.resources.Res
import peshehod.feature.auth.generated.resources.auth_confirm_password
import peshehod.feature.auth.generated.resources.auth_email
import peshehod.feature.auth.generated.resources.auth_email_code
import peshehod.feature.auth.generated.resources.auth_new_password
import peshehod.feature.auth.generated.resources.auth_preview_email
import peshehod.theme.generated.resources.common_hide_password
import peshehod.theme.generated.resources.common_save
import peshehod.theme.generated.resources.common_show_password
import peshehod.theme.generated.resources.ms_visibility
import peshehod.theme.generated.resources.ms_visibility_off
import ru.pavlig43.peshehod.components.SnackBarPeshehod
import ru.pavlig43.peshehod.feature.auth.component.ForgetPasswordComponent
import ru.pavlig43.peshehod.theme.PeshehodTheme
import peshehod.theme.generated.resources.Res as ThemeRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ForgetPasswordMbs(
    component: ForgetPasswordComponent,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.Expanded,
        ),
    )
    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = { component.onDismissClick() },
        shape = BottomSheetDefaults.ExpandedShape,
        modifier = modifier,
    ) {
        Box {
            ForgetPasswordForm(
                mailState = component.mailState,
                tokenFromMail = component.tokenFromMail,
                newPassword = component.newPassword,
                repeatPassword = component.repeatPassword,
                onSavePassword = component::onSavePassword,
            )
            SnackBarPeshehod(
                snackbarHostState = snackbarHostState,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
    }
}

@Composable
private fun ForgetPasswordForm(
    mailState: TextFieldState,
    tokenFromMail: TextFieldState,
    newPassword: TextFieldState,
    repeatPassword: TextFieldState,
    onSavePassword: () -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StandardTextField(
            label = stringResource(Res.string.auth_email),
            textState = mailState,
        )
        StandardTextField(
            label = stringResource(Res.string.auth_email_code),
            textState = tokenFromMail,
        )
        SecureTextField(
            label = stringResource(Res.string.auth_new_password),
            textState = newPassword,
        )
        SecureTextField(
            label = stringResource(Res.string.auth_confirm_password),
            textState = repeatPassword,
        )
        Button(onSavePassword) {
            Text(
                stringResource(ThemeRes.string.common_save),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun StandardTextField(label: String, textState: TextFieldState, modifier: Modifier = Modifier) {
    OutlinedTextField(
        state = textState,
        label = { Text(label, style = MaterialTheme.typography.bodyLarge) },
        labelPosition = TextFieldLabelPosition.Above(Alignment.End),
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun SecureTextField(label: String, textState: TextFieldState, modifier: Modifier = Modifier) {
    var visible by remember { mutableStateOf(false) }
    val icon = if (visible) ThemeRes.drawable.ms_visibility_off else ThemeRes.drawable.ms_visibility
    val action = if (visible) ThemeRes.string.common_hide_password else ThemeRes.string.common_show_password
    OutlinedSecureTextField(
        state = textState,
        label = { Text(label, style = MaterialTheme.typography.bodyLarge) },
        labelPosition = TextFieldLabelPosition.Above(Alignment.End),
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(painterResource(icon), contentDescription = stringResource(action))
            }
        },
        textObfuscationMode = if (visible) TextObfuscationMode.Visible else TextObfuscationMode.System,
        modifier = modifier.fillMaxWidth(),
    )
}

@PreviewLightDark
@Composable
private fun ForgetPasswordMbsPreview() {
    PeshehodTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ForgetPasswordForm(
                mailState = rememberTextFieldState(stringResource(Res.string.auth_preview_email)),
                tokenFromMail = rememberTextFieldState(),
                newPassword = rememberTextFieldState(),
                repeatPassword = rememberTextFieldState(),
                onSavePassword = {},
            )
        }
    }
}
