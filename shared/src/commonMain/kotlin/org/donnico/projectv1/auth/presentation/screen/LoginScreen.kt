package org.donnico.projectv1.auth.presentation.screen

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import org.donnico.projectv1.auth.presentation.viewmodel.LoginEvent
import org.donnico.projectv1.auth.presentation.viewmodel.LoginState
import org.donnico.projectv1.auth.presentation.viewmodel.LoginViewModel
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoMonogram
import org.donnico.projectv1.designsystem.components.DonNicoPasswordField
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoCodeStyle
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.koin.compose.viewmodel.koinViewModel

private data class DemoLogin(val role: String, val username: String, val password: String)

// Deben coincidir con las cuentas sembradas en auth/data/datasource/DemoAccounts.
private val demoLogins = listOf(
    DemoLogin("Administrador", "admin", "admin123"),
    DemoLogin("Empleado", "maria", "emp123"),
)

@Composable
fun LoginScreen(viewModel: LoginViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()

    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = DonNicoSpacing.Medium, vertical = DonNicoSpacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large, Alignment.CenterVertically),
        ) {
            val cardModifier = Modifier.widthIn(max = DonNicoDimensions.FormMaxWidth).fillMaxWidth()
            LoginCard(state = state, onEvent = viewModel::onEvent, modifier = cardModifier)
            DemoAccountsCard(
                onSelected = { viewModel.onEvent(LoginEvent.DemoAccountSelected(it.username, it.password)) },
                modifier = cardModifier,
            )
        }
    }
}

@Composable
private fun LoginCard(state: LoginState, onEvent: (LoginEvent) -> Unit, modifier: Modifier) {
    DonNicoCard(
        modifier = modifier,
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
                    onValueChange = { onEvent(LoginEvent.UsernameChanged(it)) },
                    label = "NOMBRE DE USUARIO",
                )
                DonNicoPasswordField(
                    value = state.password,
                    onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                    label = "CONTRASEÑA",
                )
                state.error?.let { DonNicoMessage(it, DonNicoStatus.Error) }
                DonNicoPrimaryButton(
                    label = if (state.loading) "Ingresando…" else "Ingresar al Sistema",
                    onClick = { onEvent(LoginEvent.LoginClicked) },
                    modifier = Modifier.fillMaxWidth(),
                    loading = state.loading,
                )
            }
        }
    }
}

@Composable
private fun DemoAccountsCard(onSelected: (DemoLogin) -> Unit, modifier: Modifier) {
    DonNicoCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
            Text(
                text = "USUARIOS DE PRUEBA",
                style = MaterialTheme.typography.labelMedium,
                color = DonNicoColors.TextMuted,
            )
            demoLogins.forEach { demo ->
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = DonNicoDimensions.TouchTarget)
                        .clip(MaterialTheme.shapes.small)
                        .border(DonNicoDimensions.Border, DonNicoColors.Border, MaterialTheme.shapes.small)
                        .clickable(onClickLabel = "Completar con la cuenta ${demo.role}") { onSelected(demo) }
                        .padding(horizontal = DonNicoSpacing.Medium),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(demo.role, style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "${demo.username} / ${demo.password}",
                        style = DonNicoCodeStyle,
                        color = DonNicoColors.TextMuted,
                    )
                }
            }
        }
    }
}
