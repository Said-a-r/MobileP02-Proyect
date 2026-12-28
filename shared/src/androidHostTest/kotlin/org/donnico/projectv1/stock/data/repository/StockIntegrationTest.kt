package org.donnico.projectv1.stock.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.local.ProductEntity
import org.donnico.projectv1.product.data.datasource.ProductLocalDataSource
import org.donnico.projectv1.product.data.mapper.toDomain
import org.donnico.projectv1.product.data.repository.ProductRepositoryImpl
import org.donnico.projectv1.stock.data.datasource.StockLocalDataSource
import org.donnico.projectv1.stock.domain.model.StockGender
import org.donnico.projectv1.stock.domain.usecase.RegisterStockEntryUseCase
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class)
class StockIntegrationTest {
    private lateinit var database: DonNicoRoomDatabase
    private lateinit var register: RegisterStockEntryUseCase
    private lateinit var repository: StockRepositoryImpl

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        database = Room.inMemoryDatabaseBuilder(context, DonNicoRoomDatabase::class.java).build()
        val productRepository = ProductRepositoryImpl(ProductLocalDataSource(database.productDao()))
        repository = StockRepositoryImpl(
            StockLocalDataSource(database.stockMovementDao(), database.productDao(), database, productRepository)
        )
        register = RegisterStockEntryUseCase(repository)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private suspend fun seed() {
        database.productDao().insertOrReplace(ProductEntity("p1", "111", "Zapatilla Nike", "Desc", 200.0, 100.0, 10, 2))
        database.productDao().insertOrReplace(ProductEntity("p2", "222", "Sandalia", "Desc", 80.0, 40.0, 4, 1))
    }

    @Test
    fun `entry adds stock in the shared product table and persists the movement`() = runBlocking<Unit> {
        seed()
        val product = database.productDao().findByBarcode("111")!!.toDomain()

        val movement = register("m1", product, 6, StockGender.WOMEN, "38", "maria", "Ana López", 1000L).getOrThrow()

        // El mismo producto que leen el catálogo y el escáner ya tiene el stock nuevo.
        assertEquals(16L, database.productDao().findByBarcode("111")?.stock)
        assertEquals(4L, database.productDao().findByBarcode("222")?.stock)

        val saved = repository.getMovements().single()
        assertEquals(movement, saved)
        assertEquals("p1", saved.productId)
        assertEquals(StockGender.WOMEN, saved.gender)
        assertEquals("38", saved.size)
        assertEquals("maria", saved.username)
    }

    @Test
    fun `consecutive entries accumulate and history is newest first`() = runBlocking<Unit> {
        seed()
        val product = database.productDao().findByBarcode("111")!!.toDomain()

        register("m1", product, 5, StockGender.WOMEN, "38", "maria", "Ana", 1000L).getOrThrow()
        // La segunda entrada usa un producto con stock viejo: Room debe sumar sobre el stock real.
        register("m2", product, 3, StockGender.MEN, "42", "admin", "Said", 2000L).getOrThrow()

        assertEquals(18L, database.productDao().findByBarcode("111")?.stock)
        assertEquals(listOf("m2", "m1"), repository.observeMovements().first().map { it.id })
    }

    @Test
    fun `entry uses product id after barcode is reassigned`() = runBlocking<Unit> {
        seed()
        val selected = database.productDao().findById("p1")!!.toDomain()
        val productRepository = ProductRepositoryImpl(ProductLocalDataSource(database.productDao()))
        assertTrue(productRepository.update(selected.copy(barcode = "333"), selected.stock, false))
        val other = database.productDao().findById("p2")!!.toDomain()
        assertTrue(productRepository.update(other.copy(barcode = "111"), other.stock, false))

        register("after-edit", selected, 2, StockGender.WOMEN, "38", "maria", "Ana", 1000L).getOrThrow()

        assertEquals(12L, database.productDao().findById("p1")?.stock)
        assertEquals(4L, database.productDao().findById("p2")?.stock)
        assertEquals("p1", repository.getMovements().single().productId)
        assertEquals("333", repository.getMovements().single().productBarcode)
    }

