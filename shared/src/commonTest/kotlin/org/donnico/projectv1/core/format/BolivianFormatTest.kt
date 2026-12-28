package org.donnico.projectv1.core.format

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class BolivianFormatTest {
    @Test
    fun moneyUsesBolivianSeparatorsAndCurrencySuffix() {
        assertEquals("1.234,50 Bs", formatBolivianos(1234.5))
        assertEquals("0,01 Bs", formatBolivianos(0.01))
        assertEquals("-70,25 Bs", formatBolivianos(-70.25))
    }

    @Test
    fun priceInputAcceptsBolivianAndExistingDecimalNotation() {
        assertEquals(1234.5, parseBolivianAmount("1.234,50"))
        assertEquals(1234.5, parseBolivianAmount("1234.50"))
        assertEquals(1234.0, parseBolivianAmount("1.234"))
        assertNull(parseBolivianAmount("1,234,50"))
    }

    @Test
    fun reportDatesUseDayMonthYearAndReadOldSavedFilters() {
        val date = LocalDate(2026, 12, 28)
        assertEquals("28/12/2026", formatBolivianDate(date))
        assertEquals(date, parseBolivianDate("28/12/2026"))
        assertEquals(date, parseBolivianDate("2026-12-28"))
        assertNull(parseBolivianDate("31/02/2026"))
    }
}
