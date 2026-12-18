package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ZenvyWhiteColorScheme = lightColorScheme(
    primary = CrispBlack,
    onPrimary = PureWhite,
    primaryContainer = WarmBeige,
    onPrimaryContainer = CrispBlack,
    secondary = WarmTaupeAccent,
    onSecondary = PureWhite,
    secondaryContainer = SoftCreamCard,
    onSecondaryContainer = CrispBlack,
    tertiary = WarmTaupeAccent,
    onTertiary = PureWhite,
    background = PureWhite,
    onBackground = CrispBlack,
    surface = PureWhite,
    onSurface = CrispBlack,
    surfaceVariant = SoftCreamCard,
    onSurfaceVariant = MutedCharcoal,
    surfaceContainerLowest = SoftCreamCard,
    surfaceContainerLow = SoftCreamCard,
    surfaceContainer = WarmBeige,
    outline = SoftBeigeBorder,
    outlineVariant = WarmBeige,
    error = SoftRoseError,
    onError = PureWhite
)

val MaisonShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MaisonEliseTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZenvyWhiteColorScheme,
        typography = MaisonTypography,
        shapes = MaisonShapes,
        content = content
    )
}
