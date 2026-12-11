package org.donnico.projectv1.home.presentation.state

data class HomeState(
    val selectedSection: HomeSection = HomeSection.DASHBOARD,
    val managementSearch: String = ""
)
