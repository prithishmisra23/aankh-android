package com.prithish.aankh.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AankhLightColors = lightColorScheme(
    primary = AankhTeal,
    onPrimary = Color.White,
    primaryContainer = AankhTealContainer,
    onPrimaryContainer = AankhOnTealContainer,
    secondary = AankhAmber,
    onSecondary = AankhOnAmberContainer,
    secondaryContainer = AankhAmberContainer,
    onSecondaryContainer = AankhOnAmberContainer,
    background = AankhBackground,
    onBackground = AankhOnBackground,
    surface = AankhBackground,
    onSurface = AankhOnBackground,
    surfaceVariant = AankhSurfaceVariant,
    onSurfaceVariant = AankhOnSurfaceVariant,
    outline = AankhTealDark
)

private val AankhDarkColors = darkColorScheme(
    primary = AankhTealLight,
    onPrimary = AankhOnTealLight,
    primaryContainer = AankhTealDark,
    onPrimaryContainer = AankhTealContainer,
    secondary = AankhAmberLight,
    onSecondary = AankhOnAmberContainer,
    secondaryContainer = AankhTealDark,
    onSecondaryContainer = AankhAmberContainer,
    background = AankhDarkBackground,
    onBackground = AankhOnDark,
    surface = AankhDarkSurface,
    onSurface = AankhOnDark,
    surfaceVariant = AankhDarkSurfaceVariant,
    onSurfaceVariant = AankhOnDarkVariant,
    outline = AankhTealLight
)

/** Aankh's Material 3 theme: teal primary, amber accent, soft mint background. */
@Composable
fun AankhTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) AankhDarkColors else AankhLightColors,
        typography = AankhTypography,
        content = content
    )
}
