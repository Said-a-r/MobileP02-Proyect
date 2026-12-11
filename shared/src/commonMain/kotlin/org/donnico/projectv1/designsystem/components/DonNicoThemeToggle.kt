package org.donnico.projectv1.designsystem.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.ic_dark_mode
import donnico.shared.generated.resources.ic_light_mode
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.jetbrains.compose.resources.painterResource

/**
 * Botón para cambiar entre modo claro y oscuro. Muestra la acción disponible:
 * en modo claro ofrece "Modo oscuro" con una luna, en modo oscuro "Modo claro" con un sol.
 */
@Composable
fun DonNicoThemeToggle(
    darkTheme: Boolean,
    label: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = Color.Unspecified,
) {
    TextButton(
        onClick = onToggle,
        modifier = modifier.defaultMinSize(minHeight = DonNicoDimensions.TouchTarget),
        colors = if (contentColor == Color.Unspecified) {
            ButtonDefaults.textButtonColors()
        } else {
            ButtonDefaults.textButtonColors(contentColor = contentColor)
        },
    ) {
        Icon(
            painter = painterResource(if (darkTheme) Res.drawable.ic_light_mode else Res.drawable.ic_dark_mode),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(DonNicoSpacing.Small))
        Text(label)
    }
}
