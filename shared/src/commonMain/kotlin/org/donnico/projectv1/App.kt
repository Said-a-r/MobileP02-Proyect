package org.donnico.projectv1

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import org.donnico.projectv1.auth.presentation.screen.LoginScreen
import org.donnico.projectv1.auth.presentation.viewmodel.SessionViewModel
import org.donnico.projectv1.designsystem.theme.DonNicoTheme
import org.donnico.projectv1.home.presentation.screen.HomeScreen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun App(onLanguageSelected: ((String) -> Unit)? = null) {
    val sessionViewModel: SessionViewModel = koinViewModel()
    val currentUser by sessionViewModel.currentUser.collectAsState()

    DonNicoTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            if (currentUser != null) {
                HomeScreen(onLanguageSelected = onLanguageSelected)
            } else {
                LoginScreen(onLanguageSelected = onLanguageSelected)
            }
        }
    }
}
