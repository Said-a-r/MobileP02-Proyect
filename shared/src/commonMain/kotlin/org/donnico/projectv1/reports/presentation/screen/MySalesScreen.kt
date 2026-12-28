package org.donnico.projectv1.reports.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.home_my_sales
import donnico.shared.generated.resources.report_count
import donnico.shared.generated.resources.report_empty_period
import donnico.shared.generated.resources.report_invalid_period
import donnico.shared.generated.resources.report_loading
import donnico.shared.generated.resources.report_no_access
import donnico.shared.generated.resources.report_total
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import org.donnico.projectv1.auth.domain.model.User
import org.donnico.projectv1.core.format.formatBolivianos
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
fun MySalesScreen(activeUser: User, viewModel: ReportsViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    val today = Instant.fromEpochMilliseconds(Clock.System.now().toEpochMilliseconds())
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    var fromText by rememberSaveable { mutableStateOf(today.minus(6, DateTimeUnit.DAY).toString()) }
    var toText by rememberSaveable { mutableStateOf(today.toString()) }
    val from = runCatching { LocalDate.parse(fromText) }.getOrNull()
    val to = runCatching { LocalDate.parse(toText) }.getOrNull()
    val validPeriod = from != null && to != null && from <= to
    val ownSales = state.sales.filter { it.sellerUsername == state.currentUser?.username }
    val filtered = if (validPeriod) filterSales(ownSales, from, to) else emptyList()
    val summary = summarizeSales(filtered)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(DonNicoSpacing.Large),
        verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Large),
    ) {
        DonNicoHeader(title = stringResource(Res.string.home_my_sales), subtitle = state.currentUser?.name)
        when {
            activeUser.isAdmin -> DonNicoEmptyState(stringResource(Res.string.report_no_access))
            state.isLoading || state.currentUser?.username != activeUser.username ->
                DonNicoEmptyState(stringResource(Res.string.report_loading))
            else -> {
                ReportPeriodFilter(fromText, toText, { fromText = it }, { toText = it })
                if (!validPeriod) {
                    DonNicoEmptyState(stringResource(Res.string.report_invalid_period))
                } else {
                    ReportMetric(stringResource(Res.string.report_count), summary.count.toString())
                    ReportMetric(stringResource(Res.string.report_total), formatBolivianos(summary.total))
                    ReportSaleList(filtered, stringResource(Res.string.report_empty_period), showSeller = false)
                }
            }
        }
    }
}
