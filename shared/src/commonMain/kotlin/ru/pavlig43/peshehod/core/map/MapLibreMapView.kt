package ru.pavlig43.peshehod.core.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.UiComposable
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.style.BaseStyle

class MapLibreMapView(
    private val styleProvider: MapStyleProvider,
) : MapView {
    @Composable
    @UiComposable
    override fun Content(modifier: Modifier) {
        val state = rememberMapState(baseStyle = BaseStyle.Uri(styleProvider.debugStyleUri()))
        MaplibreMap(
            modifier = modifier,
            state = state,
        )
    }
}

class DebugMapStyleProvider : MapStyleProvider {
    override fun debugStyleUri(): String =
        "https://tiles.openfreemap.org/styles/liberty"
}
