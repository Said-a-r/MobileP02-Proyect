package org.donnico.projectv1.auth.presentation.viewmodel

data class AdminSetupState(
    val requiresSetup: Boolean? = null,
    val username: String = "",
    val password: String = "",
    val currentPassword: String = "",
    val isSaving: Boolean = false,
    val error: String? = null,
)
