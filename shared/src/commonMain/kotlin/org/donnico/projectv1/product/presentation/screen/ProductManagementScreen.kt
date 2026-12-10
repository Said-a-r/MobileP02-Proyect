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
import org.donnico.projectv1.designsystem.components.DonNicoBadge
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
import org.koin.compose.viewmodel.koinViewModel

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
                title = "Gestión de productos",
                subtitle = "${state.products.size} modelos registrados",
            )
        }
        state.actionError?.let { error ->
            item { DonNicoMessage(error, DonNicoStatus.Error) }
        }
        item {
            DonNicoSearchField(
                value = state.search,
                onValueChange = viewModel::setSearch,
                label = "Buscar producto",
                placeholder = "Nombre o código",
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
                        Text("Cargando productos…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            state.error != null -> item {
                DonNicoMessage(state.error.orEmpty(), DonNicoStatus.Error)
            }
            state.filteredProducts.isEmpty() -> item {
                DonNicoCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues()) {
                    DonNicoEmptyState("No se encontraron productos")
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
    DonNicoCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
            Text(product.name, style = MaterialTheme.typography.titleMedium)
            if (product.description.isNotBlank()) {
                Text(
                    text = product.description,
                    color = DonNicoColors.TextMuted,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Text(
                text = "Código ${product.barcode}",
                color = DonNicoColors.TextMuted,
                style = DonNicoCodeStyle,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
                verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
            ) {
                Text(
                    text = "Bs ${product.price}",
                    color = DonNicoColors.Action,
                    style = MaterialTheme.typography.titleMedium,
                )
                DonNicoBadge(
                    label = "${product.stock} pares",
                    status = if (product.stock > 0) DonNicoStatus.Success else DonNicoStatus.Accent,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                DonNicoSecondaryButton(
                    label = "Editar",
                    onClick = { onEvent(ProductManagementEvent.EditClicked(product)) },
                )
                DonNicoSecondaryButton(
                    label = if (isDeletePending) "Confirmar" else "Eliminar",
                    onClick = { onEvent(ProductManagementEvent.DeleteClicked(product.id)) },
                )
            }
        }
    }
}
