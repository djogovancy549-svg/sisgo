package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SisekarLightColorScheme = lightColorScheme(
    primary = Navy850,
    onPrimary = Color.White,
    primaryContainer = Navy800,
    onPrimaryContainer = Gold200,
    secondary = Emerald600,
    onSecondary = Color.White,
    secondaryContainer = EmeraldSoft,
    onSecondaryContainer = Emerald700,
    tertiary = Gold500,
    onTertiary = Navy900,
    tertiaryContainer = GoldSoft,
    onTertiaryContainer = Navy900,
    background = PorcelainBg,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = SlateMuted,
    onSurfaceVariant = InkSecondary,
    outline = SlateBorder
)

val SisekarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SisekarAeramoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SisekarLightColorScheme,
        typography = SisekarTypography,
        shapes = SisekarShapes,
        content = content
    )
}
