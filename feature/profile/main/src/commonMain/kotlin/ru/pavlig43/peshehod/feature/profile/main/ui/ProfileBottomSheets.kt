package ru.pavlig43.peshehod.feature.profile.main.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.profile_theme
import ru.pavlig43.data.datastore.Theme
import ru.pavlig43.peshehod.components.PeshehodChoiceItem
import ru.pavlig43.peshehod.components.PeshehodModalBottomSheet

@Composable
internal fun ThemeBottomSheet(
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
