package org.donnico.projectv1.auth.presentation.viewmodel

sealed interface AdminSetupEvent {
    data class UsernameChanged(val value: String) : AdminSetupEvent
    data class PasswordChanged(val value: String) : AdminSetupEvent
    data class CurrentPasswordChanged(val value: String) : AdminSetupEvent
    data object SaveClicked : AdminSetupEvent
}
