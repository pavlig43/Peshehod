package ru.pavlig43.peshehod.feature.profile.main.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.arkivanov.decompose.extensions.compose.subscribeAsState
import io.github.vinceglb.filekit.PlatformFile
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_sign_out
import peshehod.theme.generated.resources.navigation_profile
import peshehod.theme.generated.resources.profile_sample_name
import ru.pavlig43.data.datastore.Theme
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
            MbsChild.Avatar -> AvatarMbs(
                photo = avatar,
                onUpsertAvatar = component::upsertAvatar,
                onDeleteAvatar = component::deleteAvatar,
                onDismissRequest = component::onDismissMbs,
            )
            MbsChild.Setting -> ThemeBottomSheet(
                theme = theme,
                onSelectTheme = component::onSelectTheme,
                onDismissRequest = component::onDismissMbs,
            )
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
            ProfileAvatar(
                avatar = avatar,
                nameState = nameState,
                onEditAvatar = onEditAvatar,
            )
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
