package org.donnico.projectv1.auth.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import org.donnico.projectv1.auth.presentation.viewmodel.AdminSetupEvent
import org.donnico.projectv1.auth.presentation.viewmodel.AdminSetupViewModel
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoPasswordField
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.exchange.presentation.screen.ExchangeScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AdminSetupScreen(initialSetup: Boolean, viewModel: AdminSetupViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DonNicoCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Medium)) {
                Text(
                    if (initialSetup) "Configurar administrador" else "Cambiar administrador",
                    style = MaterialTheme.typography.headlineSmall,
                )
                Text("Introduce los datos del dueño. La contraseña se guarda protegida en este dispositivo.")
                if (!initialSetup) {
                    DonNicoPasswordField(
                        value = state.currentPassword,
                        onValueChange = { viewModel.emitEvent(AdminSetupEvent.CurrentPasswordChanged(it)) },
                        label = "Contraseña actual",
                    )
                }
                DonNicoTextField(
                    value = state.username,
                    onValueChange = { viewModel.emitEvent(AdminSetupEvent.UsernameChanged(it)) },
                    label = "Nuevo usuario administrador",
                )
                DonNicoPasswordField(
                    value = state.password,
                    onValueChange = { viewModel.emitEvent(AdminSetupEvent.PasswordChanged(it)) },
                    label = "Nueva contraseña",
                )
                state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                DonNicoPrimaryButton(
                    label = "Guardar administrador",
                    onClick = { viewModel.emitEvent(AdminSetupEvent.SaveClicked) },
                    modifier = Modifier.fillMaxWidth(),
                    loading = state.isSaving,
                )
            }
        }
        if (initialSetup) ExchangeScreen(user = null, onImported = viewModel::refresh, compact = true)
    }
}
