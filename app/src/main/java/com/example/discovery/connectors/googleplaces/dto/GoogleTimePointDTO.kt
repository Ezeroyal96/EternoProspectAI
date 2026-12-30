package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Opening/closing day and time point payload.
 */
@JsonClass(generateAdapter = true)
data class GoogleTimePointDTO(
    @Json(name = "day") val day: Int? = null,
    @Json(name = "hour") val hour: Int? = null,
    @Json(name = "minute") val minute: Int? = null,
    @Json(name = "date") val date: GoogleDateDTO? = null
)
