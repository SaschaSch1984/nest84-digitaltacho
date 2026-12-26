package de.nest84.digitaltacho.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TachoColorScheme = darkColorScheme(
    primary = TachoGold,
    onPrimary = Color(0xFF1B1608),
    primaryContainer = Color(0xFF413511),
    onPrimaryContainer = Color(0xFFFFE9A0),
    secondary = TachoMuted,
    onSecondary = TachoGraphite,
    secondaryContainer = TachoPanel,
    onSecondaryContainer = TachoText,
    tertiary = TachoSuccess,
    background = Color.Black,
    onBackground = TachoText,
    surface = TachoGraphite,
    onSurface = TachoText,
    surfaceVariant = TachoPanel,
    onSurfaceVariant = TachoMuted,
    outline = TachoOutline,
    outlineVariant = Color(0xFF35414D),
    error = TachoError,
    onError = Color(0xFF350A07)
)

@Composable
fun DigitalTachoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TachoColorScheme,
        typography = Typography,
        content = content
    )
}
