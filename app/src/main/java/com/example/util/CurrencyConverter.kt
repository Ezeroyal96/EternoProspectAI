package com.example.util

import java.text.NumberFormat
import java.util.Locale

enum class Currency(val tag: String, val code: String) {
    USD("en-US", "USD"),
    GBP("en-GB", "GBP"),
    EUR("fr-FR", "EUR"),
    NGN("en-NG", "NGN"),
    KES("en-KE", "KES"),
    ZAR("en-ZA", "ZAR"),
    GHS("en-GH", "GHS"),
    XOF("fr-FR", "XOF");

    companion object {
        fun fromCode(code: String): Currency {
            return entries.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) }
                ?: USD
        }

        fun fromLabel(label: String): Currency {
            val trimmed = label.trim()
            return when {
                trimmed.contains("NGN", ignoreCase = true) || trimmed.contains("₦") -> NGN
                trimmed.contains("USD", ignoreCase = true) || trimmed.contains("$") -> USD
                trimmed.contains("EUR", ignoreCase = true) || trimmed.contains("€") -> EUR
                trimmed.contains("GBP", ignoreCase = true) || trimmed.contains("£") -> GBP
                trimmed.contains("GHS", ignoreCase = true) || trimmed.contains("₵") -> GHS
                trimmed.contains("KES", ignoreCase = true) || trimmed.contains("KSh", ignoreCase = true) -> KES
                trimmed.contains("ZAR", ignoreCase = true) || trimmed.contains("R ", ignoreCase = true) -> ZAR
                trimmed.contains("XOF", ignoreCase = true) || trimmed.contains("FCFA", ignoreCase = true) -> XOF
                else -> USD
            }
        }
    }
}

object CurrencyConverter {
    fun format(amountInUsd: Double, currency: Currency, rates: Map<String, Double>): String {
        val safeRates = if (rates.isEmpty()) CurrencyRates.RATES else rates
        val rate = safeRates[currency.code] ?: safeRates["USD"] ?: 1.0
        val converted = amountInUsd * rate
        val locale = Locale.forLanguageTag(currency.tag)
        val formatter = NumberFormat.getCurrencyInstance(locale).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }
        return formatter.format(converted)
    }

    fun format(amountInUsd: Double, currencyCode: String, rates: Map<String, Double>): String {
        val currency = Currency.fromCode(currencyCode)
        return format(amountInUsd, currency, rates)
    }
}
