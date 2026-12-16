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

@Immutable
data class RepCraftExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val accent: Color,
    val onAccent: Color,
    val surfaceLow: Color,
    val surfaceHigh: Color,
    val separator: Color,
    val glassSurface: Color,
    val glassBorder: Color,
    val tintedButtonBg: Color,
    val accentText: Color,
    val segmentTrack: Color,
    val segmentSelected: Color,
    val switchOff: Color,
    val timerStartBlue: Color,
    val timerEndEmerald: Color,
    val timeUpCoral: Color,
    val timeUpOrange: Color,
    val timeUpAmber: Color
)

private val LightExtendedColors = RepCraftExtendedColors(
    success = SuccessGreen,
    onSuccess = OnSuccessGreen,
    accent = AccentAmber,
    onAccent = OnAccentAmber,
    surfaceLow = LightSurfaceLow,
    surfaceHigh = LightSurfaceHigh,
    separator = Color(0x283C3C43),
    glassSurface = Color(0xEBFFFFFF),
    glassBorder = Color(0x99FFFFFF),
    tintedButtonBg = Color(0x1F787880),
    accentText = LightOnPrimaryContainer,
    segmentTrack = Color(0x1F767680),
    segmentSelected = Color(0xFFFFFFFF),
    switchOff = Color(0xFFE9E9EB),
    timerStartBlue = TimerStartBlue,
    timerEndEmerald = TimerEndEmerald,
    timeUpCoral = TimeUpCoral,
    timeUpOrange = TimeUpOrange,
    timeUpAmber = TimeUpAmber
)

private val DarkExtendedColors = RepCraftExtendedColors(
    success = DarkSuccessGreen,
    onSuccess = DarkOnSuccessGreen,
    accent = DarkAccentAmber,
    onAccent = DarkOnAccentAmber,
    surfaceLow = DarkSurfaceLow,
    surfaceHigh = DarkSurfaceHigh,
    separator = Color(0x99545458),
    glassSurface = Color(0xDE1E1E20),
    glassBorder = Color(0x1FFFFFFF),
    tintedButtonBg = Color(0x3D787880),
    accentText = Color(0xFF3F9EFF),
    segmentTrack = Color(0x3D767680),
    segmentSelected = Color(0xFF636366),
    switchOff = Color(0xFF39393D),
    timerStartBlue = TimerStartBlue,
    timerEndEmerald = TimerEndEmerald,
    timeUpCoral = TimeUpCoral,
    timeUpOrange = TimeUpOrange,
    timeUpAmber = TimeUpAmber
)

val LocalRepCraftColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val RepCraftShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object RepCraftTheme {
    val colors: RepCraftExtendedColors
        @Composable get() = LocalRepCraftColors.current
}

@Composable
fun RepCraftTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalRepCraftColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RepCraftTypography,
            shapes = RepCraftShapes,
            content = content
        )
    }
}
