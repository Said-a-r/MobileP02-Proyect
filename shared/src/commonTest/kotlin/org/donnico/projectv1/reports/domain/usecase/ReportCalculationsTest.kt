package org.donnico.projectv1.reports.domain.usecase

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.model.SaleItem
import kotlin.test.Test
import kotlin.test.assertEquals

class ReportCalculationsTest {
    private fun sale(id: String, day: String, seller: String, subtotal: Double, discount: Double): Sale = Sale(
        id = id,
        timestamp = Instant.parse("${day}T12:00:00Z").toEpochMilliseconds(),
        sellerUsername = seller,
        items = listOf(SaleItem("p1", "111", "Zapatilla", 100.0, 50.0, 2, 200.0)),
        subtotal = subtotal,
        discountAmount = discount,
        total = subtotal - discount,
    )

    @Test
    fun filtersInclusivePeriodAndSellerAndSumsDiscounts() {
        val sales = listOf(
            sale("a", "2026-01-01", "maria", 200.0, 20.0),
            sale("b", "2026-01-02", "juan", 100.0, 0.0),
            sale("c", "2026-01-03", "maria", 300.0, 30.0),
        )
        val filtered = filterSales(
            sales,
            from = LocalDate.parse("2026-01-01"),
            to = LocalDate.parse("2026-01-03"),
            sellerUsername = "maria",
            timeZone = TimeZone.UTC,
        )

        assertEquals(listOf("c", "a"), filtered.map { it.id })
        val summary = summarizeSales(filtered)
        assertEquals(2, summary.count)
        assertEquals(500.0, summary.subtotal)
        assertEquals(50.0, summary.discounts)
        assertEquals(450.0, summary.total)
        assertEquals(4L, summary.pairs)
    }

    @Test
    fun dailyTotalsAndLowStockReflectRealInput() {
        val sales = listOf(
            sale("a", "2026-01-01", "maria", 200.0, 20.0),
            sale("b", "2026-01-02", "juan", 100.0, 0.0),
        )
        val days = dailyRevenue(sales, LocalDate.parse("2026-01-03"), days = 3, timeZone = TimeZone.UTC)
        assertEquals(listOf(180.0, 100.0, 0.0), days.map { it.second })

        val products = listOf(
            Product("p1", "111", "A", "", 10.0, 5.0, 2, 2),
            Product("p2", "222", "B", "", 10.0, 5.0, 8, 2),
        )
        assertEquals(listOf("A"), lowStockProducts(products).map { it.name })
    }
}
