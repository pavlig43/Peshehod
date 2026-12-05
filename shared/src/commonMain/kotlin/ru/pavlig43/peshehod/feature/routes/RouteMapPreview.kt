package ru.pavlig43.peshehod.feature.routes

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_location_on_filled
import peshehod.shared.generated.resources.route_map_preview_terrain
import peshehod.shared.generated.resources.route_waterfall
import ru.pavlig43.peshehod.core.designsystem.CatalogIcon
import ru.pavlig43.peshehod.core.designsystem.PeshehodTheme
import ru.pavlig43.peshehod.core.designsystem.dimensions
import ru.pavlig43.peshehod.core.designsystem.routeDifficultyColors

private const val MAP_WIDTH = 822f
private const val MAP_HEIGHT = 1782f

private val previewTrackPoint = RouteMapSelection.TrackPoint(altitude = "2 460 м")
private val previewPlace = RouteMapSelection.Place(
    title = "Водопад Девичьи косы",
    description = "Водопад на скальном уступе.\nК нему ведёт тропа из Терскола.",
    photo = Res.drawable.route_waterfall,
)

@Preview(name = "Карта маршрута · обзор", widthDp = 411, heightDp = 891, fontScale = 1.0f)
@Composable
private fun RouteMapOverviewPreview() = RouteMapPreview()

@Preview(name = "Карта маршрута · высота", widthDp = 411, heightDp = 891, fontScale = 1.0f)
@Composable
private fun RouteMapTrackPointPreview() = RouteMapPreview(initialSelection = previewTrackPoint)

@Preview(name = "Карта маршрута · водопад", widthDp = 411, heightDp = 891, fontScale = 1.0f)
@Composable
private fun RouteMapPlacePreview() = RouteMapPreview(initialSelection = previewPlace)

@Preview(name = "Карта маршрута · уход с трека", widthDp = 411, heightDp = 891, fontScale = 1.0f)
@Composable
private fun RouteMapOffTrackPreview() = RouteMapPreview(offRouteDistance = "70 м")

@Composable
private fun RouteMapPreview(
    initialSelection: RouteMapSelection = RouteMapSelection.Overview,
    offRouteDistance: String? = null,
) {
    var selection by remember { mutableStateOf(initialSelection) }
    val closeSelection = { selection = RouteMapSelection.Overview }
    PeshehodTheme(darkTheme = true) {
        RouteMapScreen(
            state = RouteMapUi(
                title = "К водопаду Девичьи косы",
                region = "Приэльбрусье · Терскол",
                availableOffline = true,
                selection = selection,
                offRouteDistance = offRouteDistance,
                mapCredit = "Условная карта",
                scaleLabel = "200 м",
            ),
            onBack = closeSelection,
            onCloseSelection = closeSelection,
            modifier = Modifier.fillMaxSize(),
        ) {
            RouteMapPreviewMap(
                selection = selection,
                isOffTrack = offRouteDistance != null,
                onTrackPointClick = { selection = previewTrackPoint },
                onPlaceClick = { selection = previewPlace },
                modifier = Modifier.matchParentSize(),
            )
        }
    }
}

