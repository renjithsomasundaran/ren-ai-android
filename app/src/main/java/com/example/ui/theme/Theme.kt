package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RenDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = VoidBlack,
    primaryContainer = Color(0xFF0C2A4D),
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = CyberPurple,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF281754),
    onSecondaryContainer = Color(0xFFDDD6FE),
    tertiary = TealPulse,
    onTertiary = VoidBlack,
    tertiaryContainer = Color(0xFF0B3534),
    onTertiaryContainer = Color(0xFF99F6E4),
    background = VoidBlack,
    onBackground = DarkOnSurface,
    surface = DeepNavy,
    onSurface = DarkOnSurface,
    surfaceVariant = MidnightSurface,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = VoidBlack,
    surfaceContainerLow = DeepNavy,
    surfaceContainer = MidnightSurface,
    surfaceContainerHigh = ElevatedNavy,
    surfaceContainerHighest = HighNavy,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = EmergencyRed,
    onError = Color.White,
    errorContainer = Color(0xFF451219),
    onErrorContainer = Color(0xFFFECACA)
)

private val RenLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF4C1D95),
    tertiary = LightTertiary,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCCFBF1),
    onTertiaryContainer = Color(0xFF115E59),
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightElevated,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE0E7F5),
    surfaceContainerHighest = Color(0xFFD5DEF0),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val RenShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun RenAiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RenDarkColorScheme else RenLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RenTypography,
        shapes = RenShapes,
        content = content
    )
}
