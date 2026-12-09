package org.donnico.projectv1.sales.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSearchField
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DonNicoColors.Background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(DonNicoSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
        ) {
            // Header
            item {
                DonNicoHeader(
                    title = "Nueva Venta",
                    subtitle = "Registrar una transacción",
                )
            }

            // Success or Error Banner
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
                            message = "Venta registrada • Bs ${formatAmount(state.lastCompletedTotal ?: 0.0)} • Método: $paymentLabel",
                            status = DonNicoStatus.Success,
                        )
                        TextButton(onClick = { viewModel.onEvent(SalesEvent.DismissMessageClicked) }) {
                            Text("Aceptar / Nueva venta", color = DonNicoColors.Brand, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Card 1 — Buscador de calzado
            item {
                DonNicoCard(
                    modifier = Modifier.fillMaxWidth(),
                    header = {
                        Text(
                            text = "BUSCAR CALZADO",
                            style = MaterialTheme.typography.labelMedium,
                            color = DonNicoColors.TextMuted,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
                        DonNicoSearchField(
                            value = state.searchQuery,
                            onValueChange = { viewModel.onEvent(SalesEvent.SearchQueryChanged(it)) },
                            label = "",
                            placeholder = "Buscar modelo de zapato...",
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Dropdown matches only if searchQuery is not blank
                        if (state.searchQuery.isNotBlank()) {
                            if (state.filteredProducts.isEmpty()) {
                                Text(
                                    text = "No se encontraron calzados",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DonNicoColors.TextMuted,
                                    modifier = Modifier.padding(vertical = DonNicoSpacing.Small)
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.small)
                                        .background(DonNicoColors.Field)
                                        .padding(DonNicoSpacing.Small),
                                    verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)
                                ) {
                                    state.filteredProducts.take(5).forEach { product ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(MaterialTheme.shapes.extraSmall)
                                                .clickable {
                                                    viewModel.onEvent(SalesEvent.AddProductToCart(product))
                                                }
                                                .padding(horizontal = DonNicoSpacing.Small, vertical = DonNicoSpacing.Small),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(product.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = DonNicoColors.Text)
                                                Text("Stock: ${product.stock} | Bs ${formatAmount(product.price)}", style = MaterialTheme.typography.bodySmall, color = DonNicoColors.TextMuted)
                                            }
                                            Surface(
                                                shape = MaterialTheme.shapes.extraSmall,
                                                color = DonNicoColors.Brand
                                            ) {
                                                Text(
                                                    text = "Agregar",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Card 2 — Resumen
            item {
                DonNicoCard(
                    modifier = Modifier.fillMaxWidth(),
                    header = {
                        Text(
                            text = "Resumen",
                            style = MaterialTheme.typography.titleMedium,
                            color = DonNicoColors.Text,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large)) {
                        if (state.cartItems.isNotEmpty()) {
                            HorizontalDivider(color = DonNicoColors.Border, thickness = 1.dp)

                            Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
                                state.cartItems.forEach { item ->
                                    CartItemCard(
                                        item = item,
                                        onIncrement = { viewModel.onEvent(SalesEvent.IncrementCartItem(item.product.id)) },
                                        onDecrement = { viewModel.onEvent(SalesEvent.DecrementCartItem(item.product.id)) },
                                        onRemove = { viewModel.onEvent(SalesEvent.RemoveCartItem(item.product.id)) }
                                    )
                                }
                            }

                            HorizontalDivider(color = DonNicoColors.Border, thickness = 1.dp)
                        }

                        // Subtotal Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Subtotal", style = MaterialTheme.typography.bodyMedium, color = DonNicoColors.TextMuted)
                            Text("Bs ${formatAmount(state.subtotal)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = DonNicoColors.Text)
                        }

                        // Discount Block with Dropdown (% / Bs)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)
                        ) {
                            Text("DESCUENTO", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DonNicoColors.TextMuted)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                var discountDropdownExpanded by remember { mutableStateOf(false) }
                                val isPercentage = state.discountType is DiscountType.Percentage
                                val selectedDiscountLabel = if (isPercentage) "%" else "Bs"

                                Box {
                                    Surface(
                                        modifier = Modifier
                                            .width(80.dp)
                                            .height(56.dp)
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { discountDropdownExpanded = true },
                                        shape = MaterialTheme.shapes.small,
                                        color = DonNicoColors.Field,
                                        border = BorderStroke(1.dp, DonNicoColors.Border)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = DonNicoSpacing.Small),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = selectedDiscountLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = DonNicoColors.Text
                                            )
                                            Text(
                                                text = "▾",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = DonNicoColors.TextMuted
                                            )
                                        }
                                    }

                                    DropdownMenu(
                                        expanded = discountDropdownExpanded,
                                        onDismissRequest = { discountDropdownExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "%",
                                                    fontWeight = if (isPercentage) FontWeight.Bold else FontWeight.Normal,
                                                    color = DonNicoColors.Text
                                                )
                                            },
                                            onClick = {
                                                viewModel.onEvent(SalesEvent.DiscountTypeSelected(true))
                                                discountDropdownExpanded = false
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "Bs",
                                                    fontWeight = if (!isPercentage) FontWeight.Bold else FontWeight.Normal,
                                                    color = DonNicoColors.Text
                                                )
                                            },
                                            onClick = {
                                                viewModel.onEvent(SalesEvent.DiscountTypeSelected(false))
                                                discountDropdownExpanded = false
                                            }
                                        )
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
                                    Text("Descuento aplicado", style = MaterialTheme.typography.bodySmall, color = DonNicoColors.Brand)
                                    Text("- Bs ${formatAmount(state.discountAmount)}", style = MaterialTheme.typography.bodySmall, color = DonNicoColors.Brand, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        // Thick Divider before Total
                        HorizontalDivider(color = DonNicoColors.Text, thickness = 2.dp)

                        // Total Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Total", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = DonNicoColors.Text)
                            Text("Bs ${formatAmount(state.total)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = DonNicoColors.Brand)
                        }

                        // Payment Method Selector
                        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
                            Text("MÉTODO DE PAGO", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = DonNicoColors.TextMuted)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)
                            ) {
                                PaymentMethod.entries.forEach { method ->
                                    val isSelected = state.paymentMethod == method
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable { viewModel.onEvent(SalesEvent.PaymentMethodChanged(method)) },
                                        shape = MaterialTheme.shapes.small,
                                        color = if (isSelected) DonNicoColors.Brand.copy(alpha = 0.15f) else DonNicoColors.Field,
                                        border = BorderStroke(1.dp, if (isSelected) DonNicoColors.Brand else DonNicoColors.Border)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = DonNicoSpacing.Small),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (method) {
                                                    PaymentMethod.CASH -> "Efectivo"
                                                    PaymentMethod.CARD -> "Tarjeta"
                                                    PaymentMethod.TRANSFER -> "Transferencia"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) DonNicoColors.Text else DonNicoColors.TextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(DonNicoSpacing.ExtraSmall))

                        // Action Buttons
                        val isCartEmpty = state.cartItems.isEmpty()
                        DonNicoPrimaryButton(
                            label = if (isCartEmpty) "Cobrar" else "Cobrar Bs ${formatAmount(state.total)}",
                            onClick = { viewModel.onEvent(SalesEvent.CheckoutClicked) },
                            modifier = Modifier.fillMaxWidth(),
                            loading = state.isSubmitting,
                            enabled = !isCartEmpty
                        )

                        DonNicoSecondaryButton(
                            label = "Cancelar Venta",
                            onClick = { viewModel.onEvent(SalesEvent.CancelSaleClicked) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = item.product.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = DonNicoColors.Text,
                modifier = Modifier.weight(1f)
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(28.dp)
            ) {
                Text(
                    text = "×",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DonNicoColors.OnErrorContainer
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable(onClick = onDecrement),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = DonNicoColors.Field,
                    border = BorderStroke(1.dp, DonNicoColors.Border)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("-", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = DonNicoColors.Text)
                    }
                }

                Text(
                    text = "${item.quantity}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = DonNicoColors.Text,
                    modifier = Modifier.padding(horizontal = DonNicoSpacing.ExtraSmall)
                )

                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable(onClick = onIncrement),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = DonNicoColors.Field,
                    border = BorderStroke(1.dp, DonNicoColors.Border)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("+", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = DonNicoColors.Text)
                    }
                }
            }

            Text(
                text = "Bs ${formatAmount(item.subtotal)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = DonNicoColors.Text
            )
        }
    }
}

private fun formatAmount(value: Double): String {
    val intPart = value.toLong()
    val decPart = ((value - intPart) * 100).toLong().let { kotlin.math.abs(it) }
    val decStr = if (decPart < 10) "0$decPart" else "$decPart"
    return "$intPart,$decStr"
}
