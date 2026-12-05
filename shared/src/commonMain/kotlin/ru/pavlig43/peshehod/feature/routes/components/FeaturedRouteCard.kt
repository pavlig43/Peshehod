package ru.pavlig43.peshehod.feature.routes.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.painterResource
import ru.pavlig43.peshehod.core.designsystem.PeshehodPrimaryButton
import ru.pavlig43.peshehod.core.designsystem.dimensions
import ru.pavlig43.peshehod.core.designsystem.spacing
import ru.pavlig43.peshehod.feature.routes.RouteCardUi

@Composable
fun FeaturedRouteCard(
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
        Column {
            Image(
                painter = painterResource(route.photo),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(MaterialTheme.dimensions.featuredPhotoRatio),
            )
            Column(
                modifier = Modifier.padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                Text(route.title, style = MaterialTheme.typography.titleLarge)
                RouteSummary(route, modifier = Modifier.fillMaxWidth())
                Text(
                    route.description,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
                PeshehodPrimaryButton("Открыть маршрут", onClick, Modifier.fillMaxWidth())
            }
        }
    }
}
