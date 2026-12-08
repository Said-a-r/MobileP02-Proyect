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
            title = "Añadir producto",
            subtitle = "Escanea el código y completa los datos del producto.",
        )

        if (state.isCameraScanning) {
            DonNicoScanFrame {
                BarcodeCameraScanner(
                    isScanning = true,
                    onBarcodeDetected = { viewModel.onEvent(ProductRegistrationEvent.BarcodeScanned(it)) },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            DonNicoCard(
                modifier = Modifier.fillMaxWidth(),
                header = { Text("Entrada manual", style = MaterialTheme.typography.titleSmall) },
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
                    DonNicoTextField(
                        value = state.barcode,
                        onValueChange = { viewModel.onEvent(ProductRegistrationEvent.BarcodeChanged(it)) },
                        label = "CÓDIGO DE BARRAS",
                        placeholder = "7790000000010",
                    )
                    DonNicoPrimaryButton(
                        label = "Continuar",
                        onClick = { viewModel.onEvent(ProductRegistrationEvent.BarcodeScanned(state.barcode)) },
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
    DonNicoCard(
        modifier = Modifier.fillMaxWidth(),
        header = { Text("Datos del producto", style = MaterialTheme.typography.titleSmall) },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
            Text("Código $barcode", color = DonNicoColors.TextMuted, style = DonNicoCodeStyle)
            DonNicoTextField(
                value = name,
                onValueChange = onNameChanged,
                label = "NOMBRE *",
                placeholder = "Nombre del producto",
                enabled = !isSaving,
            )
            DonNicoTextField(
                value = price,
                onValueChange = onPriceChanged,
                label = "PRECIO DE VENTA (Bs) *",
                placeholder = "0",
                enabled = !isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            if (message != null) {
                DonNicoMessage(message, if (isSaved) DonNicoStatus.Success else DonNicoStatus.Error)
            }
            DonNicoPrimaryButton(
                label = if (isSaving) "Guardando…" else "Guardar producto",
                onClick = onSaveRequested,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaved,
                loading = isSaving,
            )
            if (isSaved) {
                DonNicoSecondaryButton(
                    label = "Mostrar producto",
                    onClick = onShowProduct,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            DonNicoSecondaryButton(
                label = "Escanear otro código",
                onClick = onScanAnotherCode,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving,
            )
        }
    }
}
