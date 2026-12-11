package ru.gameexplorer.presentation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ExplorerColors = darkColorScheme(
    primary = Color(0xFFCEF38E),
    onPrimary = Color(0xFF1E3107),
    primaryContainer = Color(0xFF344A20),
    onPrimaryContainer = Color(0xFFE3FFB7),
    background = Color(0xFF10131A),
    onBackground = Color(0xFFF0F2F4),
    surface = Color(0xFF161B23),
    onSurface = Color(0xFFF0F2F4),
    surfaceVariant = Color(0xFF242D36),
    onSurfaceVariant = Color(0xFFBEC8CC),
    surfaceContainer = Color(0xFF1C232D),
    surfaceContainerHigh = Color(0xFF222A34),
    outline = Color(0xFF879399),
    outlineVariant = Color(0xFF35414A),
)

@Composable
fun ExplorerTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ExplorerColors, content = content)
}
