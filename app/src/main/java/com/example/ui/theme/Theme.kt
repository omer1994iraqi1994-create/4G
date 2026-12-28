package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.domain.model.ThemePreference

@Immutable
data class BrandPalette(
    val heroTop: Color,
    val heroBottom: Color,
    val greenTop: Color,
    val greenBottom: Color,
    val greenBevel: Color,
    val greenGlow: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val isDark: Boolean
)

private val DarkBrand = BrandPalette(
    heroTop = RoyalNavyTop,
    heroBottom = RoyalNavyBottom,
    greenTop = LteGreenTop,
    greenBottom = LteGreenBottom,
    greenBevel = LteGreenBevel,
    greenGlow = LteGreenGlow,
    success = LteGreenTop,
    successContainer = EmeraldSuccessContainerDark,
    warning = AmberWarn,
    warningContainer = AmberContainerDark,
    danger = CoralDanger,
    dangerContainer = CoralContainerDark,
    info = ElectricBlueAccent,
    infoContainer = BlueContainerDark,
    isDark = true
)

private val LightBrand = BrandPalette(
    heroTop = AzureGradTop,
    heroBottom = AzureGradBottom,
    greenTop = LteGreenLightTop,
    greenBottom = LteGreenLightBottom,
    greenBevel = LteGreenLightBevel,
    greenGlow = LteGreenLightTop,
    success = LteGreenLightBottom,
    successContainer = EmeraldSuccessContainerLight,
    warning = AmberWarnLight,
    warningContainer = AmberContainerLight,
    danger = CrimsonDangerLight,
    dangerContainer = CrimsonContainerLight,
    info = RoyalCobalt,
    infoContainer = CobaltContainerLight,
    isDark = false
)

val LocalBrandPalette = staticCompositionLocalOf { DarkBrand }

private val DarkScheme = darkColorScheme(
    primary = ElectricBlueAccent,
    onPrimary = Color(0xFF001C3A),
    primaryContainer = BlueContainerDark,
    onPrimaryContainer = FrostWhiteText,
    secondary = LteGreenTop,
    onSecondary = Color(0xFF00240E),
    secondaryContainer = EmeraldSuccessContainerDark,
    onSecondaryContainer = Color(0xFFB3FFD0),
    tertiary = AmberWarn,
    onTertiary = Color(0xFF281900),
    background = DeepSapphireBg,
    onBackground = FrostWhiteText,
    surface = BlueSurface,
    onSurface = FrostWhiteText,
    surfaceVariant = BlueCard,
    onSurfaceVariant = MistBlueText,
    surfaceContainerLowest = DeepSapphireBg,
    surfaceContainerLow = BlueSurface,
    surfaceContainer = BlueCard,
    surfaceContainerHigh = BlueCardElevated,
    outline = BlueOutlineDark,
    outlineVariant = Color(0xFF1E3A73),
    error = CoralDanger,
    onError = Color.White,
    errorContainer = CoralContainerDark,
    onErrorContainer = Color(0xFFFFB4AB)
)

private val LightScheme = lightColorScheme(
    primary = RoyalCobalt,
    onPrimary = Color.White,
    primaryContainer = CobaltContainerLight,
    onPrimaryContainer = DeepInkText,
    secondary = LteGreenLightBottom,
    onSecondary = Color.White,
    secondaryContainer = EmeraldSuccessContainerLight,
    onSecondaryContainer = Color(0xFF003316),
    tertiary = AmberWarnLight,
    onTertiary = Color.White,
    background = IceAzureBg,
    onBackground = DeepInkText,
    surface = PureWhiteSurface,
    onSurface = DeepInkText,
    surfaceVariant = SoftAzureCard,
    onSurfaceVariant = SlateBlueText,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = Color(0xFFF5F9FF),
    surfaceContainer = PureWhiteSurface,
    surfaceContainerHigh = SoftAzureCard,
    outline = AzureOutlineLight,
    outlineVariant = Color(0xFFD5E2F8),
    error = CrimsonDangerLight,
    onError = Color.White,
    errorContainer = CrimsonContainerLight,
    onErrorContainer = Color(0xFF5D0000)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

object LteThemeTokens {
    val brand: BrandPalette
        @Composable get() = LocalBrandPalette.current
}

@Composable
fun AutoForceXTheme(
    preference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (preference) {
        ThemePreference.DARK -> true
        ThemePreference.LIGHT -> false
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
    }
    val scheme = if (useDark) DarkScheme else LightScheme
    val brand = if (useDark) DarkBrand else LightBrand

    CompositionLocalProvider(LocalBrandPalette provides brand) {
        MaterialTheme(
            colorScheme = scheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
