package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Author attribution payload for photo and review content.
 */
@JsonClass(generateAdapter = true)
data class GoogleAuthorAttributionDTO(
    @Json(name = "displayName") val displayName: String? = null,
    @Json(name = "uri") val uri: String? = null,
    @Json(name = "photoUri") val photoUri: String? = null
)
