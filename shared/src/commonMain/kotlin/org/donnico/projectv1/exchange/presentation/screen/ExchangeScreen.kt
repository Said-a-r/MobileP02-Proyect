package org.donnico.projectv1.exchange.presentation.screen

import androidx.compose.runtime.Composable
import org.donnico.projectv1.auth.domain.model.User

@Composable
expect fun ExchangeScreen(user: User?, onImported: () -> Unit = {}, compact: Boolean = false)
