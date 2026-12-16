package com.zenfocus.pro.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val ZenDarkColorScheme = darkColorScheme(
    primary = SaffronGold,
    onPrimary = ObsidianDeep,
    primaryContainer = DeepSaffron,
    onPrimaryContainer = SacredCream,
    secondary = LeafEmerald,
    onSecondary = ObsidianDeep,
    secondaryContainer = ForestSurfaceHigh,
    onSecondaryContainer = SacredCream,
    tertiary = WarmAmber,
    onTertiary = ObsidianDeep,
    background = ObsidianDeep,
    onBackground = SacredCream,
    surface = ObsidianSurface,
    onSurface = SacredCream,
    surfaceVariant = ForestSurfaceContainer,
    onSurfaceVariant = MutedSage,
    outline = OutlineForest,
    error = SoftTerracotta,
    onError = ObsidianDeep
)

private val ZenShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ZenFocusTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZenDarkColorScheme,
        typography = ZenTypography,
        shapes = ZenShapes,
        content = content
    )
}
