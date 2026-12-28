package org.donnico.projectv1.sales.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.runBlocking
import org.donnico.projectv1.auth.data.local.UserEntity
import org.donnico.projectv1.auth.domain.model.UserRole
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.local.ProductEntity
import org.donnico.projectv1.product.data.datasource.ProductLocalDataSource
import org.donnico.projectv1.product.data.mapper.toDomain
import org.donnico.projectv1.product.data.repository.ProductRepositoryImpl
import org.donnico.projectv1.sales.data.datasource.SalesLocalDataSource
import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType
import org.donnico.projectv1.sales.domain.usecase.CalculateSaleTotalsUseCase
import org.donnico.projectv1.sales.domain.usecase.CheckoutSaleUseCase
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class SalesIntegrationTest {

    @Test
    fun checkoutUsesProductIdAfterBarcodeIsReassigned() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()
        try {
            val productDao = database.productDao()
            productDao.insertOrReplace(ProductEntity("p1", "111", "Zapatilla", "", 100.0, 50.0, 5, 1))
            productDao.insertOrReplace(ProductEntity("p2", "222", "Sandalia", "", 80.0, 40.0, 7, 1))
            val selected = productDao.findById("p1")!!.toDomain()
            val productRepository = ProductRepositoryImpl(ProductLocalDataSource(productDao))

            assertTrue(productRepository.update(selected.copy(barcode = "333"), selected.stock, false))
            val other = productDao.findById("p2")!!.toDomain()
            assertTrue(productRepository.update(other.copy(barcode = "111"), other.stock, false))

            val salesRepository = SalesRepositoryImpl(
                SalesLocalDataSource(database.saleDao(), productDao, database, productRepository)
            )
            val result = CheckoutSaleUseCase(salesRepository, CalculateSaleTotalsUseCase())(
                saleId = "sale-after-edit",
                sellerUsername = "admin",
                cartItems = listOf(CartItem(selected, 2)),
                discountType = DiscountType.None,
                timestamp = 1000L
            )

            assertTrue(result.isSuccess)
            assertEquals(3L, productDao.findById("p1")?.stock)
            assertEquals(7L, productDao.findById("p2")?.stock)
        } finally {
            database.close()
        }
    }

    @Test
    fun successfulCheckoutWithAdminAndEmployeeAppliesDiscountAndDecrementsStock() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()

        try {
            val userDao = database.userDao()
            val productDao = database.productDao()
            val saleDao = database.saleDao()

            userDao.insert(UserEntity("admin", "Admin User", "pass", UserRole.ADMIN.name, true, "2026-01-01"))
            userDao.insert(UserEntity("employee1", "Employee One", "pass", UserRole.EMPLOYEE.name, true, "2026-01-01"))

            productDao.insertOrReplace(ProductEntity("p1", "111", "Zapatilla Nike", "Desc", 200.0, 100.0, 10, 2))
            productDao.insertOrReplace(ProductEntity("p2", "222", "Zapatilla Adidas", "Desc", 150.0, 75.0, 5, 2))

            val productRepository = ProductRepositoryImpl(ProductLocalDataSource(productDao))
            val salesLocalDataSource = SalesLocalDataSource(saleDao, productDao, database, productRepository)
            val salesRepository = SalesRepositoryImpl(salesLocalDataSource)
            val checkoutUseCase = CheckoutSaleUseCase(salesRepository, CalculateSaleTotalsUseCase())

            // 1. Checkout with ADMIN
            val p1 = productDao.findByBarcode("111")!!.toDomain()
            val cartAdmin = listOf(CartItem(product = p1, quantity = 3L))

            val resultAdmin = checkoutUseCase(
                saleId = "sale-admin-1",
                sellerUsername = "admin",
                cartItems = cartAdmin,
                discountType = DiscountType.Percentage(10.0),
                timestamp = 1000L
            )

            assertTrue(resultAdmin.isSuccess)
            assertEquals("admin", saleDao.getAll().first().sale.sellerUsername)
            assertEquals(540.0, saleDao.getAll().first().sale.total)
            assertEquals(60.0, saleDao.getAll().first().sale.discountAmount)
            assertEquals(7, productDao.findByBarcode("111")?.stock)

            // 2. Checkout with EMPLOYEE
            val p2 = productDao.findByBarcode("222")!!.toDomain()
            val cartEmployee = listOf(CartItem(product = p2, quantity = 2L))

            val resultEmployee = checkoutUseCase(
                saleId = "sale-emp-1",
                sellerUsername = "employee1",
                cartItems = cartEmployee,
                discountType = DiscountType.None,
                timestamp = 2000L
            )

            assertTrue(resultEmployee.isSuccess)
            val salesList = saleDao.getAll()
            assertEquals(2, salesList.size)
            assertEquals("employee1", salesList.find { it.sale.id == "sale-emp-1" }?.sale?.sellerUsername)
            assertEquals(3, productDao.findByBarcode("222")?.stock)

        } finally {
            database.close()
        }
    }

    @Test
    fun atomicRollbackOnFailureDoesNotModifyStockOrInsertSale() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()

        try {
            val userDao = database.userDao()
            val productDao = database.productDao()
            val saleDao = database.saleDao()

            userDao.insert(UserEntity("admin", "Admin", "pass", UserRole.ADMIN.name, true, "2026-01-01"))
            productDao.insertOrReplace(ProductEntity("p1", "111", "Zapatilla", "Desc", 100.0, 50.0, 5, 2))
            productDao.insertOrReplace(ProductEntity("p2", "222", "Sandalia", "Desc", 80.0, 40.0, 1, 1))

            val productRepository = ProductRepositoryImpl(ProductLocalDataSource(productDao))
            val salesLocalDataSource = SalesLocalDataSource(saleDao, productDao, database, productRepository)
            val salesRepository = SalesRepositoryImpl(salesLocalDataSource)
            val checkoutUseCase = CheckoutSaleUseCase(salesRepository, CalculateSaleTotalsUseCase())

            val p1 = productDao.findByBarcode("111")!!.toDomain()
            val p2 = productDao.findByBarcode("222")!!.toDomain()

            val cartItems = listOf(
                CartItem(product = p1, quantity = 2L),
                // El carrito conserva un stock antiguo; Room debe detectar el stock real.
                CartItem(product = p2.copy(stock = 5), quantity = 5L)
            )

            val result = checkoutUseCase(
                saleId = "sale-fail-1",
                sellerUsername = "admin",
                cartItems = cartItems,
                discountType = DiscountType.None,
                timestamp = 3000L
            )

            assertTrue(result.isFailure)
            assertEquals(
                "Stock insuficiente para Sandalia (Disponible: 1, Requerido: 5)",
                result.exceptionOrNull()?.message
            )
            assertEquals(0, saleDao.getAll().size)
            assertEquals(5, productDao.findByBarcode("111")?.stock)
            assertEquals(1, productDao.findByBarcode("222")?.stock)

        } finally {
            database.close()
        }
    }

    @Test
    fun duplicateSaleIdFailsWithoutReplacingSaleOrDiscountingStockAgain() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()
        try {
            database.productDao().insertOrReplace(
                ProductEntity("duplicate-product", "dup-111", "Zapatilla", "", 100.0, 50.0, 5, 2)
            )
            val productRepository = ProductRepositoryImpl(ProductLocalDataSource(database.productDao()))
            val salesRepository = SalesRepositoryImpl(
                SalesLocalDataSource(database.saleDao(), database.productDao(), database, productRepository)
            )
            val checkout = CheckoutSaleUseCase(salesRepository, CalculateSaleTotalsUseCase())
            val product = database.productDao().findById("duplicate-product")!!.toDomain()
            assertTrue(checkout("same-sale", "admin", listOf(CartItem(product, 1)), DiscountType.None, 1000L).isSuccess)
            assertTrue(checkout("same-sale", "maria", listOf(CartItem(product, 1)), DiscountType.None, 2000L).isFailure)

            assertEquals(4L, database.productDao().findById("duplicate-product")?.stock)
            val saved = database.saleDao().getAll().single()
            assertEquals("admin", saved.sale.sellerUsername)
            assertEquals(1000L, saved.sale.timestamp)
            assertEquals(1, saved.items.size)
        } finally {
            database.close()
        }
    }

    @Test
    fun checkoutAndStockSurviveDatabaseReopening() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val databaseName = "sale-reopen-test.db"
        context.deleteDatabase(databaseName)
        fun openDatabase() = Room.databaseBuilder(context, DonNicoRoomDatabase::class.java, databaseName).build()

        var database = openDatabase()
        try {
            database.productDao().insertOrReplace(
                ProductEntity("reopen-product", "reopen-222", "Sandalia", "", 80.0, 40.0, 5, 2)
            )
            val productRepository = ProductRepositoryImpl(ProductLocalDataSource(database.productDao()))
            val salesRepository = SalesRepositoryImpl(
                SalesLocalDataSource(database.saleDao(), database.productDao(), database, productRepository)
            )
            val product = database.productDao().findById("reopen-product")!!.toDomain()
            val checkout = CheckoutSaleUseCase(salesRepository, CalculateSaleTotalsUseCase())
            assertTrue(
                checkout("reopen-sale", "maria", listOf(CartItem(product, 2)), DiscountType.Fixed(10.0), 3000L)
                    .isSuccess
            )
        } finally {
            database.close()
        }

        database = openDatabase()
        try {
            assertEquals(3L, database.productDao().findById("reopen-product")?.stock)
            val saved = database.saleDao().getAll().single()
            assertEquals("reopen-sale", saved.sale.id)
            assertEquals("maria", saved.sale.sellerUsername)
            assertEquals(150.0, saved.sale.total)
            assertEquals(2L, saved.items.single().quantity)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }
}
