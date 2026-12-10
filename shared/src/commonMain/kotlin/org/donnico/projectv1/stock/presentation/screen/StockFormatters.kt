package org.donnico.projectv1.stock.presentation.screen

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

/** Fecha del movimiento como `dd/MM/yyyy HH:mm` en la zona horaria indicada. */
fun formatMovementDate(timestamp: Long, timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val dt = Instant.fromEpochMilliseconds(timestamp).toLocalDateTime(timeZone)
    fun two(n: Int) = n.toString().padStart(2, '0')
    return "${two(dt.dayOfMonth)}/${two(dt.monthNumber)}/${dt.year} ${two(dt.hour)}:${two(dt.minute)}"
}

fun pairsLabel(quantity: Long): String = if (quantity == 1L) "$quantity par" else "$quantity pares"
