package org.donnico.projectv1.home.presentation.state

data class HomeState(
    val selectedSection: HomeSection = HomeSection.SCANNER,
    val managementSearch: String = ""
)
