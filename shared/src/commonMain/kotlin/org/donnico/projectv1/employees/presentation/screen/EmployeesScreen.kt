package org.donnico.projectv1.employees.presentation.screen

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.designsystem.components.DonNicoBadge
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoLoadingIndicator
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.theme.DonNicoCodeStyle
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.employees.domain.model.EmployeeRules
import org.donnico.projectv1.employees.presentation.viewmodel.EmployeesEvent
import org.donnico.projectv1.employees.presentation.viewmodel.EmployeesState
import org.donnico.projectv1.employees.presentation.viewmodel.EmployeesViewModel
import org.koin.compose.viewmodel.koinViewModel

private val AvatarSize = 40.dp

@Composable
fun EmployeesScreen(viewModel: EmployeesViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()

    if (!state.isAdmin) {
        Box(Modifier.fillMaxSize().padding(DonNicoSpacing.Large)) {
            DonNicoCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues()) {
                DonNicoEmptyState(EmployeeRules.ADMIN_ONLY_MESSAGE)
            }
        }
        return
    }

    EmployeesList(state = state, onEvent = viewModel::emitEvent)
    state.form?.let { EmployeeFormDialog(form = it, onEvent = viewModel::emitEvent) }
}

@Composable
private fun EmployeesList(state: EmployeesState, onEvent: (EmployeesEvent) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
    ) {
        item {
            DonNicoHeader(
                title = "Gestión de empleados",
                subtitle = "${state.employees.size} empleados registrados",
                action = { DonNicoPrimaryButton("+ Agregar", onClick = { onEvent(EmployeesEvent.AddClicked) }) },
            )
        }
        state.message?.let { item { DonNicoMessage(it, DonNicoStatus.Success) } }
        state.error?.let { item { DonNicoMessage(it, DonNicoStatus.Error) } }

        when {
            state.isLoading && state.employees.isEmpty() -> item {
                DonNicoCard(Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DonNicoLoadingIndicator()
                        Text("Cargando empleados…", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            state.employees.isEmpty() -> item {
                DonNicoCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues()) {
                    DonNicoEmptyState("No hay empleados registrados aún")
                }
            }
            else -> items(state.employees, key = { it.username }) { employee ->
                EmployeeRow(
                    employee = employee,
                    confirmingDeactivation = state.pendingDeactivation == employee.username,
                    onEvent = onEvent,
                )
            }
        }
    }
}

@Composable
private fun EmployeeRow(employee: User, confirmingDeactivation: Boolean, onEvent: (EmployeesEvent) -> Unit) {
    DonNicoCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(AvatarSize).background(DonNicoColors.AccentContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = employee.name.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = DonNicoColors.OnAccentContainer,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                ) {
                    Text(employee.name, style = MaterialTheme.typography.titleMedium)
                    Text(employee.username, style = DonNicoCodeStyle, color = DonNicoColors.TextMuted)
                    Text(
                        text = "Alta: ${employee.createdAt}",
                        style = MaterialTheme.typography.bodySmall,
                        color = DonNicoColors.TextMuted,
                    )
                }
                DonNicoBadge(
                    label = if (employee.active) "Activo" else "Inactivo",
                    status = if (employee.active) DonNicoStatus.Success else DonNicoStatus.Error,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                DonNicoSecondaryButton(
                    label = "Editar",
                    onClick = { onEvent(EmployeesEvent.EditClicked(employee)) },
                    modifier = Modifier.weight(1f),
                )
                val toggle = { onEvent(EmployeesEvent.ToggleActiveClicked(employee)) }
                when {
                    !employee.active -> DonNicoSecondaryButton("Reactivar", toggle, Modifier.weight(1f))
                    confirmingDeactivation -> DonNicoPrimaryButton("Confirmar", toggle, Modifier.weight(1f))
                    else -> DonNicoSecondaryButton("Desactivar", toggle, Modifier.weight(1f))
                }
            }
        }
    }
}
