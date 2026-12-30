package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Geographical viewport bounding box representation payload.
 */
@JsonClass(generateAdapter = true)
data class GoogleViewportDTO(
    @Json(name = "low") val low: GoogleLatLngDTO? = null,
    @Json(name = "high") val high: GoogleLatLngDTO? = null
)
