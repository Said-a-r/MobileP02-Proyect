package org.donnico.projectv1.employees.domain.model

object EmployeeRules {
    const val MIN_PASSWORD_LENGTH = 6
    const val ADMIN_ONLY_MESSAGE = "Solo el administrador puede gestionar vendedores"

    fun validateName(name: String) {
        require(name.isNotBlank()) { "El nombre completo es obligatorio" }
    }

    fun validateUsername(username: String) {
        require(username.isNotEmpty()) { "El nombre de usuario es obligatorio" }
        require(username.none { it.isWhitespace() }) { "El nombre de usuario no puede tener espacios" }
    }

    fun validatePassword(password: String) {
        require(password.length >= MIN_PASSWORD_LENGTH) {
            "La contraseña debe tener al menos $MIN_PASSWORD_LENGTH caracteres"
        }
    }
}
