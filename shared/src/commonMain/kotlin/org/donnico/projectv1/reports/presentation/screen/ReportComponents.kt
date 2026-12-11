package org.donnico.projectv1.reports.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.donnico.projectv1.designsystem.components.DonNicoCard
import org.donnico.projectv1.designsystem.components.DonNicoEmptyState
import org.donnico.projectv1.designsystem.components.DonNicoTextField
import org.donnico.projectv1.designsystem.theme.DonNicoColors
import org.donnico.projectv1.designsystem.theme.DonNicoSpacing
import org.donnico.projectv1.sales.domain.model.Sale
import org.jetbrains.compose.resources.stringResource
import donnico.shared.generated.resources.Res
import donnico.shared.generated.resources.report_sale_discount
import donnico.shared.generated.resources.report_subtotal
import donnico.shared.generated.resources.report_from
import donnico.shared.generated.resources.report_to
import kotlin.math.roundToLong

internal fun formatReportMoney(amount: Double): String {
    val cents = (amount * 100).roundToLong()
    return "${cents / 100},${(cents % 100).toString().padStart(2, '0')}"
}

internal fun formatReportDate(timestamp: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val dateTime = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(timeZone)
    fun two(value: Int) = value.toString().padStart(2, '0')
    return "${two(dateTime.dayOfMonth)}/${two(dateTime.monthNumber)}/${dateTime.year} " +
        "${two(dateTime.hour)}:${two(dateTime.minute)}"
}

@Composable
internal fun ReportMetric(label: String, value: String, modifier: Modifier = Modifier) {
    DonNicoCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = DonNicoColors.TextMuted)
        Text(value, style = MaterialTheme.typography.headlineSmall)
    }
}

@Composable
internal fun ReportSaleList(sales: List<Sale>, emptyLabel: String, showSeller: Boolean) {
    if (sales.isEmpty()) {
        DonNicoEmptyState(emptyLabel)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
        sales.forEach { sale ->
            DonNicoCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            sale.items.joinToString { "${it.productName} × ${it.quantity}" },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Text(
                            buildString {
                                append(formatReportDate(sale.timestamp))
                                if (showSeller) append(" · ${sale.sellerUsername}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = DonNicoColors.TextMuted,
                        )
                    }
                    Text("Bs ${formatReportMoney(sale.total)}", style = MaterialTheme.typography.titleMedium)
                }
                if (sale.discountAmount > 0) {
                    Text(
                        stringResource(Res.string.report_sale_discount, formatReportMoney(sale.discountAmount)),
                        style = MaterialTheme.typography.bodySmall,
                        color = DonNicoColors.TextMuted,
                    )
                }
                Text(
                    "${stringResource(Res.string.report_subtotal)}: Bs ${formatReportMoney(sale.subtotal)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DonNicoColors.TextMuted,
                )
            }
        }
    }
}

@Composable
internal fun ReportPeriodFilter(
    from: String,
    to: String,
    onFromChanged: (String) -> Unit,
    onToChanged: (String) -> Unit,
) {
    DonNicoCard(modifier = Modifier.fillMaxWidth()) {
        DonNicoTextField(
            value = from,
            onValueChange = onFromChanged,
            label = stringResource(Res.string.report_from),
        )
        DonNicoTextField(
            value = to,
            onValueChange = onToChanged,
            label = stringResource(Res.string.report_to),
        )
    }
}

@Composable
internal fun DailyRevenueChart(days: List<Pair<kotlinx.datetime.LocalDate, Double>>) {
    val maximum = days.maxOfOrNull { it.second }?.coerceAtLeast(1.0) ?: 1.0
    DonNicoCard(modifier = Modifier.fillMaxWidth()) {
        days.forEach { (day, total) ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DonNicoSpacing.Small)) {
                Text("${day.dayOfMonth}/${day.monthNumber}", modifier = Modifier.weight(1f))
                Text("Bs ${formatReportMoney(total)}")
            }
            LinearProgressIndicator(
                progress = { (total / maximum).toFloat() },
                modifier = Modifier.fillMaxWidth().padding(bottom = DonNicoSpacing.Small),
            )
        }
    }
}
