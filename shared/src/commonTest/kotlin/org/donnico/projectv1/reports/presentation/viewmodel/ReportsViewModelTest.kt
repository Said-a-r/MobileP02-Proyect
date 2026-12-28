package org.donnico.projectv1.reports.presentation.viewmodel

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
import org.donnico.projectv1.employees.domain.repository.EmployeeRepository
import org.donnico.projectv1.employees.domain.usecase.ListEmployeesUseCase
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.repository.ProductRepository
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.repository.SalesRepository
import org.donnico.projectv1.sales.domain.usecase.ObserveSalesUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReportsViewModelTest {
    private fun user(name: String, role: UserRole) = User(name, name, role, true, "2026-01-01")
    private fun sale(id: String, seller: String) = Sale(id, 1000L, seller, emptyList(), 100.0, 10.0, 90.0)

    @Test
    fun newlyChargedSaleAppearsOnlyForItsSellerAndAdmin() = runBlocking {
        val session = FakeAuthRepository(user("maria", UserRole.EMPLOYEE))
        val sales = FakeSalesRepository()
        val products = FakeProductRepository()
        val viewModel = ReportsViewModel(
            ObserveSalesUseCase(sales),
            ObserveSessionUseCase(session),
            ListProductsUseCase(products),
            ListEmployeesUseCase(session, FakeEmployeeRepository()),
        )

        withTimeout(5_000) { viewModel.state.first { !it.isLoading && it.currentUser?.username == "maria" } }
        sales.records.value = listOf(sale("juan-1", "juan"), sale("maria-1", "maria"))
        val employeeState = withTimeout(5_000) { viewModel.state.first { it.sales.size == 1 } }
        assertEquals(listOf("maria-1"), employeeState.sales.map { it.id })

        session.user.value = user("juan", UserRole.EMPLOYEE)
        val otherEmployeeState = withTimeout(5_000) { viewModel.state.first { it.currentUser?.username == "juan" } }
        assertEquals(listOf("juan-1"), otherEmployeeState.sales.map { it.id })

        session.user.value = user("admin", UserRole.ADMIN)
        val adminState = withTimeout(5_000) { viewModel.state.first { it.currentUser?.username == "admin" } }
        assertEquals(2, adminState.sales.size)
        assertTrue(adminState.products.isEmpty())
        assertTrue("without-sales" in adminState.sellerUsernames)

        products.items = listOf(Product("p1", "111", "Zapatilla", "", 100.0, 50.0, 2, 3))
        viewModel.refreshProducts()
        val refreshed = withTimeout(5_000) { viewModel.state.first { it.products.size == 1 } }
        assertEquals(2L, refreshed.products.single().stock)
    }

    private class FakeAuthRepository(initial: User) : AuthRepository {
        val user = MutableStateFlow<User?>(initial)
        override val currentUser: StateFlow<User?> = user
        override suspend fun login(username: String, password: String): Result<User> = error("not used")
        override fun logout() { user.value = null }
    }

    private class FakeSalesRepository : SalesRepository {
        val records = MutableStateFlow<List<Sale>>(emptyList())
        override suspend fun registerSale(sale: Sale, cartItems: List<CartItem>): Result<Unit> = error("not used")
        override suspend fun getSales(): List<Sale> = records.value
        override fun observeSales(): Flow<List<Sale>> = records
    }

    private class FakeProductRepository : ProductRepository {
        var items: List<Product> = emptyList()
        override suspend fun findByBarcode(barcode: String): Product? = null
        override suspend fun getAll(): List<Product> = items
        override suspend fun save(product: Product) = Unit
        override suspend fun update(product: Product, expectedStock: Long, stockEdited: Boolean): Boolean = false
        override suspend fun delete(productId: String) = Unit
        override suspend fun increaseStock(productId: String, quantity: Long): Boolean = false
        override suspend fun decreaseStock(productId: String, quantity: Long): Boolean = false
    }

    private class FakeEmployeeRepository : EmployeeRepository {
        override suspend fun getAll(): List<User> = listOf(
            User("without-sales", "without-sales", UserRole.EMPLOYEE, true, "2026-01-01")
        )
        override suspend fun exists(username: String): Boolean = false
        override suspend fun create(name: String, username: String, password: String): User = error("not used")
        override suspend fun updateName(username: String, name: String) = Unit
        override suspend fun updatePassword(username: String, password: String) = Unit
        override suspend fun setActive(username: String, active: Boolean) = Unit
    }
}
