package ru.pavlig43.peshehod.feature.auth.ui.components


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_check_email
import peshehod.theme.generated.resources.auth_confirm_password
import peshehod.theme.generated.resources.auth_email_code
import peshehod.theme.generated.resources.auth_email_verification_title
import peshehod.theme.generated.resources.auth_new_password
import peshehod.theme.generated.resources.auth_preview_email
import peshehod.theme.generated.resources.auth_resend_code
import peshehod.theme.generated.resources.auth_resend_code_in
import peshehod.theme.generated.resources.common_confirm
import peshehod.theme.generated.resources.common_hide_password
import peshehod.theme.generated.resources.common_save
import peshehod.theme.generated.resources.common_show_password
import peshehod.theme.generated.resources.ms_visibility
import peshehod.theme.generated.resources.ms_visibility_off
import ru.pavlig43.peshehod.feature.auth.component.ConfirmCodeComponent
import ru.pavlig43.peshehod.feature.auth.component.NewPasswordComponent
import ru.pavlig43.peshehod.theme.PeshehodTheme


@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AuthMbs(onDismissClick: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.Expanded,
        ),
    )
    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = { onDismissClick() },
        shape = BottomSheetDefaults.ExpandedShape,
        modifier = modifier,
    ) {
        content()
    }
}

@Composable
internal fun ConfirmEmailMbs(confirmCodeComponent: ConfirmCodeComponent, modifier: Modifier = Modifier) {
    val resendSeconds by confirmCodeComponent.resendSeconds.collectAsState()
    Column(
        modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    )
    {
        Text(stringResource(Res.string.auth_email_verification_title))
        Text(stringResource(Res.string.auth_check_email, confirmCodeComponent.email))

        StandardTextField(
            textState = confirmCodeComponent.codeState,
            label = stringResource(Res.string.auth_email_code),
        )
        Button(
            onClick = confirmCodeComponent::confirmCode,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.common_confirm))
        }

        Button(
            onClick = confirmCodeComponent::resendCode,
            enabled = resendSeconds == 0,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(Res.string.auth_resend_code))
        }
        if (resendSeconds > 0) {
            Text(
                pluralStringResource(
                    Res.plurals.auth_resend_code_in,
                    resendSeconds,
                    resendSeconds,
                ),
            )
        }
    }
}

@Composable
internal fun NewPasswordMbs(component: NewPasswordComponent) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SecureTextField(
            label = stringResource(Res.string.auth_new_password),
            textState = component.newPassword,
        )
        SecureTextField(
            label = stringResource(Res.string.auth_confirm_password),
            textState = component.repeatPassword,
        )
        Button(
            onClick = component::saveNewPassword,
        ) {
            Text(
                stringResource(Res.string.common_save),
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
    val icon =
        if (visible) Res.drawable.ms_visibility_off else Res.drawable.ms_visibility
    val action =
        if (visible) Res.string.common_hide_password else Res.string.common_show_password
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
private fun ConfirmEmailMbsPreview() {
    val email = stringResource(Res.string.auth_preview_email)
    val component = remember(email) {
        ConfirmCodeComponent(
            componentContext = DefaultComponentContext(lifecycle = LifecycleRegistry()),
            email = email,
            onDismissClick = {},
            onConfirm = { _, _ -> },
            onResendCode = { _, _ -> },
        )
    }
    PeshehodTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ConfirmEmailMbs(confirmCodeComponent = component)
        }
    }
}

@PreviewLightDark
@Composable
private fun NewPasswordMbsPreview() {
    val component = remember {
        NewPasswordComponent(
            componentContext = DefaultComponentContext(lifecycle = LifecycleRegistry()),
            onDismissClick = {},
            onSaveNewPassword = { _, _ -> },
        )
    }
    PeshehodTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            NewPasswordMbs(component = component)
        }
    }
}
