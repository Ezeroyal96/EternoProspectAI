package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Geographical WGS-84 coordinate pair payload.
 */
@JsonClass(generateAdapter = true)
data class GoogleLatLngDTO(
    @Json(name = "latitude") val latitude: Double? = null,
    @Json(name = "longitude") val longitude: Double? = null
)
