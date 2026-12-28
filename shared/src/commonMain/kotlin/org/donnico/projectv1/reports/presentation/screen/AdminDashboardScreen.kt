package org.donnico.projectv1.reports.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.home_dashboard
import donnico.shared.generated.resources.home_reports
import donnico.shared.generated.resources.report_last_seven_days
import donnico.shared.generated.resources.report_loading
import donnico.shared.generated.resources.report_low_stock
import donnico.shared.generated.resources.report_low_stock_empty
import donnico.shared.generated.resources.report_error
import donnico.shared.generated.resources.report_no_access
import donnico.shared.generated.resources.report_product_stock
import donnico.shared.generated.resources.report_recent_empty
import donnico.shared.generated.resources.report_recent_sales
import donnico.shared.generated.resources.report_stock_pairs
import donnico.shared.generated.resources.report_today_revenue
import donnico.shared.generated.resources.report_today_sales
import org.donnico.projectv1.core.format.formatBolivianos
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.home.presentation.state.HomeSection
import org.donnico.projectv1.reports.domain.usecase.dailyRevenue
import org.donnico.projectv1.reports.domain.usecase.filterSales
import org.donnico.projectv1.reports.domain.usecase.lowStockProducts
import org.donnico.projectv1.reports.domain.usecase.summarizeSales
import org.donnico.projectv1.reports.presentation.viewmodel.ReportsViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock
import kotlinx.datetime.Instant

@Composable
fun AdminDashboardScreen(
    activeUser: User,
    onNavigate: (HomeSection) -> Unit,
    viewModel: ReportsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(activeUser.username) { viewModel.refreshProducts() }
    val today = Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds())
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    val todaySummary = summarizeSales(filterSales(state.sales, from = today, to = today))
    val lowStock = lowStockProducts(state.products)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
    ) {
        DonNicoHeader(title = stringResource(Res.string.home_dashboard))
        when {
            !activeUser.isAdmin -> DonNicoEmptyState(stringResource(Res.string.report_no_access))
            state.isLoading || state.currentUser?.username != activeUser.username ->
                DonNicoEmptyState(stringResource(Res.string.report_loading))
            else -> {
                if (state.error != null) {
                    DonNicoMessage(stringResource(Res.string.report_error), DonNicoStatus.Error)
                }
                ReportMetric(stringResource(Res.string.report_today_sales), todaySummary.count.toString())
                ReportMetric(
                    stringResource(Res.string.report_today_revenue),
                    formatBolivianos(todaySummary.total),
                )
                ReportMetric(
                    stringResource(Res.string.report_stock_pairs),
                    state.products.sumOf { it.stock }.toString(),
                )

                Text(stringResource(Res.string.report_last_seven_days), style = MaterialTheme.typography.titleMedium)
                DailyRevenueChart(dailyRevenue(state.sales, today))

                Text(stringResource(Res.string.report_low_stock), style = MaterialTheme.typography.titleMedium)
                if (lowStock.isEmpty()) {
                    DonNicoEmptyState(stringResource(Res.string.report_low_stock_empty))
                } else {
                    lowStock.forEach { product ->
                        DonNicoCard(modifier = Modifier.fillMaxWidth()) {
                            Text(product.name)
                            Text(stringResource(Res.string.report_product_stock, product.stock, product.minStock))
                        }
                    }
                }

                TextButton(onClick = { onNavigate(HomeSection.REPORTS) }) {
                    Text(stringResource(Res.string.home_reports))
                }
                Text(stringResource(Res.string.report_recent_sales), style = MaterialTheme.typography.titleMedium)
                ReportSaleList(state.sales.take(5), stringResource(Res.string.report_recent_empty), showSeller = true)
            }
        }
    }
}
