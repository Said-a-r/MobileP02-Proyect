package org.donnico.projectv1.stock.presentation.screen

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals

class StockFormattersTest {
    @Test
    fun `date is formatted as dd MM yyyy HH mm`() {
        // 2026-03-05 07:09:00 UTC
        assertEquals("05/03/2026 07:09", formatMovementDate(1_772_694_540_000L, TimeZone.UTC))
    }

    @Test
    fun `pairs label uses singular only for one`() {
        assertEquals("1 par", pairsLabel(1))
        assertEquals("2 pares", pairsLabel(2))
    }
}
