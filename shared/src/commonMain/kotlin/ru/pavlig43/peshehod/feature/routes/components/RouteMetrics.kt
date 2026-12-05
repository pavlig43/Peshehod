package ru.pavlig43.peshehod.feature.routes.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_landscape
import peshehod.shared.generated.resources.ms_route
import peshehod.shared.generated.resources.ms_schedule
import ru.pavlig43.peshehod.core.designsystem.PeshehodDifficultyBadge
import ru.pavlig43.peshehod.core.designsystem.PeshehodMetric
import ru.pavlig43.peshehod.core.designsystem.routeDifficultyColors
import ru.pavlig43.peshehod.core.designsystem.spacing
import ru.pavlig43.peshehod.feature.routes.RouteCardUi
import ru.pavlig43.peshehod.feature.routes.RouteDifficulty

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RouteSummary(
    route: RouteCardUi,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
    ) {
        DifficultyBadge(route.difficulty)
        RouteMetrics(route, modifier = Modifier.align(Alignment.CenterVertically))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RouteMetrics(
    route: RouteCardUi,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.tiny),
    ) {
        PeshehodMetric(Res.drawable.ms_route, route.distance, showDivider = true)
        PeshehodMetric(Res.drawable.ms_landscape, route.ascent, showDivider = true)
        PeshehodMetric(Res.drawable.ms_schedule, route.duration)
    }
}

@Composable
internal fun DifficultyBadge(
    difficulty: RouteDifficulty,
    modifier: Modifier = Modifier,
) {
    val color = when (difficulty) {
        RouteDifficulty.Easy -> MaterialTheme.routeDifficultyColors.easy
        RouteDifficulty.Medium -> MaterialTheme.routeDifficultyColors.medium
        RouteDifficulty.Hard -> MaterialTheme.routeDifficultyColors.hard
    }
    PeshehodDifficultyBadge(label = difficulty.label, color = color, modifier = modifier)
}
