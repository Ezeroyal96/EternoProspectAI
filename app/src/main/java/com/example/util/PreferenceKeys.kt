package com.example.util

object PreferenceKeys {
    const val PREFS_NAME = "eterno_prospect_ai_prefs"
    const val KEY_ONBOARDING_COMPLETED = "onboarding_completed_v1"
    const val KEY_PREFERRED_LANGUAGE = "key_preferred_language"
    const val KEY_PREFERRED_CURRENCY = "key_preferred_currency"

    val SUPPORTED_LANGUAGES = listOf(
        "English (US) — Default",
        "French (Français)",
        "Spanish (Español)",
        "German (Deutsch)",
        "Arabic (العربية)",
        "Portuguese (Português)",
        "Swahili (Kiswahili)",
        "Hausa (Yaren Hausa)"
    )

    val SUPPORTED_CURRENCIES = listOf(
        "₦ (NGN) — Nigerian Naira (Default)",
        "$ (USD) — US Dollar",
        "€ (EUR) — Euro",
        "£ (GBP) — British Pound",
        "₵ (GHS) — Ghanaian Cedi",
        "KSh (KES) — Kenyan Shilling",
        "R (ZAR) — South African Rand",
        "FCFA (XOF) — West African CFA Franc"
    )
}
