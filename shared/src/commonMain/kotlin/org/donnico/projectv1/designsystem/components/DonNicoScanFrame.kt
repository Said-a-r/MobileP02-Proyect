package org.donnico.projectv1.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing

@Composable
fun DonNicoScanFrame(
    modifier: Modifier = Modifier,
    height: Dp = DonNicoDimensions.ScanFrameHeight,
    showGuide: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.fillMaxWidth()
            .height(height)
            .clip(MaterialTheme.shapes.large)
            .background(DonNicoColors.Drawer),
    ) {
        content()
        if (showGuide) {
            Box(
                modifier = Modifier.fillMaxSize().padding(DonNicoSpacing.Large),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth().height(DonNicoDimensions.ScanGuideHeight)
                        .border(DonNicoDimensions.IndicatorStroke, DonNicoColors.OnDrawer, MaterialTheme.shapes.medium),
                )
            }
        }
    }
}
