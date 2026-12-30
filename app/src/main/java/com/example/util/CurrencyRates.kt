package com.example.util

object CurrencyRates {
    const val BASE_CURRENCY = "USD"

    val RATES: Map<String, Double> = mapOf(
        "USD" to 1.0,
        "NGN" to 1550.0,
        "GBP" to 0.79,
        "EUR" to 0.92,
        "GHS" to 15.2,
        "KES" to 129.0,
        "ZAR" to 18.5,
        "XOF" to 560.0
    )

    fun normalizeFromLabel(label: String): String {
        val normalized = label.trim()
        return when {
            normalized.contains("NGN") || normalized.contains("₦") -> "NGN"
            normalized.contains("USD") || normalized.contains("$") -> "USD"
            normalized.contains("EUR") || normalized.contains("€") -> "EUR"
            normalized.contains("GBP") || normalized.contains("£") -> "GBP"
            normalized.contains("GHS") || normalized.contains("₵") -> "GHS"
            normalized.contains("KES") || normalized.contains("KSh") -> "KES"
            normalized.contains("ZAR") || normalized.contains("R ") -> "ZAR"
            normalized.contains("XOF") || normalized.contains("FCFA") -> "XOF"
            else -> BASE_CURRENCY
        }
    }

    fun convertAmount(amount: Double, fromCurrency: String, toCurrency: String): Double {
        val sourceCode = normalizeCurrencyCode(fromCurrency)
        val targetCode = normalizeCurrencyCode(toCurrency)
        if (sourceCode == targetCode) return amount

        val usdEquivalent = amount / (RATES[sourceCode] ?: 1.0)
        return usdEquivalent * (RATES[targetCode] ?: 1.0)
    }

    fun convertAmount(amount: Double, targetCurrency: String): Double {
        return convertAmount(amount, BASE_CURRENCY, targetCurrency)
    }

    fun normalizeCurrencyCode(currency: String): String {
        val sanitized = currency.trim()
        return when {
            sanitized.equals("NGN", ignoreCase = true) || sanitized.contains("₦") -> "NGN"
            sanitized.equals("USD", ignoreCase = true) || sanitized.contains("$") -> "USD"
            sanitized.equals("EUR", ignoreCase = true) || sanitized.contains("€") -> "EUR"
            sanitized.equals("GBP", ignoreCase = true) || sanitized.contains("£") -> "GBP"
            sanitized.equals("GHS", ignoreCase = true) || sanitized.contains("₵") -> "GHS"
            sanitized.equals("KES", ignoreCase = true) || sanitized.contains("KSh") -> "KES"
            sanitized.equals("ZAR", ignoreCase = true) || sanitized.contains("R") -> "ZAR"
            sanitized.equals("XOF", ignoreCase = true) || sanitized.contains("FCFA") -> "XOF"
            else -> sanitized.uppercase()
        }
    }

    fun currencySymbol(currencyCode: String): String {
        return when (normalizeCurrencyCode(currencyCode)) {
            "NGN" -> "₦"
            "EUR" -> "€"
            "GBP" -> "£"
            "GHS" -> "₵"
            "KES" -> "KSh "
            "ZAR" -> "R "
            "XOF" -> "FCFA "
            else -> "$"
        }
    }
}
