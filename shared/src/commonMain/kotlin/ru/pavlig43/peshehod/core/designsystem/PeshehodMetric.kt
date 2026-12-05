package ru.pavlig43.peshehod.core.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun PeshehodMetric(
    icon: DrawableResource,
    value: String,
    modifier: Modifier = Modifier,
    showDivider: Boolean = false,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
    ) {
        CatalogIcon(icon, Modifier.size(MaterialTheme.dimensions.iconSmall))
        Text(value, style = MaterialTheme.typography.bodyMedium)
        if (showDivider) {
            VerticalDivider(
                modifier = Modifier
                    .padding(start = MaterialTheme.spacing.tiny)
                    .height(MaterialTheme.dimensions.iconSmall),
                color = MaterialTheme.colorScheme.outline,
            )
        }
    }
}
