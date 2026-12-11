package org.donnico.projectv1.employees.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.Dialog
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.employee_add_title
import donnico.shared.generated.resources.employee_admin_only
import donnico.shared.generated.resources.employee_cancel
import donnico.shared.generated.resources.employee_create
import donnico.shared.generated.resources.employee_edit_title
import donnico.shared.generated.resources.employee_error_duplicate
import donnico.shared.generated.resources.employee_error_name_required
import donnico.shared.generated.resources.employee_error_password_short
import donnico.shared.generated.resources.employee_error_save
import donnico.shared.generated.resources.employee_error_username_required
import donnico.shared.generated.resources.employee_error_username_spaces
import donnico.shared.generated.resources.employee_full_name
import donnico.shared.generated.resources.employee_keep_password
import donnico.shared.generated.resources.employee_new_password
import donnico.shared.generated.resources.employee_password_minimum
import donnico.shared.generated.resources.employee_password_required
import donnico.shared.generated.resources.employee_save_changes
import donnico.shared.generated.resources.employee_username_readonly
import donnico.shared.generated.resources.employee_username_required
import donnico.shared.generated.resources.login_username
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoPasswordField
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoSecondaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoCodeStyle
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.employees.domain.model.EmployeeRules
import org.donnico.projectv1.employees.presentation.viewmodel.EmployeeFormState
import org.donnico.projectv1.employees.presentation.viewmodel.EmployeesEvent
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun EmployeeFormDialog(
    form: EmployeeFormState,
    onEvent: (EmployeesEvent) -> Unit,
) {
    val title = if (form.isEditing) {
        Res.string.employee_edit_title
    } else {
        Res.string.employee_add_title
    }
    val submitLabel = if (form.isEditing) {
        Res.string.employee_save_changes
    } else {
        Res.string.employee_create
    }

    Dialog(onDismissRequest = { if (!form.isSaving) onEvent(EmployeesEvent.FormDismissed) }) {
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
                    text = stringResource(title),
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )

                EmployeeFormFields(form, onEvent)

                form.error?.let { error ->
                    DonNicoMessage(
                        employeeFormErrorText(error, form.username.trim().lowercase()),
                        DonNicoStatus.Error,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                    DonNicoSecondaryButton(
                        label = stringResource(Res.string.employee_cancel),
                        onClick = { onEvent(EmployeesEvent.FormDismissed) },
                        modifier = Modifier.weight(1f),
                        enabled = !form.isSaving,
                    )
                    DonNicoPrimaryButton(
                        label = stringResource(submitLabel),
                        onClick = { onEvent(EmployeesEvent.SaveClicked) },
                        modifier = Modifier.weight(1f),
                        loading = form.isSaving,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmployeeFormFields(
    form: EmployeeFormState,
    onEvent: (EmployeesEvent) -> Unit,
) {
    DonNicoTextField(
        value = form.name,
        onValueChange = { onEvent(EmployeesEvent.NameChanged(it)) },
        label = stringResource(Res.string.employee_full_name),
        placeholder = "Said García",
    )

    if (form.isEditing) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
            Text(
                text = stringResource(Res.string.login_username),
                style = MaterialTheme.typography.labelMedium,
                color = DonNicoColors.TextMuted,
            )
            Text(form.username, style = DonNicoCodeStyle)
            Text(
                text = stringResource(Res.string.employee_username_readonly),
                style = MaterialTheme.typography.bodySmall,
                color = DonNicoColors.TextMuted,
            )
        }
    } else {
        DonNicoTextField(
            value = form.username,
            onValueChange = { onEvent(EmployeesEvent.UsernameChanged(it)) },
            label = stringResource(Res.string.employee_username_required),
            placeholder = "said.garcia",
        )
    }

    val passwordLabel = if (form.isEditing) {
        Res.string.employee_new_password
    } else {
        Res.string.employee_password_required
    }
    val passwordHint = if (form.isEditing) {
        stringResource(Res.string.employee_keep_password)
    } else {
        stringResource(Res.string.employee_password_minimum, EmployeeRules.MIN_PASSWORD_LENGTH)
    }

    DonNicoPasswordField(
        value = form.password,
        onValueChange = { onEvent(EmployeesEvent.PasswordChanged(it)) },
        label = stringResource(passwordLabel),
        supportingText = passwordHint,
    )
}

@Composable
private fun employeeFormErrorText(error: String, username: String): String =
    when (error) {
        EmployeeRules.ADMIN_ONLY_MESSAGE ->
            stringResource(Res.string.employee_admin_only)

        "El nombre completo es obligatorio" ->
            stringResource(Res.string.employee_error_name_required)

        "El nombre de usuario es obligatorio" ->
            stringResource(Res.string.employee_error_username_required)

        "El nombre de usuario no puede tener espacios" ->
            stringResource(Res.string.employee_error_username_spaces)

        "La contraseña debe tener al menos ${EmployeeRules.MIN_PASSWORD_LENGTH} caracteres" ->
            stringResource(Res.string.employee_error_password_short, EmployeeRules.MIN_PASSWORD_LENGTH)

        "El usuario \"$username\" ya está registrado",
        "El usuario $username ya existe" ->
            stringResource(Res.string.employee_error_duplicate, username)

        else -> stringResource(Res.string.employee_error_save)
    }