package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = RoseBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF5D1036),
    onPrimaryContainer = Color(0xFFFFD9E2),
    secondary = OrchidAccent,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF3E1E5C),
    onSecondaryContainer = OrchidSoft,
    tertiary = SuperLikeBlue,
    onTertiary = Color.White,
    background = PlumDeep,
    onBackground = TextLightPrimary,
    surface = PlumSurface,
    onSurface = TextLightPrimary,
    surfaceVariant = PlumSurfaceElevated,
    onSurfaceVariant = TextLightSecondary,
    outline = Color(0xFF533A6B),
    error = DangerCoral,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = RosePrimary,
    onPrimary = Color.White,
    primaryContainer = BlushContainer,
    onPrimaryContainer = Color(0xFF4E0022),
    secondary = OrchidAccent,
    onSecondary = Color.White,
    secondaryContainer = OrchidSoft,
    onSecondaryContainer = Color(0xFF2D0A4E),
    tertiary = SuperLikeBlue,
    onTertiary = Color.White,
    background = BlushBackground,
    onBackground = TextDarkPrimary,
    surface = PearlSurface,
    onSurface = TextDarkPrimary,
    surfaceVariant = PearlVariant,
    onSurfaceVariant = TextDarkSecondary,
    outline = Color(0xFFE0CFE8),
    error = DangerCoral,
    onError = Color.White
)

val LoveConnectShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun LoveConnectTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LoveConnectTypography,
        shapes = LoveConnectShapes,
        content = content
    )
}
