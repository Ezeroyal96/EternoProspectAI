package com.example.discovery.connectors.googleplaces.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

/**
 * Place entity DTO mirroring Google Places API (New) place payload schema.
 */
@JsonClass(generateAdapter = true)
data class GooglePlaceDTO(
    @Json(name = "id") val id: String? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "types") val types: List<String>? = null,
    @Json(name = "primaryType") val primaryType: String? = null,
    @Json(name = "primaryTypeDisplayName") val primaryTypeDisplayName: GoogleLocalizedTextDTO? = null,
    @Json(name = "displayName") val displayName: GoogleLocalizedTextDTO? = null,
    @Json(name = "nationalPhoneNumber") val nationalPhoneNumber: String? = null,
    @Json(name = "internationalPhoneNumber") val internationalPhoneNumber: String? = null,
    @Json(name = "formattedAddress") val formattedAddress: String? = null,
    @Json(name = "addressComponents") val addressComponents: List<GoogleAddressComponentDTO>? = null,
    @Json(name = "plusCode") val plusCode: GooglePlusCodeDTO? = null,
    @Json(name = "location") val location: GoogleLatLngDTO? = null,
    @Json(name = "viewport") val viewport: GoogleViewportDTO? = null,
    @Json(name = "rating") val rating: Double? = null,
    @Json(name = "googleMapsUri") val googleMapsUri: String? = null,
    @Json(name = "websiteUri") val websiteUri: String? = null,
    @Json(name = "reviews") val reviews: List<GoogleReviewDTO>? = null,
    @Json(name = "regularOpeningHours") val regularOpeningHours: GoogleOpeningHoursDTO? = null,
    @Json(name = "photos") val photos: List<GooglePhotoDTO>? = null,
    @Json(name = "businessStatus") val businessStatus: String? = null,
    @Json(name = "priceLevel") val priceLevel: String? = null,
    @Json(name = "userRatingCount") val userRatingCount: Int? = null,
    @Json(name = "shortFormattedAddress") val shortFormattedAddress: String? = null,
    @Json(name = "utcOffsetMinutes") val utcOffsetMinutes: Int? = null
)
