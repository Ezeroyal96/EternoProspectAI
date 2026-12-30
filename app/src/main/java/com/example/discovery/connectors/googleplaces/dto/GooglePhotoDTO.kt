package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Place photo reference and attribution payload.
 */
@JsonClass(generateAdapter = true)
data class GooglePhotoDTO(
    @Json(name = "name") val name: String? = null,
    @Json(name = "widthPx") val widthPx: Int? = null,
    @Json(name = "heightPx") val heightPx: Int? = null,
    @Json(name = "authorAttributions") val authorAttributions: List<GoogleAuthorAttributionDTO>? = null
)
