package com.example.discovery.connectors.googleplaces

import com.example.discovery.connectors.ConnectorConfig
import com.example.discovery.connectors.DiscoveryRequest
import com.example.discovery.connectors.googleplaces.dto.GooglePlacesSearchRequestDTO
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class GooglePlacesRequestSerializationTest {

    @Test
    fun request_body_omits_blank_optional_fields() {
        val moshi = Moshi.Builder().build()
        val adapter = moshi.adapter(GooglePlacesSearchRequestDTO::class.java)

        val request = GooglePlacesSearchRequestDTO(
            textQuery = "Restaurants",
            languageCode = null,
            regionCode = null,
            pageSize = null,
            pageToken = "",
            locationBias = null,
            locationRestriction = null,
            minRating = null,
            openNow = null,
            priceLevels = null,
            strictTypeFiltering = null,
            includedType = null
        )

        val json = adapter.toJson(request)

        assertTrue(json.contains("\"textQuery\":\"Restaurants\""))
        assertFalse(json.contains("\"languageCode\""))
        assertFalse(json.contains("\"pageToken\""))
        assertFalse(json.contains("\"regionCode\""))
    }

    @Test
    fun text_queries_use_requested_city_and_country_when_no_coordinates_are_available() {
        val apiClient = GooglePlacesApiClient(
            okHttpClient = OkHttpClient(),
            moshi = Moshi.Builder().build(),
            config = ConnectorConfig(apiKey = "test-key")
        )

        val request = DiscoveryRequest(
            query = "Restaurants",
            city = "Lagos",
            country = "Nigeria",
            radiusMeters = 10_000
        )

        val payload = apiClient.buildValidatedRequest(request)

        assertEquals("Restaurants in Lagos, Nigeria", payload.textQuery)
        assertNull(payload.locationRestriction)
    }

    @Test
    fun location_restriction_is_used_when_coordinates_are_available() {
        val apiClient = GooglePlacesApiClient(
            okHttpClient = OkHttpClient(),
            moshi = Moshi.Builder().build(),
            config = ConnectorConfig(apiKey = "test-key")
        )

        val request = DiscoveryRequest(
            query = "Hotels",
            city = "Lagos",
            country = "Nigeria",
            latitude = 6.5244,
            longitude = 3.3792,
            radiusMeters = 25_000
        )

        val payload = apiClient.buildValidatedRequest(request)

        assertEquals("Hotels", payload.textQuery)
        assertNotNull(payload.locationRestriction)
        assertNotNull(payload.locationRestriction?.circle)
        assertEquals(6.5244, payload.locationRestriction?.circle?.center?.latitude, 0.0001)
        assertEquals(3.3792, payload.locationRestriction?.circle?.center?.longitude, 0.0001)
    }
}
