package ru.pavlig43.peshehod.feature.profile.main.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.common_confirm
import peshehod.theme.generated.resources.ms_check
import peshehod.theme.generated.resources.ms_edit
import peshehod.theme.generated.resources.navigation_guest
import peshehod.theme.generated.resources.profile_edit_name
import peshehod.theme.generated.resources.profile_name

@Composable
internal fun NameRow(
    nameState: String?,
    onSaveName: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (nameState == null) {
        Text(
            text = stringResource(Res.string.navigation_guest),
            style = MaterialTheme.typography.titleLarge,
            modifier = modifier,
        )
        return
    }

    var isEdit by remember { mutableStateOf(false) }
    val label = stringResource(Res.string.profile_name)

    if (isEdit) {
        val draft = rememberTextFieldState(initialText = nameState)
        val focusRequester = remember { FocusRequester() }
        val confirm = {
            onSaveName(draft.text.toString())
            isEdit = false
        }
        OutlinedTextField(
            state = draft,
            modifier = modifier.fillMaxWidth().focusRequester(focusRequester),
            label = { Text(label) },
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            onKeyboardAction = { confirm() },
            trailingIcon = {
                IconButton(onClick = confirm) {
                    Icon(
                        painter = painterResource(Res.drawable.ms_check),
                        contentDescription = stringResource(Res.string.common_confirm),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            },
        )

        SideEffect(focusRequester) {
            focusRequester.requestFocus()
        }
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            // С каждой стороны оставляем 8 dp до значка, 24 dp под него и 12 dp до края кнопки.
            Text(
                text = nameState.ifBlank { label },
                modifier = Modifier.padding(horizontal = 44.dp),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            IconButton(
                onClick = { isEdit = true },
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ms_edit),
                    contentDescription = stringResource(Res.string.profile_edit_name),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
