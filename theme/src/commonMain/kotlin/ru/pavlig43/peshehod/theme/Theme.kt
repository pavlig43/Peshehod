package ru.pavlig43.peshehod.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFD700),
    onPrimary = Color(0xFF0A0A0A),
    primaryContainer = Color(0xFFFFD700).copy(alpha = 0.16f),
    onPrimaryContainer = Color(0xFFFFD700),
    inversePrimary = Color(0xFF705D00),

    secondary = Color(0xFFFFB300),
    onSecondary = Color(0xFF0A0A0A),
    secondaryContainer = Color(0xFFFFB300).copy(alpha = 0.16f),
    onSecondaryContainer = Color(0xFFFFB300),

    tertiary = Color(0xFF43A047),
    onTertiary = Color(0xFF0A0A0A),
    tertiaryContainer = Color(0xFF43A047).copy(alpha = 0.16f),
    onTertiaryContainer = Color(0xFF43A047),

    background = Color(0xFF0A0A0A),
    onBackground = Color(0xFFE4E2E6),
    surface = Color(0xFF1F1F1F),
    onSurface = Color(0xFFE4E2E6),
    surfaceVariant = Color(0xFF1F1F1F),
    onSurfaceVariant = Color(0xFFA9A8AE),
    surfaceTint = Color(0xFFFFD700),
    inverseSurface = Color(0xFFE4E2E6),
    inverseOnSurface = Color(0xFF0A0A0A),

    surfaceDim = Color(0xFF0A0A0A),
    surfaceBright = Color(0xFF1F1F1F),
    surfaceContainerLowest = Color(0xFF0A0A0A),
    surfaceContainerLow = Color(0xFF141414),
    surfaceContainer = Color(0xFF1F1F1F),
    surfaceContainerHigh = Color(0xFF1F1F1F),
    surfaceContainerHighest = Color(0xFF292929),

    error = Color(0xFFE53935),
    onError = Color(0xFF0A0A0A),
    errorContainer = Color(0xFFE53935).copy(alpha = 0.16f),
    onErrorContainer = Color(0xFFE53935),

    outline = Color(0xFF77767B),
    outlineVariant = Color(0xFF343438),
    scrim = Color(0xFF0A0A0A),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF236044),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF4E6A3),
    onPrimaryContainer = Color(0xFF332700),
    inversePrimary = Color(0xFFFFD700),

    secondary = Color(0xFF765A00),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF3E3B8),
    onSecondaryContainer = Color(0xFF2C2100),

    tertiary = Color(0xFF23642C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFDCEEDB),
    onTertiaryContainer = Color(0xFF183F1D),

    background = Color(0xFFFFF9EE),
    onBackground = Color(0xFF211B00),
    surface = Color(0xFFFFF9EE),
    onSurface = Color(0xFF211B00),
    surfaceVariant = Color(0xFFEEE4D4),
    onSurfaceVariant = Color(0xFF615746),
    surfaceTint = Color(0xFF705D00),
    inverseSurface = Color(0xFF332C21),
    inverseOnSurface = Color(0xFFFFF9EE),

    surfaceDim = Color(0xFFE4D9C8),
    surfaceBright = Color(0xFFFFFDF7),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF3EBDD),
    surfaceContainer = Color(0xFFEFE5D6),
    surfaceContainerHigh = Color(0xFFEAE0D0),
    surfaceContainerHighest = Color(0xFFE5DAC9),

    error = Color(0xFFA12022),
    onError = Color.White,
    errorContainer = Color(0xFFFCE3DF),
    onErrorContainer = Color(0xFF671215),

    outline = Color(0xFF837764),
    outlineVariant = Color(0xFFD9CDBA),
    scrim = Color.Black,
)

@Composable
fun PeshehodTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {

    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = PeshehodShapes,
        typography = PeshehodTypography,
        content = content,
    )

}
