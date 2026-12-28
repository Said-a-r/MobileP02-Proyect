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
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.home_scanner
import donnico.shared.generated.resources.product_barcode
import donnico.shared.generated.resources.product_barcode_value
import donnico.shared.generated.resources.product_current_stock
import donnico.shared.generated.resources.product_error_lookup
import donnico.shared.generated.resources.product_error_lookup_barcode
import donnico.shared.generated.resources.product_error_not_found
import donnico.shared.generated.resources.product_found
import donnico.shared.generated.resources.product_lookup
import donnico.shared.generated.resources.product_looking_up
import donnico.shared.generated.resources.product_manual_lookup
import donnico.shared.generated.resources.product_price
import donnico.shared.generated.resources.product_scan_again
import donnico.shared.generated.resources.product_scanner_hint
import donnico.shared.generated.resources.product_scanning_barcode
import org.donnico.projectv1.core.format.formatBolivianos
import donnico.shared.generated.resources.product_searching_barcode
import donnico.shared.generated.resources.product_show
import donnico.shared.generated.resources.product_stock_pairs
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
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import donnico.shared.generated.resources.product_manually_added_description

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
        DonNicoHeader(title = stringResource(Res.string.home_scanner))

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
                label = stringResource(Res.string.product_scan_again),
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
                Text(
                    text = stringResource(Res.string.product_searching_barcode),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            isScanning -> Text(
                text = stringResource(Res.string.product_scanning_barcode),
                style = MaterialTheme.typography.titleSmall,
            )

            product != null -> ProductResult(product, onShowProduct)

            message != null -> {
                val errorResource = when (message) {
                    "Ingresa un codigo de barras para realizar la consulta" ->
                        Res.string.product_error_lookup_barcode
                    "El producto no fue encontrado" ->
                        Res.string.product_error_not_found
                    else -> Res.string.product_error_lookup
                }

                DonNicoMessage(stringResource(errorResource), DonNicoStatus.Error)
            }

            else -> DonNicoEmptyState(stringResource(Res.string.product_scanner_hint))
        }
    }
}

@Composable
private fun ProductResult(product: Product, onShowProduct: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
        DonNicoBadge(
            label = stringResource(Res.string.product_found),
            status = DonNicoStatus.Success,
        )

        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
            Text(product.name, style = MaterialTheme.typography.titleLarge)

            if (product.description.isNotBlank()) {
                Text(
                    text = if (product.description == "Producto agregado manualmente") {
                        stringResource(Res.string.product_manually_added_description)
                    } else {
                        product.description
                    },
                    color = DonNicoColors.TextMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
            ProductFact(
                label = stringResource(Res.string.product_price),
                value = formatBolivianos(product.price),
                modifier = Modifier.weight(1f),
            )
            ProductFact(
                label = stringResource(Res.string.product_current_stock),
                value = stringResource(Res.string.product_stock_pairs, product.stock),
                modifier = Modifier.weight(1f),
                valueColor = if (product.stock > 0) {
                    DonNicoColors.OnSuccessContainer
                } else {
                    DonNicoColors.OnErrorContainer
                },
            )
        }

        Text(
            text = stringResource(Res.string.product_barcode_value, product.barcode),
            color = DonNicoColors.TextMuted,
            style = DonNicoCodeStyle,
        )

        DonNicoPrimaryButton(
            label = stringResource(Res.string.product_show),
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
    val lookupLabel = if (isLoading) Res.string.product_looking_up else Res.string.product_lookup

    DonNicoCard(
        modifier = Modifier.fillMaxWidth(),
        header = {
            Text(
                text = stringResource(Res.string.product_manual_lookup),
                style = MaterialTheme.typography.titleSmall,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
            DonNicoTextField(
                value = barcode,
                onValueChange = onBarcodeChanged,
                label = stringResource(Res.string.product_barcode),
                placeholder = "7790000000010",
            )

            DonNicoPrimaryButton(
                label = stringResource(lookupLabel),
                onClick = onSearchRequested,
                modifier = Modifier.fillMaxWidth(),
                loading = isLoading,
            )
        }
    }
}
