package ru.pavlig43.peshehod.feature.profile.main.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.auth_sign_out
import peshehod.theme.generated.resources.ms_contrast
import peshehod.theme.generated.resources.ms_download
import peshehod.theme.generated.resources.ms_edit
import peshehod.theme.generated.resources.ms_favorite
import peshehod.theme.generated.resources.ms_history
import peshehod.theme.generated.resources.navigation_profile
import peshehod.theme.generated.resources.profile_downloaded_routes
import peshehod.theme.generated.resources.profile_edit_name
import peshehod.theme.generated.resources.profile_favourites
import peshehod.theme.generated.resources.profile_history
import peshehod.theme.generated.resources.profile_my_routes
import peshehod.theme.generated.resources.profile_sample_name
import peshehod.theme.generated.resources.profile_settings
import peshehod.theme.generated.resources.profile_theme
import peshehod.theme.generated.resources.profile_theme_system
import ru.pavlig43.peshehod.components.PeshehodListItem
import ru.pavlig43.peshehod.feature.avatar.component.AvatarComponent
import ru.pavlig43.peshehod.feature.avatar.ui.AvatarLayout
import ru.pavlig43.peshehod.feature.avatar.ui.previewAvatar
import ru.pavlig43.peshehod.feature.profile.main.component.Config
import ru.pavlig43.peshehod.theme.PeshehodTheme

@Composable
fun ProfileMainScreen(
    name: String,
    avatar: AvatarComponent,
    onNavigation: (Config) -> Unit,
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
            AvatarLayout(size = 104.dp, component = avatar)
            Row(
                modifier = Modifier.padding(start = 48.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Icon(
                    painter = painterResource(Res.drawable.ms_edit),
                    contentDescription = stringResource(Res.string.profile_edit_name),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(12.dp).size(24.dp),
                )
            }
            ProfileSection(title = stringResource(Res.string.profile_my_routes)) {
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
            ProfileSection(title = stringResource(Res.string.profile_settings)) {
                PeshehodListItem(
                    icon = Res.drawable.ms_contrast,
                    title = stringResource(Res.string.profile_theme),
                    value = stringResource(Res.string.profile_theme_system),
                )
            }
            Text(
                text = stringResource(Res.string.auth_sign_out),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 48.dp, bottom = 16.dp),
            )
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

@PreviewLightDark
@Composable
private fun ProfileMainScreenPreview() {
    PeshehodTheme {
        ProfileMainScreen(
            name = stringResource(Res.string.profile_sample_name),
            avatar = previewAvatar,
            onNavigation = {},
            modifier = Modifier.size(411.dp, 891.dp),
        )
    }
}
