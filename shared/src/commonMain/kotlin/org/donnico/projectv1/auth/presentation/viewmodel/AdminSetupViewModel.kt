package org.donnico.projectv1.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.donnico.projectv1.auth.domain.usecase.ConfigureAdminUseCase

class AdminSetupViewModel(private val configureAdmin: ConfigureAdminUseCase) : ViewModel() {
    private val _state = MutableStateFlow(AdminSetupState())
    val state = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(error = null) }
        viewModelScope.launch(Dispatchers.Default) {
            runCatching { configureAdmin.needsSetup() }.fold(
                onSuccess = { needsSetup -> _state.update { it.copy(requiresSetup = needsSetup) } },
                onFailure = { error -> _state.update { it.copy(error = error.message ?: "Error al abrir la base de datos") } },
            )
        }
    }

    fun emitEvent(event: AdminSetupEvent) {
        when (event) {
            is AdminSetupEvent.UsernameChanged -> _state.update { it.copy(username = event.value, error = null) }
            is AdminSetupEvent.PasswordChanged -> _state.update { it.copy(password = event.value, error = null) }
            is AdminSetupEvent.CurrentPasswordChanged -> _state.update { it.copy(currentPassword = event.value, error = null) }
            AdminSetupEvent.SaveClicked -> save()
        }
    }

    private fun save() {
        val current = _state.value
        if (current.isSaving) return
        _state.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch(Dispatchers.Default) {
            configureAdmin(current.username, current.password, current.currentPassword).fold(
                onSuccess = { _state.value = AdminSetupState(requiresSetup = false) },
                onFailure = { error -> _state.update { it.copy(isSaving = false, error = error.message) } },
            )
        }
    }
}
