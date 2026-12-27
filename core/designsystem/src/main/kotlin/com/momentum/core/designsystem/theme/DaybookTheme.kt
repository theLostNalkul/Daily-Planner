package com.momentum.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.unit.dp

private val DaybookShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

object DaybookTheme {
    val colors: DaybookColors
        @Composable
        @ReadOnlyComposable
        get() = LocalDaybookColors.current

    val typography: DaybookTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalDaybookTypography.current
}

/**
 * Custom architectural theme overriding all Material 3 tokens.
 * Dynamic Color is deliberately disabled so the Daybook palette remains unmistakable.
 */
@Composable
fun MomentumTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isDarkNight: Boolean = false,
    customAccentHex: String? = null,
    content: @Composable () -> Unit,
) {
    val baseColors = when {
        isDarkNight -> DarkNightColors
        darkTheme -> GraphiteDarkColors
        else -> DaybookLightColors
    }
    val customAccent = parseHexColor(customAccentHex)
    val colors = if (customAccent != null) {
        baseColors.copy(
            accentSignal = customAccent,
            accentSage = customAccent,
            accentSlate = customAccent,
            accentOchre = customAccent,
            accentDanger = customAccent,
            inkOnAccent = contrastInkFor(customAccent),
        )
    } else {
        baseColors
    }

    val colorScheme = if (colors.isDark) {
        darkColorScheme(
            primary = colors.accentSignal,
            onPrimary = colors.inkOnAccent,
            secondary = colors.accentSlate,
            onSecondary = colors.inkOnAccent,
            tertiary = colors.accentSage,
            onTertiary = colors.inkOnAccent,
            background = colors.bgCanvas,
            onBackground = colors.inkPrimary,
            surface = colors.bgSurface1,
            onSurface = colors.inkPrimary,
            surfaceVariant = colors.bgSurface2,
            onSurfaceVariant = colors.inkSecondary,
            outline = colors.borderHairline,
            outlineVariant = colors.borderHairline,
            error = colors.accentSignal,
            onError = colors.inkOnAccent,
        )
    } else {
        lightColorScheme(
            primary = colors.accentSignal,
            onPrimary = colors.inkOnAccent,
            secondary = colors.accentSlate,
            onSecondary = colors.inkOnAccent,
            tertiary = colors.accentSage,
            onTertiary = colors.inkOnAccent,
            background = colors.bgCanvas,
            onBackground = colors.inkPrimary,
            surface = colors.bgSurface1,
            onSurface = colors.inkPrimary,
            surfaceVariant = colors.bgSurface2,
            onSurfaceVariant = colors.inkSecondary,
            outline = colors.borderHairline,
            outlineVariant = colors.borderHairline,
            error = colors.accentSignal,
            onError = colors.inkOnAccent,
        )
    }

    val m3Typography = Typography(
        displayLarge = MomentumTypography.screenTitle,
        headlineLarge = MomentumTypography.screenTitle,
        headlineMedium = MomentumTypography.editorialHeadline,
        titleLarge = MomentumTypography.sectionTitle,
        titleMedium = MomentumTypography.cardTitle,
        bodyLarge = MomentumTypography.body,
        bodyMedium = MomentumTypography.bodySmall,
        labelLarge = MomentumTypography.buttonLabel,
        labelMedium = MomentumTypography.navLabel,
        labelSmall = MomentumTypography.microLabel,
    )

    CompositionLocalProvider(
        LocalDaybookColors provides colors,
        LocalDaybookTypography provides MomentumTypography,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = m3Typography,
            shapes = DaybookShapes,
            content = content,
        )
    }
}
