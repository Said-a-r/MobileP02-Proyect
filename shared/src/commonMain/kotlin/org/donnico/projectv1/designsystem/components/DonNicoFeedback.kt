package org.donnico.projectv1.designsystem.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing

enum class DonNicoStatus {
    Accent,
    Success,
    Error,
}

// Los colores se leen de la paleta activa para que cambien con el modo oscuro.
internal val DonNicoStatus.background: Color
    @Composable @ReadOnlyComposable get() = when (this) {
        DonNicoStatus.Accent -> DonNicoColors.AccentContainer
        DonNicoStatus.Success -> DonNicoColors.SuccessContainer
        DonNicoStatus.Error -> DonNicoColors.ErrorContainer
    }

internal val DonNicoStatus.foreground: Color
    @Composable @ReadOnlyComposable get() = when (this) {
        DonNicoStatus.Accent -> DonNicoColors.OnAccentContainer
        DonNicoStatus.Success -> DonNicoColors.OnSuccessContainer
        DonNicoStatus.Error -> DonNicoColors.OnErrorContainer
    }

@Composable
fun DonNicoBadge(
    label: String,
    modifier: Modifier = Modifier,
    status: DonNicoStatus = DonNicoStatus.Accent,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraSmall,
        color = status.background,
        contentColor = status.foreground,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = DonNicoSpacing.Small, vertical = DonNicoSpacing.ExtraSmall),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
fun DonNicoMessage(
    message: String,
    status: DonNicoStatus,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth().semantics {
            liveRegion = LiveRegionMode.Polite
            if (status == DonNicoStatus.Error) error(message)
        },
        shape = MaterialTheme.shapes.small,
        color = status.background,
        contentColor = status.foreground,
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(DonNicoSpacing.Medium),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

@Composable
fun DonNicoEmptyState(
    message: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(DonNicoSpacing.ExtraLarge),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = DonNicoColors.TextMuted,
            textAlign = TextAlign.Center,
        )
        action?.invoke()
    }
}

@Composable
fun DonNicoLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    CircularProgressIndicator(
        modifier = modifier.size(DonNicoDimensions.LoadingIndicator),
        color = color,
        strokeWidth = DonNicoDimensions.IndicatorStroke,
    )
}
