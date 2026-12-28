package org.donnico.projectv1.employees.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
import org.donnico.projectv1.employees.domain.usecase.CreateEmployeeUseCase
import org.donnico.projectv1.employees.domain.usecase.ListEmployeesUseCase
import org.donnico.projectv1.employees.domain.usecase.SetEmployeeActiveUseCase
import org.donnico.projectv1.employees.domain.usecase.UpdateEmployeeUseCase

class EmployeesViewModel(
    observeSession: ObserveSessionUseCase,
    private val listEmployees: ListEmployeesUseCase,
    private val createEmployee: CreateEmployeeUseCase,
    private val updateEmployee: UpdateEmployeeUseCase,
    private val setEmployeeActive: SetEmployeeActiveUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(EmployeesState())
    val state = _state.asStateFlow()

    init {
        // Si cambia la sesión (cerrar sesión y entrar con otro rol), se reinicia la pantalla.
        viewModelScope.launch {
            observeSession().collect { user ->
                val isAdmin = user?.isAdmin == true
                _state.value = EmployeesState(isAdmin = isAdmin)
                if (isAdmin) loadEmployees()
            }
        }
    }

    fun emitEvent(event: EmployeesEvent) {
        when (event) {
            EmployeesEvent.AddClicked -> _state.update {
                it.copy(form = EmployeeFormState(), message = null, pendingDeactivation = null)
            }
            is EmployeesEvent.EditClicked -> _state.update {
                it.copy(
                    form = EmployeeFormState(
                        editingUsername = event.employee.username,
                        name = event.employee.name,
                        username = event.employee.username
                    ),
                    message = null,
                    pendingDeactivation = null
                )
            }
            is EmployeesEvent.NameChanged -> updateForm { it.copy(name = event.value, error = null) }
            is EmployeesEvent.UsernameChanged -> updateForm { it.copy(username = event.value, error = null) }
            is EmployeesEvent.PasswordChanged -> updateForm { it.copy(password = event.value, error = null) }
            EmployeesEvent.FormDismissed -> _state.update { it.copy(form = null) }
            EmployeesEvent.SaveClicked -> save()
            is EmployeesEvent.ToggleActiveClicked -> toggleActive(event.employee)
        }
    }

    private fun updateForm(change: (EmployeeFormState) -> EmployeeFormState) {
        _state.update { state -> state.copy(form = state.form?.let(change)) }
    }

    private fun save() {
        val form = _state.value.form ?: return
        if (form.isSaving) return
        viewModelScope.launch {
            updateForm { it.copy(isSaving = true, error = null) }
            val editingUsername = form.editingUsername
            val result = if (editingUsername != null) {
                updateEmployee(editingUsername, form.name, form.password).map { "Vendedor actualizado" }
            } else {
                createEmployee(form.name, form.username, form.password).map {
                    "Vendedor creado. Ya puede ingresar como \"${it.username}\"."
                }
            }
            result.fold(
                onSuccess = { message ->
                    _state.update { it.copy(form = null, message = message) }
                    loadEmployees()
                },
                onFailure = { e ->
                    updateForm { it.copy(isSaving = false, error = e.message ?: "No se pudo guardar") }
                }
            )
        }
    }

    private fun toggleActive(employee: User) {
        // Desactivar pide un segundo toque para confirmar; reactivar es directo.
        if (employee.active && _state.value.pendingDeactivation != employee.username) {
            _state.update { it.copy(pendingDeactivation = employee.username, message = null) }
            return
        }
        viewModelScope.launch {
            setEmployeeActive(employee.username, !employee.active).fold(
                onSuccess = {
                    val action = if (employee.active) "desactivó" else "reactivó"
                    _state.update { it.copy(pendingDeactivation = null, message = "Se $action a ${employee.name}") }
                    loadEmployees()
                },
                onFailure = { e ->
                    _state.update { it.copy(pendingDeactivation = null, error = e.message) }
                }
            )
        }
    }

    private suspend fun loadEmployees() {
        _state.update { it.copy(isLoading = true, error = null) }
        listEmployees().fold(
            onSuccess = { employees -> _state.update { it.copy(isLoading = false, employees = employees) } },
            onFailure = { e ->
                _state.update {
                    it.copy(isLoading = false, error = e.message ?: "No se pudieron cargar los vendedores")
                }
            }
        )
    }
}
