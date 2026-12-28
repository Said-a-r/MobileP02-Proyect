package org.donnico.projectv1.exchange.data.repository

import androidx.room.withTransaction
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.donnico.projectv1.auth.data.local.UserDao
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.exchange.data.dto.ExchangeArchive
import org.donnico.projectv1.exchange.data.dto.SaleArchive
import org.donnico.projectv1.exchange.data.security.ExchangeCipher
import org.donnico.projectv1.exchange.domain.repository.ExchangeRepository
import org.donnico.projectv1.product.data.local.DonNicoRoomDatabase
import org.donnico.projectv1.product.data.local.ProductDao
import org.donnico.projectv1.sales.data.local.SaleDao
import org.donnico.projectv1.stock.data.local.StockMovementDao

class RoomExchangeRepository(
    private val database: DonNicoRoomDatabase,
    private val products: ProductDao,
    private val users: UserDao,
    private val sales: SaleDao,
    private val movements: StockMovementDao,
    private val cipher: ExchangeCipher,
) : ExchangeRepository {
    private val json = Json { ignoreUnknownKeys = false }

    override suspend fun export(user: User, passphrase: String): ByteArray {
        val archive = database.withTransaction {
            if (user.isAdmin) {
                ExchangeArchive(
                    kind = "admin_snapshot",
                    sourceUsername = user.username,
                    generatedAt = System.currentTimeMillis(),
                    products = products.getAll(),
                    users = users.getAll(),
                    sales = sales.getAll().map { SaleArchive(it.sale, it.items) },
                    movements = movements.getAll(),
                )
            } else {
                ExchangeArchive(
                    kind = "seller_changes",
                    sourceUsername = user.username,
                    generatedAt = System.currentTimeMillis(),
                    sales = sales.getAll().filter { it.sale.sellerUsername == user.username }
                        .map { SaleArchive(it.sale, it.items) },
                    movements = movements.getAll().filter { it.username == user.username },
                )
            }
        }
        return cipher.encrypt(json.encodeToString(archive).encodeToByteArray(), passphrase)
    }

    override suspend fun import(user: User?, bytes: ByteArray, passphrase: String): Result<Unit> = runCatching {
        val archive = json.decodeFromString<ExchangeArchive>(cipher.decrypt(bytes, passphrase).decodeToString())
        require(archive.version == 1) { "Versión de archivo incompatible" }
        when {
            user == null -> {
                require(users.countUsers() == 0L) { "Inicia sesión para importar en este dispositivo" }
                require(archive.kind == "admin_snapshot") { "Se necesita un archivo del administrador" }
                installSnapshot(archive)
            }
            user.isAdmin -> {
                require(archive.kind == "seller_changes") { "Selecciona un archivo de vendedor" }
                mergeSellerChanges(archive)
            }
            else -> {
                require(archive.kind == "admin_snapshot") { "Selecciona un archivo del administrador" }
                installSnapshot(archive, currentSeller = user.username)
            }
        }
    }

    private suspend fun mergeSellerChanges(archive: ExchangeArchive) = database.withTransaction {
        require(archive.products.isEmpty() && archive.users.isEmpty()) { "El archivo de vendedor contiene datos inesperados" }
        val sender = users.findByUsername(archive.sourceUsername)
        require(sender?.role == "EMPLOYEE") { "Vendedor no reconocido" }
        require(archive.sales.all { it.sale.sellerUsername == archive.sourceUsername }) { "Vendedor de venta inválido" }
        require(archive.movements.all { it.username == archive.sourceUsername }) { "Vendedor de movimiento inválido" }
        require(archive.sales.map { it.sale.id }.distinct().size == archive.sales.size) { "Ventas duplicadas en archivo" }
        require(archive.movements.map { it.id }.distinct().size == archive.movements.size) { "Entradas duplicadas en archivo" }

        // Las entradas se aplican antes que las ventas que pueden consumir ese stock.
        archive.movements.forEach { record ->
            require(record.quantity > 0) { "Cantidad de entrada inválida" }
            val existing = movements.findById(record.id)
            if (existing != null) {
                require(existing == record) { "Movimiento duplicado con datos distintos" }
            } else {
                require(products.adjustStock(record.productId, record.quantity) == 1) {
                    "Producto de entrada no encontrado: ${record.productName}"
                }
                movements.insert(record)
            }
        }
        archive.sales.forEach { record ->
            require(record.items.isNotEmpty() && record.items.all { it.saleId == record.sale.id && it.quantity > 0 }) {
                "Detalle de venta inválido"
            }
            val existing = sales.findById(record.sale.id)
            if (existing != null) {
                require(existing.sale == record.sale) { "Venta duplicada con datos distintos" }
                require(existing.items.map { it.copy(id = 0L) }.toSet() == record.items.map { it.copy(id = 0L) }.toSet()) {
                    "Detalle de venta duplicada con datos distintos"
                }
            } else {
                record.items.forEach { item ->
                    require(products.adjustStock(item.productId, -item.quantity) == 1) {
                        "Stock insuficiente o producto ausente: ${item.productName}"
                    }
                }
                sales.insertSale(record.sale)
                sales.insertSaleItems(record.items.map { it.copy(id = 0L) })
            }
        }
    }

    private suspend fun installSnapshot(archive: ExchangeArchive, currentSeller: String? = null) =
        database.withTransaction {
            require(archive.users.count { it.role == "ADMIN" } == 1) { "Archivo sin administrador único" }
            require(archive.users.any { it.username == archive.sourceUsername && it.role == "ADMIN" }) {
                "Origen administrador inválido"
            }
            if (currentSeller != null) {
                require(archive.users.any { it.username == currentSeller && it.active }) {
                    "El vendedor no figura activo en el archivo"
                }
                val archivedSales = archive.sales.associateBy { it.sale.id }
                val archivedMovements = archive.movements.associateBy { it.id }
                require(sales.getAll().filter { it.sale.sellerUsername == currentSeller }.all { local ->
                    val remote = archivedSales[local.sale.id]
                    remote != null && remote.sale == local.sale &&
                        remote.items.map { it.copy(id = 0L) }.toSet() == local.items.map { it.copy(id = 0L) }.toSet()
                }) {
                    "Hay ventas locales pendientes de enviar al administrador"
                }
                require(movements.getAll().filter { it.username == currentSeller }.all { local ->
                    archivedMovements[local.id] == local
                }) {
                    "Hay entradas de stock pendientes de enviar al administrador"
                }
            }
            require(archive.products.all { it.stock >= 0 && it.minStock >= 0 }) { "Stock inválido en archivo" }
            sales.deleteAllItems()
            sales.deleteAllSales()
            movements.deleteAll()
            products.deleteAll()
            users.deleteAll()
            archive.users.forEach { users.insert(it) }
            archive.products.forEach { products.insertOrReplace(it) }
            archive.sales.forEach { record ->
                sales.insertSale(record.sale)
                sales.insertSaleItems(record.items)
            }
            archive.movements.forEach { movements.insert(it) }
        }
}
