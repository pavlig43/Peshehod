package ru.pavlig43.peshehod.feature.profile.main.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.ms_contrast
import peshehod.theme.generated.resources.ms_download
import peshehod.theme.generated.resources.ms_favorite
import peshehod.theme.generated.resources.ms_history
import peshehod.theme.generated.resources.profile_downloaded_routes
import peshehod.theme.generated.resources.profile_favourites
import peshehod.theme.generated.resources.profile_history
import peshehod.theme.generated.resources.profile_my_routes
import peshehod.theme.generated.resources.profile_settings
import peshehod.theme.generated.resources.profile_theme
import peshehod.theme.generated.resources.profile_theme_dark
import peshehod.theme.generated.resources.profile_theme_light
import peshehod.theme.generated.resources.profile_theme_system
import ru.pavlig43.data.datastore.Theme
import ru.pavlig43.peshehod.components.PeshehodListItem
import ru.pavlig43.peshehod.feature.profile.main.component.Config

@Composable
private fun ProfileSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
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
internal fun MyRoutesSection(onNavigation: (Config) -> Unit, modifier: Modifier = Modifier) {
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
internal fun SettingsSection(theme: Theme, onNavigation: () -> Unit, modifier: Modifier = Modifier) {
    ProfileSection(title = stringResource(Res.string.profile_settings), modifier = modifier) {
        PeshehodListItem(
            icon = Res.drawable.ms_contrast,
            title = stringResource(Res.string.profile_theme),
            value = stringResource(theme.title),
            modifier = Modifier.clickable(onClick = onNavigation),
        )
    }
}

internal val Theme.title: StringResource
    get() = when (this) {
        Theme.System -> Res.string.profile_theme_system
        Theme.Light -> Res.string.profile_theme_light
        Theme.Dark -> Res.string.profile_theme_dark
    }
