package org.donnico.projectv1.sales.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSearchField
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType
import org.donnico.projectv1.sales.domain.model.PaymentMethod
import org.donnico.projectv1.sales.presentation.viewmodel.SalesEvent
import org.donnico.projectv1.sales.presentation.viewmodel.SalesViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NewSaleScreen(
    viewModel: SalesViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
    ) {
        item {
            DonNicoHeader(
                title = "Nueva Venta",
                subtitle = "Registrar una transacción",
            )
        }

        if (state.errorMessage != null) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
                    DonNicoMessage(
                        message = state.errorMessage.orEmpty(),
                        status = DonNicoStatus.Error,
                    )
                    TextButton(onClick = { viewModel.onEvent(SalesEvent.DismissMessageClicked) }) {
                        Text("Descartar error", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        if (state.saleSuccess) {
            item {
                val paymentLabel = when (state.lastCompletedPaymentMethod) {
                    PaymentMethod.CASH -> "Efectivo"
                    PaymentMethod.CARD -> "Tarjeta"
                    PaymentMethod.TRANSFER -> "Transferencia"
                    null -> "Efectivo"
                }
                Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
                    DonNicoMessage(
                        message = "Venta registrada • Bs ${state.lastCompletedTotal ?: 0.0} • Método: $paymentLabel",
                        status = DonNicoStatus.Success,
                    )
                    TextButton(onClick = { viewModel.onEvent(SalesEvent.DismissMessageClicked) }) {
                        Text("Aceptar / Nueva venta", color = DonNicoColors.Action)
                    }
                }
            }
        }

        // Search Section ("BUSCAR CALZADO")
        item {
            DonNicoCard(
                modifier = Modifier.fillMaxWidth(),
                header = {
                    Text("BUSCAR CALZADO", style = MaterialTheme.typography.titleMedium)
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
                    DonNicoSearchField(
                        value = state.searchQuery,
                        onValueChange = { viewModel.onEvent(SalesEvent.SearchQueryChanged(it)) },
                        label = "Buscar",
                        placeholder = "Buscar modelo de zapato...",
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (state.filteredProducts.isEmpty()) {
                        DonNicoEmptyState("No se encontraron productos")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                            state.filteredProducts.take(5).forEach { product ->
                                ProductSearchItemRow(
                                    product = product,
                                    onAdd = { viewModel.onEvent(SalesEvent.AddProductToCart(product)) }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Summary / Cart Section ("RESUMEN")
        item {
            DonNicoCard(
                modifier = Modifier.fillMaxWidth(),
                header = {
                    Text("RESUMEN", style = MaterialTheme.typography.titleMedium)
                }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
                    if (state.cartItems.isEmpty()) {
                        DonNicoEmptyState("El carrito está vacío")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                            state.cartItems.forEach { item ->
                                CartItemRow(
                                    item = item,
                                    onIncrement = { viewModel.onEvent(SalesEvent.IncrementCartItem(item.product.id)) },
                                    onDecrement = { viewModel.onEvent(SalesEvent.DecrementCartItem(item.product.id)) },
                                    onRemove = { viewModel.onEvent(SalesEvent.RemoveCartItem(item.product.id)) }
                                )
                            }
                        }
                    }

                    // Totals & Discount
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Subtotal", style = MaterialTheme.typography.bodyLarge)
                            Text("Bs ${state.subtotal}", style = MaterialTheme.typography.bodyLarge)
                        }

                        // Discount Block ("DESCUENTO")
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)
                        ) {
                            Text("DESCUENTO", style = MaterialTheme.typography.labelMedium, color = DonNicoColors.TextMuted)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val isPercentage = state.discountType is DiscountType.Percentage || state.discountType is DiscountType.None && true
                                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
                                    OutlinedButton(
                                        onClick = { viewModel.onEvent(SalesEvent.DiscountTypeSelected(true)) },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (isPercentage) DonNicoColors.Action.copy(alpha = 0.1f) else DonNicoColors.Surface
                                        )
                                    ) {
                                        Text("%")
                                    }
                                    OutlinedButton(
                                        onClick = { viewModel.onEvent(SalesEvent.DiscountTypeSelected(false)) },
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = if (!isPercentage) DonNicoColors.Action.copy(alpha = 0.1f) else DonNicoColors.Surface
                                        )
                                    ) {
                                        Text("Bs")
                                    }
                                }
                                DonNicoTextField(
                                    value = state.discountInput,
                                    onValueChange = { viewModel.onEvent(SalesEvent.DiscountInputChanged(it)) },
                                    label = "",
                                    placeholder = "0",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (state.discountAmount > 0.0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Descuento aplicado", color = DonNicoColors.Action)
                                    Text("- Bs ${state.discountAmount}", color = DonNicoColors.Action)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total", style = MaterialTheme.typography.titleLarge)
                            Text("Bs ${state.total}", style = MaterialTheme.typography.titleLarge, color = DonNicoColors.Action)
                        }
                    }

                    // Payment Method Selector
                    Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
                        Text("MÉTODO DE PAGO", style = MaterialTheme.typography.labelMedium, color = DonNicoColors.TextMuted)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)
                        ) {
                            PaymentMethod.entries.forEach { method ->
                                val isSelected = state.paymentMethod == method
                                OutlinedButton(
                                    onClick = { viewModel.onEvent(SalesEvent.PaymentMethodChanged(method)) },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isSelected) DonNicoColors.Action.copy(alpha = 0.15f) else DonNicoColors.Surface
                                    )
                                ) {
                                    Text(
                                        text = when (method) {
                                            PaymentMethod.CASH -> "Efectivo"
                                            PaymentMethod.CARD -> "Tarjeta"
                                            PaymentMethod.TRANSFER -> "Transferencia"
                                        },
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    // Action Buttons ("Cobrar" / "Cancelar Venta")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)
                    ) {
                        DonNicoSecondaryButton(
                            label = "Cancelar Venta",
                            onClick = { viewModel.onEvent(SalesEvent.CancelSaleClicked) },
                            modifier = Modifier.weight(1f)
                        )
                        val cobrarLabel = if (state.cartItems.isEmpty()) "Cobrar" else "Cobrar Bs ${state.total}"
                        DonNicoPrimaryButton(
                            label = cobrarLabel,
                            onClick = { viewModel.onEvent(SalesEvent.CheckoutClicked) },
                            modifier = Modifier.weight(1f),
                            loading = state.isSubmitting,
                            enabled = state.cartItems.isNotEmpty()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProductSearchItemRow(product: Product, onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(product.name, style = MaterialTheme.typography.bodyLarge)
            Text("Stock: ${product.stock} | Bs ${product.price}", style = MaterialTheme.typography.bodySmall, color = DonNicoColors.TextMuted)
        }
        DonNicoPrimaryButton(
            label = "Agregar",
            onClick = onAdd,
            enabled = product.stock > 0
        )
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(item.product.name, style = MaterialTheme.typography.bodyMedium)
            Text("Bs ${item.unitPrice} c/u", style = MaterialTheme.typography.bodySmall, color = DonNicoColors.TextMuted)
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(onClick = onDecrement) { Text("-") }
            Text("${item.quantity}", style = MaterialTheme.typography.bodyMedium)
            OutlinedButton(onClick = onIncrement) { Text("+") }
            Text("Bs ${item.subtotal}", style = MaterialTheme.typography.bodyMedium, color = DonNicoColors.Action)
            TextButton(onClick = onRemove) {
                Text("✕", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
