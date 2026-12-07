package org.donnico.projectv1.auth.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import org.donnico.projectv1.auth.presentation.viewmodel.LoginEvent
import org.donnico.projectv1.auth.presentation.viewmodel.LoginViewModel
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoMonogram
import org.donnico.projectv1.designsystem.components.DonNicoPasswordField
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.loginSuccess) {
        if (state.loginSuccess) onLoginSuccess()
    }

    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = DonNicoSpacing.Medium, vertical = DonNicoSpacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            DonNicoCard(
                modifier = Modifier.widthIn(max = DonNicoDimensions.FormMaxWidth).fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = DonNicoSpacing.ExtraLarge,
                    vertical = DonNicoSpacing.DoubleExtraLarge,
                ),
                shape = MaterialTheme.shapes.extraLarge,
                shadowElevation = DonNicoDimensions.CardShadow,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
                ) {
                    DonNicoMonogram(size = DonNicoDimensions.LoginMonogramSize)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.ExtraSmall),
                    ) {
                        Text(
                            text = "Comercial Don Nico",
                            modifier = Modifier.semantics { heading() },
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "Sistema de gestión de calzado",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DonNicoColors.TextMuted,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = DonNicoSpacing.Medium),
                        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
                    ) {
                        DonNicoTextField(
                            value = state.username,
                            onValueChange = { viewModel.onEvent(LoginEvent.UsernameChanged(it)) },
                            label = "NOMBRE DE USUARIO",
                        )
                        DonNicoPasswordField(
                            value = state.password,
                            onValueChange = { viewModel.onEvent(LoginEvent.PasswordChanged(it)) },
                            label = "CONTRASEÑA",
                        )
                        state.error?.let { DonNicoMessage(it, DonNicoStatus.Error) }
                        DonNicoPrimaryButton(
                            label = if (state.loading) "Ingresando…" else "Ingresar al Sistema",
                            onClick = { viewModel.onEvent(LoginEvent.LoginClicked) },
                            modifier = Modifier.fillMaxWidth(),
                            loading = state.loading,
                        )
                    }
                }
            }
        }
    }
}
