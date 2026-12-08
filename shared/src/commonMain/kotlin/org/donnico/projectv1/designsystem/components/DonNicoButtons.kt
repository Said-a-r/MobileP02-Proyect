package org.donnico.projectv1.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing

@Composable
fun DonNicoPrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    Button(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = DonNicoDimensions.TouchTarget),
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = DonNicoColors.Disabled,
            disabledContentColor = DonNicoColors.OnDisabled,
        ),
    ) {
        ButtonLabel(label, loading, leadingIcon)
    }
}

@Composable
fun DonNicoSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.defaultMinSize(minHeight = DonNicoDimensions.TouchTarget),
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(
            DonNicoDimensions.Border,
            if (enabled && !loading) DonNicoColors.ControlBorder else DonNicoColors.Border,
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = DonNicoColors.Text,
            disabledContentColor = DonNicoColors.OnDisabled,
        ),
    ) {
        ButtonLabel(label, loading, leadingIcon)
    }
}

@Composable
private fun ButtonLabel(label: String, loading: Boolean, leadingIcon: (@Composable () -> Unit)?) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (loading) {
            DonNicoLoadingIndicator(color = LocalContentColor.current)
        } else {
            leadingIcon?.invoke()
        }
        Text(label)
    }
}
