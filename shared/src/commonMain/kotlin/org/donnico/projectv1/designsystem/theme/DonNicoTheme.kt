package org.donnico.projectv1.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun DonNicoTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val palette = if (darkTheme) DonNicoDarkPalette else DonNicoLightPalette
    CompositionLocalProvider(LocalDonNicoPalette provides palette) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(dark = darkTheme),
            typography = DonNicoTypography,
            shapes = DonNicoShapes,
            content = content,
        )
    }
}
