package ru.pavlig43.peshehod.feature.routes.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ru.pavlig43.peshehod.feature.routes.RouteCardUi

@Composable
fun RouteCard(
    route: RouteCardUi,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (route.featured) {
        FeaturedRouteCard(route = route, onClick = onClick, modifier = modifier)
    } else {
        CompactRouteCard(route = route, onClick = onClick, modifier = modifier)
    }
}
