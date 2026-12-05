package ru.pavlig43.peshehod.feature.routes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.route_valley
import peshehod.shared.generated.resources.route_waterfall
import ru.pavlig43.peshehod.core.designsystem.PeshehodTheme

@Preview(name = "Каталог · телефон", device = Devices.PHONE, fontScale = 1.0f, showBackground = true)
@Composable
private fun RoutesCatalogPreview() {
    var query by remember { mutableStateOf("") }
    PeshehodTheme(darkTheme = true) {
        RoutesCatalogScreen(
            routes = listOf(
                RouteCardUi(
                    id = "sample-waterfall",
                    title = "К водопаду Девичьи косы",
                    description = "Живописный маршрут к одному из самых известных водопадов Приэльбрусья. Тропа проходит по горной долине с видами на пик Эльбруса.",
                    difficulty = RouteDifficulty.Easy,
                    distance = "5,2 км",
                    ascent = "420 м",
                    duration = "2–3 ч",
                    photo = Res.drawable.route_waterfall,
                    featured = true,
                ),
                RouteCardUi(
                    id = "sample-valley",
                    title = "По долине Терскола",
                    description = "Прогулка по долине реки Терскол с панорамными видами на Главный Кавказский хребет.",
                    difficulty = RouteDifficulty.Medium,
                    distance = "8,1 км",
                    ascent = "600 м",
                    duration = "3–4 ч",
                    photo = Res.drawable.route_valley,
                ),
            ),
            areaLabel = "ПРИЭЛЬБРУСЬЕ",
            regionLabel = "Терскол",
            query = query,
            onQueryChange = { query = it },
            onRegionClick = {},
            onFilterClick = {},
            onRouteClick = {},
            onSectionSelect = {},
        )
    }
}
