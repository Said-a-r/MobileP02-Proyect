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
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.employee_active
import donnico.shared.generated.resources.employee_add
import donnico.shared.generated.resources.employee_admin_only
import donnico.shared.generated.resources.employee_confirm
import donnico.shared.generated.resources.employee_count
import donnico.shared.generated.resources.employee_created
import donnico.shared.generated.resources.employee_created_at
import donnico.shared.generated.resources.employee_deactivate
import donnico.shared.generated.resources.employee_deactivated
import donnico.shared.generated.resources.employee_edit
import donnico.shared.generated.resources.employee_empty
import donnico.shared.generated.resources.employee_error_load
import donnico.shared.generated.resources.employee_error_operation
import donnico.shared.generated.resources.employee_inactive
import donnico.shared.generated.resources.employee_loading
import donnico.shared.generated.resources.employee_reactivate
import donnico.shared.generated.resources.employee_reactivated
import donnico.shared.generated.resources.employee_updated
import donnico.shared.generated.resources.home_employees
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
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private val AvatarSize = 40.dp

@Composable
fun EmployeesScreen(viewModel: EmployeesViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()

    if (!state.isAdmin) {
        Box(Modifier.fillMaxSize().padding(DonNicoSpacing.Large)) {
            DonNicoCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues()) {
                DonNicoEmptyState(stringResource(Res.string.employee_admin_only))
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
                title = stringResource(Res.string.home_employees),
                subtitle = stringResource(Res.string.employee_count, state.employees.size),
                action = {
                    DonNicoPrimaryButton(
                        label = stringResource(Res.string.employee_add),
                        onClick = { onEvent(EmployeesEvent.AddClicked) },
                    )
                },
            )
        }

        state.message?.let { message ->
            item { DonNicoMessage(employeeSuccessText(message), DonNicoStatus.Success) }
        }

        state.error?.let { error ->
            item {
                val resource = when (error) {
                    EmployeeRules.ADMIN_ONLY_MESSAGE -> Res.string.employee_admin_only
                    "No se pudieron cargar los empleados" -> Res.string.employee_error_load
                    else -> Res.string.employee_error_operation
                }
                DonNicoMessage(stringResource(resource), DonNicoStatus.Error)
            }
        }

        when {
            state.isLoading && state.employees.isEmpty() -> item {
                DonNicoCard(Modifier.fillMaxWidth()) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DonNicoLoadingIndicator()
                        Text(
                            text = stringResource(Res.string.employee_loading),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            state.employees.isEmpty() -> item {
                DonNicoCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues()) {
                    DonNicoEmptyState(stringResource(Res.string.employee_empty))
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
private fun EmployeeRow(
    employee: User,
    confirmingDeactivation: Boolean,
    onEvent: (EmployeesEvent) -> Unit,
) {
    DonNicoCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(AvatarSize)
                        .background(DonNicoColors.AccentContainer, CircleShape),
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
                        text = stringResource(Res.string.employee_created_at, employee.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = DonNicoColors.TextMuted,
                    )
                }

                val statusLabel = if (employee.active) {
                    Res.string.employee_active
                } else {
                    Res.string.employee_inactive
                }
                DonNicoBadge(
                    label = stringResource(statusLabel),
                    status = if (employee.active) DonNicoStatus.Success else DonNicoStatus.Error,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                DonNicoSecondaryButton(
                    label = stringResource(Res.string.employee_edit),
                    onClick = { onEvent(EmployeesEvent.EditClicked(employee)) },
                    modifier = Modifier.weight(1f),
                )

                val toggle = { onEvent(EmployeesEvent.ToggleActiveClicked(employee)) }

                when {
                    !employee.active -> DonNicoSecondaryButton(
                        label = stringResource(Res.string.employee_reactivate),
                        onClick = toggle,
                        modifier = Modifier.weight(1f),
                    )

                    confirmingDeactivation -> DonNicoPrimaryButton(
                        label = stringResource(Res.string.employee_confirm),
                        onClick = toggle,
                        modifier = Modifier.weight(1f),
                    )

                    else -> DonNicoSecondaryButton(
                        label = stringResource(Res.string.employee_deactivate),
                        onClick = toggle,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun employeeSuccessText(message: String): String {
    val createdPrefix = "Empleado creado. Ya puede ingresar como \""
    val deactivatedPrefix = "Se desactivó a "
    val reactivatedPrefix = "Se reactivó a "

    return when {
        message == "Empleado actualizado" ->
            stringResource(Res.string.employee_updated)

        message.startsWith(createdPrefix) ->
            stringResource(
                Res.string.employee_created,
                message.removePrefix(createdPrefix).removeSuffix("\"."),
            )

        message.startsWith(deactivatedPrefix) ->
            stringResource(
                Res.string.employee_deactivated,
                message.removePrefix(deactivatedPrefix),
            )

        message.startsWith(reactivatedPrefix) ->
            stringResource(
                Res.string.employee_reactivated,
                message.removePrefix(reactivatedPrefix),
            )

        else -> message
    }
}