package com.example.ui.localization

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.util.Currency
import com.example.viewmodel.AppSettingsViewModel

val LocalAppLanguage = compositionLocalOf { "en" }
val LocalAppCurrency = compositionLocalOf { Currency.USD }

@Composable
fun AppLanguageProvider(
    viewModel: AppSettingsViewModel,
    content: @Composable () -> Unit
) {
    val language by viewModel.selectedLanguageCode.collectAsStateWithLifecycle()
    val currency by viewModel.selectedCurrency.collectAsStateWithLifecycle()
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalAppCurrency provides currency,
        content = content
    )
}