@Composable
private fun RouteMapPreviewMap(
    selection: RouteMapSelection,
    isOffTrack: Boolean,
    onTrackPointClick: () -> Unit,
    onPlaceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val dimensions = MaterialTheme.dimensions
    BoxWithConstraints(modifier) {
        val mapWidth = maxWidth
        val mapHeight = maxHeight
        fun position(x: Float, y: Float) = Modifier.absoluteOffset(
            x = mapWidth * (x / MAP_WIDTH),
            y = mapHeight * (y / MAP_HEIGHT),
        )

        Image(
            painter = painterResource(Res.drawable.route_map_preview_terrain),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize(),
        )
        RouteMapPreviewTrack(
            showTrackPoint = !isOffTrack && selection !is RouteMapSelection.Place,
            isOffTrack = isOffTrack,
            modifier = Modifier.matchParentSize(),
        )
        Text("Терскол", position(58f, 1150f), color = colors.onSurface.copy(alpha = 0.78f), style = typography.bodyMedium)
        Text("Долина Терскола", position(258f, 286f), color = colors.onSurface.copy(alpha = 0.52f), style = typography.bodySmall)
        Text("р. Терскол", position(70f, 940f), color = colors.onSurface.copy(alpha = 0.57f), style = typography.bodySmall)
        Text("2 400", position(102f, 584f), color = colors.onSurface.copy(alpha = 0.44f), style = typography.bodySmall)
        Text("2 650", position(680f, 873f), color = colors.onSurface.copy(alpha = 0.44f), style = typography.bodySmall)
        Text("Старт", position(111f, 1036f), color = colors.onSurface, style = typography.labelMedium)

        if (!isOffTrack && selection == RouteMapSelection.Overview) {
            RouteMapAction("Высота", onTrackPointClick, position(495f, 674f))
        }
        if (!isOffTrack && selection !is RouteMapSelection.Place) {
            RouteMapAction("О водопаде", onPlaceClick, position(498f, 272f))
        } else {
            Text("Девичьи косы", position(501f, 315f), color = colors.onSurface, style = typography.bodyMedium)
        }
        IconButton(onClick = onPlaceClick, modifier = position(556f, 359f).size(dimensions.minTouchTarget)) {
            Box(
                modifier = Modifier
                    .size(dimensions.selectionWidth)
                    .background(colors.primary, CircleShape)
                    .border(dimensions.backButtonBorder, colors.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                CatalogIcon(
                    resource = Res.drawable.ms_location_on_filled,
                    modifier = Modifier.size(dimensions.icon),
                    contentDescription = previewPlace.title,
                    tint = colors.onPrimary,
                )
            }
        }
    }
}

@Composable
private fun RouteMapPreviewTrack(
    showTrackPoint: Boolean,
    isOffTrack: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val difficulty = MaterialTheme.routeDifficultyColors
    val sections = remember {
        listOf(
            "M199 1080 C233 1034 244 1008 273 982 S317 942 313 916 309 888 339 854 372 825 378 791",
            "M378 791 C386 754 415 742 447 722 S478 699 463 671 450 640 478 624 514 608 519 580",
            "M519 580 C527 550 507 536 534 508 S585 495 576 462 578 425 604 407",
        ).map { PathParser().parsePathString(it).toPath() }
    }
    val paths = remember {
        listOf(
+            "M174 1121 C251 1055 318 1100 356 1013 S413 941 465 962 520 972 573 899 609 840 647 823",
            "M333 815 C285 797 253 738 230 706 S194 642 153 631 111 548 80 535",
            "M541 568 C606 555 602 492 650 470 S730 410 753 341",
        ).map { PathParser().parsePathString(it).toPath() }
    }
    val sectionColors = listOf(difficulty.easy, difficulty.medium, difficulty.hard)
    val trailStroke = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 10f)))
    val distanceStroke = PathEffect.dashPathEffect(floatArrayOf(9f, 11f))
    val outlineStroke = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val trackStroke = Stroke(width = 12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val start = Offset(199f, 1080f)
    val trackPoint = Offset(447f, 722f)
    val gps = if (isOffTrack) Offset(445f, 914f) else Offset(339f, 872f)
    Canvas(modifier) {
        withTransform({ scale(size.width / MAP_WIDTH, size.height / MAP_HEIGHT, pivot = Offset.Zero) }) {
            paths.forEach { drawPath(it, Color(0xFF777A65), style = trailStroke) }
            sections.forEach { drawPath(it, Color(0xFF101611), style = outlineStroke) }
            sections.forEachIndexed { index, path -> drawPath(path, sectionColors[index], style = trackStroke) }
            drawCircle(colors.onSurface, 17f, start)
            drawCircle(colors.background, 11f, start)
            if (showTrackPoint) {
                drawCircle(colors.onSurface, 20f, trackPoint)
                drawCircle(colors.background, 16f, trackPoint)
                drawCircle(difficulty.medium, 10f, trackPoint)
            }
            if (isOffTrack) {
                drawLine(
                    color = colors.onSurface.copy(alpha = 0.72f),
                    start = Offset(319f, 895f),
                    end = gps,
                    strokeWidth = 4f,
                    pathEffect = distanceStroke,
                )
            }
            drawCircle(Color(0xFF7CBFE5).copy(alpha = 0.19f), 48f, gps)
            drawCircle(colors.onSurface, 16f, gps)
            drawCircle(Color(0xFF70C5F4), 11f, gps)
        }
    }
}
