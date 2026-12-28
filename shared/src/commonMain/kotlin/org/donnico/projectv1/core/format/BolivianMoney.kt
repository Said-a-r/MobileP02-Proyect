package org.donnico.projectv1.core.format

import kotlin.math.abs
import kotlin.math.roundToLong

/** Formato comercial de la app: 1.234,50 Bs. */
fun formatBolivianAmount(value: Double): String {
    val cents = (value * 100).roundToLong()
    val whole = abs(cents / 100).toString().reversed().chunked(3).joinToString(".").reversed()
    val fraction = abs(cents % 100).toString().padStart(2, '0')
    return "${if (cents < 0) "-" else ""}$whole,$fraction"
}

fun formatBolivianos(value: Double): String = "${formatBolivianAmount(value)} Bs"

/** Acepta la escritura boliviana y precios antiguos guardados con punto decimal. */
fun parseBolivianAmount(input: String): Double? {
    val text = input.trim().replace(" ", "")
    val normalized = when {
        text.matches(Regex("""\d{1,3}(?:\.\d{3})+(?:,\d{1,2})?""")) ->
            text.replace(".", "").replace(',', '.')
        text.matches(Regex("""\d+(?:,\d{1,2})?""")) -> text.replace(',', '.')
        text.matches(Regex("""\d+(?:\.\d{1,2})?""")) -> text
        else -> return null
    }
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}
