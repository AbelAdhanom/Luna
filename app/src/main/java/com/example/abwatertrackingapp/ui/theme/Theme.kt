package com.example.abwatertrackingapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.abwatertrackingapp.data.local.model.ThemeMode

data class ThemeColors(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val background: Color,
    val surface: Color,
    val onPrimary: Color,
    val waterDeep: Color,
    val waterLight: Color
)

fun getThemeColors(mode: ThemeMode): ThemeColors {
    return when (mode) {
        ThemeMode.OCEAN_PASTEL -> ThemeColors(
            primary = OceanPrimary,
            secondary = OceanSecondary,
            tertiary = OceanTertiary,
            background = OceanBackground,
            surface = OceanSurface,
            onPrimary = OceanOnPrimary,
            waterDeep = OceanWaterDeep,
            waterLight = OceanWaterLight
        )
        ThemeMode.MATCHA_MINT -> ThemeColors(
            primary = MatchaPrimary,
            secondary = MatchaSecondary,
            tertiary = MatchaTertiary,
            background = MatchaBackground,
            surface = MatchaSurface,
            onPrimary = MatchaOnPrimary,
            waterDeep = MatchaWaterDeep,
            waterLight = MatchaWaterLight
        )
        ThemeMode.STRAWBERRY_MILK -> ThemeColors(
            primary = StrawberryPrimary,
            secondary = StrawberrySecondary,
            tertiary = StrawberryTertiary,
            background = StrawberryBackground,
            surface = StrawberrySurface,
            onPrimary = StrawberryOnPrimary,
            waterDeep = StrawberryWaterDeep,
            waterLight = StrawberryWaterLight
        )
        ThemeMode.COZY_DARK -> ThemeColors(
            primary = DarkPrimary,
            secondary = DarkSecondary,
            tertiary = DarkTertiary,
            background = DarkBackground,
            surface = DarkSurface,
            onPrimary = DarkOnPrimary,
            waterDeep = DarkWaterDeep,
            waterLight = DarkWaterLight
        )
    }
}

@Composable
fun ABWaterTrackingAppTheme(
    themeMode: ThemeMode = ThemeMode.OCEAN_PASTEL,
    content: @Composable () -> Unit
) {
    val themeColors = getThemeColors(themeMode)

    val colorScheme = if (themeMode == ThemeMode.COZY_DARK) {
        darkColorScheme(
            primary = themeColors.primary,
            secondary = themeColors.secondary,
            tertiary = themeColors.tertiary,
            background = themeColors.background,
            surface = themeColors.surface,
            onPrimary = themeColors.onPrimary,
            onSurface = themeColors.onPrimary
        )
    } else {
        lightColorScheme(
            primary = themeColors.primary,
            secondary = themeColors.secondary,
            tertiary = themeColors.tertiary,
            background = themeColors.background,
            surface = themeColors.surface,
            onPrimary = themeColors.onPrimary,
            onSurface = themeColors.onPrimary
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = CuteShapes,
        typography = Typography,
        content = content
    )
}
