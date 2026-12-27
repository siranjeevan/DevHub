// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Lennox

package app.devswitch.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// DevHub Slate & Electric Yellow palette inspired by modern minimal control dashboards
private val ElectricYellow = Color(0xFFF2EC22)
private val SoftLime = Color(0xFFE2F0BE)
private val Charcoal = Color(0xFF1E2428)
private val SlateBg = Color(0xFF687276)
private val SlateBgDark = Color(0xFF23292C)
private val MistSurface = Color(0xFFCFD6D8)
private val OffWhiteCard = Color(0xFFF4F6F5)
private val DarkCard = Color(0xFF31393D)
private val DarkCardAlt = Color(0xFF3C464B)
private val MutedText = Color(0xFF535D62)
private val LightMutedText = Color(0xFFB7C2C6)

private val DevHubLightColors = lightColorScheme(
    primary = ElectricYellow,
    onPrimary = Charcoal,
    primaryContainer = SoftLime,
    onPrimaryContainer = Charcoal,
    secondary = Charcoal,
    onSecondary = OffWhiteCard,
    secondaryContainer = MistSurface,
    onSecondaryContainer = Charcoal,
    background = SlateBg,
    onBackground = OffWhiteCard,
    surface = SlateBg,
    onSurface = OffWhiteCard,
    surfaceVariant = OffWhiteCard,
    onSurfaceVariant = MutedText,
    surfaceContainerLowest = OffWhiteCard,
    surfaceContainerLow = OffWhiteCard,
    surfaceContainer = MistSurface,
    surfaceContainerHigh = OffWhiteCard,
    surfaceContainerHighest = MistSurface,
    outline = Color(0xFF4B5559),
    outlineVariant = Color(0xFF9AA5A9),
)

private val DevHubDarkColors = darkColorScheme(
    primary = ElectricYellow,
    onPrimary = Charcoal,
    primaryContainer = Charcoal,
    onPrimaryContainer = ElectricYellow,
    secondary = SoftLime,
    onSecondary = Charcoal,
    secondaryContainer = DarkCardAlt,
    onSecondaryContainer = OffWhiteCard,
    background = SlateBgDark,
    onBackground = OffWhiteCard,
    surface = SlateBgDark,
    onSurface = OffWhiteCard,
    surfaceVariant = DarkCard,
    onSurfaceVariant = LightMutedText,
    surfaceContainerLowest = DarkCard,
    surfaceContainerLow = DarkCard,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkCardAlt,
    surfaceContainerHighest = Color(0xFF4A565C),
    outline = Color(0xFFD0D9DC),
    outlineVariant = Color(0xFF5A656B),
)

private val DevHubShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DevSwitchTheme(content: @Composable () -> Unit) {
    val colorScheme = if (isSystemInDarkTheme()) DevHubDarkColors else DevHubLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = DevHubShapes,
        content = content,
    )
}
