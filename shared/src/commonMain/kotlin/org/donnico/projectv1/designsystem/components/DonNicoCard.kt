package org.donnico.projectv1.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing

@Composable
fun DonNicoCard(
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(DonNicoSpacing.Large),
    shape: Shape = MaterialTheme.shapes.medium,
    shadowElevation: Dp = Dp.Hairline,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = shape,
        color = DonNicoColors.Surface,
        contentColor = DonNicoColors.Text,
        border = BorderStroke(DonNicoDimensions.Border, DonNicoColors.Border),
        shadowElevation = shadowElevation,
    ) {
        Column {
            if (header != null) {
                Surface(
                    color = DonNicoColors.Section,
                    contentColor = DonNicoColors.Text,
                ) {
                    Column(Modifier.fillMaxWidth().padding(contentPadding)) { header() }
                }
                HorizontalDivider(color = DonNicoColors.Border)
            }
            Column(modifier = Modifier.padding(contentPadding), content = content)
        }
    }
}
