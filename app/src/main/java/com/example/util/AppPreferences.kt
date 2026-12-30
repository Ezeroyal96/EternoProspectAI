package com.example.util

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object AppPreferences {
    private const val DEFAULT_LANGUAGE = "English (US) — Default"
    private const val DEFAULT_CURRENCY = "₦ (NGN) — Nigerian Naira (Default)"
    private const val DEFAULT_LANGUAGE_CODE = "en"
    private const val DEFAULT_CURRENCY_CODE = "NGN"

    private lateinit var appContext: Context

    private val _selectedLanguage = MutableStateFlow(DEFAULT_LANGUAGE)
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedLanguageCode = MutableStateFlow(DEFAULT_LANGUAGE_CODE)
    val selectedLanguageCode: StateFlow<String> = _selectedLanguageCode.asStateFlow()

    private val _selectedCurrency = MutableStateFlow(DEFAULT_CURRENCY)
    val selectedCurrency: StateFlow<String> = _selectedCurrency.asStateFlow()

    private val _selectedCurrencyCode = MutableStateFlow(DEFAULT_CURRENCY_CODE)
    val selectedCurrencyCode: StateFlow<String> = _selectedCurrencyCode.asStateFlow()

    private val _exchangeRates = MutableStateFlow(CurrencyRates.RATES)
    val exchangeRates: StateFlow<Map<String, Double>> = _exchangeRates.asStateFlow()

    fun initialize(context: Context) {
        if (!::appContext.isInitialized) {
            appContext = context.applicationContext
        }

        val prefs = appContext.getSharedPreferences(PreferenceKeys.PREFS_NAME, Context.MODE_PRIVATE)
        val storedLanguage = prefs.getString(PreferenceKeys.KEY_PREFERRED_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
        val storedCurrency = prefs.getString(PreferenceKeys.KEY_PREFERRED_CURRENCY, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY

        _selectedLanguage.value = storedLanguage
        _selectedLanguageCode.value = normalizeLanguageCode(storedLanguage)
        _selectedCurrency.value = storedCurrency
        _selectedCurrencyCode.value = CurrencyRates.normalizeFromLabel(storedCurrency)
        _exchangeRates.value = CurrencyRates.RATES
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(_selectedLanguageCode.value))
    }

    fun setLanguage(language: String) {
        _selectedLanguage.value = language
        _selectedLanguageCode.value = normalizeLanguageCode(language)
        appContext.getSharedPreferences(PreferenceKeys.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(PreferenceKeys.KEY_PREFERRED_LANGUAGE, language)
            .apply()
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(_selectedLanguageCode.value))
    }

    fun setCurrency(currency: String) {
        _selectedCurrency.value = currency
        _selectedCurrencyCode.value = CurrencyRates.normalizeFromLabel(currency)
        appContext.getSharedPreferences(PreferenceKeys.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(PreferenceKeys.KEY_PREFERRED_CURRENCY, currency)
            .apply()
    }

    fun currentCurrency(): Currency = Currency.fromLabel(_selectedCurrency.value)

    private fun normalizeLanguageCode(languageLabel: String): String {
        val cleaned = languageLabel.trim()
        return when {
            cleaned.contains("French", ignoreCase = true) -> "fr"
            cleaned.contains("Spanish", ignoreCase = true) -> "es"
            cleaned.contains("German", ignoreCase = true) -> "de"
            cleaned.contains("Arabic", ignoreCase = true) -> "ar"
            cleaned.contains("Portuguese", ignoreCase = true) -> "pt"
            cleaned.contains("Swahili", ignoreCase = true) -> "sw"
            cleaned.contains("Hausa", ignoreCase = true) -> "ha"
            cleaned.startsWith("en", ignoreCase = true) -> "en"
            else -> "en"
        }
    }
}
