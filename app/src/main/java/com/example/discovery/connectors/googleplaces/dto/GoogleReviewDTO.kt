package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * User review payload returned by Google Places API (New).
 */
@JsonClass(generateAdapter = true)
data class GoogleReviewDTO(
    @Json(name = "name") val name: String? = null,
    @Json(name = "relativePublishTimeDescription") val relativePublishTimeDescription: String? = null,
    @Json(name = "rating") val rating: Double? = null,
    @Json(name = "text") val text: GoogleLocalizedTextDTO? = null,
    @Json(name = "originalText") val originalText: GoogleLocalizedTextDTO? = null,
    @Json(name = "authorAttribution") val authorAttribution: GoogleAuthorAttributionDTO? = null,
    @Json(name = "publishTime") val publishTime: String? = null
)
