package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val Color_OnSage = androidx.compose.ui.graphics.Color(0xFF143828)

private val CasaLightColorScheme = lightColorScheme(
    primary = BrassAccent,
    onPrimary = CrispWhite,
    primaryContainer = BrassContainer,
    onPrimaryContainer = OnBrassContainer,
    secondary = CharcoalInk,
    onSecondary = CrispWhite,
    secondaryContainer = SlateContainer,
    onSecondaryContainer = CharcoalInk,
    tertiary = SageSuccess,
    onTertiary = CrispWhite,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = Color_OnSage,
    background = StoneCanvas,
    onBackground = CharcoalInk,
    surface = CrispWhite,
    onSurface = CharcoalInk,
    surfaceVariant = StoneSurfaceVariant,
    onSurfaceVariant = CharcoalMuted,
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = StoneCanvas,
    surfaceContainer = StoneSurfaceVariant,
    surfaceContainerHigh = StoneHairline,
    surfaceContainerHighest = StoneHairline,
    outline = StoneHairline,
    outlineVariant = StoneSurfaceVariant,
    error = TerracottaError,
    onError = CrispWhite,
    errorContainer = TerracottaContainer,
    onErrorContainer = TerracottaError
)

private val CasaDarkColorScheme = darkColorScheme(
    primary = BrassAccentBright,
    onPrimary = DarkCanvas,
    primaryContainer = BrassAccent,
    onPrimaryContainer = CrispWhite,
    secondary = WarmIvoryText,
    onSecondary = DarkCanvas,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = WarmIvoryText,
    tertiary = SageContainer,
    onTertiary = Color_OnSage,
    background = DarkCanvas,
    onBackground = WarmIvoryText,
    surface = DarkSurface,
    onSurface = WarmIvoryText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = WarmMutedText,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkOutline,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
    error = TerracottaContainer,
    onError = TerracottaError
)

val CasaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CasaTilesTheme(
    darkTheme: Boolean = false, // Showroom defaults to warm light stone aesthetic matching brief
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme && isSystemInDarkTheme()) {
        CasaDarkColorScheme
    } else if (darkTheme) {
        CasaDarkColorScheme
    } else {
        CasaLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CasaTypography,
        shapes = CasaShapes,
        content = content
    )
}
