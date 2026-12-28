package org.donnico.projectv1.reports.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
import org.donnico.projectv1.employees.domain.usecase.ListEmployeesUseCase
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.sales.domain.usecase.ObserveSalesUseCase

class ReportsViewModel(
    private val observeSalesUseCase: ObserveSalesUseCase,
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val listProductsUseCase: ListProductsUseCase,
    private val listEmployeesUseCase: ListEmployeesUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ReportsState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.Default) {
            combine(observeSalesUseCase(), observeSessionUseCase()) { sales, user -> sales to user }
                .collectLatest { (sales, user) ->
                    if (user == null) {
                        _state.value = ReportsState(isLoading = false)
                        return@collectLatest
                    }
                    val visibleSales = if (user.isAdmin) sales else sales.filter {
                        it.sellerUsername == user.username
                    }
                    val sellerUsernames = if (user.isAdmin) {
                        listEmployeesUseCase().getOrDefault(emptyList()).map { it.username }
                    } else emptyList()
                    try {
                        _state.value = ReportsState(
                            currentUser = user,
                            sales = visibleSales,
                            products = listProductsUseCase(),
                            sellerUsernames = sellerUsernames,
                            isLoading = false,
                        )
                    } catch (error: Exception) {
                        _state.value = ReportsState(
                            currentUser = user,
                            sales = visibleSales,
                            sellerUsernames = sellerUsernames,
                            isLoading = false,
                            error = error.message ?: "No se pudieron cargar los productos",
                        )
                    }
                }
        }
    }

    fun refreshProducts() {
        viewModelScope.launch(Dispatchers.Default) {
            val username = observeSessionUseCase().value?.username ?: return@launch
            try {
                val products = listProductsUseCase()
                _state.update { current ->
                    if (current.currentUser?.username == username) current.copy(products = products, error = null)
                    else current
                }
            } catch (error: Exception) {
                _state.update { current ->
                    if (current.currentUser?.username == username) {
                        current.copy(error = error.message ?: "No se pudieron cargar los productos")
                    } else current
                }
            }
        }
    }

    fun refreshSellers() {
        viewModelScope.launch(Dispatchers.Default) {
            val username = observeSessionUseCase().value?.takeIf { it.isAdmin }?.username ?: return@launch
            val sellers = listEmployeesUseCase().getOrDefault(emptyList()).map { it.username }
            _state.update { current ->
                if (current.currentUser?.username == username) current.copy(sellerUsernames = sellers)
                else current
            }
        }
    }
}
