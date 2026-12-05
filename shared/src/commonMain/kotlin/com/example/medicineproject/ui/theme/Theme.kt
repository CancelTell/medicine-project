package com.example.medicineproject.ui.theme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val PrimaryBlue = Color(0xFF2D5482)
private val SecondaryLightBlue = Color(0xFFD7DEEB)
private val DarkGray = Color(0xFF1F2937)
private val White = Color.White
private val LightGray = Color.Gray
private val VeryLightBlue = Color(0xFFD8DEEE)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = White,
    secondary = SecondaryLightBlue,
    onSecondary = PrimaryBlue,
    onSecondaryContainer = PrimaryBlue,
    surface = White,
    onSurface = DarkGray,
    outline = LightGray,
    background = White,
    onBackground = DarkGray
)

private val DarkColorScheme = darkColorScheme(
    primary = White,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF333333),
    onPrimaryContainer = White,
    secondary = Color(0xFF242424),
    onSecondary = White,
    secondaryContainer = Color(0xFF242424),
    onSecondaryContainer = White,
    tertiary = Color(0xFFD0D0D0),
    onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF333333),
    onTertiaryContainer = White,
    background = Color.Black,
    onBackground = White,
    surface = Color(0xFF101010),
    onSurface = White,
    surfaceVariant = Color(0xFF242424),
    onSurfaceVariant = Color(0xFFD0D0D0),
    surfaceTint = White,
    surfaceBright = Color(0xFF303030),
    surfaceDim = Color(0xFF080808),
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF101010),
    surfaceContainer = Color(0xFF181818),
    surfaceContainerHigh = Color(0xFF242424),
    surfaceContainerHighest = Color(0xFF303030),
    outline = Color(0xFF888888),
    outlineVariant = Color(0xFF444444),
    inverseSurface = White,
    inverseOnSurface = Color.Black,
    inversePrimary = Color.Black,
)

@Composable
fun MedicineAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        content = content
    )
}
