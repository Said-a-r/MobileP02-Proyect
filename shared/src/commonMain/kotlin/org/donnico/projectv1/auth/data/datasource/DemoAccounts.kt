package org.donnico.projectv1.auth.data.datasource

import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole

object DemoAccounts {
    val all = listOf(
        StoredAccount(
            user = User(
                username = "admin",
                name = "Said",
                role = UserRole.ADMIN,
                active = true,
                createdAt = "2024-01-10"
            ),
            password = "admin123"
        ),
        StoredAccount(
            user = User(
                username = "maria",
                name = "Ana López",
                role = UserRole.EMPLOYEE,
                active = true,
                createdAt = "2024-03-15"
            ),
            password = "emp123"
        ),
        StoredAccount(
            user = User(
                username = "juan",
                name = "Juan Pérez",
                role = UserRole.EMPLOYEE,
                active = true,
                createdAt = "2024-05-20"
            ),
            password = "emp123"
        )
    )
}
