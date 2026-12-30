package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * JSON request payload for Google Places API Text Search (New) `POST /v1/places:searchText`.
 */
@JsonClass(generateAdapter = true)
data class GooglePlacesSearchRequestDTO(
    @Json(name = "textQuery") val textQuery: String,
    @Json(name = "languageCode") val languageCode: String? = null,
    @Json(name = "regionCode") val regionCode: String? = null,
    @Json(name = "pageSize") val pageSize: Int? = null,
    @Json(name = "pageToken") val pageToken: String? = null,
    @Json(name = "locationBias") val locationBias: LocationRestrictionDTO? = null,
    @Json(name = "locationRestriction") val locationRestriction: LocationRestrictionDTO? = null,
    @Json(name = "minRating") val minRating: Double? = null,
    @Json(name = "openNow") val openNow: Boolean? = null,
    @Json(name = "priceLevels") val priceLevels: List<String>? = null,
    @Json(name = "strictTypeFiltering") val strictTypeFiltering: Boolean? = null,
    @Json(name = "includedType") val includedType: String? = null
)
