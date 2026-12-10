package org.donnico.projectv1.product.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.product_add
import donnico.shared.generated.resources.product_add_hint
import donnico.shared.generated.resources.product_added
import donnico.shared.generated.resources.product_barcode
import donnico.shared.generated.resources.product_barcode_value
import donnico.shared.generated.resources.product_continue
import donnico.shared.generated.resources.product_details
import donnico.shared.generated.resources.product_error_add
import donnico.shared.generated.resources.product_error_duplicate
import donnico.shared.generated.resources.product_error_name
import donnico.shared.generated.resources.product_error_price
import donnico.shared.generated.resources.product_error_scan_first
import donnico.shared.generated.resources.product_manual_entry
import donnico.shared.generated.resources.product_name_hint
import donnico.shared.generated.resources.product_name_required
import donnico.shared.generated.resources.product_sale_price
import donnico.shared.generated.resources.product_save
import donnico.shared.generated.resources.product_saving
import donnico.shared.generated.resources.product_scan_again
import donnico.shared.generated.resources.product_show
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoScanFrame
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoCodeStyle
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.product.presentation.viewmodel.ProductRegistrationEvent
import org.donnico.projectv1.product.presentation.viewmodel.ProductRegistrationViewModel
import org.donnico.projectv1.scanner.presentation.camera.BarcodeCameraScanner
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ProductRegistrationScreen(
    onShowProduct: (String) -> Unit,
    viewModel: ProductRegistrationViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
    ) {
        DonNicoHeader(
            title = stringResource(Res.string.product_add),
            subtitle = stringResource(Res.string.product_add_hint),
        )

        if (state.isCameraScanning) {
            DonNicoScanFrame {
                BarcodeCameraScanner(
                    isScanning = true,
                    onBarcodeDetected = { barcode ->
                        viewModel.onEvent(ProductRegistrationEvent.BarcodeScanned(barcode))
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            DonNicoCard(
                modifier = Modifier.fillMaxWidth(),
                header = {
                    Text(
                        text = stringResource(Res.string.product_manual_entry),
                        style = MaterialTheme.typography.titleSmall,
                    )
                },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
                    DonNicoTextField(
                        value = state.barcode,
                        onValueChange = { barcode ->
                            viewModel.onEvent(ProductRegistrationEvent.BarcodeChanged(barcode))
                        },
                        label = stringResource(Res.string.product_barcode),
                        placeholder = "7790000000010",
                    )
                    DonNicoPrimaryButton(
                        label = stringResource(Res.string.product_continue),
                        onClick = {
                            viewModel.onEvent(ProductRegistrationEvent.BarcodeScanned(state.barcode))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.barcode.isNotBlank(),
                    )
                }
            }
        } else {
            RegistrationForm(
                barcode = state.barcode,
                name = state.name,
                price = state.price,
                isSaving = state.isSaving,
                isSaved = state.isSaved,
                message = state.message,
                onNameChanged = { viewModel.onEvent(ProductRegistrationEvent.NameChanged(it)) },
                onPriceChanged = { viewModel.onEvent(ProductRegistrationEvent.PriceChanged(it)) },
                onSaveRequested = { viewModel.onEvent(ProductRegistrationEvent.SaveRequested) },
                onShowProduct = { onShowProduct(state.barcode) },
                onScanAnotherCode = {
                    viewModel.onEvent(ProductRegistrationEvent.ScanAnotherCodeRequested)
                },
            )
        }
    }
}

@Composable
private fun RegistrationForm(
    barcode: String,
    name: String,
    price: String,
    isSaving: Boolean,
    isSaved: Boolean,
    message: String?,
    onNameChanged: (String) -> Unit,
    onPriceChanged: (String) -> Unit,
    onSaveRequested: () -> Unit,
    onShowProduct: () -> Unit,
    onScanAnotherCode: () -> Unit,
) {
    val saveLabel = if (isSaving) Res.string.product_saving else Res.string.product_save

    DonNicoCard(
        modifier = Modifier.fillMaxWidth(),
        header = {
            Text(
                text = stringResource(Res.string.product_details),
                style = MaterialTheme.typography.titleSmall,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
            Text(
                text = stringResource(Res.string.product_barcode_value, barcode),
                color = DonNicoColors.TextMuted,
                style = DonNicoCodeStyle,
            )

            DonNicoTextField(
                value = name,
                onValueChange = onNameChanged,
                label = stringResource(Res.string.product_name_required),
                placeholder = stringResource(Res.string.product_name_hint),
                enabled = !isSaving,
            )

            DonNicoTextField(
                value = price,
                onValueChange = onPriceChanged,
                label = stringResource(Res.string.product_sale_price),
                placeholder = "0",
                enabled = !isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )

            if (message != null) {
                val messageResource = when {
                    isSaved -> Res.string.product_added
                    message == "Primero escanea un codigo de barras" ->
                        Res.string.product_error_scan_first
                    message == "Ingresa el nombre del producto" ->
                        Res.string.product_error_name
                    message == "Ingresa un precio valido" ->
                        Res.string.product_error_price
                    message == "Este código ya está registrado" ->
                        Res.string.product_error_duplicate
                    else -> Res.string.product_error_add
                }

                DonNicoMessage(
                    stringResource(messageResource),
                    if (isSaved) DonNicoStatus.Success else DonNicoStatus.Error,
                )
            }

            DonNicoPrimaryButton(
                label = stringResource(saveLabel),
                onClick = onSaveRequested,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaved,
                loading = isSaving,
            )

            if (isSaved) {
                DonNicoSecondaryButton(
                    label = stringResource(Res.string.product_show),
                    onClick = onShowProduct,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            DonNicoSecondaryButton(
                label = stringResource(Res.string.product_scan_again),
                onClick = onScanAnotherCode,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving,
            )
        }
    }
}