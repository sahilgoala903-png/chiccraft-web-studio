package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = DeepBurgundy,
    onPrimary = PureCream,
    primaryContainer = RoseBlush,
    onPrimaryContainer = EspressoInk,
    secondary = ChampagneGold,
    onSecondary = PureCream,
    secondaryContainer = SoftChampagne,
    onSecondaryContainer = EspressoInk,
    tertiary = TerracottaRose,
    onTertiary = PureCream,
    background = Alabaster,
    onBackground = EspressoInk,
    surface = Alabaster,
    onSurface = EspressoInk,
    surfaceVariant = SoftLinen,
    onSurfaceVariant = MutedTaupe,
    surfaceContainerLowest = PureCream,
    surfaceContainerLow = SoftLinen,
    surfaceContainer = WarmSand,
    outline = HairlineWarm,
    outlineVariant = WarmSand
)

private val DarkColorScheme = darkColorScheme(
    primary = GildedChampagne,
    onPrimary = VelvetNoir,
    primaryContainer = SmokedUmber,
    onPrimaryContainer = WarmIvory,
    secondary = RoseSilk,
    onSecondary = VelvetNoir,
    secondaryContainer = CharcoalPlum,
    onSecondaryContainer = WarmIvory,
    tertiary = TerracottaRose,
    onTertiary = WarmIvory,
    background = VelvetNoir,
    onBackground = WarmIvory,
    surface = VelvetNoir,
    onSurface = WarmIvory,
    surfaceVariant = CharcoalPlum,
    onSurfaceVariant = SoftStone,
    surfaceContainerLowest = CharcoalPlum,
    surfaceContainerLow = SmokedUmber,
    surfaceContainer = SmokedUmber,
    outline = DarkHairline,
    outlineVariant = CharcoalPlum
)

val MaisonShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MaisonEliseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaisonTypography,
        shapes = MaisonShapes,
        content = content
    )
}
