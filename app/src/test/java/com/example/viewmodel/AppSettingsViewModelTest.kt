package com.example.viewmodel

import com.example.util.Currency
import com.example.util.CurrencyConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppSettingsViewModelTest {
    @Test
    fun `currency converter uses selected currency and fallback rates`() {
        val rates = mapOf(
            "USD" to 1.0,
            "NGN" to 1550.0
        )

        val formatted = CurrencyConverter.format(10000.0, Currency.NGN, rates)
        assertTrue(formatted.contains("₦") || formatted.contains("NGN"))
        assertTrue(formatted.contains("15") || formatted.contains("15,500,000"))

        val fallback = CurrencyConverter.format(100.0, Currency.NGN, emptyMap())
        assertTrue(fallback.startsWith("$") || fallback.contains("$"))
    }

    @Test
    fun `settings view model exposes language and currency flows`() {
        val viewModel = AppSettingsViewModel()
        assertEquals("en", viewModel.selectedLanguageCode.value)
        assertEquals(Currency.USD, viewModel.selectedCurrency.value)
    }
}
