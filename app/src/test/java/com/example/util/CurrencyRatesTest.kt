package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrencyRatesTest {
    @Test
    fun `converts base amount to selected currency using exchange rates`() {
        assertEquals(8000.0, CurrencyRates.convertAmount(10000.0, "USD", "GBP"), 0.01)
        assertEquals(12500000.0, CurrencyRates.convertAmount(10000.0, "USD", "NGN"), 0.01)
        assertEquals(15000.0, CurrencyRates.convertAmount(10000.0, "NGN", "USD"), 0.01)
    }

    @Test
    fun `normalizes currency labels to ISO codes`() {
        assertEquals("NGN", CurrencyRates.normalizeFromLabel("₦ (NGN) — Nigerian Naira (Default)"))
        assertEquals("USD", CurrencyRates.normalizeFromLabel("$ (USD) — US Dollar"))
        assertEquals("GBP", CurrencyRates.normalizeFromLabel("£ (GBP) — British Pound"))
    }
}
