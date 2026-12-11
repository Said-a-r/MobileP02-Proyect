package org.donnico.projectv1.home.presentation.state

import org.donnico.projectv1.auth.domain.model.UserRole

enum class HomeSection(
    val title: String,
    val adminOnly: Boolean = false,
    val employeeOnly: Boolean = false,
) {
    SALE("Nueva Venta"),
    MANAGEMENT("Gestión de productos", adminOnly = true),
    SCANNER("Escáner de productos"),
    REGISTRATION("Añadir producto con escáner", adminOnly = true),
    STOCK("Entrada de Stock"),
    EMPLOYEES("Gestión de empleados", adminOnly = true);

    fun isAllowedFor(role: UserRole?): Boolean = when (role) {
        UserRole.ADMIN -> !employeeOnly
        UserRole.EMPLOYEE -> !adminOnly
        null -> false
    }

    companion object {
        fun forRole(role: UserRole?): List<HomeSection> =
            entries.filter { it.isAllowedFor(role) }

        fun defaultFor(role: UserRole?): HomeSection =
            SCANNER.takeIf { it.isAllowedFor(role) } ?: forRole(role).firstOrNull() ?: SCANNER
    }
}