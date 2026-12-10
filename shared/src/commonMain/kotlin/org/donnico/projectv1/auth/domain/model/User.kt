package org.donnico.projectv1.auth.domain.model

data class User(
    val username: String,
    val name: String,
    val role: UserRole,
    val active: Boolean,
    val createdAt: String
) {
    val isAdmin: Boolean
        get() = role == UserRole.ADMIN
}
