package ru.pavlig43.peshehod.feature.profile.main.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import io.github.vinceglb.filekit.PlatformFile
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_sign_out
import peshehod.theme.generated.resources.common_confirm
import peshehod.theme.generated.resources.ms_check
import peshehod.theme.generated.resources.ms_contrast
import peshehod.theme.generated.resources.ms_download
import peshehod.theme.generated.resources.ms_edit
import peshehod.theme.generated.resources.ms_favorite
import peshehod.theme.generated.resources.ms_history
import peshehod.theme.generated.resources.navigation_guest
import peshehod.theme.generated.resources.navigation_profile
import peshehod.theme.generated.resources.profile_downloaded_routes
import peshehod.theme.generated.resources.profile_edit_name
import peshehod.theme.generated.resources.profile_edit_photo
import peshehod.theme.generated.resources.profile_favourites
import peshehod.theme.generated.resources.profile_history
import peshehod.theme.generated.resources.profile_my_routes
import peshehod.theme.generated.resources.profile_name
import peshehod.theme.generated.resources.profile_sample_name
import peshehod.theme.generated.resources.profile_settings
import peshehod.theme.generated.resources.profile_theme
import peshehod.theme.generated.resources.profile_theme_dark
import peshehod.theme.generated.resources.profile_theme_light
import peshehod.theme.generated.resources.profile_theme_system
import ru.pavlig43.data.datastore.Theme
import ru.pavlig43.peshehod.components.PeshehodChoiceItem
import ru.pavlig43.peshehod.components.PeshehodListItem
import ru.pavlig43.peshehod.components.PeshehodModalBottomSheet
import ru.pavlig43.peshehod.feature.avatar.ui.AvatarLayout
import ru.pavlig43.peshehod.feature.profile.main.component.Config
import ru.pavlig43.peshehod.feature.profile.main.component.MbsChild
import ru.pavlig43.peshehod.feature.profile.main.component.ProfileMainComponent
import ru.pavlig43.peshehod.theme.PeshehodTheme

@Composable
fun ProfileMainScreen(component: ProfileMainComponent, modifier: Modifier = Modifier) {
    val nameState = component.nameState?.collectAsState(initial = "")?.value
    val avatar by component.avatar.collectAsState(initial = null)
    val theme by component.theme.collectAsState(initial = Theme.System)
    val mbsSlot by component.mbsSlot.subscribeAsState()
    ProfileMainScreen(
        nameState = nameState,
        onSaveName = component::onSaveName,
        avatar = avatar,
        theme = theme,
        onEditTheme = component::onEditTheme,
        onNavigation = component::onNavigation,
        onExit = { component.onExit() },
        onEditAvatar = component::onEditAvatar,
        modifier = modifier,
    )

    mbsSlot.child?.instance?.also { child ->
        when (child) {
            is MbsChild.Avatar -> Unit
            MbsChild.Setting -> ThemeBottomSheet(
                theme = theme,
                onSelectTheme = component::onSelectTheme,
                onDismissRequest = component::onDismissMbs,
            )
        }
    }
}

@Composable
private fun ThemeBottomSheet(
    theme: Theme,
    onSelectTheme: (Theme) -> Unit,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PeshehodModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        title = stringResource(Res.string.profile_theme),
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).selectableGroup()) {
            listOf(Theme.System, Theme.Light, Theme.Dark).forEach { option ->
                PeshehodChoiceItem(
                    title = stringResource(option.title),
                    selected = option == theme,
                    onClick = { onSelectTheme(option) },
                )
            }
        }
    }
}

@Suppress("LongParameterList")
@Composable
private fun ProfileMainScreen(
    nameState: String?,
    onSaveName: (String) -> Unit,
    avatar: PlatformFile?,
    theme: Theme,
    onEditTheme: () -> Unit,
    onNavigation: (Config) -> Unit,
    onExit: () -> Unit,
    onEditAvatar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(Res.string.navigation_profile),
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.align(Alignment.Start).padding(bottom = 16.dp),
            )
            Box {
                AvatarLayout(
                    size = 180.dp,
                    photo = avatar,
                    name = nameState.orEmpty(),
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                OutlinedIconButton(
                    onClick = onEditAvatar,
                    modifier = Modifier.align(Alignment.BottomEnd),
                    shape = CircleShape,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.background),
                    colors = IconButtonDefaults.outlinedIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.ms_edit),
                        contentDescription = stringResource(Res.string.profile_edit_photo),
                    )
                }
            }
            NameRow(
                nameState = nameState,
                onSaveName = onSaveName,
                modifier = Modifier.padding(top = 8.dp),
            )
            MyRoutesSection(onNavigation)
            SettingsSection(theme, onEditTheme)
            TextButton(
                onClick = onExit,
                modifier = Modifier.padding(top = 48.dp, bottom = 16.dp),
            ) {
                Text(
                    text = stringResource(Res.string.auth_sign_out),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
private fun ProfileSection(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = modifier.fillMaxWidth().padding(top = 24.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
        ) {
            Column(content = content)
        }
    }
}

@Composable
private fun MyRoutesSection(onNavigation: (Config) -> Unit, modifier: Modifier = Modifier) {
    ProfileSection(title = stringResource(Res.string.profile_my_routes), modifier = modifier) {
        PeshehodListItem(
            icon = Res.drawable.ms_favorite,
            title = stringResource(Res.string.profile_favourites),
            modifier = Modifier.clickable { onNavigation(Config.Favourites) },
            divider = true,
        )
        PeshehodListItem(
            icon = Res.drawable.ms_history,
            title = stringResource(Res.string.profile_history),
            modifier = Modifier.clickable { onNavigation(Config.History) },
            divider = true,
        )
        PeshehodListItem(
            icon = Res.drawable.ms_download,
            title = stringResource(Res.string.profile_downloaded_routes),
            modifier = Modifier.clickable { onNavigation(Config.SaveRoutes) },
        )
    }
}

@Composable
private fun SettingsSection(theme: Theme, onNavigation: () -> Unit, modifier: Modifier = Modifier) {
    ProfileSection(title = stringResource(Res.string.profile_settings), modifier = modifier) {
        PeshehodListItem(
            icon = Res.drawable.ms_contrast,
            title = stringResource(Res.string.profile_theme),
            value = stringResource(theme.title),
            modifier = Modifier.clickable(onClick = onNavigation),
        )
    }
}

private val Theme.title: StringResource
    get() = when (this) {
        Theme.System -> Res.string.profile_theme_system
        Theme.Light -> Res.string.profile_theme_light
        Theme.Dark -> Res.string.profile_theme_dark
    }

@Composable
private fun NameRow(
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

@PreviewLightDark
@Composable
private fun ProfileMainScreenPreview() {
    PeshehodTheme {
        ProfileMainScreen(
            nameState = stringResource(Res.string.profile_sample_name),
            onSaveName = {},
            avatar = null,
            theme = Theme.System,
            onEditTheme = {},
            onNavigation = {},
            onEditAvatar = {},
            onExit = {},
            modifier = Modifier.size(411.dp, 891.dp),
        )
    }
}
