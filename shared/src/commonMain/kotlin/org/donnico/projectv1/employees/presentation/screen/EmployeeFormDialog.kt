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

@Composable
internal fun EmployeeFormDialog(form: EmployeeFormState, onEvent: (EmployeesEvent) -> Unit) {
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
                    text = if (form.isEditing) "Editar empleado" else "Agregar empleado",
                    modifier = Modifier.semantics { heading() },
                    style = MaterialTheme.typography.titleLarge,
                )
                EmployeeFormFields(form, onEvent)
                form.error?.let { DonNicoMessage(it, DonNicoStatus.Error) }
                Row(horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                    DonNicoSecondaryButton(
                        label = "Cancelar",
                        onClick = { onEvent(EmployeesEvent.FormDismissed) },
                        modifier = Modifier.weight(1f),
                        enabled = !form.isSaving,
                    )
                    DonNicoPrimaryButton(
                        label = if (form.isEditing) "Guardar cambios" else "Crear empleado",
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
private fun EmployeeFormFields(form: EmployeeFormState, onEvent: (EmployeesEvent) -> Unit) {
    DonNicoTextField(
        value = form.name,
        onValueChange = { onEvent(EmployeesEvent.NameChanged(it)) },
        label = "NOMBRE COMPLETO *",
        placeholder = "Said García",
    )
    if (form.isEditing) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall)) {
            Text("NOMBRE DE USUARIO", style = MaterialTheme.typography.labelMedium, color = DonNicoColors.TextMuted)
            Text(form.username, style = DonNicoCodeStyle)
            Text(
                text = "No se puede cambiar porque identifica sus ventas.",
                style = MaterialTheme.typography.bodySmall,
                color = DonNicoColors.TextMuted,
            )
        }
    } else {
        DonNicoTextField(
            value = form.username,
            onValueChange = { onEvent(EmployeesEvent.UsernameChanged(it)) },
            label = "NOMBRE DE USUARIO *",
            placeholder = "said.garcia",
        )
    }
    DonNicoPasswordField(
        value = form.password,
        onValueChange = { onEvent(EmployeesEvent.PasswordChanged(it)) },
        label = if (form.isEditing) "NUEVA CONTRASEÑA (OPCIONAL)" else "CONTRASEÑA *",
        supportingText = if (form.isEditing) {
            "Déjala vacía para mantener la actual"
        } else {
            "Mínimo ${EmployeeRules.MIN_PASSWORD_LENGTH} caracteres"
        },
    )
}
