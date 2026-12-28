package org.donnico.projectv1.exchange.presentation.screen

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import org.donnico.projectv1.auth.domain.model.User

@Composable
actual fun ExchangeScreen(user: User?, onImported: () -> Unit, compact: Boolean) {
    Text("Intercambio de archivos disponible en Android")
}
