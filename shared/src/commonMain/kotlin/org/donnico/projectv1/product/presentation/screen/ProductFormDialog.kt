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
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.product_barcode_required
import donnico.shared.generated.resources.product_cancel
import donnico.shared.generated.resources.product_cost_price
import donnico.shared.generated.resources.product_description
import donnico.shared.generated.resources.product_edit_title
import donnico.shared.generated.resources.product_error_barcode
import donnico.shared.generated.resources.product_error_changed
import donnico.shared.generated.resources.product_error_cost
import donnico.shared.generated.resources.product_error_duplicate
import donnico.shared.generated.resources.product_error_name
import donnico.shared.generated.resources.product_error_price
import donnico.shared.generated.resources.product_error_save
import donnico.shared.generated.resources.product_error_stock
import donnico.shared.generated.resources.product_error_min_stock
import donnico.shared.generated.resources.product_name_required
import donnico.shared.generated.resources.product_sale_price
import donnico.shared.generated.resources.product_save_changes
import donnico.shared.generated.resources.product_stock
import donnico.shared.generated.resources.product_min_stock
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
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ProductFormDialog(
    form: ProductFormState,
    onEvent: (ProductManagementEvent) -> Unit,
) {
    Dialog(
        onDismissRequest = {
            if (!form.isSaving) onEvent(ProductManagementEvent.FormDismissed)
        },
    ) {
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
                    text = stringResource(Res.string.product_edit_title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )

                ProductFormFields(form, onEvent)

                form.error?.let { error ->
                    val message = when (error) {
                        "Ingresa el codigo de barras" -> Res.string.product_error_barcode
                        "Ingresa el nombre del producto" -> Res.string.product_error_name
                        "Ingresa un precio valido" -> Res.string.product_error_price
                        "Ingresa un costo valido" -> Res.string.product_error_cost
                        "Ingresa un stock valido" -> Res.string.product_error_stock
                        "Ingresa un stock minimo valido" -> Res.string.product_error_min_stock
                        "Este código ya está registrado" -> Res.string.product_error_duplicate
                        "El producto cambió; vuelve a abrirlo" -> Res.string.product_error_changed
                        else -> Res.string.product_error_save
                    }
                    DonNicoMessage(stringResource(message), DonNicoStatus.Error)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                    DonNicoSecondaryButton(
                        label = stringResource(Res.string.product_cancel),
                        onClick = { onEvent(ProductManagementEvent.FormDismissed) },
                        modifier = Modifier.weight(1f),
                        enabled = !form.isSaving,
                    )
                    DonNicoPrimaryButton(
                        label = stringResource(Res.string.product_save_changes),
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
private fun ProductFormFields(
    form: ProductFormState,
    onEvent: (ProductManagementEvent) -> Unit,
) {
    val decimal = KeyboardOptions(keyboardType = KeyboardType.Decimal)

    DonNicoTextField(
        value = form.barcode,
        onValueChange = { onEvent(ProductManagementEvent.BarcodeChanged(it)) },
        label = stringResource(Res.string.product_barcode_required),
    )
    DonNicoTextField(
        value = form.name,
        onValueChange = { onEvent(ProductManagementEvent.NameChanged(it)) },
        label = stringResource(Res.string.product_name_required),
    )
    DonNicoTextField(
        value = form.description,
        onValueChange = { onEvent(ProductManagementEvent.DescriptionChanged(it)) },
        label = stringResource(Res.string.product_description),
    )
    DonNicoTextField(
        value = form.price,
        onValueChange = { onEvent(ProductManagementEvent.PriceChanged(it)) },
        label = stringResource(Res.string.product_sale_price),
        keyboardOptions = decimal,
    )
    DonNicoTextField(
        value = form.costPrice,
        onValueChange = { onEvent(ProductManagementEvent.CostPriceChanged(it)) },
        label = stringResource(Res.string.product_cost_price),
        keyboardOptions = decimal,
    )
    DonNicoTextField(
        value = form.stock,
        onValueChange = { onEvent(ProductManagementEvent.StockChanged(it)) },
        label = stringResource(Res.string.product_stock),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    DonNicoTextField(
        value = form.minStock,
        onValueChange = { onEvent(ProductManagementEvent.MinStockChanged(it)) },
        label = stringResource(Res.string.product_min_stock),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
}
