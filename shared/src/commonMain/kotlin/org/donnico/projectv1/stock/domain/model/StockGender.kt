package org.donnico.projectv1.stock.domain.model

/** Sección del calzado y tallas disponibles para cada una (igual que StockEntry.tsx). */
enum class StockGender(val label: String, val sizes: List<String>) {
    WOMEN("Dama", listOf("35", "36", "37", "38", "39", "40", "41")),
    MEN("Caballero", listOf("39", "40", "41", "42", "43", "44", "45", "46"));

    fun isValidSize(size: String): Boolean = size in sizes
}
