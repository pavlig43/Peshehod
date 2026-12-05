package ru.pavlig43.peshehod.feature.routes

import org.jetbrains.compose.resources.DrawableResource

enum class RouteDifficulty(val label: String) {
    Easy("Лёгкий"),
    Medium("Средний"),
    Hard("Сложный"),
}

data class RouteCardUi(
    val id: String,
    val title: String,
    val description: String,
    val difficulty: RouteDifficulty,
    val distance: String,
    val ascent: String,
    val duration: String,
    val photo: DrawableResource,
    val featured: Boolean = false,
)

enum class RouteFilter(val label: String) {
    Difficulty("Сложность"),
    Length("Длина"),
    Ascent("Набор высоты"),
    Nearby("Рядом"),
}

