package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Calendar date payload (year, month, day).
 */
@JsonClass(generateAdapter = true)
data class GoogleDateDTO(
    @Json(name = "year") val year: Int? = null,
    @Json(name = "month") val month: Int? = null,
    @Json(name = "day") val day: Int? = null
)
