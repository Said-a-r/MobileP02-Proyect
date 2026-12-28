package org.donnico.projectv1.auth.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.login_error_generic
import donnico.shared.generated.resources.login_error_inactive_account
import donnico.shared.generated.resources.login_error_invalid_credentials
import donnico.shared.generated.resources.login_error_missing_credentials
import donnico.shared.generated.resources.login_password
import donnico.shared.generated.resources.login_sign_in
import donnico.shared.generated.resources.login_signing_in
import donnico.shared.generated.resources.login_subtitle
import donnico.shared.generated.resources.login_username
import donnico.shared.generated.resources.theme_dark
import donnico.shared.generated.resources.theme_light
import org.donnico.projectv1.auth.presentation.viewmodel.LoginEvent
import org.donnico.projectv1.auth.presentation.viewmodel.LoginState
import org.donnico.projectv1.auth.presentation.viewmodel.LoginViewModel
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoLogo
import org.donnico.projectv1.designsystem.components.DonNicoPasswordField
import org.donnico.projectv1.designsystem.components.DonNicoPrimaryButton
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.components.DonNicoThemeToggle
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoDimensions
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = koinViewModel(),
    onLanguageSelected: ((String) -> Unit)? = null,
    darkTheme: Boolean = false,
    onToggleDarkTheme: (() -> Unit)? = null,
) {
    val state by viewModel.state.collectAsState()

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = DonNicoSpacing.Medium, vertical = DonNicoSpacing.Large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                DonNicoSpacing.Large,
                Alignment.CenterVertically,
            ),
        ) {
            val cardModifier = Modifier.widthIn(max = DonNicoDimensions.FormMaxWidth)
                .fillMaxWidth()

            if (onLanguageSelected != null || onToggleDarkTheme != null) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small, Alignment.CenterHorizontally),
                ) {
                    if (onLanguageSelected != null) {
                        TextButton(onClick = { onLanguageSelected("es") }) {
                            Text("Español")
                        }
                        TextButton(onClick = { onLanguageSelected("en") }) {
                            Text("English")
                        }
                    }
                    if (onToggleDarkTheme != null) {
                        DonNicoThemeToggle(
                            darkTheme = darkTheme,
                            label = stringResource(if (darkTheme) Res.string.theme_light else Res.string.theme_dark),
                            onToggle = onToggleDarkTheme,
                        )
                    }
                }
            }

            LoginCard(state = state, onEvent = viewModel::onEvent, modifier = cardModifier)

        }
    }
}

@Composable
private fun LoginCard(
    state: LoginState,
    onEvent: (LoginEvent) -> Unit,
    modifier: Modifier,
) {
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
            DonNicoLogo(size = DonNicoDimensions.LoginMonogramSize)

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
                    text = stringResource(Res.string.login_subtitle),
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
                    label = stringResource(Res.string.login_username),
                )
                DonNicoPasswordField(
                    value = state.password,
                    onValueChange = { onEvent(LoginEvent.PasswordChanged(it)) },
                    label = stringResource(Res.string.login_password),
                )

                state.error?.let { error ->
                    val message = when (error) {
                        "MISSING_CREDENTIALS",
                        "Ingresa tu usuario y contraseña." ->
                            Res.string.login_error_missing_credentials

                        "INVALID_CREDENTIALS",
                        "Usuario o contraseña incorrectos. Verifica tus credenciales." ->
                            Res.string.login_error_invalid_credentials

                        "INACTIVE_ACCOUNT",
                        "Tu cuenta está desactivada. Consulta con el administrador." ->
                            Res.string.login_error_inactive_account

                        else -> Res.string.login_error_generic
                    }
                    DonNicoMessage(stringResource(message), DonNicoStatus.Error)
                }

                val buttonLabel = if (state.loading) {
                    Res.string.login_signing_in
                } else {
                    Res.string.login_sign_in
                }

                DonNicoPrimaryButton(
                    label = stringResource(buttonLabel),
                    onClick = { onEvent(LoginEvent.LoginClicked) },
                    modifier = Modifier.fillMaxWidth(),
                    loading = state.loading,
                )
            }
        }
    }
}
