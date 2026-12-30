package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Circular geographical search area restriction payload.
 */
@JsonClass(generateAdapter = true)
data class CircleDTO(
    @Json(name = "center") val center: GoogleLatLngDTO? = null,
    @Json(name = "radius") val radius: Double? = null
)
