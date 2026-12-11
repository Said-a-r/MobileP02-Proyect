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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import donnico.shared.generated.resources.*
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
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun StockEntryScreen(
    viewModel: StockViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.emitEvent(StockEvent.ScreenShown)
    }

    StockEntryContent(state = state, onEvent = viewModel::emitEvent)
}

/** Contenido sin ViewModel para probar la pantalla con un estado fijo. */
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
                    title = stringResource(Res.string.home_stock),
                    subtitle = stringResource(Res.string.stock_subtitle),
                )
            }

            state.errorMessage?.let { message ->
                item {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                    ) {
                        DonNicoMessage(
                            message = stockErrorText(message),
                            status = DonNicoStatus.Error,
                        )
                        TextButton(onClick = { onEvent(StockEvent.DismissMessageClicked) }) {
                            Text(
                                text = stringResource(Res.string.stock_dismiss_error),
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }
            }

            if (state.successMessage != null) {
                item {
                    DonNicoMessage(
                        message = stringResource(Res.string.stock_registered),
                        status = DonNicoStatus.Success,
                    )
                }
            }

            item {
                EntryFormCard(state = state, onEvent = onEvent)
            }

            item {
                DonNicoCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(0.dp),
                    header = {
                        Text(
                            text = stringResource(Res.string.stock_movements),
                            style = MaterialTheme.typography.labelMedium,
                            color = DonNicoColors.TextMuted,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                ) {
                    if (state.movements.isEmpty()) {
                        DonNicoEmptyState(message = stringResource(Res.string.stock_empty))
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
                text = stringResource(Res.string.stock_form_title),
                style = MaterialTheme.typography.labelMedium,
                color = DonNicoColors.TextMuted,
                fontWeight = FontWeight.Bold,
            )
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large)) {
            DonNicoSearchField(
                value = state.searchQuery,
                onValueChange = { onEvent(StockEvent.SearchQueryChanged(it)) },
                label = stringResource(Res.string.stock_model),
                placeholder = stringResource(Res.string.stock_model_hint),
                modifier = Modifier.fillMaxWidth(),
            )

            if (state.suggestions.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(DonNicoColors.Field)
                        .padding(DonNicoSpacing.Small),
                    verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                ) {
                    state.suggestions.forEach { product ->
                        Column(
                            modifier = Modifier.fillMaxWidth()
                                .clip(MaterialTheme.shapes.extraSmall)
                                .clickable { onEvent(StockEvent.ProductSelected(product)) }
                                .padding(DonNicoSpacing.Small),
                        ) {
                            Text(
                                text = product.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DonNicoColors.Text,
                            )
                            Text(
                                text = stringResource(Res.string.stock_current, product.stock),
                                style = MaterialTheme.typography.bodySmall,
                                color = DonNicoColors.TextMuted,
                            )
                        }
                    }
                }
            } else if (state.showNoResults) {
                Text(
                    text = stringResource(Res.string.product_empty),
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
                            text = product.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DonNicoColors.Text,
                        )
                        Text(
                            text = stringResource(Res.string.stock_current_total, product.stock),
                            style = MaterialTheme.typography.bodyMedium,
                            color = DonNicoColors.TextMuted,
                        )

                        state.resultingStock?.let { resulting ->
                            Text(
                                text = stringResource(Res.string.stock_resulting, resulting),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DonNicoColors.OnSuccessContainer,
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                FieldLabel(stringResource(Res.string.stock_section))

                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                    StockGender.entries.forEach { gender ->
                        SelectableChip(
                            label = stockGenderLabel(gender),
                            selected = state.gender == gender,
                            onClick = { onEvent(StockEvent.GenderSelected(gender)) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                FieldLabel(stringResource(Res.string.stock_size))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                    verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                ) {
                    state.gender.sizes.forEach { size ->
                        SelectableChip(
                            label = size,
                            description = stringResource(Res.string.stock_size_value, size),
                            selected = state.size == size,
                            onClick = { onEvent(StockEvent.SizeSelected(size)) },
                            modifier = Modifier.size(
                                width = 56.dp,
                                height = DonNicoDimensions.TouchTarget,
                            ),
                        )
                    }
                }

                if (state.size.isNotEmpty()) {
                    Text(
                        text = stringResource(
                            Res.string.stock_size_and_gender,
                            state.size,
                            stockGenderLabel(state.gender),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DonNicoColors.Action,
                    )
                }
            }

            val decreaseDescription = stringResource(Res.string.stock_decrease)
            val increaseDescription = stringResource(Res.string.stock_increase)

            Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                FieldLabel(stringResource(Res.string.stock_pair_quantity))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DonNicoSecondaryButton(
                        label = "−",
                        onClick = { onEvent(StockEvent.QuantityDecremented) },
                        modifier = Modifier.semantics { contentDescription = decreaseDescription },
                    )
                    DonNicoTextField(
                        value = state.quantityInput,
                        onValueChange = { onEvent(StockEvent.QuantityChanged(it)) },
                        label = stringResource(Res.string.stock_quantity),
                        placeholder = "0",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                    )
                    DonNicoSecondaryButton(
                        label = "+",
                        onClick = { onEvent(StockEvent.QuantityIncremented) },
                        modifier = Modifier.semantics { contentDescription = increaseDescription },
                    )
                }
            }

            DonNicoPrimaryButton(
                label = stringResource(Res.string.stock_confirm),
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
        modifier = modifier.defaultMinSize(minHeight = DonNicoDimensions.TouchTarget)
            .semantics {
                contentDescription = description
                this.selected = selected
            },
        shape = MaterialTheme.shapes.small,
        color = if (selected) DonNicoColors.Action else DonNicoColors.Field,
        contentColor = if (selected) DonNicoColors.OnAction else DonNicoColors.Text,
        border = BorderStroke(
            DonNicoDimensions.Border,
            if (selected) DonNicoColors.Border else DonNicoColors.ControlBorder,
        ),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(DonNicoSpacing.Small),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
            )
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
                    text = movement.productName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = DonNicoColors.Text,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                    DonNicoBadge(label = stockGenderLabel(movement.gender))
                    DonNicoBadge(
                        label = stringResource(Res.string.stock_size_value, movement.size),
                    )
                }

                Text(
                    text = "${movement.userDisplayName} · ${formatMovementDate(movement.timestamp)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DonNicoColors.TextMuted,
                )
            }

            DonNicoBadge(
                label = stringResource(Res.string.stock_movement_quantity, movement.quantity),
                status = DonNicoStatus.Success,
            )
        }
    }
}

@Composable
private fun stockGenderLabel(gender: StockGender): String {
    val label = when (gender) {
        StockGender.WOMEN -> Res.string.stock_gender_women
        StockGender.MEN -> Res.string.stock_gender_men
    }
    return stringResource(label)
}

@Composable
private fun stockErrorText(message: String): String {
    val limitPrefix = "La cantidad no puede superar "
    val limitSuffix = " pares por entrada"

    if (message.startsWith(limitPrefix) && message.endsWith(limitSuffix)) {
        val limit = message.removePrefix(limitPrefix).removeSuffix(limitSuffix)
        return stringResource(Res.string.stock_error_max_quantity, limit)
    }

    val resource = when {
        message == "Selecciona un modelo de calzado" -> Res.string.stock_error_model
        message == "Selecciona un talle" -> Res.string.stock_error_size
        message == "La cantidad debe ser mayor a cero" -> Res.string.stock_error_quantity
        message == "No hay una sesión activa" -> Res.string.stock_error_session
        message == "Usuario no válido" -> Res.string.stock_error_user
        message.startsWith("Talle no válido para ") -> Res.string.stock_error_invalid_size
        message.startsWith("Error al cargar movimientos:") -> Res.string.stock_error_movements
        message.startsWith("Error al cargar productos:") -> Res.string.stock_error_products
        else -> Res.string.stock_error_save
    }

    return stringResource(resource)
}