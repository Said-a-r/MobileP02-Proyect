package org.donnico.projectv1.reports.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.home_dashboard
import donnico.shared.generated.resources.report_available_models
import donnico.shared.generated.resources.report_error
import donnico.shared.generated.resources.report_loading
import donnico.shared.generated.resources.report_my_recent_empty
import donnico.shared.generated.resources.report_no_access
import donnico.shared.generated.resources.report_recent_sales
import donnico.shared.generated.resources.report_today_revenue
import donnico.shared.generated.resources.report_today_sales
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.core.format.formatBolivianos
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.components.DonNicoMessage
import org.donnico.projectv1.designsystem.components.DonNicoStatus
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.reports.domain.usecase.filterSales
import org.donnico.projectv1.reports.domain.usecase.summarizeSales
import org.donnico.projectv1.reports.presentation.viewmodel.ReportsViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
fun EmployeeDashboardScreen(
    activeUser: User,
    viewModel: ReportsViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(activeUser.username) { viewModel.refreshProducts() }
    val today = Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds())
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    val ownSales = state.sales.filter { it.sellerUsername == state.currentUser?.username }
    val todaySummary = summarizeSales(filterSales(ownSales, from = today, to = today))

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
    ) {
        DonNicoHeader(title = stringResource(Res.string.home_dashboard), subtitle = state.currentUser?.name)
        when {
            activeUser.isAdmin -> DonNicoEmptyState(stringResource(Res.string.report_no_access))
            state.isLoading || state.currentUser?.username != activeUser.username ->
                DonNicoEmptyState(stringResource(Res.string.report_loading))
            else -> {
                if (state.error != null) {
                    DonNicoMessage(stringResource(Res.string.report_error), DonNicoStatus.Error)
                }
                ReportMetric(stringResource(Res.string.report_today_sales), todaySummary.count.toString())
                ReportMetric(stringResource(Res.string.report_today_revenue), formatBolivianos(todaySummary.total))
                ReportMetric(
                    stringResource(Res.string.report_available_models),
                    state.products.count { it.stock > 0 }.toString(),
                )
                Text(stringResource(Res.string.report_recent_sales), style = MaterialTheme.typography.titleMedium)
                ReportSaleList(ownSales.take(5), stringResource(Res.string.report_my_recent_empty), showSeller = false)
            }
        }
    }
}
