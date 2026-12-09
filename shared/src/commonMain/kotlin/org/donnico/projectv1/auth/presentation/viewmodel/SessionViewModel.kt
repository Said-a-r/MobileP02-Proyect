package org.donnico.projectv1.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.usecase.LogoutUseCase
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase

/**
 * Expone el usuario con sesión activa (null si no hay sesión) y su rol.
 * App() lo usa para elegir entre Login y Home; el menú lo usa para filtrar por rol.
 */
class SessionViewModel(
    observeSession: ObserveSessionUseCase,
    private val logout: LogoutUseCase
) : ViewModel() {
    val currentUser: StateFlow<User?> = observeSession()

    fun emitEvent(event: SessionEvent) {
        when (event) {
            SessionEvent.LogoutClicked -> logout()
        }
    }
}
