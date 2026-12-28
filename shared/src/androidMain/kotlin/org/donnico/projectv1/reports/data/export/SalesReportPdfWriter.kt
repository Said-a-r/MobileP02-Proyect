package org.donnico.projectv1.reports.data.export

import android.content.ContentResolver
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import org.donnico.projectv1.core.format.formatBolivianos
import org.donnico.projectv1.sales.domain.model.Sale

class SalesReportPdfWriter(private val resolver: ContentResolver) {
    fun write(uri: Uri, sales: List<Sale>, from: String, to: String, seller: String?): Result<Unit> = runCatching {
        val document = PdfDocument()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-BO"))
        val money = ::formatBolivianos
        var pageNumber = 0
        var page: PdfDocument.Page? = null
        var y = 0f

        fun nextPage() {
            page?.let(document::finishPage)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(595, 842, pageNumber).create())
            y = 48f
            paint.color = android.graphics.Color.rgb(0, 44, 122)
            paint.textSize = 18f
            paint.isFakeBoldText = true
            page!!.canvas.drawText("Comercial Don Nico - Reporte de ventas", 40f, y, paint)
            paint.isFakeBoldText = false
            paint.textSize = 11f
            paint.color = android.graphics.Color.BLACK
            y += 28f
            page!!.canvas.drawText("Periodo: $from a $to    Vendedor: ${seller ?: "Todos"}", 40f, y, paint)
            y += 28f
        }

        fun line(value: String, indent: Float = 40f) {
            if (page == null || y > 792f) nextPage()
            page!!.canvas.drawText(value.take(88), indent, y, paint)
            y += 17f
        }

        try {
            nextPage()
            line("Ventas: ${sales.size}    Pares: ${sales.sumOf { sale -> sale.items.sumOf { it.quantity } }}")
            line("Subtotal: ${money(sales.sumOf { it.subtotal })}    Descuentos: ${money(sales.sumOf { it.discountAmount })}")
            line("Total: ${money(sales.sumOf { it.total })}")
            y += 10f
            if (sales.isEmpty()) line("No hay ventas para los filtros seleccionados")
            sales.forEach { sale ->
                line("${dateFormat.format(Date(sale.timestamp))}  ${sale.sellerUsername}  ${money(sale.total)}")
                sale.items.forEach { item -> line("${item.quantity} x ${item.productName}  ${money(item.subtotal)}", 55f) }
                y += 7f
            }
            page?.let(document::finishPage)
            resolver.openOutputStream(uri, "w")?.use(document::writeTo)
                ?: error("No se pudo abrir el archivo PDF")
        } finally {
            document.close()
        }
    }
}
