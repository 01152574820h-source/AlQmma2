package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val AlQimmaDarkColorScheme = darkColorScheme(
    primary = QimmaPrimary,
    onPrimary = Color.White,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = QimmaElectric,
    onSecondary = NavyDeep,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = AccentViolet,
    onTertiary = Color.White,
    tertiaryContainer = DarkSecondaryContainer,
    onTertiaryContainer = DarkOnSecondaryContainer,
    background = NavyDeep,
    onBackground = DarkOnSurface,
    surface = Navy,
    onSurface = DarkOnSurface,
    surfaceVariant = NavySurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = NavyDeep,
    surfaceContainerLow = Navy,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavyElevated,
    surfaceContainerHighest = Color(0xFF1E356E),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = StatusDangerDark,
    onError = NavyDeep,
)

private val AlQimmaLightColorScheme = lightColorScheme(
    primary = QimmaPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = AccentViolet,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = QimmaBlue,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0EAFF),
    onTertiaryContainer = Color(0xFF0A2472),
    background = SoftWhite,
    onBackground = Ink,
    surface = CardLight,
    onSurface = Ink,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = InkSoft,
    surfaceContainerLowest = CardLight,
    surfaceContainerLow = SoftWhite,
    surfaceContainer = CardLight,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFD9E3F5),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = StatusDanger,
    onError = Color.White,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AlQimmaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) AlQimmaDarkColorScheme else AlQimmaLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
