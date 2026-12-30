package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Localized string object payload returned by Google Places API (New).
 */
@JsonClass(generateAdapter = true)
data class GoogleLocalizedTextDTO(
    @Json(name = "text") val text: String? = null,
    @Json(name = "languageCode") val languageCode: String? = null
)
