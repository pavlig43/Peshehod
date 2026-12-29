package ru.pavlig43.peshehod.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import peshehod.theme.generated.resources.Res
import peshehod.theme.generated.resources.ms_chevron_right
import peshehod.theme.generated.resources.ms_contrast
import peshehod.theme.generated.resources.profile_theme
import peshehod.theme.generated.resources.profile_theme_system
import ru.pavlig43.peshehod.theme.PeshehodTheme

@Composable
fun PeshehodListItem(
    icon: DrawableResource,
    title: String,
    modifier: Modifier = Modifier,
    value: String? = null,
    divider: Boolean = false,
    showChevron: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val colors = MaterialTheme.colorScheme
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = contentColor,
            )
            Text(
                text = title,
                color = contentColor,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
            )
            if (value != null) {
                Text(
                    text = value,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }
            if (showChevron) {
                Icon(
                    painter = painterResource(Res.drawable.ms_chevron_right),
                    contentDescription = null,
                    tint = colors.onSurface.copy(alpha = 0.48f),
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        if (divider) {
            HorizontalDivider(
                modifier = Modifier.padding(start = 52.dp, end = 16.dp),
                thickness = 0.5.dp,
                color = colors.onSurface.copy(alpha = 0.16f),
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun PeshehodListItemPreview() {
    PeshehodTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainer, shape = MaterialTheme.shapes.medium) {
            PeshehodListItem(
                icon = Res.drawable.ms_contrast,
                title = stringResource(Res.string.profile_theme),
                value = stringResource(Res.string.profile_theme_system),
            )
        }
    }
}
