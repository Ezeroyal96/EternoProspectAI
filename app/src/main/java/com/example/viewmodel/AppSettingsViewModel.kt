package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.util.AppPreferences
import com.example.util.Currency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppSettingsViewModel : ViewModel() {
    private val _selectedLanguage = MutableStateFlow(AppPreferences.selectedLanguage.value)
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    private val _selectedLanguageCode = MutableStateFlow(AppPreferences.selectedLanguageCode.value)
    val selectedLanguageCode: StateFlow<String> = _selectedLanguageCode.asStateFlow()

    private val _selectedCurrencyLabel = MutableStateFlow(AppPreferences.selectedCurrency.value)
    val selectedCurrencyLabel: StateFlow<String> = _selectedCurrencyLabel.asStateFlow()

    private val _selectedCurrency = MutableStateFlow(AppPreferences.currentCurrency())
    val selectedCurrency: StateFlow<Currency> = _selectedCurrency.asStateFlow()

    val selectedCurrencyCode: StateFlow<String> = AppPreferences.selectedCurrencyCode
    val exchangeRates: StateFlow<Map<String, Double>> = AppPreferences.exchangeRates

    fun setLanguage(language: String) {
        AppPreferences.setLanguage(language)
        _selectedLanguage.value = language
        _selectedLanguageCode.value = AppPreferences.selectedLanguageCode.value
    }

    fun setCurrency(currency: String) {
        AppPreferences.setCurrency(currency)
        _selectedCurrencyLabel.value = currency
        _selectedCurrency.value = AppPreferences.currentCurrency()
    }
}
