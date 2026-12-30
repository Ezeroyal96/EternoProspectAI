package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Structured address component payload returned by Google Places API (New).
 */
@JsonClass(generateAdapter = true)
data class GoogleAddressComponentDTO(
    @Json(name = "longText") val longText: String? = null,
    @Json(name = "shortText") val shortText: String? = null,
    @Json(name = "types") val types: List<String>? = null,
    @Json(name = "languageCode") val languageCode: String? = null
)
