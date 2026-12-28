package org.donnico.projectv1.reports.presentation.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.donnico.projectv1.reports.data.export.SalesReportPdfWriter
import org.donnico.projectv1.sales.domain.model.Sale
import org.koin.compose.koinInject

@Composable
actual fun ReportPdfButton(sales: List<Sale>, from: String, to: String, seller: String?) {
    val writer: SalesReportPdfWriter = koinInject()
    var pending by remember { mutableStateOf<List<Sale>?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null) {
            message = writer.write(uri, pending.orEmpty(), from, to, seller).fold(
                onSuccess = { "PDF guardado" },
                onFailure = { it.message ?: "No se pudo guardar el PDF" },
            )
        }
        pending = null
    }
    TextButton(onClick = {
        pending = sales.toList()
        launcher.launch("reporte_ventas_${from}_${to}.pdf")
    }) { Text("Descargar PDF") }
    message?.let { Text(it) }
}
