package org.donnico.projectv1.auth.data.mapper

import org.donnico.projectv1.auth.data.local.UserEntity
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole

fun UserEntity.toDomain(): User = User(
    username = username,
    name = name,
    role = UserRole.valueOf(role),
    active = active,
    createdAt = createdAt
)

fun User.toEntity(password: String): UserEntity = UserEntity(
    username = username,
    name = name,
    password = password,
    role = role.name,
    active = active,
    createdAt = createdAt
)
