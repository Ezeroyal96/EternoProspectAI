package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Root response payload returned by Google Places API Text Search (New) `POST /v1/places:searchText`.
 */
@JsonClass(generateAdapter = true)
data class GooglePlacesSearchResponseDTO(
    @Json(name = "places") val places: List<GooglePlaceDTO>? = null,
    @Json(name = "nextPageToken") val nextPageToken: String? = null
)
