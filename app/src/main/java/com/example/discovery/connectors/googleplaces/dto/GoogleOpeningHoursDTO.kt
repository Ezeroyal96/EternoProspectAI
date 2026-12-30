package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Operating hours payload returned by Google Places API (New).
 */
@JsonClass(generateAdapter = true)
data class GoogleOpeningHoursDTO(
    @Json(name = "openNow") val openNow: Boolean? = null,
    @Json(name = "periods") val periods: List<GoogleOpeningPeriodDTO>? = null,
    @Json(name = "weekdayDescriptions") val weekdayDescriptions: List<String>? = null
)
