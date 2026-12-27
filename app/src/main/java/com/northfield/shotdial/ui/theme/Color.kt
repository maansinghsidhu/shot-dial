package com.northfield.shotdial.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

val LightSurface = Color(0xFFFBF8F3)
val LightSurfaceLow = Color(0xFFF2ECE2)
val LightSurfaceContainer = Color(0xFFEAE1D3)
val LightSurfaceHigh = Color(0xFFE1D6C5)
val LightInk = Color(0xFF1A1714)
val LightInkMuted = Color(0xFF4E4740)
val LightPrimary = Color(0xFF8C3B1E)
val LightPrimaryContainer = Color(0xFFFADCD1)
val LightOnPrimaryContainer = Color(0xFF381104)
val LightSecondary = Color(0xFF355E4B)
val LightSecondaryContainer = Color(0xFFD2E8DC)
val LightOnSecondaryContainer = Color(0xFF0E2B1E)
val LightTertiary = Color(0xFF735100)
val LightTertiaryContainer = Color(0xFFFBE1A8)
val LightOnTertiaryContainer = Color(0xFF261900)
val LightError = Color(0xFFB3261E)
val LightOutline = Color(0xFF756B60)
val LightOutlineVariant = Color(0xFFCFC5B7)

val DarkSurface = Color(0xFF11100F)
val DarkSurfaceLow = Color(0xFF1A1816)
val DarkSurfaceContainer = Color(0xFF23201D)
val DarkSurfaceHigh = Color(0xFF2D2925)
val DarkInk = Color(0xFFF5EFE6)
val DarkInkMuted = Color(0xFFC7BDB0)
val DarkPrimary = Color(0xFFE89272)
val DarkOnPrimary = Color(0xFF2F0E03)
val DarkPrimaryContainer = Color(0xFF6F2B13)
val DarkOnPrimaryContainer = Color(0xFFFFDBD0)
val DarkSecondary = Color(0xFF82C2A3)
val DarkOnSecondary = Color(0xFF072619)
val DarkSecondaryContainer = Color(0xFF1E4634)
val DarkOnSecondaryContainer = Color(0xFFC7F0DB)
val DarkTertiary = Color(0xFFE6BE68)
val DarkOnTertiary = Color(0xFF291D00)
val DarkTertiaryContainer = Color(0xFF553D00)
val DarkOnTertiaryContainer = Color(0xFFFFE09B)
val DarkError = Color(0xFFF2B8B5)
val DarkOnError = Color(0xFF601410)
val DarkOutline = Color(0xFF93897C)
val DarkOutlineVariant = Color(0xFF46403A)

val ShotDialLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    background = LightSurface,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceLow,
    onSurfaceVariant = LightInkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = LightSurfaceLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = Color(0xFFD8CCB9),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = LightError,
    onError = Color.White,
)

val ShotDialDarkColorScheme = darkColorScheme(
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
    background = DarkSurface,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceLow,
    onSurfaceVariant = DarkInkMuted,
    surfaceContainerLowest = Color(0xFF0A0908),
    surfaceContainerLow = DarkSurfaceLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    surfaceContainerHighest = Color(0xFF38332E),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = DarkError,
    onError = DarkOnError,
)
