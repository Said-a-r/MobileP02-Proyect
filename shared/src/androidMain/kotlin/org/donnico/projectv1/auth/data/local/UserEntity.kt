package org.donnico.projectv1.auth.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_user")
data class UserEntity(
    @PrimaryKey val username: String,
    val name: String,
    val password: String,
    val role: String,
    val active: Boolean,
    val createdAt: String
)
