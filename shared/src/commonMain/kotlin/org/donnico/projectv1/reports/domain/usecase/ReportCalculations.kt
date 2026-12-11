package org.donnico.projectv1.reports.domain.usecase

import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import org.donnico.projectv1.product.domain.model.Product
import org.donnico.projectv1.reports.domain.model.SalesSummary
import org.donnico.projectv1.sales.domain.model.Sale

fun filterSales(
    sales: List<Sale>,
    from: LocalDate? = null,
    to: LocalDate? = null,
    sellerUsername: String? = null,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): List<Sale> = sales.filter { sale ->
    val date = Instant.fromEpochMilliseconds(sale.timestamp).toLocalDateTime(timeZone).date
    (from == null || date >= from) &&
        (to == null || date <= to) &&
        (sellerUsername == null || sale.sellerUsername == sellerUsername)
}.sortedByDescending { it.timestamp }

fun summarizeSales(sales: List<Sale>): SalesSummary = SalesSummary(
    count = sales.size,
    subtotal = sales.sumOf { it.subtotal },
    discounts = sales.sumOf { it.discountAmount },
    total = sales.sumOf { it.total },
    pairs = sales.sumOf { sale -> sale.items.sumOf { it.quantity } },
)

fun dailyRevenue(
    sales: List<Sale>,
    today: LocalDate,
    days: Int = 7,
    timeZone: TimeZone = TimeZone.currentSystemDefault(),
): List<Pair<LocalDate, Double>> = (days - 1 downTo 0).map { offset ->
    val day = today.minus(offset, DateTimeUnit.DAY)
    day to filterSales(sales, from = day, to = day, timeZone = timeZone).sumOf { it.total }
}

fun lowStockProducts(products: List<Product>): List<Product> =
    products.filter { it.stock <= it.minStock }.sortedBy { it.stock }
