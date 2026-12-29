package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MultiSyncDarkColorScheme = darkColorScheme(
    primary = LuminousWhite,
    onPrimary = LuminousIconDark,
    primaryContainer = SlateSurface,
    onPrimaryContainer = PureWhite,
    secondary = SilverText,
    onSecondary = ObsidianBlack,
    secondaryContainer = GraphiteBase,
    onSecondaryContainer = SoftWhite,
    tertiary = SoftWhite,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CharcoalDeep,
    onSurface = PureWhite,
    surfaceVariant = GraphiteBase,
    onSurfaceVariant = SilverText,
    outline = GlassBorderSoft,
    outlineVariant = GlassBorderDim,
)

private val MultiSyncShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun MultiSyncTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = MultiSyncDarkColorScheme,
        typography = MultiSyncTypography,
        shapes = MultiSyncShapes,
        content = content,
    )
}