    @Test
    fun `unknown product fails without saving anything`() = runBlocking<Unit> {
        seed()
        val ghost = database.productDao().findByBarcode("111")!!.toDomain().copy(id = "missing", barcode = "999", name = "Fantasma")

        val result = register("m1", ghost, 2, StockGender.WOMEN, "38", "maria", "Ana", 1000L)

        assertTrue(result.isFailure)
        assertEquals("Producto no encontrado: Fantasma", result.exceptionOrNull()?.message)
        assertTrue(repository.getMovements().isEmpty())
        assertEquals(10L, database.productDao().findByBarcode("111")?.stock)
    }

    @Test
    fun `duplicate movement id rolls back so stock is not added twice`() = runBlocking<Unit> {
        seed()
        val product = database.productDao().findByBarcode("111")!!.toDomain()
        register("same", product, 5, StockGender.WOMEN, "38", "maria", "Ana", 1000L).getOrThrow()

        val repeated = register("same", product, 5, StockGender.WOMEN, "38", "maria", "Ana", 1000L)

        assertTrue(repeated.isFailure)
        assertEquals(15L, database.productDao().findByBarcode("111")?.stock)
        assertEquals(1, repository.getMovements().size)
    }

    @Test
    fun `invalid input never reaches the database`() = runBlocking<Unit> {
        seed()
        val product = database.productDao().findByBarcode("111")!!.toDomain()

        assertTrue(register("m1", product, 0, StockGender.WOMEN, "38", "maria", "Ana", 1000L).isFailure)
        assertTrue(register("m2", product, 2, StockGender.WOMEN, "44", "maria", "Ana", 1000L).isFailure)

        assertTrue(repository.getMovements().isEmpty())
        assertEquals(10L, database.productDao().findByBarcode("111")?.stock)
    }

    @Test
    fun `movement and product stock survive database reopening`() = runBlocking<Unit> {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val databaseName = "stock-reopen-test.db"
        context.deleteDatabase(databaseName)
        fun openDatabase() = Room.databaseBuilder(context, DonNicoRoomDatabase::class.java, databaseName).build()

        var fileDatabase = openDatabase()
        try {
            fileDatabase.productDao().insertOrReplace(
                ProductEntity("reopen-product", "reopen-111", "Zapatilla", "", 100.0, 50.0, 4, 2)
            )
            val productRepository = ProductRepositoryImpl(ProductLocalDataSource(fileDatabase.productDao()))
            val stockRepository = StockRepositoryImpl(
                StockLocalDataSource(fileDatabase.stockMovementDao(), fileDatabase.productDao(), fileDatabase, productRepository)
            )
            val product = fileDatabase.productDao().findById("reopen-product")!!.toDomain()
            assertTrue(
                RegisterStockEntryUseCase(stockRepository)(
                    "reopen-movement", product, 3, StockGender.WOMEN, "38", "maria", "Ana", 1000L
                ).isSuccess
            )
        } finally {
            fileDatabase.close()
        }

        fileDatabase = openDatabase()
        try {
            assertEquals(7L, fileDatabase.productDao().findById("reopen-product")?.stock)
            val productRepository = ProductRepositoryImpl(ProductLocalDataSource(fileDatabase.productDao()))
            val stockRepository = StockRepositoryImpl(
                StockLocalDataSource(fileDatabase.stockMovementDao(), fileDatabase.productDao(), fileDatabase, productRepository)
            )
            val movement = stockRepository.getMovements().single()
            assertEquals("reopen-movement", movement.id)
            assertEquals("maria", movement.username)
            assertEquals(3L, movement.quantity)
        } finally {
            fileDatabase.close()
            context.deleteDatabase(databaseName)
        }
    }
}
