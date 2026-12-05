package ru.pavlig43.peshehod.feature.routes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_download
import peshehod.shared.generated.resources.ms_landscape
import ru.pavlig43.peshehod.core.designsystem.CatalogIcon
import ru.pavlig43.peshehod.core.designsystem.PeshehodBackButton
import ru.pavlig43.peshehod.core.designsystem.dimensions
import ru.pavlig43.peshehod.core.designsystem.spacing

@Immutable
data class RouteMapUi(
    val title: String,
    val region: String,
    val availableOffline: Boolean,
    val selection: RouteMapSelection = RouteMapSelection.Overview,
    val offRouteDistance: String? = null,
    val mapCredit: String? = null,
    val scaleLabel: String? = null,
)

@Immutable
sealed interface RouteMapSelection {
    data object Overview : RouteMapSelection

    data class TrackPoint(val altitude: String) : RouteMapSelection

    data class Place(
        val title: String,
        val description: String,
        val photo: DrawableResource? = null,
    ) : RouteMapSelection
}

@Composable
fun RouteMapScreen(
    state: RouteMapUi,
    onBack: () -> Unit,
    onCloseSelection: () -> Unit,
    modifier: Modifier = Modifier,
    mapContent: @Composable BoxScope.() -> Unit,
) {
    val spacing = MaterialTheme.spacing
    Box(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        Box(modifier = Modifier.matchParentSize(), content = mapContent)
        Box(modifier = Modifier.matchParentSize().safeDrawingPadding()) {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(start = spacing.large, end = spacing.screenHorizontal, top = spacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.small)) {
                    PeshehodBackButton(onClick = onBack)
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                    ) {
                        Text(
                            text = "Карта маршрута",
                            modifier = Modifier
                                .semantics { heading() }
                                .padding(horizontal = spacing.large, vertical = spacing.small),
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                }
                state.offRouteDistance?.let { distance ->
                    RouteMapWarning(distance, Modifier.padding(start = spacing.tiny).fillMaxWidth())
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = spacing.screenHorizontal)
                    .padding(bottom = spacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(spacing.large),
            ) {
                if (state.mapCredit != null || state.scaleLabel != null) {
                    MapCaption(state.mapCredit, state.scaleLabel, Modifier.fillMaxWidth())
                }
                RouteMapPanel(state, onCloseSelection, Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
internal fun RouteMapAction(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = MaterialTheme.dimensions.minTouchTarget)
                .padding(horizontal = MaterialTheme.spacing.medium),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun RouteMapWarning(distance: String, modifier: Modifier = Modifier) {
    val spacing = MaterialTheme.spacing
    Surface(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .padding(spacing.large)
                .background(MaterialTheme.colorScheme.secondary, MaterialTheme.shapes.extraSmall)
                .padding(start = spacing.micro)
                .background(MaterialTheme.colorScheme.surface)
                .padding(start = spacing.medium),
            verticalArrangement = Arrangement.spacedBy(spacing.tiny),
        ) {
            Text("Вы сошли с трека", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)
            Text("До линии маршрута $distance", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MapCaption(credit: String?, scaleLabel: String?, modifier: Modifier = Modifier) {
    val captionColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.74f)
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) {
            if (credit != null) Text(credit, style = MaterialTheme.typography.bodySmall, color = captionColor)
        }
        if (scaleLabel != null) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.micro),
            ) {
                Text(scaleLabel, style = MaterialTheme.typography.bodySmall, color = captionColor)
                HorizontalDivider(Modifier.width(53.dp), color = captionColor)
            }
        }
    }
}

@Composable
private fun RouteMapPanel(
    state: RouteMapUi,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = MaterialTheme.spacing
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
    ) {
        Column(
            modifier = Modifier.padding(spacing.large),
            verticalArrangement = Arrangement.spacedBy(spacing.small),
        ) {
            when (val selection = state.selection) {
                RouteMapSelection.Overview -> {
                    Text(state.title, style = MaterialTheme.typography.titleLarge)
                    Text(state.region, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (state.availableOffline) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier.padding(vertical = spacing.tiny),
                            horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CatalogIcon(Res.drawable.ms_download, Modifier.size(MaterialTheme.dimensions.icon))
                            Text("Доступен без сети", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                is RouteMapSelection.TrackPoint -> {
                    Text("Точка на треке", style = MaterialTheme.typography.titleLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.medium),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CatalogIcon(Res.drawable.ms_landscape, Modifier.size(MaterialTheme.dimensions.icon))
                        Text(selection.altitude, style = MaterialTheme.typography.titleLarge)
                    }
                    Text(
                        text = "Над уровнем моря",
                        modifier = Modifier.padding(start = MaterialTheme.dimensions.icon + spacing.medium),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                is RouteMapSelection.Place -> {
                    selection.photo?.let { photo ->
                        Image(
                            painter = painterResource(photo),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(84.dp)
                                .clip(MaterialTheme.shapes.small),
                        )
                    }
                    Text(selection.title, style = MaterialTheme.typography.titleLarge)
                    Text(selection.description, style = MaterialTheme.typography.bodyLarge)
                }
            }
            if (state.selection != RouteMapSelection.Overview) {
                TextButton(onClick = onClose, modifier = Modifier.align(Alignment.End)) {
                    Text("Закрыть", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}
