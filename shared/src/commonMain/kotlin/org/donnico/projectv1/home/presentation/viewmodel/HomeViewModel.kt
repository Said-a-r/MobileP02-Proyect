package org.donnico.projectv1.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.donnico.projectv1.home.presentation.state.HomeSection
import org.donnico.projectv1.home.presentation.state.HomeState

class HomeViewModel : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()

    fun emitEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.SectionSelected -> _state.update {
                it.copy(selectedSection = event.section, managementSearch = "")
            }
            is HomeEvent.ShowProduct -> _state.update {
                it.copy(
                    selectedSection = HomeSection.MANAGEMENT,
                    managementSearch = event.barcode
                )
            }
        }
    }
}
