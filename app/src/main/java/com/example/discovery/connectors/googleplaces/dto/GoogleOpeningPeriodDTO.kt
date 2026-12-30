package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Weekly schedule open/close period payload.
 */
@JsonClass(generateAdapter = true)
data class GoogleOpeningPeriodDTO(
    @Json(name = "open") val open: GoogleTimePointDTO? = null,
    @Json(name = "close") val close: GoogleTimePointDTO? = null
)
