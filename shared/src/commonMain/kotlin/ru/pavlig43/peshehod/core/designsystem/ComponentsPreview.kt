package ru.pavlig43.peshehod.core.designsystem

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import org.jetbrains.compose.resources.painterResource
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.ms_chat_bubble
import peshehod.shared.generated.resources.ms_chevron_right
import peshehod.shared.generated.resources.ms_download
import peshehod.shared.generated.resources.ms_expand_more
import peshehod.shared.generated.resources.ms_landscape
import peshehod.shared.generated.resources.ms_location_on_filled
import peshehod.shared.generated.resources.ms_map
import peshehod.shared.generated.resources.ms_map_filled
import peshehod.shared.generated.resources.ms_person
import peshehod.shared.generated.resources.ms_route
import peshehod.shared.generated.resources.ms_schedule
import peshehod.shared.generated.resources.ms_search
import peshehod.shared.generated.resources.ms_sort
import peshehod.shared.generated.resources.ms_wb_sunny
import peshehod.shared.generated.resources.route_waterfall

@Composable
private fun ComponentPreview(content: @Composable () -> Unit) {
    PeshehodTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(MaterialTheme.spacing.large),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                content()
            }
        }
    }
}

@Preview(name = "Кнопка", widthDp = 371)
@Composable
private fun PrimaryButtonPreview() = ComponentPreview {
    PeshehodPrimaryButton("Открыть маршрут", {}, Modifier.fillMaxWidth())
}

@Preview(name = "Кнопка · длинная подпись", widthDp = 371)
@Composable
private fun PrimaryButtonLongPreview() = ComponentPreview {
    PeshehodPrimaryButton("Скачать маршрут для прогулки без сети", {}, Modifier.fillMaxWidth())
}

@Preview(name = "Поле поиска · пустое", widthDp = 371)
@Composable
private fun EmptySearchPreview() = ComponentPreview {
    PeshehodSearchField("", {}, Modifier.fillMaxWidth())
}

@Preview(name = "Поле поиска · заполненное", widthDp = 371)
@Composable
private fun FilledSearchPreview() = ComponentPreview {
    PeshehodSearchField("Водопад Девичьи косы", {}, Modifier.fillMaxWidth())
}

@Preview(name = "Поле поиска · длинный текст", widthDp = 371)
@Composable
private fun LongSearchPreview() = ComponentPreview {
    PeshehodSearchField("Прогулка по долине Терскола к водопаду Девичьи косы", {}, Modifier.fillMaxWidth())
}

@Preview(name = "Выбор и фильтры · регион", widthDp = 371)
@Composable
private fun RegionPreview() = ComponentPreview { PeshehodRegionSelector("Терскол", {}) }

@Preview(name = "Выбор и фильтры · длинный регион", widthDp = 371)
@Composable
private fun LongRegionPreview() = ComponentPreview {
    PeshehodRegionSelector("Кабардино-Балкарская Республика", {}, Modifier.fillMaxWidth())
}

@Preview(name = "Выбор и фильтры · фильтр", widthDp = 371)
@Composable
private fun FilterPreview() = ComponentPreview { PeshehodFilterChip("Сложность", {}) }

@Preview(name = "Выбор и фильтры · со значком", widthDp = 371)
@Composable
private fun IconFilterPreview() = ComponentPreview {
    PeshehodFilterChip("Рядом", {}, leadingIcon = Res.drawable.ms_sort)
}

@Preview(name = "Выбор и фильтры · длинная подпись", widthDp = 371)
@Composable
private fun LongFilterPreview() = ComponentPreview {
    PeshehodFilterChip("Маршруты с небольшим набором высоты", {}, Modifier.fillMaxWidth())
}

@Preview(name = "Метка сложности · лёгкий")
@Composable
private fun EasyBadgePreview() = ComponentPreview {
    PeshehodDifficultyBadge("Лёгкий", MaterialTheme.routeDifficultyColors.easy)
}

@Preview(name = "Метка сложности · средний")
@Composable
private fun MediumBadgePreview() = ComponentPreview {
    PeshehodDifficultyBadge("Средний", MaterialTheme.routeDifficultyColors.medium)
}

@Preview(name = "Метка сложности · сложный")
@Composable
private fun HardBadgePreview() = ComponentPreview {
    PeshehodDifficultyBadge("Сложный", MaterialTheme.routeDifficultyColors.hard)
}

@Preview(name = "Показатель · расстояние")
@Composable
private fun DistancePreview() = ComponentPreview { PeshehodMetric(Res.drawable.ms_route, "5,2 км") }

@Preview(name = "Показатель · набор высоты")
@Composable
private fun AscentPreview() = ComponentPreview { PeshehodMetric(Res.drawable.ms_landscape, "420 м") }

@Preview(name = "Показатель · время")
@Composable
private fun DurationPreview() = ComponentPreview { PeshehodMetric(Res.drawable.ms_schedule, "2–3 ч") }

@Preview(name = "Нижнее меню", widthDp = 411)
@Composable
private fun BottomBarPreview() = ComponentPreview {
    PeshehodBottomBar(MainSection.Routes, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Нижнее меню · пункт обычный", widthDp = 112)
@Composable
private fun BottomBarItemPreview() = ComponentPreview {
    PeshehodBottomBarItem("Карта", Res.drawable.ms_map, false, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Нижнее меню · пункт выбранный", widthDp = 112)
@Composable
private fun SelectedBottomBarItemPreview() = ComponentPreview {
    PeshehodBottomBarItem("Маршруты", Res.drawable.ms_map_filled, true, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Нижнее меню · длинная подпись", widthDp = 112)
@Composable
private fun LongBottomBarItemPreview() = ComponentPreview {
    PeshehodBottomBarItem("Скачанные маршруты", Res.drawable.ms_download, false, {}, Modifier.fillMaxWidth())
}

@Preview(name = "Кнопка назад", widthDp = 240, heightDp = 180)
@Composable
private fun BackButtonPreview() = ComponentPreview {
    Box {
        Image(
            painterResource(Res.drawable.route_waterfall),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(MaterialTheme.dimensions.routeSchemeHeight),
        )
        PeshehodBackButton({}, Modifier.padding(MaterialTheme.spacing.small))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(name = "Значки", widthDp = 371)
@Composable
private fun IconsPreview() = ComponentPreview {
    val icons = listOf(
        "Поиск" to Res.drawable.ms_search,
        "Стрелка вниз" to Res.drawable.ms_expand_more,
        "Путь" to Res.drawable.ms_route,
        "Высота" to Res.drawable.ms_landscape,
        "Время" to Res.drawable.ms_schedule,
        "Сортировка" to Res.drawable.ms_sort,
        "Место" to Res.drawable.ms_location_on_filled,
        "Маршруты" to Res.drawable.ms_map_filled,
        "Карта" to Res.drawable.ms_map,
        "Загрузки" to Res.drawable.ms_download,
        "Профиль" to Res.drawable.ms_person,
        "Дальше" to Res.drawable.ms_chevron_right,
        "Комментарии" to Res.drawable.ms_chat_bubble,
        "Погода" to Res.drawable.ms_wb_sunny,
    )
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
    ) {
        icons.forEach { (label, icon) ->
            Column {
                CatalogIcon(icon, Modifier.size(MaterialTheme.dimensions.icon))
                Text(label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
