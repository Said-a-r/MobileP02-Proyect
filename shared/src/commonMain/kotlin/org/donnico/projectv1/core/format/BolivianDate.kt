package org.donnico.projectv1.core.format

import kotlinx.datetime.LocalDate

fun formatBolivianDate(date: LocalDate): String =
    "${date.dayOfMonth.toString().padStart(2, '0')}/${date.monthNumber.toString().padStart(2, '0')}/${date.year}"

fun parseBolivianDate(input: String): LocalDate? {
    val parts = Regex("""(\d{2})/(\d{2})/(\d{4})""").matchEntire(input.trim())?.destructured
    return if (parts != null) {
        runCatching { LocalDate(parts.component3().toInt(), parts.component2().toInt(), parts.component1().toInt()) }.getOrNull()
    } else {
        // Conserva filtros previos guardados en formato ISO al actualizar la app.
        runCatching { LocalDate.parse(input.trim()) }.getOrNull()
    }
}
