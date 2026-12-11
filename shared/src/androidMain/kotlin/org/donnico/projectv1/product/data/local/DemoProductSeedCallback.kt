package org.donnico.projectv1.product.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Inserta los productos de demostración solo cuando la base queda vacía por Room:
 * al crearla por primera vez o al rehacerla en una actualización destructiva.
 * Abrir la app de nuevo no los vuelve a insertar, así un producto borrado no reaparece.
 */
object DemoProductSeedCallback : RoomDatabase.Callback() {
    @Volatile
    private var seedAfterDestructiveMigration = false

    override fun onCreate(db: SupportSQLiteDatabase) {
        insertDemoProducts(db)
    }

    // Room llama a este método antes de recrear las tablas, por eso se inserta en onOpen.
    override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
        seedAfterDestructiveMigration = true
    }

    override fun onOpen(db: SupportSQLiteDatabase) {
        if (!seedAfterDestructiveMigration) return
        seedAfterDestructiveMigration = false
        insertDemoProducts(db)
    }

    private fun insertDemoProducts(db: SupportSQLiteDatabase) {
        val products = listOf(
            ProductEntity(
                "product-1", "7790000000010", "Zapatilla urbana",
                "Zapatilla de uso diario", 350.0, 190.0, 12, 3
            ),
            ProductEntity(
                "product-2", "7790000000027", "Sandalia dama",
                "Sandalia de tiras para temporada de verano", 220.0, 115.0, 8, 3
            ),
            ProductEntity(
                "product-3", "7790000000034", "Bota caballero",
                "Bota de cuero con suela de goma", 480.0, 265.0, 5, 2
            )
        )
        products.forEach { product ->
            db.execSQL(
                """INSERT INTO product (id, barcode, name, description, price, costPrice, stock, minStock)
                   VALUES (?, ?, ?, ?, ?, ?, ?, ?)""",
                arrayOf<Any>(
                    product.id, product.barcode, product.name, product.description,
                    product.price, product.costPrice, product.stock, product.minStock
                )
            )
        }
    }
}
