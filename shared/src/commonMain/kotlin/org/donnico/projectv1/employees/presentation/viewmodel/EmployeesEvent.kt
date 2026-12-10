package org.donnico.projectv1.employees.presentation.viewmodel

import org.donnico.projectv1.auth.domain.model.User

sealed interface EmployeesEvent {
    data object AddClicked : EmployeesEvent
    data class EditClicked(val employee: User) : EmployeesEvent
    data class NameChanged(val value: String) : EmployeesEvent
    data class UsernameChanged(val value: String) : EmployeesEvent
    data class PasswordChanged(val value: String) : EmployeesEvent
    data object FormDismissed : EmployeesEvent
    data object SaveClicked : EmployeesEvent
    data class ToggleActiveClicked(val employee: User) : EmployeesEvent
}
