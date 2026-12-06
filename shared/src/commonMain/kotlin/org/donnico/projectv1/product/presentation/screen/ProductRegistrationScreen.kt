package org.donnico.projectv1.product.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.donnico.projectv1.product.presentation.viewmodel.ProductRegistrationEvent
import org.donnico.projectv1.product.presentation.viewmodel.ProductRegistrationViewModel
import org.donnico.projectv1.scanner.presentation.camera.BarcodeCameraScanner
import org.koin.compose.viewmodel.koinViewModel

private val OrangeColor = Color(0xFFD4703A)
private val CreamColor = Color(0xFFF5EFE8)
private val BrownColor = Color(0xFF4A3020)
private val CameraBackground = Color(0xFF2C1A0E)

@Composable
fun ProductRegistrationScreen(
    onShowProduct: (String) -> Unit,
    viewModel: ProductRegistrationViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamColor)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Añadir producto",
            style = MaterialTheme.typography.headlineSmall,
            color = BrownColor,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Escanea el codigo y completa los datos basicos del producto.",
            color = Color(0xFF725547),
            style = MaterialTheme.typography.bodyMedium
        )

        if (state.isCameraScanning) {
            RegistrationCameraPreview(
                onBarcodeDetected = { viewModel.onEvent(ProductRegistrationEvent.BarcodeScanned(it)) }
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEFAF5))
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("O ingresa el código manualmente", color = BrownColor)
                    OutlinedTextField(
                        value = state.barcode,
                        onValueChange = { viewModel.onEvent(ProductRegistrationEvent.BarcodeChanged(it)) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("7790000000010") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        colors = registrationTextFieldColors()
                    )
                    Button(
                        onClick = { viewModel.onEvent(ProductRegistrationEvent.BarcodeScanned(state.barcode)) },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = state.barcode.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeColor)
                    ) {
                        Text("Continuar")
                    }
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
                }
            )
        }
    }
}

@Composable
private fun RegistrationCameraPreview(onBarcodeDetected: (String) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CameraBackground)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        ) {
            BarcodeCameraScanner(
                isScanning = true,
                onBarcodeDetected = onBarcodeDetected,
                modifier = Modifier.fillMaxSize()
            )
            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth(0.82f)
                        .height(150.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x224A3020))
                )
            }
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
    onScanAnotherCode: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEFAF5))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(barcode, color = BrownColor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = name,
                onValueChange = onNameChanged,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Nombre del producto") },
                singleLine = true,
                enabled = !isSaving,
                colors = registrationTextFieldColors()
            )
            OutlinedTextField(
                value = price,
                onValueChange = onPriceChanged,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Precio (Bs)") },
                singleLine = true,
                enabled = !isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                colors = registrationTextFieldColors()
            )
            if (message != null) {
                Text(
                    text = message,
                    color = if (isSaved) Color(0xFF3A6B45) else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Button(
                onClick = onSaveRequested,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving && !isSaved,
                colors = ButtonDefaults.buttonColors(containerColor = OrangeColor)
            ) {
                Text(if (isSaving) "Guardando..." else "Guardar producto")
            }
            if (isSaved) {
                OutlinedButton(
                    onClick = onShowProduct,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangeColor)
                ) {
                    Text("Mostrar producto")
                }
            }
            OutlinedButton(
                onClick = onScanAnotherCode,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = OrangeColor)
            ) {
                Text("Escanear otro codigo")
            }
        }
    }
}

@Composable
private fun registrationTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = OrangeColor,
    focusedLabelColor = OrangeColor,
    cursorColor = OrangeColor
)
