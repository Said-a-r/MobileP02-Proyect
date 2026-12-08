package org.donnico.projectv1.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

@Composable
fun DonNicoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DonNicoLightColorScheme,
        typography = DonNicoTypography,
        shapes = DonNicoShapes,
        content = content,
    )
}
