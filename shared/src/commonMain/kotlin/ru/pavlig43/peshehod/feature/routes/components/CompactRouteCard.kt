package ru.pavlig43.peshehod.feature.routes.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_chevron_right
import ru.pavlig43.peshehod.core.designsystem.CatalogIcon
import ru.pavlig43.peshehod.core.designsystem.dimensions
import ru.pavlig43.peshehod.core.designsystem.spacing
import ru.pavlig43.peshehod.feature.routes.RouteCardUi

@Composable
fun CompactRouteCard(
    route: RouteCardUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
    ) {
        val photoWeight = MaterialTheme.dimensions.compactPhotoWeight
        Row(
            modifier = Modifier.padding(MaterialTheme.spacing.small),
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
        ) {
            Image(
                painter = painterResource(route.photo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .weight(photoWeight)
                    .aspectRatio(MaterialTheme.dimensions.compactPhotoRatio)
                    .clip(MaterialTheme.shapes.extraSmall),
            )
            Column(
                modifier = Modifier
                    .weight(1f - photoWeight)
                    .padding(vertical = MaterialTheme.spacing.tiny),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(route.title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                    CatalogIcon(Res.drawable.ms_chevron_right, Modifier.size(MaterialTheme.dimensions.icon))
                }
                DifficultyBadge(route.difficulty)
                RouteMetrics(route, Modifier.fillMaxWidth())
                Text(
                    route.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
