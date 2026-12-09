package org.donnico.projectv1.auth.presentation.viewmodel

sealed interface SessionEvent {
    data object LogoutClicked : SessionEvent
}
