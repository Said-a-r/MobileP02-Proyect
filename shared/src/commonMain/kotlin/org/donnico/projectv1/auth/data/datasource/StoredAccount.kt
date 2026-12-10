package org.donnico.projectv1.auth.data.datasource

import org.donnico.projectv1.auth.domain.model.User

data class StoredAccount(
    val user: User,
    val password: String
)
