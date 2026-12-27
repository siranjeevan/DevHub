// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Lennox

package app.devswitch.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// DevHub Obsidian & Cyan Blue theme
private val AcidYellow = Color(0xFF00E5FF)
private val ObsidianBg = Color(0xFF0B0C0E)
private val GraphiteCard = Color(0xFF1A1B1F)
private val GraphiteElevated = Color(0xFF282A30)
private val CrispWhite = Color(0xFFFFFFFF)
private val SoftGray = Color(0xFF91959C)
private val DarkOutline = Color(0xFF3A3D45)

private val DevHubColors = darkColorScheme(
    primary = AcidYellow,
    onPrimary = ObsidianBg,
    primaryContainer = AcidYellow,
    onPrimaryContainer = ObsidianBg,
    secondary = CrispWhite,
    onSecondary = ObsidianBg,
    secondaryContainer = GraphiteElevated,
    onSecondaryContainer = CrispWhite,
    background = ObsidianBg,
    onBackground = CrispWhite,
    surface = ObsidianBg,
    onSurface = CrispWhite,
    surfaceVariant = GraphiteCard,
    onSurfaceVariant = SoftGray,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = GraphiteCard,
    surfaceContainer = GraphiteCard,
    surfaceContainerHigh = GraphiteCard,
    surfaceContainerHighest = GraphiteElevated,
    outline = Color(0xFF6B707A),
    outlineVariant = DarkOutline,
)

private val DevHubShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun DevSwitchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DevHubColors,
        shapes = DevHubShapes,
        content = content,
    )
}
