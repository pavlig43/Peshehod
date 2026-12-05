package ru.pavlig43.peshehod.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import peshehod.shared.generated.resources.Res
import peshehod.shared.generated.resources.inter_bold
import peshehod.shared.generated.resources.inter_medium
import peshehod.shared.generated.resources.inter_regular
import peshehod.shared.generated.resources.inter_semibold

@Immutable
data class PeshehodSpacing(
    val micro: Dp = 2.dp,
    val tiny: Dp = 4.dp,
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val screenHorizontal: Dp = 20.dp,
    val section: Dp = 24.dp,
    val screenTop: Dp = 28.dp,
    val routeActionVertical: Dp = 10.dp,
)

@Immutable
data class PeshehodDimensions(
    val icon: Dp = 24.dp,
    val iconSmall: Dp = 20.dp,
    val minTouchTarget: Dp = 48.dp,
    val searchHeight: Dp = 48.dp,
    val buttonHeight: Dp = 48.dp,
    val bottomBarHeight: Dp = 64.dp,
    val selectionWidth: Dp = 32.dp,
    val selectionHeight: Dp = 2.dp,
    val featuredPhotoRatio: Float = 809f / 516f,
    val compactPhotoRatio: Float = 291f / 265f,
    val compactPhotoWeight: Float = 0.36f,
    val backButtonSurface: Dp = 36.dp,
    val backButtonBorder: Dp = 1.dp,
    val routeActionHeight: Dp = 80.dp,
    val routeSchemeHeight: Dp = 180.dp,
)

@Immutable
data class RouteDifficultyColors(
    val easy: Color = EasyRoute,
    val medium: Color = MediumRoute,
    val hard: Color = HardRoute,
)

internal val LocalSpacing = staticCompositionLocalOf { PeshehodSpacing() }
internal val LocalDimensions = staticCompositionLocalOf { PeshehodDimensions() }
internal val LocalDifficultyColors = staticCompositionLocalOf { RouteDifficultyColors() }

val MaterialTheme.spacing: PeshehodSpacing
    @Composable get() { return LocalSpacing.current }

val MaterialTheme.dimensions: PeshehodDimensions
    @Composable get() { return LocalDimensions.current }

val MaterialTheme.routeDifficultyColors: RouteDifficultyColors
    @Composable get() { return LocalDifficultyColors.current }

internal val PeshehodShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
internal fun peshehodTypography(): Typography {
    val inter = FontFamily(
        Font(Res.font.inter_regular, FontWeight.Normal),
        Font(Res.font.inter_medium, FontWeight.Medium),
        Font(Res.font.inter_semibold, FontWeight.SemiBold),
        Font(Res.font.inter_bold, FontWeight.Bold),
    )
    val base = TextStyle(fontFamily = inter, letterSpacing = 0.sp)
    return Typography(
        displayLarge = base.copy(fontSize = 57.sp, lineHeight = 64.sp),
        displayMedium = base.copy(fontSize = 45.sp, lineHeight = 52.sp),
        displaySmall = base.copy(fontSize = 36.sp, lineHeight = 44.sp),
        headlineLarge = base.copy(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold),
        headlineMedium = base.copy(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.SemiBold),
        headlineSmall = base.copy(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
        titleLarge = base.copy(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = base.copy(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Medium),
        titleSmall = base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        bodyLarge = base.copy(fontSize = 16.sp, lineHeight = 24.sp),
        bodyMedium = base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        bodySmall = base.copy(fontSize = 12.sp, lineHeight = 16.sp),
        labelLarge = base.copy(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
        labelMedium = base.copy(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
        labelSmall = base.copy(fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
    )
}
