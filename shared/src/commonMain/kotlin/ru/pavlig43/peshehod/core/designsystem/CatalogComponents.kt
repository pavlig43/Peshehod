package ru.pavlig43.peshehod.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_chevron_right
import peshehod.shared.generated.resources.ms_download
import peshehod.shared.generated.resources.ms_expand_more
import peshehod.shared.generated.resources.ms_location_on_filled
import peshehod.shared.generated.resources.ms_map
import peshehod.shared.generated.resources.ms_map_filled
import peshehod.shared.generated.resources.ms_person
import peshehod.shared.generated.resources.ms_search

@Composable
fun CatalogIcon(
    resource: DrawableResource,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.onSurface,
) {
    Icon(
        painter = painterResource(resource),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

@Composable
fun PeshehodPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = MaterialTheme.dimensions.buttonHeight),
        shape = MaterialTheme.shapes.small,
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f, fill = false))
        CatalogIcon(
            resource = Res.drawable.ms_chevron_right,
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .padding(start = MaterialTheme.spacing.tiny)
                .size(MaterialTheme.dimensions.icon),
        )
    }
}

@Composable
fun PeshehodRegionSelector(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = MaterialTheme.colorScheme.background,
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.heightIn(min = MaterialTheme.dimensions.minTouchTarget),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
        ) {
            CatalogIcon(
                resource = Res.drawable.ms_location_on_filled,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(MaterialTheme.dimensions.icon),
            )
            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f, fill = false))
            CatalogIcon(Res.drawable.ms_expand_more, Modifier.size(MaterialTheme.dimensions.icon))
        }
    }
}

@Composable
fun PeshehodSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Найти маршрут",
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.heightIn(min = MaterialTheme.dimensions.searchHeight),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacing.large),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
                ) {
                    CatalogIcon(Res.drawable.ms_search, Modifier.size(MaterialTheme.dimensions.icon))
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                        innerTextField()
                    }
                }
            },
        )
    }
}

@Composable
fun PeshehodFilterChip(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: DrawableResource? = null,
) {
    Surface(
        modifier = modifier,
        onClick = onClick,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier
                .heightIn(min = MaterialTheme.dimensions.minTouchTarget)
                .padding(horizontal = MaterialTheme.spacing.medium),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
        ) {
            if (leadingIcon != null) {
                CatalogIcon(leadingIcon, Modifier.size(MaterialTheme.dimensions.icon))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f, fill = false))
            CatalogIcon(Res.drawable.ms_expand_more, Modifier.size(MaterialTheme.dimensions.icon))
        }
    }
}

enum class MainSection(val title: String) {
    Routes("Маршруты"),
    Map("Карта"),
    Downloads("Загрузки"),
    Profile("Профиль"),
}

@Composable
fun PeshehodBottomBar(
    selected: MainSection,
    onSelect: (MainSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                modifier = Modifier.selectableGroup(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MainSection.entries.forEach { section ->
                    val isSelected = selected == section
                    val icon = when (section) {
                        MainSection.Routes -> Res.drawable.ms_map_filled
                        MainSection.Map -> Res.drawable.ms_map
                        MainSection.Downloads -> Res.drawable.ms_download
                        MainSection.Profile -> Res.drawable.ms_person
                    }
                    PeshehodBottomBarItem(
                        label = section.title,
                        icon = icon,
                        selected = isSelected,
                        onClick = { onSelect(section) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
