package com.example.util

import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyConverterTest {
    @Test
    fun `formats usd amount into selected currency using exchange rate`() {
        val rates = mapOf(
            "USD" to 1.0,
            "NGN" to 1550.0
        )

        val formatted = CurrencyConverter.format(10000.0, Currency.NGN, rates)

        assertTrue(formatted.contains("15"))
        assertTrue(formatted.contains("500") || formatted.contains("15,500,000") || formatted.contains("₦"))
    }

    @Test
    fun `falls back to usd when rate missing`() {
        val formatted = CurrencyConverter.format(100.0, Currency.NGN, emptyMap())

        assertTrue(formatted.contains("$"))
    }
}
