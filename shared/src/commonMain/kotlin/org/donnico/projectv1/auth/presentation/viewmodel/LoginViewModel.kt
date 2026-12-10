package org.donnico.projectv1.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.donnico.projectv1.auth.domain.model.AuthException
import org.donnico.projectv1.auth.domain.usecase.LoginUseCase

internal enum class LoginError {
    MISSING_CREDENTIALS,
    INVALID_CREDENTIALS,
    INACTIVE_ACCOUNT,
    GENERIC,
}

class LoginViewModel(private val loginUseCase: LoginUseCase) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            is LoginEvent.UsernameChanged -> _state.update {
                it.copy(username = event.value, error = null)
            }
            is LoginEvent.PasswordChanged -> _state.update {
                it.copy(password = event.value, error = null)
            }
            is LoginEvent.DemoAccountSelected -> _state.update {
                it.copy(username = event.username, password = event.password, error = null)
            }
            LoginEvent.LoginClicked -> login()
        }
    }

    private fun login() {
        if (_state.value.loading) return

        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null) }

            loginUseCase(_state.value.username, _state.value.password).fold(
                onSuccess = { _state.value = LoginState() },
                onFailure = { exception ->
                    val error = when (exception) {
                        is AuthException.MissingCredentials -> LoginError.MISSING_CREDENTIALS
                        is AuthException.InvalidCredentials -> LoginError.INVALID_CREDENTIALS
                        is AuthException.InactiveAccount -> LoginError.INACTIVE_ACCOUNT
                        else -> LoginError.GENERIC
                    }

                    _state.update { it.copy(loading = false, error = error.name) }
                },
            )
        }
    }
}