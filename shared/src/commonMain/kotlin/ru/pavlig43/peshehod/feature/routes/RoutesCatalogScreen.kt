package ru.pavlig43.peshehod.feature.routes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_sort
import ru.pavlig43.peshehod.core.designsystem.MainSection
import ru.pavlig43.peshehod.core.designsystem.PeshehodBottomBar
import ru.pavlig43.peshehod.core.designsystem.PeshehodFilterChip
import ru.pavlig43.peshehod.core.designsystem.PeshehodRegionSelector
import ru.pavlig43.peshehod.core.designsystem.PeshehodSearchField
import ru.pavlig43.peshehod.core.designsystem.spacing
import ru.pavlig43.peshehod.feature.routes.components.RouteCard

@Composable
fun RoutesCatalogScreen(
    routes: List<RouteCardUi>,
    regionLabel: String,
    onRegionClick: () -> Unit,
    onFilterClick: (RouteFilter) -> Unit,
    onRouteClick: (String) -> Unit,
    onSectionSelect: (MainSection) -> Unit,
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    areaLabel: String = "ПЕШЕХОД",
) {
    val visibleRoutes = routes.filter { route -> route.title.contains(query, ignoreCase = true) }
    val spacing = MaterialTheme.spacing
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            PeshehodBottomBar(
                selected = MainSection.Routes,
                onSelect = onSectionSelect,
                modifier = Modifier.fillMaxWidth(),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = spacing.screenHorizontal,
                end = spacing.screenHorizontal,
                top = spacing.screenTop,
                bottom = spacing.section,
            ),
            verticalArrangement = Arrangement.spacedBy(spacing.medium),
        ) {
            item {
                CatalogHeader(
                    areaLabel = areaLabel,
                    regionLabel = regionLabel,
                    onRegionClick = onRegionClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                PeshehodSearchField(
                    value = query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                    items(RouteFilter.entries, key = { it.name }) { filter ->
                        PeshehodFilterChip(
                            label = filter.label,
                            onClick = { onFilterClick(filter) },
                            leadingIcon = if (filter == RouteFilter.Nearby) Res.drawable.ms_sort else null,
                        )
                    }
                }
            }
            if (visibleRoutes.isEmpty()) {
                item {
                    Text(
                        text = "Маршруты не найдены",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(top = spacing.section),
                    )
                }
            } else {
                items(visibleRoutes, key = { it.id }) { route ->
                    RouteCard(
                        route = route,
                        onClick = { onRouteClick(route.id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatalogHeader(
    areaLabel: String,
    regionLabel: String,
    onRegionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = areaLabel,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
        ) {
            Text(
                text = "Маршруты",
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
            PeshehodRegionSelector(
                label = regionLabel,
                onClick = onRegionClick,
                modifier = Modifier.align(Alignment.CenterVertically),
            )
        }
    }
}
