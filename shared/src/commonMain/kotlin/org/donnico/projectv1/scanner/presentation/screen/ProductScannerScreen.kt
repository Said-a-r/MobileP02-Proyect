package org.donnico.projectv1.scanner.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.donnico.projectv1.designsystem.components.DonNicoBadge
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoLoadingIndicator
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoScanFrame
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoCodeStyle
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.scanner.presentation.camera.BarcodeCameraScanner
import org.donnico.projectv1.scanner.presentation.viewmodel.ProductScannerEvent
import org.donnico.projectv1.scanner.presentation.viewmodel.ProductScannerViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProductScannerScreen(
    onShowProduct: (String) -> Unit,
    viewModel: ProductScannerViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
    ) {
        DonNicoHeader(title = "Escáner de productos")
        if (state.isCameraScanning) {
            DonNicoScanFrame {
                BarcodeCameraScanner(
                    isScanning = true,
                    onBarcodeDetected = { viewModel.onEvent(ProductScannerEvent.BarcodeScanned(it)) },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            DonNicoSecondaryButton(
                label = "Escanear otro código",
                onClick = { viewModel.onEvent(ProductScannerEvent.StartCameraScan) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading,
            )
        }

        ScannerResult(
            isScanning = state.isCameraScanning,
            isLoading = state.isLoading,
            product = state.product,
            message = state.message,
            onShowProduct = onShowProduct,
        )

        ManualLookup(
            barcode = state.barcode,
            isLoading = state.isLoading,
            onBarcodeChanged = { viewModel.onEvent(ProductScannerEvent.BarcodeChanged(it)) },
            onSearchRequested = { viewModel.onEvent(ProductScannerEvent.SearchRequested) },
        )
    }
}

@Composable
private fun ScannerResult(
    isScanning: Boolean,
    isLoading: Boolean,
    product: Product?,
    message: String?,
    onShowProduct: (String) -> Unit,
) {
    DonNicoCard(modifier = Modifier.fillMaxWidth()) {
        when {
            isLoading -> Row(
                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DonNicoLoadingIndicator()
                Text("Buscando código…", style = MaterialTheme.typography.bodyMedium)
            }
            isScanning -> Text("Buscando código", style = MaterialTheme.typography.titleSmall)
            product != null -> ProductResult(product, onShowProduct)
            message != null -> DonNicoMessage(message, DonNicoStatus.Error)
            else -> DonNicoEmptyState("Escanea un código o ingrésalo manualmente")
        }
    }
}

@Composable
private fun ProductResult(product: Product, onShowProduct: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
        DonNicoBadge("PRODUCTO ENCONTRADO", status = DonNicoStatus.Success)
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
            Text(product.name, style = MaterialTheme.typography.titleLarge)
            if (product.description.isNotBlank()) {
                Text(
                    text = product.description,
                    color = DonNicoColors.TextMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
            ProductFact(
                label = "Precio",
                value = "Bs ${product.price.toInt()}",
                modifier = Modifier.weight(1f),
            )
            ProductFact(
                label = "Stock actual",
                value = "${product.stock} pares",
                modifier = Modifier.weight(1f),
                valueColor = if (product.stock > 0) {
                    DonNicoColors.OnSuccessContainer
                } else {
                    DonNicoColors.OnErrorContainer
                },
            )
        }
        Text(
            text = "Código ${product.barcode}",
            color = DonNicoColors.TextMuted,
            style = DonNicoCodeStyle,
        )
        DonNicoPrimaryButton(
            label = "Mostrar producto",
            onClick = { onShowProduct(product.barcode) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun ProductFact(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = DonNicoColors.Text,
) {
    Column(
        modifier = modifier.background(DonNicoColors.Section, MaterialTheme.shapes.small)
            .padding(DonNicoSpacing.Medium),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
    ) {
        Text(label, color = DonNicoColors.TextMuted, style = MaterialTheme.typography.labelMedium)
        Text(value, color = valueColor, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ManualLookup(
    barcode: String,
    isLoading: Boolean,
    onBarcodeChanged: (String) -> Unit,
    onSearchRequested: () -> Unit,
) {
    DonNicoCard(
        modifier = Modifier.fillMaxWidth(),
        header = { Text("Consulta manual", style = MaterialTheme.typography.titleSmall) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
            DonNicoTextField(
                value = barcode,
                onValueChange = onBarcodeChanged,
                label = "CÓDIGO DE BARRAS",
                placeholder = "7790000000010",
            )
            DonNicoPrimaryButton(
                label = if (isLoading) "Consultando…" else "Consultar",
                onClick = onSearchRequested,
                modifier = Modifier.fillMaxWidth(),
                loading = isLoading,
            )
        }
    }
}
