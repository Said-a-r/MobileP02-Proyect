package org.donnico.projectv1.home.presentation.state

import org.donnico.projectv1.auth.domain.model.UserRole

enum class HomeSection(
    val title: String,
    val adminOnly: Boolean = false,
    val employeeOnly: Boolean = false,
) {
    DASHBOARD("Panel de control"),
    SALE("Nueva Venta"),
    MANAGEMENT("Gestión de productos", adminOnly = true),
    SCANNER("Escáner de productos"),
    REGISTRATION("Agregar producto con escáner", adminOnly = true),
    STOCK("Entrada de Stock"),
    EXCHANGE("Intercambiar archivos"),
    EMPLOYEES("Gestión de vendedores", adminOnly = true),
    ADMIN_ACCOUNT("Cuenta administrador", adminOnly = true),
    REPORTS("Reporte de ventas", adminOnly = true),
    MY_SALES("Mis ventas", employeeOnly = true);

    fun isAllowedFor(role: UserRole?): Boolean = when (role) {
        UserRole.ADMIN -> !employeeOnly
        UserRole.EMPLOYEE -> !adminOnly
        null -> false
    }

    companion object {
        fun forRole(role: UserRole?): List<HomeSection> =
            entries.filter { it.isAllowedFor(role) }

        fun defaultFor(role: UserRole?): HomeSection =
            DASHBOARD.takeIf { it.isAllowedFor(role) } ?: forRole(role).firstOrNull() ?: DASHBOARD
    }
}
