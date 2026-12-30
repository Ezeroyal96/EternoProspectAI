package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Open Location Code (Plus Code) location payload.
 */
@JsonClass(generateAdapter = true)
data class GooglePlusCodeDTO(
    @Json(name = "globalCode") val globalCode: String? = null,
    @Json(name = "compoundCode") val compoundCode: String? = null
)
