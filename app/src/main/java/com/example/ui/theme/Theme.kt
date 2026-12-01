package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val FastEmoteDarkColorScheme = darkColorScheme(
    primary = NeonGreen,
    onPrimary = ObsidianBlack,
    primaryContainer = NeonGreenSoft,
    onPrimaryContainer = NeonGreen,
    secondary = GoldAccent,
    onSecondary = ObsidianBlack,
    secondaryContainer = GoldSoft,
    onSecondaryContainer = GoldAccent,
    tertiary = RarityRare,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlatePanel,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = SlatePanel,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = Color(0xFF202B3A),
    outline = TacticalBorder,
    outlineVariant = Color(0xFF1A2330),
    error = CrimsonError,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError
)

private val FastEmoteShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun FastEmoteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FastEmoteDarkColorScheme,
        typography = Typography,
        shapes = FastEmoteShapes,
        content = content
    )
}
