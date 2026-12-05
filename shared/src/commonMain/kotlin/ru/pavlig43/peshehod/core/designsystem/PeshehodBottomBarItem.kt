package ru.pavlig43.peshehod.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun PeshehodBottomBarItem(
    label: String,
    icon: DrawableResource,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = modifier
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .heightIn(min = MaterialTheme.dimensions.bottomBarHeight)
            .padding(vertical = MaterialTheme.spacing.small),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
    ) {
        CatalogIcon(icon, Modifier.size(MaterialTheme.dimensions.icon), tint = tint)
        Text(label, color = tint, style = MaterialTheme.typography.labelMedium)
        Box(
            modifier = Modifier
                .size(MaterialTheme.dimensions.selectionWidth, MaterialTheme.dimensions.selectionHeight)
                .background(
                    color = if (selected) tint else MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.extraSmall,
                ),
        )
    }
}
