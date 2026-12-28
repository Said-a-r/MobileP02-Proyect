package org.donnico.projectv1.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import kotlinx.coroutines.runBlocking
import org.donnico.projectv1.App
import org.donnico.projectv1.auth.domain.repository.AuthRepository
import org.donnico.projectv1.di.initKoinAndroid
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.domain.model.ProductSearchResult
import org.donnico.projectv1.product.domain.usecase.FindProductByBarcodeUseCase
import org.donnico.projectv1.reports.presentation.screen.SalesReportScreen
import org.donnico.projectv1.reports.presentation.viewmodel.ReportsViewModel
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType
import org.donnico.projectv1.sales.domain.usecase.CheckoutSaleUseCase
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext
import org.koin.core.context.stopKoin
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.time.Clock

/** Una venta real en Room se refleja en el panel, Mis ventas y el reporte del administrador. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "es-rBO-w411dp-h2400dp")
class ReportsIntegrationUiTest {
    @get:Rule val composeRule = createComposeRule()

    @Before
    fun setUp() {
        stopKoin()
        val app = RuntimeEnvironment.getApplication()
        app.deleteDatabase("donnico_room.db")
        initKoinAndroid(app)
        seedTestUsers()
    }

    @After
    fun tearDown() {
        runCatching { GlobalContext.getOrNull()?.get<DonNicoRoomDatabase>()?.close() }
        stopKoin()
    }

    @Test
    fun chargedSaleAppearsForSellerAndAdministrator() {
        val koin = GlobalContext.get()
        val auth = koin.get<AuthRepository>()
        runBlocking { auth.login("maria", "emp123").getOrThrow() }
        composeRule.setContent { App() }

        val product = runBlocking {
            (koin.get<FindProductByBarcodeUseCase>()("7790000000010") as ProductSearchResult.Found).product
        }
        val result = runBlocking {
            koin.get<CheckoutSaleUseCase>()(
                saleId = "report-checkout-1",
                sellerUsername = auth.currentUser.value!!.username,
                cartItems = listOf(CartItem(product, 1)),
                discountType = DiscountType.Percentage(10.0),
                timestamp = Clock.System.now().toEpochMilliseconds(),
            )
        }
        assertTrue(result.isSuccess)

        composeRule.waitUntil(10_000) { composeRule.onAllNodesWithTextCount("315,00 Bs") > 0 }
        composeRule.onNodeWithContentDescription("Abrir menú de navegación").performClick()
        composeRule.onAllNodesWithText("Mis ventas").onFirst().performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTextCount("Zapatilla urbana (ejemplo) × 1") > 0
        }
        assertTrue(composeRule.onAllNodesWithTextCount("315,00 Bs") > 0)

        auth.logout()
        runBlocking { auth.login("admin", "admin123").getOrThrow() }
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithContentDescriptionCount("Abrir menú de navegación") > 0
        }
        composeRule.onNodeWithContentDescription("Abrir menú de navegación").performClick()
        composeRule.onAllNodesWithText("Reporte de ventas").onFirst().performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTextCount("Zapatilla urbana (ejemplo) × 1") > 0
        }
        assertTrue(composeRule.onAllNodesWithTextCount("315,00 Bs") > 0)
    }

    @Test
    fun sellerWithoutSalesCanBeSelectedInReport() {
        val koin = GlobalContext.get()
        val admin = runBlocking { koin.get<AuthRepository>().login("admin", "admin123").getOrThrow() }
        val viewModel = ReportsViewModel(koin.get(), koin.get(), koin.get(), koin.get())
        composeRule.setContent { SalesReportScreen(activeUser = admin, viewModel = viewModel) }

        composeRule.waitUntil(10_000) { composeRule.onAllNodesWithTextCount("juan") > 0 }
        composeRule.onAllNodesWithText("juan").onFirst().performClick()
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodesWithTextCount("No hay ventas en el período seleccionado") > 0
        }
    }
}
