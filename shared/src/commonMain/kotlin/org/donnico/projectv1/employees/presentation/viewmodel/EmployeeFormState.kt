package org.donnico.projectv1.employees.presentation.viewmodel

data class EmployeeFormState(
    val editingUsername: String? = null,
    val name: String = "",
    val username: String = "",
    val password: String = "",
    val isSaving: Boolean = false,
    val error: String? = null
) {
    val isEditing: Boolean
        get() = editingUsername != null
}
