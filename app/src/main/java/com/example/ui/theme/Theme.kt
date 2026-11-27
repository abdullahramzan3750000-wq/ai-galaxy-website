package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = GalaxyViolet,
    onPrimary = StarlightWhite,
    primaryContainer = DeepIndigo.copy(alpha = 0.45f),
    onPrimaryContainer = StarlightWhite,
    secondary = ElectricBlue,
    onSecondary = VoidBlack,
    secondaryContainer = ElectricBlue.copy(alpha = 0.18f),
    onSecondaryContainer = ElectricBlue,
    tertiary = CosmicPurple,
    onTertiary = StarlightWhite,
    tertiaryContainer = CosmicPurple.copy(alpha = 0.22f),
    onTertiaryContainer = StarlightWhite,
    background = DeepSpaceNavy,
    onBackground = StarlightWhite,
    surface = NebulaNavy,
    onSurface = StarlightWhite,
    surfaceVariant = OrbitalSlate,
    onSurfaceVariant = MoonMist,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = DeepSpaceNavy,
    surfaceContainer = NebulaNavy,
    surfaceContainerHigh = OrbitalSlate,
    surfaceContainerHighest = Color(0xFF1E293B),
    outline = GlassBorderDark,
    outlineVariant = Color(0xFF1E293B),
    error = RosePaid,
    onError = StarlightWhite
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimaryViolet,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF3B0764),
    secondary = LightElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = CosmicPurple,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF3E8FF),
    onTertiaryContainer = Color(0xFF581C87),
    background = FrostWhite,
    onBackground = InkNavy,
    surface = CrispSurface,
    onSurface = InkNavy,
    surfaceVariant = SoftLavenderTint,
    onSurfaceVariant = SlateBody,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = FrostWhite,
    surfaceContainer = SoftLavenderTint,
    surfaceContainerHigh = Color(0xFFE2E8F0),
    surfaceContainerHighest = Color(0xFFCBD5E1),
    outline = LightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = RosePaid,
    onError = Color.White
)

val AiGalaxyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AiGalaxyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AiGalaxyTypography,
        shapes = AiGalaxyShapes,
        content = content
    )
}
