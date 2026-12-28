package org.donnico.projectv1.product.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.home_management
import donnico.shared.generated.resources.product_barcode_value
import donnico.shared.generated.resources.product_confirm
import donnico.shared.generated.resources.product_delete
import donnico.shared.generated.resources.product_edit
import donnico.shared.generated.resources.product_empty
import donnico.shared.generated.resources.product_error_delete
import donnico.shared.generated.resources.product_error_load
import donnico.shared.generated.resources.product_loading
import donnico.shared.generated.resources.product_model_count
import donnico.shared.generated.resources.product_search
import donnico.shared.generated.resources.product_search_hint
import donnico.shared.generated.resources.product_stock_pairs
import org.donnico.projectv1.designsystem.components.DonNicoBadge
import org.donnico.projectv1.core.format.formatBolivianos
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoLoadingIndicator
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoSearchField
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.theme.DonNicoCodeStyle
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.presentation.viewmodel.ProductManagementEvent
import org.donnico.projectv1.product.presentation.viewmodel.ProductManagementViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import donnico.shared.generated.resources.product_manually_added_description

@Composable
fun ProductManagementScreen(
    initialSearch: String,
    viewModel: ProductManagementViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(initialSearch) {
        viewModel.setSearch(initialSearch)
        viewModel.refresh()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
    ) {
        item {
            DonNicoHeader(
                title = stringResource(Res.string.home_management),
                subtitle = stringResource(Res.string.product_model_count, state.products.size),
            )
        }

        if (state.actionError != null) {
            item {
                DonNicoMessage(
                    stringResource(Res.string.product_error_delete),
                    DonNicoStatus.Error,
                )
            }
        }

        item {
            DonNicoSearchField(
                value = state.search,
                onValueChange = viewModel::setSearch,
                label = stringResource(Res.string.product_search),
                placeholder = stringResource(Res.string.product_search_hint),
                modifier = Modifier.fillMaxWidth(),
            )
        }

        when {
            state.isLoading -> item {
                DonNicoCard(Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DonNicoLoadingIndicator()
                        Text(
                            text = stringResource(Res.string.product_loading),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            state.error != null -> item {
                DonNicoMessage(
                    stringResource(Res.string.product_error_load),
                    DonNicoStatus.Error,
                )
            }

            state.filteredProducts.isEmpty() -> item {
                DonNicoCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues()) {
                    DonNicoEmptyState(stringResource(Res.string.product_empty))
                }
            }

            else -> items(state.filteredProducts, key = { it.id }) { product ->
                ProductRow(
                    product = product,
                    isDeletePending = state.pendingDeleteId == product.id,
                    onEvent = viewModel::emitEvent,
                )
            }
        }
    }

    state.form?.let { form -> ProductFormDialog(form, viewModel::emitEvent) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProductRow(
    product: Product,
    isDeletePending: Boolean,
    onEvent: (ProductManagementEvent) -> Unit,
) {
    val deleteLabel = if (isDeletePending) {
        Res.string.product_confirm
    } else {
        Res.string.product_delete
    }

    DonNicoCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
            Text(product.name, style = MaterialTheme.typography.titleMedium)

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

            Text(
                text = stringResource(Res.string.product_barcode_value, product.barcode),
                color = DonNicoColors.TextMuted,
                style = DonNicoCodeStyle,
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
            ) {
                Text(
                    text = formatBolivianos(product.price),
                    color = DonNicoColors.Action,
                    style = MaterialTheme.typography.titleMedium,
                )
                DonNicoBadge(
                    label = stringResource(Res.string.product_stock_pairs, product.stock),
                    status = if (product.stock > 0) DonNicoStatus.Success else DonNicoStatus.Accent,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                DonNicoSecondaryButton(
                    label = stringResource(Res.string.product_edit),
                    onClick = { onEvent(ProductManagementEvent.EditClicked(product)) },
                )
                DonNicoSecondaryButton(
                    label = stringResource(deleteLabel),
                    onClick = { onEvent(ProductManagementEvent.DeleteClicked(product.id)) },
                )
            }
        }
    }
}
