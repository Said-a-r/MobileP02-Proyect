package org.donnico.projectv1

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.donnico.projectv1.auth.presentation.screen.LoginScreen
import org.donnico.projectv1.auth.presentation.screen.AdminSetupScreen
import org.donnico.projectv1.auth.presentation.viewmodel.AdminSetupViewModel
import org.donnico.projectv1.auth.presentation.viewmodel.SessionViewModel
import org.donnico.projectv1.designsystem.theme.DonNicoTheme
import org.donnico.projectv1.home.presentation.screen.HomeScreen
import org.koin.compose.viewmodel.koinViewModel

/**
 * @param initialDarkTheme modo con el que arranca la app (Android lo lee de sus preferencias).
 * @param onDarkThemeChanged avisa a la plataforma para que guarde la elección del usuario.
 */
@Composable
fun App(
    onLanguageSelected: ((String) -> Unit)? = null,
    initialDarkTheme: Boolean = false,
    onDarkThemeChanged: (Boolean) -> Unit = {},
) {
    val sessionViewModel: SessionViewModel = koinViewModel()
    val adminSetupViewModel: AdminSetupViewModel = koinViewModel()
    val adminSetupState by adminSetupViewModel.state.collectAsState()
    val currentUser by sessionViewModel.currentUser.collectAsState()
    var darkTheme by rememberSaveable { mutableStateOf(initialDarkTheme) }
    val toggleDarkTheme = {
        darkTheme = !darkTheme
        onDarkThemeChanged(darkTheme)
    }

    DonNicoTheme(darkTheme = darkTheme) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            if (adminSetupState.requiresSetup == null) {
                if (adminSetupState.error == null) {
                    CircularProgressIndicator()
                } else {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(adminSetupState.error ?: "Error al abrir la base de datos")
                        TextButton(onClick = adminSetupViewModel::refresh) { Text("Reintentar") }
                    }
                }
            } else if (adminSetupState.requiresSetup == true) {
                AdminSetupScreen(initialSetup = true, viewModel = adminSetupViewModel)
            } else if (currentUser != null) {
                HomeScreen(
                    onLanguageSelected = onLanguageSelected,
                    darkTheme = darkTheme,
                    onToggleDarkTheme = toggleDarkTheme,
                )
            } else {
                LoginScreen(
                    onLanguageSelected = onLanguageSelected,
                    darkTheme = darkTheme,
                    onToggleDarkTheme = toggleDarkTheme,
                )
            }
        }
    }
}
