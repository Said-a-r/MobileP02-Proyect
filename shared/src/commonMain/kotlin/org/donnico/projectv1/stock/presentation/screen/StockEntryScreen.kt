package org.donnico.projectv1.stock.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.donnico.projectv1.designsystem.components.DonNicoBadge
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSearchField
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.stock.domain.model.StockGender
import org.donnico.projectv1.stock.domain.model.StockMovement
import org.donnico.projectv1.stock.presentation.viewmodel.StockEvent
import org.donnico.projectv1.stock.presentation.viewmodel.StockState
import org.donnico.projectv1.stock.presentation.viewmodel.StockViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StockEntryScreen(
    viewModel: StockViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.emitEvent(StockEvent.ScreenShown) }

    StockEntryContent(state = state, onEvent = viewModel::emitEvent)
}

/** Contenido sin ViewModel: permite probar la pantalla con un estado fijo. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StockEntryContent(
    state: StockState,
    onEvent: (StockEvent) -> Unit,
) {
    Box(modifier = Modifier.fillMaxSize().background(DonNicoColors.Background)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(DonNicoSpacing.Large),
            verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
        ) {
            item {
                DonNicoHeader(
                    title = "Entrada de Stock",
                    subtitle = "Registrar ingreso de calzado",
                )
            }

            state.errorMessage?.let { message ->
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
                        DonNicoMessage(message = message, status = DonNicoStatus.Error)
                        TextButton(onClick = { onEvent(StockEvent.DismissMessageClicked) }) {
                            Text("Descartar error", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            state.successMessage?.let { message ->
                item {
                    DonNicoMessage(message = message, status = DonNicoStatus.Success)
                }
            }

            item { EntryFormCard(state = state, onEvent = onEvent) }

            item {
                DonNicoCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp),
                    header = {
                        Text(
                            text = "MOVIMIENTOS REGISTRADOS",
                            style = MaterialTheme.typography.labelMedium,
                            color = DonNicoColors.TextMuted,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                ) {
                    if (state.movements.isEmpty()) {
                        DonNicoEmptyState(message = "No hay movimientos registrados aún")
                    }
                }
            }

            if (state.movements.isNotEmpty()) {
                items(state.movements, key = { it.id }) { movement ->
                    MovementRow(movement)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EntryFormCard(
    state: StockState,
    onEvent: (StockEvent) -> Unit,
) {
    DonNicoCard(
        modifier = Modifier.fillMaxWidth(),
        header = {
            Text(
                text = "REGISTRAR ENTRADA DE CALZADO",
                style = MaterialTheme.typography.labelMedium,
                color = DonNicoColors.TextMuted,
                fontWeight = FontWeight.Bold,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large)) {
            // Modelo de calzado
            DonNicoSearchField(
                value = state.searchQuery,
                onValueChange = { onEvent(StockEvent.SearchQueryChanged(it)) },
                label = "Modelo de calzado",
                placeholder = "Buscar modelo de zapato...",
                modifier = Modifier.fillMaxWidth(),
            )

            if (state.suggestions.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(DonNicoColors.Field)
                        .padding(DonNicoSpacing.Small),
                    verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                ) {
                    state.suggestions.forEach { product ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.extraSmall)
                                .clickable { onEvent(StockEvent.ProductSelected(product)) }
                                .padding(DonNicoSpacing.Small),
                        ) {
                            Text(
                                product.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DonNicoColors.Text,
                            )
                            Text(
                                "Stock actual: ${product.stock} pares",
                                style = MaterialTheme.typography.bodySmall,
                                color = DonNicoColors.TextMuted,
                            )
                        }
                    }
                }
            } else if (state.showNoResults) {
                Text(
                    text = "No se encontraron calzados",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DonNicoColors.TextMuted,
                )
            }

            state.selectedProduct?.let { product ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    color = DonNicoColors.Section,
                    border = BorderStroke(DonNicoDimensions.Border, DonNicoColors.Border),
                ) {
                    Column(
                        modifier = Modifier.padding(DonNicoSpacing.Medium),
                        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                    ) {
                        Text(
                            product.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DonNicoColors.Text,
                        )
                        Text(
                            "Stock total actual: ${product.stock} pares",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DonNicoColors.TextMuted,
                        )
                        state.resultingStock?.let { resulting ->
                            Text(
                                "Stock resultante: $resulting pares",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DonNicoColors.OnSuccessContainer,
                            )
                        }
                    }
                }
            }

            // Sección (género)
            Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                FieldLabel("Sección")
                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                    StockGender.entries.forEach { gender ->
                        SelectableChip(
                            label = gender.label,
                            selected = state.gender == gender,
                            onClick = { onEvent(StockEvent.GenderSelected(gender)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            // Talle
            Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                FieldLabel("Talle")
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                    verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                ) {
                    state.gender.sizes.forEach { size ->
                        SelectableChip(
                            label = size,
                            description = "Talle $size",
                            selected = state.size == size,
                            onClick = { onEvent(StockEvent.SizeSelected(size)) },
                            modifier = Modifier.size(width = 56.dp, height = DonNicoDimensions.TouchTarget),
                        )
                    }
                }
                if (state.size.isNotEmpty()) {
                    Text(
                        "Talle ${state.size} — ${state.gender.label}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DonNicoColors.Action,
                    )
                }
            }

            // Cantidad
            Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                FieldLabel("Cantidad de pares")
                Row(
                    horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DonNicoSecondaryButton(
                        label = "−",
                        onClick = { onEvent(StockEvent.QuantityDecremented) },
                        modifier = Modifier.semantics { contentDescription = "Disminuir cantidad" },
                    )
                    DonNicoTextField(
                        value = state.quantityInput,
                        onValueChange = { onEvent(StockEvent.QuantityChanged(it)) },
                        label = "Cantidad",
                        placeholder = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    DonNicoSecondaryButton(
                        label = "+",
                        onClick = { onEvent(StockEvent.QuantityIncremented) },
                        modifier = Modifier.semantics { contentDescription = "Aumentar cantidad" },
                    )
                }
            }

            DonNicoPrimaryButton(
                label = "Confirmar Entrada de Stock",
                onClick = { onEvent(StockEvent.SubmitClicked) },
                enabled = state.canSubmit,
                loading = state.isSubmitting,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = DonNicoColors.TextMuted,
        fontWeight = FontWeight.Bold,
    )
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String = label,
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minHeight = DonNicoDimensions.TouchTarget)
            .semantics {
                contentDescription = description
                this.selected = selected
            },
        shape = MaterialTheme.shapes.small,
        color = if (selected) DonNicoColors.Action else DonNicoColors.Field,
        contentColor = if (selected) DonNicoColors.OnAction else DonNicoColors.Text,
        border = BorderStroke(
            DonNicoDimensions.Border,
            if (selected) DonNicoColors.Action else DonNicoColors.ControlBorder,
        ),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(DonNicoSpacing.Small)) {
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun MovementRow(movement: StockMovement) {
    DonNicoCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
            ) {
                Text(
                    movement.productName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DonNicoColors.Text,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                    DonNicoBadge(label = movement.gender.label)
                    DonNicoBadge(label = "Talle ${movement.size}")
                }
                Text(
                    "${movement.userDisplayName} · ${formatMovementDate(movement.timestamp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DonNicoColors.TextMuted,
                )
            }
            DonNicoBadge(label = "+${pairsLabel(movement.quantity)}", status = DonNicoStatus.Success)
        }
    }
}
