package org.donnico.projectv1.product.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.window.Dialog
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.product.presentation.state.ProductFormState
import org.donnico.projectv1.product.presentation.viewmodel.ProductManagementEvent

@Composable
internal fun ProductFormDialog(form: ProductFormState, onEvent: (ProductManagementEvent) -> Unit) {
    Dialog(onDismissRequest = { if (!form.isSaving) onEvent(ProductManagementEvent.FormDismissed) }) {
        DonNicoCard(
            modifier = Modifier.widthIn(max = DonNicoDimensions.FormMaxWidth).fillMaxWidth(),
            contentPadding = PaddingValues(DonNicoSpacing.ExtraLarge),
            shape = MaterialTheme.shapes.extraLarge,
            shadowElevation = DonNicoDimensions.CardShadow,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
            ) {
                Text(
                    text = "Editar producto",
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
                ProductFormFields(form, onEvent)
                form.error?.let { DonNicoMessage(it, DonNicoStatus.Error) }
                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                    DonNicoSecondaryButton(
                        label = "Cancelar",
                        onClick = { onEvent(ProductManagementEvent.FormDismissed) },
                        modifier = Modifier.weight(1f),
                        enabled = !form.isSaving,
                    )
                    DonNicoPrimaryButton(
                        label = "Guardar cambios",
                        onClick = { onEvent(ProductManagementEvent.SaveClicked) },
                        modifier = Modifier.weight(1f),
                        loading = form.isSaving,
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductFormFields(form: ProductFormState, onEvent: (ProductManagementEvent) -> Unit) {
    val decimal = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    DonNicoTextField(
        value = form.barcode,
        onValueChange = { onEvent(ProductManagementEvent.BarcodeChanged(it)) },
        label = "CÓDIGO DE BARRAS *",
    )
    DonNicoTextField(
        value = form.name,
        onValueChange = { onEvent(ProductManagementEvent.NameChanged(it)) },
        label = "NOMBRE *",
    )
    DonNicoTextField(
        value = form.description,
        onValueChange = { onEvent(ProductManagementEvent.DescriptionChanged(it)) },
        label = "DESCRIPCIÓN",
    )
    DonNicoTextField(
        value = form.price,
        onValueChange = { onEvent(ProductManagementEvent.PriceChanged(it)) },
        label = "PRECIO DE VENTA (BS) *",
        keyboardOptions = decimal,
    )
    DonNicoTextField(
        value = form.costPrice,
        onValueChange = { onEvent(ProductManagementEvent.CostPriceChanged(it)) },
        label = "PRECIO DE COSTO (BS)",
        keyboardOptions = decimal,
    )
    DonNicoTextField(
        value = form.stock,
        onValueChange = { onEvent(ProductManagementEvent.StockChanged(it)) },
        label = "STOCK",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
