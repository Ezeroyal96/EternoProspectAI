package com.example.util

import android.content.Context
import java.text.NumberFormat
import java.util.Locale

object CurrencyFormatter {

    fun format(context: Context, amount: Double): String {
        return format(amount, AppPreferences.selectedCurrencyCode.value)
    }

    fun format(amount: Double, currencyCode: String = AppPreferences.selectedCurrencyCode.value): String {
        val normalizedCode = CurrencyRates.normalizeCurrencyCode(currencyCode)
        val convertedAmount = CurrencyRates.convertAmount(amount, normalizedCode)
        val symbol = CurrencyRates.currencySymbol(normalizedCode)
        val formatter = NumberFormat.getNumberInstance(Locale.US)
        formatter.maximumFractionDigits = 0
        return "$symbol${formatter.format(convertedAmount)}"
    }

    fun getSymbol(context: Context): String {
        return CurrencyRates.currencySymbol(AppPreferences.selectedCurrencyCode.value)
    }

    fun getSelectedCurrencyCode(context: Context): String {
        return AppPreferences.selectedCurrencyCode.value
    }

    fun convertAmount(amount: Double, targetCurrency: String): Double {
        return CurrencyRates.convertAmount(amount, targetCurrency)
    }
}

