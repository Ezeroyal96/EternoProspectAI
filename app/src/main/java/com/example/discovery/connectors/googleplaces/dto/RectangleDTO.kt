package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Rectangular viewport bounding box restriction payload.
 */
@JsonClass(generateAdapter = true)
data class RectangleDTO(
    @Json(name = "low") val low: GoogleLatLngDTO? = null,
    @Json(name = "high") val high: GoogleLatLngDTO? = null
)
