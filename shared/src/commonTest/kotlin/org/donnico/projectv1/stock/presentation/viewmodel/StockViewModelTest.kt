package org.donnico.projectv1.stock.presentation.viewmodel

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.auth.domain.usecase.ObserveSessionUseCase
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.product.domain.usecase.ListProductsUseCase
import org.donnico.projectv1.stock.FakeProductRepository
import org.donnico.projectv1.stock.FakeStockRepository
import org.donnico.projectv1.stock.domain.model.StockGender
import org.donnico.projectv1.stock.domain.usecase.ObserveStockMovementsUseCase
import org.donnico.projectv1.stock.domain.usecase.RegisterStockEntryUseCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class StockViewModelTest {
    private val nike = Product("p1", "111", "Zapatilla Nike", "", 100.0, 50.0, 10, 2)
    private val bota = Product("p2", "222", "Bota caballero", "", 100.0, 50.0, 3, 2)
    private val activeUser = User("maria", "Ana López", UserRole.EMPLOYEE, true, "2026-01-01")

    private class FakeAuth(user: User?) : AuthRepository {
        override val currentUser: StateFlow<User?> = MutableStateFlow(user)
        override suspend fun login(username: String, password: String): Result<User> = error("no usado")
        override fun logout() = Unit
    }

    private val products = FakeProductRepository(listOf(nike, bota))
    private val stockRepo = FakeStockRepository(products)

    private fun viewModel(user: User? = activeUser) = StockViewModel(
        listProductsUseCase = ListProductsUseCase(products),
        registerStockEntryUseCase = RegisterStockEntryUseCase(stockRepo),
        observeStockMovementsUseCase = ObserveStockMovementsUseCase(stockRepo),
        observeSessionUseCase = ObserveSessionUseCase(FakeAuth(user))
    )

    /** El ViewModel trabaja en Dispatchers.Default; se espera a que el estado cumpla la condición. */
    private suspend fun StockViewModel.await(condition: (StockState) -> Boolean): StockState =
        withTimeout(5_000) {
            while (!condition(state.value)) delay(10)
            state.value
        }

    @Test
    fun `loads products on start`() = runBlocking<Unit> {
        val vm = viewModel()
        val state = vm.await { it.availableProducts.isNotEmpty() }

        assertEquals(listOf(nike, bota), state.availableProducts)
    }

    @Test
    fun `selecting a product fills the search and typing again clears the selection`() = runBlocking<Unit> {
        val vm = viewModel()
        vm.await { it.availableProducts.isNotEmpty() }

        vm.emitEvent(StockEvent.ProductSelected(nike))
        assertEquals(nike, vm.state.value.selectedProduct)
        assertEquals("Zapatilla Nike", vm.state.value.searchQuery)

        vm.emitEvent(StockEvent.SearchQueryChanged("Bot"))
        assertNull(vm.state.value.selectedProduct)
    }

    @Test
    fun `changing section clears the size and rejects sizes of the other section`() {
        val vm = viewModel()

        vm.emitEvent(StockEvent.SizeSelected("36"))
        assertEquals("36", vm.state.value.size)

        vm.emitEvent(StockEvent.GenderSelected(StockGender.MEN))
        assertEquals("", vm.state.value.size)

        vm.emitEvent(StockEvent.SizeSelected("36")) // 36 no existe en Caballero
        assertEquals("", vm.state.value.size)
        vm.emitEvent(StockEvent.SizeSelected("44"))
        assertEquals("44", vm.state.value.size)
    }

    @Test
    fun `quantity accepts only digits and plus minus buttons stay in range`() {
        val vm = viewModel()

        vm.emitEvent(StockEvent.QuantityChanged("1a2-"))
        assertEquals("12", vm.state.value.quantityInput)

        vm.emitEvent(StockEvent.QuantityChanged(""))
        vm.emitEvent(StockEvent.QuantityDecremented)
        assertEquals("1", vm.state.value.quantityInput) // nunca baja de 1

        vm.emitEvent(StockEvent.QuantityIncremented)
        assertEquals("2", vm.state.value.quantityInput)
    }

    @Test
    fun `submit without product shows error and registers nothing`() = runBlocking<Unit> {
        val vm = viewModel()
        vm.emitEvent(StockEvent.SizeSelected("38"))
        vm.emitEvent(StockEvent.QuantityChanged("3"))

        vm.emitEvent(StockEvent.SubmitClicked)

        assertEquals("Selecciona un modelo de calzado", vm.state.value.errorMessage)
        assertTrue(stockRepo.getMovements().isEmpty())
    }

    @Test
    fun `submit without session shows error and registers nothing`() = runBlocking<Unit> {
        val vm = viewModel(user = null)
        vm.emitEvent(StockEvent.ProductSelected(nike))
        vm.emitEvent(StockEvent.SizeSelected("38"))
        vm.emitEvent(StockEvent.QuantityChanged("3"))

        vm.emitEvent(StockEvent.SubmitClicked)

        assertEquals("No hay una sesión activa", vm.state.value.errorMessage)
        assertTrue(stockRepo.getMovements().isEmpty())
        assertEquals(10L, products.items.first { it.id == "p1" }.stock)
    }

    @Test
    fun `successful submit adds stock logs the movement and resets the form`() = runBlocking<Unit> {
        val vm = viewModel()
        vm.await { it.availableProducts.isNotEmpty() }
        vm.emitEvent(StockEvent.ProductSelected(nike))
        vm.emitEvent(StockEvent.GenderSelected(StockGender.MEN))
        vm.emitEvent(StockEvent.SizeSelected("42"))
        vm.emitEvent(StockEvent.QuantityChanged("4"))

        vm.emitEvent(StockEvent.SubmitClicked)
        val state = vm.await { it.successMessage != null }

        assertEquals(14L, products.items.first { it.id == "p1" }.stock)
        assertEquals("Se registraron 4 pares de la talla 42 (Caballero) de \"Zapatilla Nike\"", state.successMessage)
        assertNull(state.selectedProduct)
        assertEquals("", state.size)
        assertEquals("", state.quantityInput)
        assertEquals("", state.searchQuery)

        val withHistory = vm.await { it.movements.isNotEmpty() }
        val movement = withHistory.movements.single()
        assertEquals("maria", movement.username)
        assertEquals("Ana López", movement.userDisplayName)
        assertEquals(4L, movement.quantity)

        // La lista de productos se recarga con el stock nuevo.
        val refreshed = vm.await { s -> s.availableProducts.first { it.id == "p1" }.stock == 14L }
        assertNotNull(refreshed)
    }

    @Test
    fun `failed submit keeps the form and shows the error`() = runBlocking<Unit> {
        val failingRepo = FakeStockRepository(products, failWith = IllegalStateException("Sin espacio"))
        val vm = StockViewModel(
            ListProductsUseCase(products),
            RegisterStockEntryUseCase(failingRepo),
            ObserveStockMovementsUseCase(failingRepo),
            ObserveSessionUseCase(FakeAuth(activeUser))
        )
        vm.emitEvent(StockEvent.ProductSelected(nike))
        vm.emitEvent(StockEvent.SizeSelected("38"))
        vm.emitEvent(StockEvent.QuantityChanged("3"))

        vm.emitEvent(StockEvent.SubmitClicked)
        val state = vm.await { it.errorMessage != null }

        assertEquals("Sin espacio", state.errorMessage)
        assertEquals(nike, state.selectedProduct)
        assertEquals("3", state.quantityInput)
        assertEquals("38", state.size)
        assertEquals(false, state.isSubmitting)
        assertEquals(10L, products.items.first { it.id == "p1" }.stock)
    }

    @Test
    fun `dismiss clears messages`() {
        val vm = viewModel()
        vm.emitEvent(StockEvent.SubmitClicked)
        assertNotNull(vm.state.value.errorMessage)

        vm.emitEvent(StockEvent.DismissMessageClicked)
        assertNull(vm.state.value.errorMessage)
    }
}
