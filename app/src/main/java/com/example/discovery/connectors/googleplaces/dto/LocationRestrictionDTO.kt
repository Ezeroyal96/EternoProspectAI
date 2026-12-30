package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Location restriction wrapper payload for Google Places API queries.
 */
@JsonClass(generateAdapter = true)
data class LocationRestrictionDTO(
    @Json(name = "circle") val circle: CircleDTO? = null,
    @Json(name = "rectangle") val rectangle: RectangleDTO? = null
)
