package ru.pavlig43.peshehod.feature.routes.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_chat_bubble
import peshehod.shared.generated.resources.ms_location_on_filled
import peshehod.shared.generated.resources.ms_wb_sunny
import peshehod.shared.generated.resources.route_valley
import peshehod.shared.generated.resources.route_waterfall
import ru.pavlig43.peshehod.core.designsystem.PeshehodTheme
import ru.pavlig43.peshehod.core.designsystem.spacing
import ru.pavlig43.peshehod.feature.routes.RouteCardUi
import ru.pavlig43.peshehod.feature.routes.RouteDifficulty

private val waterfall = RouteCardUi(
    id = "sample-waterfall",
    title = "К водопаду Девичьи косы",
    description = "Живописный маршрут к одному из самых известных водопадов Приэльбрусья. Тропа проходит по горной долине с видами на пик Эльбруса.",
    difficulty = RouteDifficulty.Easy,
    distance = "5,2 км",
    ascent = "420 м",
    duration = "2–3 ч",
    photo = Res.drawable.route_waterfall,
    featured = true,
)

private val valley = RouteCardUi(
    id = "sample-valley",
    title = "По долине Терскола",
    description = "Прогулка по долине реки Терскол с панорамными видами на Главный Кавказский хребет.",
    difficulty = RouteDifficulty.Medium,
    distance = "8,1 км",
    ascent = "600 м",
    duration = "3–4 ч",
    photo = Res.drawable.route_valley,
)

@Composable
private fun RouteComponentPreview(content: @Composable () -> Unit) {
    PeshehodTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(MaterialTheme.spacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                content()
            }
        }
    }
}

@Preview(name = "Карточка маршрута · большая", widthDp = 411)
@Composable
private fun FeaturedCardPreview() = RouteComponentPreview {
    FeaturedRouteCard(waterfall, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Карточка маршрута · компактная", widthDp = 411)
@Composable
private fun CompactCardPreview() = RouteComponentPreview {
    CompactRouteCard(valley, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Карточка маршрута · большая · длинный текст", widthDp = 411)
@Composable
private fun LongFeaturedCardPreview() = RouteComponentPreview {
    FeaturedRouteCard(
        waterfall.copy(title = "Прогулка по долине Терскола к водопаду Девичьи косы и смотровой площадке"),
        {},
        Modifier.fillMaxWidth(),
    )
}

@Preview(name = "Карточка маршрута · компактная · длинный текст", widthDp = 411)
@Composable
private fun LongCompactCardPreview() = RouteComponentPreview {
    CompactRouteCard(
        valley.copy(title = "По долине Терскола к смотровой площадке у подножия Эльбруса"),
        {},
        Modifier.fillMaxWidth(),
    )
}

@Preview(name = "Показатели маршрута", widthDp = 411)
@Composable
private fun RouteMetricsPreview() = RouteComponentPreview {
    RouteMetrics(waterfall, Modifier.fillMaxWidth())
}

@Preview(name = "Действие маршрута · места", widthDp = 158)
@Composable
private fun PlacesActionPreview() = RouteComponentPreview {
    RouteAction("Места", "По пути", Res.drawable.ms_location_on_filled, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Действие маршрута · комментарии", widthDp = 158)
@Composable
private fun CommentsActionPreview() = RouteComponentPreview {
    RouteAction("Комментарии", "72 часа", Res.drawable.ms_chat_bubble, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Действие маршрута · погода", widthDp = 158)
@Composable
private fun WeatherActionPreview() = RouteComponentPreview {
    RouteAction("Погода", "Сообщить", Res.drawable.ms_wb_sunny, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Действие маршрута · длинная подпись", widthDp = 158)
@Composable
private fun LongActionPreview() = RouteComponentPreview {
    RouteAction("Достопримечательности", "На пути к водопаду", Res.drawable.ms_location_on_filled, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Схема маршрута", widthDp = 411)
@Composable
private fun RouteSchemePreview() = RouteComponentPreview {
    val gold = MaterialTheme.colorScheme.primary
    RouteScheme("Схема маршрута", Modifier.fillMaxWidth()) {
        // The example route belongs to this preview; callers supply their own content.
        Canvas(Modifier.fillMaxSize()) {
            val start = Offset(size.width * 0.08f, size.height * 0.80f)
            val finish = Offset(size.width * 0.92f, size.height * 0.18f)
            val path = Path().apply {
                moveTo(start.x, start.y)
                cubicTo(size.width * 0.35f, size.height * 0.90f, size.width * 0.28f, size.height * 0.08f, size.width * 0.52f, size.height * 0.45f)
                cubicTo(size.width * 0.72f, size.height * 0.72f, size.width * 0.75f, size.height * 0.12f, finish.x, finish.y)
            }
            drawPath(path, gold, style = Stroke(width = 3f * density, cap = StrokeCap.Round))
            drawCircle(gold, radius = 6f * density, center = start)
            drawCircle(gold, radius = 6f * density, center = finish)
        }
    }
}
