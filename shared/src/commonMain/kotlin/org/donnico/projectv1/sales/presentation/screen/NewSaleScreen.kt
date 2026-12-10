package org.donnico.projectv1.sales.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import donnico.shared.generated.resources.*
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSearchField
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.presentation.viewmodel.SalesEvent
import org.donnico.projectv1.sales.presentation.viewmodel.SalesViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun NewSaleScreen(
    viewModel: SalesViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize().background(DonNicoColors.Background),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(DonNicoSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
        ) {
            item {
                DonNicoHeader(
                    title = stringResource(Res.string.home_sale),
                    subtitle = stringResource(Res.string.sale_subtitle),
                )
            }

            state.errorMessage?.let { message ->
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                    ) {
                        DonNicoMessage(
                            message = saleErrorText(message),
                            status = DonNicoStatus.Error,
                        )
                        TextButton(
                            onClick = { viewModel.onEvent(SalesEvent.DismissMessageClicked) },
                        ) {
                            Text(
                                text = stringResource(Res.string.stock_dismiss_error),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            if (state.saleSuccess) {
                item {
                    DonNicoMessage(
                        message = stringResource(
                            Res.string.sale_completed,
                            formatAmount(state.lastCompletedTotal ?: 0.0),
                        ),
                        status = DonNicoStatus.Success,
                    )
                }
            }

            item {
                DonNicoCard(
                    modifier = Modifier.fillMaxWidth(),
                    header = {
                        Text(
                            text = stringResource(Res.string.sale_search_heading),
                            style = MaterialTheme.typography.labelMedium,
                            color = DonNicoColors.TextMuted,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
                    ) {
                        DonNicoSearchField(
                            value = state.searchQuery,
                            onValueChange = {
                                viewModel.onEvent(SalesEvent.SearchQueryChanged(it))
                            },
                            label = "",
                            placeholder = stringResource(Res.string.stock_model_hint),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (state.searchQuery.isNotBlank()) {
                            if (state.filteredProducts.isEmpty()) {
                                Text(
                                    text = stringResource(Res.string.product_empty),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DonNicoColors.TextMuted,
                                    modifier = Modifier.padding(vertical = DonNicoSpacing.Small),
                                )
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth()
                                        .clip(MaterialTheme.shapes.small)
                                        .background(DonNicoColors.Field)
                                        .padding(DonNicoSpacing.Small),
                                    verticalArrangement = Arrangement.spacedBy(
                                        DonNicoSpacing.ExtraSmall,
                                    ),
                                ) {
                                    state.filteredProducts.take(5).forEach { product ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth()
                                                .clip(MaterialTheme.shapes.extraSmall)
                                                .clickable {
                                                    viewModel.onEvent(
                                                        SalesEvent.AddProductToCart(product),
                                                    )
                                                }
                                                .padding(DonNicoSpacing.Small),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = product.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = DonNicoColors.Text,
                                                )
                                                Text(
                                                    text = stringResource(
                                                        Res.string.sale_stock_and_price,
                                                        product.stock,
                                                        formatAmount(product.price),
                                                    ),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = DonNicoColors.TextMuted,
                                                )
                                            }

                                            Surface(
                                                shape = MaterialTheme.shapes.extraSmall,
                                                color = DonNicoColors.Brand,
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.sale_add),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(
                                                        horizontal = 10.dp,
                                                        vertical = 4.dp,
                                                    ),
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

            item {
                DonNicoCard(
                    modifier = Modifier.fillMaxWidth(),
                    header = {
                        Text(
                            text = stringResource(Res.string.sale_summary),
                            style = MaterialTheme.typography.titleMedium,
                            color = DonNicoColors.Text,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
                    ) {
                        if (state.cartItems.isNotEmpty()) {
                            HorizontalDivider(color = DonNicoColors.Border, thickness = 1.dp)

                            Column(
                                verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
                            ) {
                                state.cartItems.forEach { item ->
                                    CartItemCard(
                                        item = item,
                                        onIncrement = {
                                            viewModel.onEvent(
                                                SalesEvent.IncrementCartItem(item.product.id),
                                            )
                                        },
                                        onDecrement = {
                                            viewModel.onEvent(
                                                SalesEvent.DecrementCartItem(item.product.id),
                                            )
                                        },
                                        onRemove = {
                                            viewModel.onEvent(
                                                SalesEvent.RemoveCartItem(item.product.id),
                                            )
                                        },
                                    )
                                }
                            }

                            HorizontalDivider(color = DonNicoColors.Border, thickness = 1.dp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.sale_subtotal),
                                style = MaterialTheme.typography.bodyMedium,
                                color = DonNicoColors.TextMuted,
                            )
                            Text(
                                text = "Bs ${formatAmount(state.subtotal)}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DonNicoColors.Text,
                            )
                        }

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                        ) {
                            Text(
                                text = stringResource(Res.string.sale_discount),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = DonNicoColors.TextMuted,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                            ) {
                                DiscountModeButton(
                                    label = stringResource(Res.string.sale_discount_percentage),
                                    selected = state.discountIsPercentage,
                                    onClick = {
                                        viewModel.onEvent(SalesEvent.DiscountTypeSelected(true))
                                    },
                                    enabled = !state.isSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                                DiscountModeButton(
                                    label = stringResource(Res.string.sale_discount_fixed),
                                    selected = !state.discountIsPercentage,
                                    onClick = {
                                        viewModel.onEvent(SalesEvent.DiscountTypeSelected(false))
                                    },
                                    enabled = !state.isSubmitting,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                DonNicoTextField(
                                    value = state.discountInput,
                                    onValueChange = {
                                        viewModel.onEvent(SalesEvent.DiscountInputChanged(it))
                                    },
                                    label = "",
                                    placeholder = "0",
                                    modifier = Modifier.weight(1f),
                                    enabled = !state.isSubmitting,
                                )
                                Text(
                                    text = if (state.discountIsPercentage) "%" else "Bs",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = DonNicoColors.Text,
                                )
                            }

                            if (state.discountAmount > 0.0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.sale_discount_applied),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DonNicoColors.Brand,
                                    )
                                    Text(
                                        text = "- Bs ${formatAmount(state.discountAmount)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DonNicoColors.Brand,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = DonNicoColors.Text, thickness = 2.dp)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(Res.string.sale_total),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = DonNicoColors.Text,
                            )
                            Text(
                                text = "Bs ${formatAmount(state.total)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = DonNicoColors.Brand,
                            )
                        }

                        val isCartEmpty = state.cartItems.isEmpty()

                        DonNicoPrimaryButton(
                            label = if (isCartEmpty) {
                                stringResource(Res.string.sale_charge)
                            } else {
                                stringResource(
                                    Res.string.sale_charge_total,
                                    formatAmount(state.total),
                                )
                            },
                            onClick = { viewModel.onEvent(SalesEvent.CheckoutClicked) },
                            modifier = Modifier.fillMaxWidth(),
                            loading = state.isSubmitting,
                            enabled = !state.isSubmitting && !isCartEmpty,
                        )

                        DonNicoSecondaryButton(
                            label = stringResource(Res.string.sale_cancel),
                            onClick = { viewModel.onEvent(SalesEvent.CancelSaleClicked) },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = !state.isSubmitting,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscountModeButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier,
) {
    if (selected) {
        DonNicoPrimaryButton(label = label, onClick = onClick, enabled = enabled, modifier = modifier)
    } else {
        DonNicoSecondaryButton(label = label, onClick = onClick, enabled = enabled, modifier = modifier)
    }
}

@Composable
private fun CartItemCard(
    item: CartItem,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.product.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = DonNicoColors.Text,
                modifier = Modifier.weight(1f),
            )

            IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                Text(
                    text = "×",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DonNicoColors.OnErrorContainer,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(32.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable(onClick = onDecrement),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = DonNicoColors.Field,
                    border = BorderStroke(1.dp, DonNicoColors.Border),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "-",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = DonNicoColors.Text,
                        )
                    }
                }

                Text(
                    text = item.quantity.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = DonNicoColors.Text,
                    modifier = Modifier.padding(horizontal = DonNicoSpacing.ExtraSmall),
                )

                Surface(
                    modifier = Modifier.size(32.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .clickable(onClick = onIncrement),
                    shape = MaterialTheme.shapes.extraSmall,
                    color = DonNicoColors.Field,
                    border = BorderStroke(1.dp, DonNicoColors.Border),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = DonNicoColors.Text,
                        )
                    }
                }
            }

            Text(
                text = "Bs ${formatAmount(item.subtotal)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = DonNicoColors.Text,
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

private val saleStockErrorPattern = Regex(
    """Stock insuficiente para (.+) \(Disponible: (\d+)(?:, Requerido: (\d+))?\)""",
)

@Composable
private fun saleErrorText(message: String): String {
    val stockError = saleStockErrorPattern.matchEntire(message)

    if (stockError != null) {
        val (productName, available, required) = stockError.destructured

        return if (required.isEmpty()) {
            stringResource(Res.string.sale_error_stock_available, productName, available)
        } else {
            stringResource(Res.string.sale_error_stock_required, productName, available, required)
        }
    }

    val invalidQuantityPrefix = "Cantidad inválida para "

    return when {
        message == "El carrito está vacío" ->
            stringResource(Res.string.sale_error_empty_cart)

        message == "Vendedor no válido" ->
            stringResource(Res.string.sale_error_invalid_seller)

        message.startsWith(invalidQuantityPrefix) ->
            stringResource(
                Res.string.sale_error_invalid_quantity,
                message.removePrefix(invalidQuantityPrefix),
            )

        message.startsWith("Error al cargar productos:") ->
            stringResource(Res.string.sale_error_load_products)

        else -> stringResource(Res.string.sale_error_checkout)
    }
}