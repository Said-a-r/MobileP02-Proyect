package org.donnico.projectv1.employees.presentation.viewmodel

import org.donnico.projectv1.auth.domain.model.User

data class EmployeesState(
    val isAdmin: Boolean = false,
    val isLoading: Boolean = false,
    val employees: List<User> = emptyList(),
    val error: String? = null,
    val message: String? = null,
    val form: EmployeeFormState? = null,
    val pendingDeactivation: String? = null
)
