package org.donnico.projectv1.reports.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.home_reports
import donnico.shared.generated.resources.report_all_sellers
import donnico.shared.generated.resources.report_count
import donnico.shared.generated.resources.report_discounts
import donnico.shared.generated.resources.report_empty_period
import donnico.shared.generated.resources.report_invalid_period
import donnico.shared.generated.resources.report_loading
import donnico.shared.generated.resources.report_no_access
import donnico.shared.generated.resources.report_pairs_sold
import donnico.shared.generated.resources.report_seller
import donnico.shared.generated.resources.report_subtotal
import donnico.shared.generated.resources.report_total
import org.donnico.projectv1.core.format.formatBolivianos
import org.donnico.projectv1.core.format.formatBolivianDate
import org.donnico.projectv1.core.format.parseBolivianDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoHeader
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.reports.domain.usecase.filterSales
import org.donnico.projectv1.reports.domain.usecase.summarizeSales
import org.donnico.projectv1.reports.presentation.viewmodel.ReportsViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
fun SalesReportScreen(activeUser: User, viewModel: ReportsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    LaunchedEffect(activeUser.username) { viewModel.refreshSellers() }
    val today = Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds())
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    var fromText by rememberSaveable { mutableStateOf(formatBolivianDate(today.minus(6, DateTimeUnit.DAY))) }
    var toText by rememberSaveable { mutableStateOf(formatBolivianDate(today)) }
    var seller by rememberSaveable { mutableStateOf<String?>(null) }
    val from = parseBolivianDate(fromText)
    val to = parseBolivianDate(toText)
    val validPeriod = from != null && to != null && from <= to
    val filtered = if (validPeriod) filterSales(state.sales, from, to, seller) else emptyList()
    val summary = summarizeSales(filtered)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
    ) {
        DonNicoHeader(title = stringResource(Res.string.home_reports))
        when {
            !activeUser.isAdmin -> DonNicoEmptyState(stringResource(Res.string.report_no_access))
            state.isLoading || state.currentUser?.username != activeUser.username ->
                DonNicoEmptyState(stringResource(Res.string.report_loading))
            else -> {
                ReportPeriodFilter(fromText, toText, { fromText = it }, { toText = it })
                Text(stringResource(Res.string.report_seller), style = MaterialTheme.typography.titleMedium)
                FilterChip(
                    selected = seller == null,
                    onClick = { seller = null },
                    label = { Text(stringResource(Res.string.report_all_sellers)) },
                )
                (state.sellerUsernames + activeUser.username + state.sales.map { it.sellerUsername })
                    .distinct().sorted().forEach { username ->
                        FilterChip(
                            selected = seller == username,
                            onClick = { seller = username },
                            label = { Text(username) },
                        )
                    }
                if (!validPeriod) {
                    DonNicoEmptyState(stringResource(Res.string.report_invalid_period))
                } else {
                    ReportPdfButton(filtered, fromText, toText, seller)
                    ReportMetric(stringResource(Res.string.report_count), summary.count.toString())
                    ReportMetric(stringResource(Res.string.report_subtotal), formatBolivianos(summary.subtotal))
                    ReportMetric(stringResource(Res.string.report_discounts), formatBolivianos(summary.discounts))
                    ReportMetric(stringResource(Res.string.report_total), formatBolivianos(summary.total))
                    ReportMetric(stringResource(Res.string.report_pairs_sold), summary.pairs.toString())
                    ReportSaleList(filtered, stringResource(Res.string.report_empty_period), showSeller = true)
                }
            }
        }
    }
}
